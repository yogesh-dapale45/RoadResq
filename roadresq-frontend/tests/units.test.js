import { describe, it, expect, beforeEach, vi } from 'vitest';
import axios from 'axios';
import { featureToPlace } from '@/api/geocodeApi';
import { distanceKm, estimateEtaMinutes, formatAge, formatDistance, isValidCoordinate } from '@/utils/geo';
import { IDLE_LIMIT_MS, getLastActivity, hasKeepAlive, isIdleTooLong, markActivity, popKeepAlive, pushKeepAlive, setLogoutReason, takeLogoutReason } from '@/utils/session';
import { getFreshAccessToken } from '@/api/axiosClient';
import { getAccessToken, getRefreshToken, saveTokens } from '@/utils/tokenStorage';

const token = (payload) => `aaa.${btoa(JSON.stringify(payload)).replace(/=+$/, '')}.bbb`;
const secondsFromNow = (s) => Math.floor(Date.now() / 1000) + s;

beforeEach(() => { localStorage.clear(); sessionStorage.clear(); vi.restoreAllMocks(); });

describe('place search results', () => {
  it('turns a Photon feature into a place', () => {
    const place = featureToPlace({
      geometry: { coordinates: [73.8567, 18.5204] },
      properties: { osm_type: 'N', osm_id: 5, name: 'Shivaji Nagar', district: 'Pune City', city: 'Pune', state: 'Maharashtra', postcode: '411005', country: 'India' },
    });
    expect(place.latitude).toBe(18.5204);
    expect(place.longitude).toBe(73.8567);
    expect(place.label).toBe('Shivaji Nagar, Pune City, Pune, Maharashtra, 411005, India');
    expect(place.shortLabel).toBe('Shivaji Nagar');
  });
  it('does not repeat the same part twice and copes with missing fields', () => {
    const place = featureToPlace({ geometry: { coordinates: [1, 2] }, properties: { name: 'Pune', city: 'Pune', country: 'India' } });
    expect(place.label).toBe('Pune, India');
  });
});

describe('geo helpers', () => {
  it('measures distance', () => {
    expect(Math.round(distanceKm(18.5204, 73.8567, 19.076, 72.8777))).toBe(120);
    expect(distanceKm(18.5, 73.8, 18.5, 73.8)).toBe(0);
  });
  it('estimates arrival and formats', () => {
    expect(estimateEtaMinutes(5)).toBe(12);
    expect(estimateEtaMinutes(0.01)).toBe(1);
    expect(formatDistance(0.45)).toBe('450 m');
    expect(formatDistance(2.345)).toBe('2.3 km');
    expect(formatAge(2)).toBe('just now');
    expect(formatAge(30)).toBe('30 s ago');
    expect(formatAge(180)).toBe('3 min ago');
  });
  it('validates coordinates', () => {
    expect(isValidCoordinate(18.5, 73.8)).toBe(true);
    expect(isValidCoordinate('', 73.8)).toBe(false);
    expect(isValidCoordinate(91, 0)).toBe(false);
    expect(isValidCoordinate(0, 181)).toBe(false);
  });
});

describe('session inactivity rule', () => {
  it('no recorded activity counts as too long ago', () => { expect(isIdleTooLong()).toBe(true); });
  it('recent activity is fine, 31 minutes ago is not', () => {
    markActivity();
    expect(isIdleTooLong()).toBe(false);
    localStorage.setItem('roadresq_last_activity', String(Date.now() - IDLE_LIMIT_MS - 60000));
    expect(isIdleTooLong()).toBe(true);
    expect(getLastActivity()).toBeGreaterThan(0);
  });
  it('keep-alive counter', () => {
    expect(hasKeepAlive()).toBe(false);
    pushKeepAlive(); pushKeepAlive();
    popKeepAlive();
    expect(hasKeepAlive()).toBe(true);
    popKeepAlive(); popKeepAlive();
    expect(hasKeepAlive()).toBe(false);
  });
  it('logout reason is shown once', () => {
    setLogoutReason('Bye');
    expect(takeLogoutReason()).toBe('Bye');
    expect(takeLogoutReason()).toBeNull();
  });
});

describe('access token renewal (getFreshAccessToken)', () => {
  it('keeps a token that is valid for a while, without calling the server', async () => {
    const t = token({ sub: '2', role: 'CUSTOMER', exp: secondsFromNow(600) });
    saveTokens({ accessToken: t, refreshToken: 'r1' });
    const post = vi.spyOn(axios, 'post');
    expect(await getFreshAccessToken()).toBe(t);
    expect(post).not.toHaveBeenCalled();
  });
  it('renews an expired token with the refresh token and stores the new pair', async () => {
    saveTokens({ accessToken: token({ sub: '2', role: 'CUSTOMER', exp: secondsFromNow(-60) }), refreshToken: 'r1' });
    const fresh = token({ sub: '2', role: 'CUSTOMER', exp: secondsFromNow(900) });
    const post = vi.spyOn(axios, 'post').mockResolvedValue({ data: { data: { accessToken: fresh, refreshToken: 'r2' } } });
    expect(await getFreshAccessToken()).toBe(fresh);
    expect(post).toHaveBeenCalledTimes(1);
    expect(getAccessToken()).toBe(fresh);
    expect(getRefreshToken()).toBe('r2');
  });
  it('renews a token that is about to expire (less than 30 s left)', async () => {
    saveTokens({ accessToken: token({ sub: '2', role: 'CUSTOMER', exp: secondsFromNow(10) }), refreshToken: 'r1' });
    const fresh = token({ sub: '2', role: 'CUSTOMER', exp: secondsFromNow(900) });
    vi.spyOn(axios, 'post').mockResolvedValue({ data: { data: { accessToken: fresh, refreshToken: 'r2' } } });
    expect(await getFreshAccessToken()).toBe(fresh);
  });
  it('several calls at once cause only one refresh', async () => {
    saveTokens({ accessToken: token({ sub: '2', role: 'CUSTOMER', exp: secondsFromNow(-60) }), refreshToken: 'r1' });
    const fresh = token({ sub: '2', role: 'CUSTOMER', exp: secondsFromNow(900) });
    const post = vi.spyOn(axios, 'post').mockResolvedValue({ data: { data: { accessToken: fresh, refreshToken: 'r2' } } });
    await Promise.all([getFreshAccessToken(), getFreshAccessToken(), getFreshAccessToken()]);
    expect(post).toHaveBeenCalledTimes(1);
  });
  it('ends the session when the refresh token is no longer accepted', async () => {
    saveTokens({ accessToken: token({ sub: '2', role: 'CUSTOMER', exp: secondsFromNow(-60) }), refreshToken: 'old' });
    vi.spyOn(axios, 'post').mockRejectedValue({ response: { status: 401, data: { message: 'Invalid or expired refresh token' } } });
    const loggedOut = vi.fn();
    window.addEventListener('auth:logout', loggedOut);
    await expect(getFreshAccessToken()).rejects.toBeTruthy();
    window.removeEventListener('auth:logout', loggedOut);
    expect(getAccessToken()).toBeNull();
    expect(getRefreshToken()).toBeNull();
    expect(loggedOut).toHaveBeenCalledTimes(1);
    expect(takeLogoutReason()).toMatch(/session has expired/i);
  });
});
