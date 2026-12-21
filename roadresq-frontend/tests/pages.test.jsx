import { describe, it, expect, beforeEach, vi } from 'vitest';
import { render, screen, cleanup, fireEvent, act, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';

// ---- fake backend: every api call goes through axiosClient ----
vi.mock('@/api/axiosClient', () => {
  const call = (method, url, body) => {
    const table = globalThis.__fake || {};
    const key = `${method} ${url}`;
    (globalThis.__calls = globalThis.__calls || []).push({ method, url, body });
    if (!(key in table)) return Promise.reject({ response: { status: 404, data: { message: `no fake for ${key}` } } });
    const value = table[key];
    if (value && value.__error) return Promise.reject({ response: value.__error });
    if (value && value.__envelope) return Promise.resolve({ data: value.__envelope });
    return Promise.resolve({ data: { message: 'ok', data: value } });
  };
  const client = { get: (url) => call('GET', url), post: (url, body) => call('POST', url, body), put: (url, body) => call('PUT', url, body), patch: (url, body) => call('PATCH', url, body) };
  return {
    default: client,
    unwrap: (promise) => promise.then((r) => r.data.data),
    getFreshAccessToken: async () => 'fake-token',
    wsUrl: 'ws://test/ws',
    baseURL: 'http://test',
  };
});

// ---- maps: tiles and canvas are not needed to test our logic ----
vi.mock('react-leaflet', async () => {
  const { createElement } = await import('react');
  const box = (testid) => ({ children }) => createElement('div', { 'data-testid': testid }, children);
  const map = { flyTo() {}, setView() {}, fitBounds() {}, panTo() {}, getZoom: () => 10, getBounds: () => ({ contains: () => true }) };
  return {
    MapContainer: box('map'),
    Marker: box('marker'),
    Popup: box('popup'),
    TileLayer: () => null,
    Polyline: () => null,
    Circle: () => null,
    useMap: () => map,
    useMapEvents: () => null,
  };
});

// ---- WebSocket: a fake STOMP client we can push points into ----
vi.mock('@stomp/stompjs', () => {
  class Client {
    constructor(config) { this.config = config; this.subs = {}; globalThis.__stomp = this; }
    activate() { Promise.resolve(this.config.beforeConnect?.()).then(() => this.config.onConnect?.()); }
    deactivate() {}
    subscribe(destination, callback) { this.subs[destination] = callback; return { unsubscribe() {} }; }
  }
  return { Client };
});

// ---- address search ----
vi.mock('@/api/geocodeApi', async (importOriginal) => {
  const actual = await importOriginal();
  return {
    ...actual,
    searchPlaces: vi.fn(async () => [{ id: 'p1', label: 'Shivaji Nagar, Pune, Maharashtra, India', shortLabel: 'Shivaji Nagar', latitude: 18.5308, longitude: 73.8475 }]),
    reverseGeocode: vi.fn(async () => 'Shivaji Nagar, Pune'),
  };
});

import App from '@/App';
import { AuthProvider } from '@/context/AuthContext';
import { ToastProvider } from '@/context/ToastContext';

const makeToken = (role) => `aaa.${btoa(JSON.stringify({ sub: '2', role, email: 'x@test.com', exp: Math.floor(Date.now() / 1000) + 900 })).replace(/=+$/, '')}.bbb`;
const login = (role) => {
  localStorage.setItem('roadresq_access_token', makeToken(role));
  localStorage.setItem('roadresq_last_activity', String(Date.now()));
};

const vehicle = { vehicleType: 'CAR', registrationNumber: 'MH12AB1234', brand: 'Maruti', model: 'Swift', color: 'White' };
const location = { latitude: 18.5204, longitude: 73.8567, address: 'Near Shivaji Nagar bridge' };
const request = (over = {}) => ({
  id: 7, status: 'SEARCHING', serviceTypeId: 1, serviceName: 'Puncture Repair', basePrice: 200, visitingCharge: 100, labourCharge: 150, perKmCharge: 12.5,
  vehicle, location, description: 'Flat tyre', providerId: null, cancelReason: null, assignedAt: null, completedAt: null,
  createdAt: '2026-12-10T10:00:00', updatedAt: '2026-12-10T10:00:00', ...over,
});
const service = { id: 1, name: 'Puncture Repair', description: 'Tyre fix', vehicleType: 'CAR', basePrice: 200, visitingCharge: 100, labourCharge: 150, perKmCharge: 12.5, active: true };
const profile = (over = {}) => ({
  providerId: 3, name: 'Yash', email: 'y@test.com', phone: '7845784578', approvalStatus: 'APPROVED', approvalReason: null, available: true,
  serviceRadiusKm: 10, latitude: 18.5204, longitude: 73.8567, lastLocationUpdate: '2026-12-10T10:00:00', serviceTypeIds: [1], createdAt: '2026-12-10T09:00:00', ...over,
});
const bill = { requestId: 7, serviceName: 'Puncture Repair', baseAmount: 200, visitingAmount: 100, labourAmount: 150, distanceKm: 1.11, perKmRate: 12.5, distanceAmount: 13.88, extraAmount: 150, notes: 'Valve replaced', totalAmount: 613.88, paymentStatus: 'UNPAID', createdAt: '2026-12-10T11:00:00', paidAt: null };

const show = (path) => render(
  <MemoryRouter initialEntries={[path]}>
    <ToastProvider><AuthProvider><App /></AuthProvider></ToastProvider>
  </MemoryRouter>
);

beforeEach(() => {
  cleanup(); localStorage.clear(); sessionStorage.clear(); globalThis.__fake = {}; globalThis.__calls = []; globalThis.__stomp = undefined;
  Object.defineProperty(globalThis.navigator, 'geolocation', { configurable: true, value: { getCurrentPosition: (ok) => ok({ coords: { latitude: 18.5204, longitude: 73.8567 } }) } });
});

describe('public pages', () => {
  it('landing page for guests', async () => { show('/'); expect(await screen.findByText(/Stuck on the road/)).toBeTruthy(); });
  it('login page', async () => { show('/login'); expect(await screen.findByText('Welcome back')).toBeTruthy(); });
  it('provider register page', async () => { show('/provider/register'); expect(await screen.findByText('Become a provider')).toBeTruthy(); });
  it('protected page without login goes to login', async () => { show('/customer'); expect(await screen.findByText('Welcome back')).toBeTruthy(); });
  it('provider area without login goes to provider login', async () => { show('/provider/jobs'); expect(await screen.findByText('Provider login')).toBeTruthy(); });
  it('unknown url', async () => { show('/nope'); expect(await screen.findByText('Page not found')).toBeTruthy(); });
});

describe('session expiry', () => {
  it('a token left behind after a long absence is not trusted: you land on login with the reason', async () => {
    localStorage.setItem('roadresq_access_token', makeToken('CUSTOMER'));
    localStorage.setItem('roadresq_last_activity', String(Date.now() - 24 * 60 * 60 * 1000)); // a day ago
    show('/customer');
    expect(await screen.findByText('Welcome back')).toBeTruthy();
    expect(await screen.findByText(/You were away for a while/)).toBeTruthy();
    expect(localStorage.getItem('roadresq_access_token')).toBeNull();
  });
  it('a recent token is trusted', async () => {
    login('CUSTOMER');
    globalThis.__fake['GET /api/users/me'] = { id: 2, name: 'Asha Rao', email: 'a@test.com', phone: '1', role: 'CUSTOMER' };
    globalThis.__fake['POST /api/requests/getMyRequests'] = [];
    show('/customer');
    expect(await screen.findByText(/Hello, Asha/)).toBeTruthy();
  });
  it('the forced-logout event sends you to login with the reason', async () => {
    login('CUSTOMER');
    globalThis.__fake['GET /api/users/me'] = { id: 2, name: 'Asha', email: 'a@test.com', phone: '1', role: 'CUSTOMER' };
    globalThis.__fake['POST /api/requests/getMyRequests'] = [];
    show('/customer');
    await screen.findByText(/Hello, Asha/);
    sessionStorage.setItem('roadresq_logout_reason', 'Your session has expired. Please log in again.');
    localStorage.removeItem('roadresq_access_token');
    act(() => { window.dispatchEvent(new Event('auth:logout')); });
    expect(await screen.findByText('Welcome back')).toBeTruthy();
    expect(await screen.findByText(/session has expired/)).toBeTruthy();
  });
});

describe('customer', () => {
  beforeEach(() => {
    login('CUSTOMER');
    Object.assign(globalThis.__fake, {
      'GET /api/users/me': { id: 2, name: 'Asha', email: 'a@test.com', phone: '9876543210', role: 'CUSTOMER' },
      'POST /api/requests/getMyRequests': [request({ status: 'ASSIGNED', providerId: 3 })],
      'POST /api/services/getServices': [service],
    });
  });
  it('home: greeting, stats, active request with timeline', async () => {
    show('/customer');
    expect(await screen.findByText(/Hello, Asha/)).toBeTruthy();
    expect(await screen.findByText('Total requests')).toBeTruthy();
    expect(await screen.findByText('Your active request')).toBeTruthy();
    expect(await screen.findByText('Provider assigned')).toBeTruthy();
    expect(await screen.findByText('Track provider')).toBeTruthy();
  });
  it('my requests list', async () => { show('/customer/requests'); expect(await screen.findByText(/#7 · Puncture Repair/)).toBeTruthy(); });
  it('new request: vehicle -> service -> search a place -> providers near that spot', async () => {
    globalThis.__fake['POST /api/tracking/nearbyProviders'] = [
      { providerId: 3, name: 'Yash', distanceKm: 1.2, serviceRadiusKm: 10, latitude: 18.53, longitude: 73.85, serviceTypeIds: [1], averageRating: 4.6, ratingCount: 23 },
      { providerId: 4, name: 'Ravi', distanceKm: 3.4, serviceRadiusKm: 15, latitude: 18.54, longitude: 73.86, serviceTypeIds: [1], averageRating: null, ratingCount: 0 },
    ];
    globalThis.__fake['POST /api/provider/getPublicProfile'] = {
      providerId: 3, name: 'Yash', memberSince: '2026-11-01T09:00:00', serviceRadiusKm: 10, serviceTypeIds: [1],
      averageRating: 4.6, ratingCount: 23, distribution: { 1: 0, 2: 1, 3: 2, 4: 7, 5: 13 },
      reviews: [{ requestId: 5, serviceName: 'Puncture Repair', rating: 5, comment: 'Quick and friendly', createdAt: '2026-12-01T10:00:00' }],
    };
    show('/customer/new-request');
    await screen.findByText('Which vehicle broke down?');
    fireEvent.change(screen.getByLabelText(/Vehicle type/), { target: { value: 'CAR' } });
    fireEvent.click(screen.getByText('Next: choose service'));

    fireEvent.click(await screen.findByText('Puncture Repair'));
    fireEvent.click(screen.getByText('Next: location'));

    await screen.findByText('Where are you?');
    fireEvent.change(screen.getByLabelText('Search a place'), { target: { value: 'Shivaji Nagar' } });
    fireEvent.click(await screen.findByText('Shivaji Nagar', {}, { timeout: 3000 }));

    expect(await screen.findByText(/2 providers available near this spot/, {}, { timeout: 4000 })).toBeTruthy();
    expect((await screen.findAllByText(/Yash/)).length).toBeGreaterThan(0); // in the list and on the map
    // stars: one provider has reviews, the other is new
    expect(await screen.findByText('4.6')).toBeTruthy();
    expect((await screen.findAllByText(/\(23\)/)).length).toBeGreaterThan(0);
    expect((await screen.findAllByText(/New · no reviews yet/)).length).toBeGreaterThan(0);
    // open a provider's profile
    fireEvent.click((await screen.findAllByText('View profile'))[0]);
    expect(await screen.findByText('Provider profile')).toBeTruthy();
    expect(await screen.findByText('23 reviews')).toBeTruthy();
    expect(await screen.findByText('Quick and friendly')).toBeTruthy();
    expect((await screen.findAllByText(/Puncture Repair \(CAR\)/)).length).toBeGreaterThan(0);
    // the address filled in by the search is kept
    expect(screen.getByLabelText('Search a place').value).toMatch(/Shivaji Nagar/);
  });
  it('request details: searching has no tracking card', async () => {
    globalThis.__fake['POST /api/requests/getRequest'] = request();
    show('/customer/requests/7');
    expect(await screen.findByText('Searching for a provider near you...')).toBeTruthy();
    expect(screen.queryByText('Track your provider')).toBeNull();
  });
  it('request details: assigned shows live tracking, and a pushed point makes it Live', async () => {
    globalThis.__fake['POST /api/requests/getRequest'] = request({ status: 'ON_THE_WAY', providerId: 3 });
    globalThis.__fake['POST /api/tracking/getProviderLocation'] = {
      requestId: 7, status: 'ON_THE_WAY', providerId: 3, providerName: 'Yash', providerPhone: '7845784578',
      latitude: 18.5304, longitude: 73.8567, updatedAt: Date.now() - 120000, live: false, averageRating: 4.4, ratingCount: 12,
    };
    show('/customer/requests/7');
    expect(await screen.findByText('Track your provider')).toBeTruthy();
    expect((await screen.findAllByText('Yash')).length).toBeGreaterThan(0); // card header and map popup
    expect(await screen.findByText(/Arrives in/)).toBeTruthy();
    expect((await screen.findAllByText('4.4')).length).toBeGreaterThan(0); // the provider's rating next to the name
    expect(await screen.findByText(/Last seen/)).toBeTruthy();

    // the server pushes a fresh point over the WebSocket
    await waitFor(() => expect(globalThis.__stomp?.subs['/topic/request/7/location']).toBeTruthy());
    act(() => {
      globalThis.__stomp.subs['/topic/request/7/location']({
        body: JSON.stringify({ requestId: 7, providerId: 3, latitude: 18.5262, longitude: 73.8567, updatedAt: Date.now() }),
      });
    });
    expect(await screen.findByText('Live')).toBeTruthy();
    expect(screen.getByText('Call').closest('a').getAttribute('href')).toBe('tel:7845784578');
  });
  it('completed request shows the bill', async () => {
    globalThis.__fake['POST /api/requests/getRequest'] = request({ status: 'COMPLETED', providerId: 3 });
    globalThis.__fake['POST /api/requests/getBill'] = bill;
    globalThis.__fake['POST /api/requests/getReview'] = null;
    show('/customer/requests/7');
    expect(await screen.findByText('Total')).toBeTruthy();
    expect(await screen.findByText('₹613.88')).toBeTruthy();
  });
});

describe('provider', () => {
  beforeEach(() => login('PROVIDER'));
  it('profile page: location with map, services, availability', async () => {
    Object.assign(globalThis.__fake, {
      'GET /api/provider/getMyProfile': profile({ approvalStatus: 'PENDING', available: false }),
      'POST /api/services/getServices': [service],
    });
    show('/provider');
    expect(await screen.findByText('My profile and settings')).toBeTruthy();
    expect(await screen.findByText('Services I offer')).toBeTruthy();
    expect(await screen.findByText(/waiting for admin approval/)).toBeTruthy();
    expect(await screen.findByText('My location and service area')).toBeTruthy();
    expect(await screen.findByLabelText('Search a place')).toBeTruthy();
  });
  it('jobs: nearby requests when there is no active job', async () => {
    Object.assign(globalThis.__fake, {
      'POST /api/requests/getMyJobs': [],
      'GET /api/requests/getNearbyRequests': { __envelope: { message: 'ok', data: [{
        id: 7, serviceTypeId: 1, serviceName: 'Puncture Repair', basePrice: 200, visitingCharge: 100, labourCharge: 150, perKmCharge: 12.5,
        vehicle, location, description: 'Flat tyre', distanceKm: 1.11, createdAt: '2026-12-10T10:00:00' }] } },
    });
    show('/provider/jobs');
    expect(await screen.findByText('Accept request')).toBeTruthy();
    expect(await screen.findByText('1.11 km away')).toBeTruthy();
  });
  it('jobs: empty list shows the server message', async () => {
    Object.assign(globalThis.__fake, {
      'POST /api/requests/getMyJobs': [],
      'GET /api/requests/getNearbyRequests': { __envelope: { message: 'No open requests for your services within 10.0 km right now', data: [] } },
    });
    show('/provider/jobs');
    expect(await screen.findByText(/No open requests for your services/)).toBeTruthy();
  });
  it('jobs: an active job switches live location sharing on and shows the map', async () => {
    Object.assign(globalThis.__fake, {
      'POST /api/requests/getMyJobs': [request({ status: 'ASSIGNED', providerId: 3, assignedAt: '2026-12-10T10:05:00' })],
      'POST /api/provider/shareLocation': { tracking: true, requestId: 7 },
    });
    show('/provider/jobs');
    expect(await screen.findByText(/Your job #7/)).toBeTruthy();
    expect(await screen.findByText("I'm on my way")).toBeTruthy();
    expect(screen.getAllByTestId('map').length).toBeGreaterThan(0);
    expect(await screen.findByText(/customer can see you/)).toBeTruthy();
  });
  it('jobs: in-progress job offers completion', async () => {
    globalThis.__fake['POST /api/requests/getMyJobs'] = [request({ status: 'IN_PROGRESS', providerId: 3 })];
    globalThis.__fake['POST /api/provider/shareLocation'] = { tracking: true, requestId: 7 };
    show('/provider/jobs');
    expect(await screen.findByText('Complete job')).toBeTruthy();
  });
});

describe('ratings and feedback', () => {
  const review = { requestId: 7, serviceName: 'Puncture Repair', rating: 4, comment: 'Quick and friendly', createdAt: '2026-12-10T12:00:00' };
  beforeEach(() => {
    login('CUSTOMER');
    Object.assign(globalThis.__fake, {
      'POST /api/requests/getRequest': request({ status: 'COMPLETED', providerId: 3 }),
      'POST /api/requests/getBill': bill,
    });
  });

  it('a completed job asks for a rating, checks it, and sends stars + feedback', async () => {
    globalThis.__fake['POST /api/requests/getReview'] = null;
    globalThis.__fake['POST /api/requests/rateRequest'] = review;
    show('/customer/requests/7');
    expect(await screen.findByText('Rate your provider')).toBeTruthy();

    fireEvent.click(screen.getByText('Submit rating')); // no star chosen yet
    expect(await screen.findByText('Please choose a star rating')).toBeTruthy();
    expect(globalThis.__calls.some((c) => c.url === '/api/requests/rateRequest')).toBe(false);

    fireEvent.click(screen.getByLabelText('4 stars'));
    expect(screen.getByText('Very good')).toBeTruthy();
    fireEvent.change(screen.getByLabelText(/Feedback/), { target: { value: 'Quick and friendly' } });
    fireEvent.click(screen.getByText('Submit rating'));

    expect(await screen.findByText('Your rating')).toBeTruthy();
    expect(await screen.findByText(/Quick and friendly/)).toBeTruthy();
    expect(screen.queryByText('Submit rating')).toBeNull();
    const sent = globalThis.__calls.find((c) => c.url === '/api/requests/rateRequest');
    expect(sent.body).toEqual({ requestId: 7, rating: 4, comment: 'Quick and friendly' });
  });

  it('feedback is optional', async () => {
    globalThis.__fake['POST /api/requests/getReview'] = null;
    globalThis.__fake['POST /api/requests/rateRequest'] = { ...review, rating: 5, comment: null };
    show('/customer/requests/7');
    await screen.findByText('Rate your provider');
    fireEvent.click(screen.getByLabelText('5 stars'));
    fireEvent.click(screen.getByText('Submit rating'));
    expect(await screen.findByText('Your rating')).toBeTruthy();
    const sent = globalThis.__calls.find((c) => c.url === '/api/requests/rateRequest');
    expect(sent.body.comment).toBeUndefined();
    expect(sent.body.rating).toBe(5);
  });

  it('shows the rating you already gave, without the form', async () => {
    globalThis.__fake['POST /api/requests/getReview'] = { ...review, rating: 5, comment: 'Great job' };
    show('/customer/requests/7');
    expect(await screen.findByText('Your rating')).toBeTruthy();
    expect(await screen.findByText(/Great job/)).toBeTruthy();
    expect(screen.queryByText('Submit rating')).toBeNull();
  });

  it('rating the same job twice shows the server message', async () => {
    globalThis.__fake['POST /api/requests/getReview'] = null;
    globalThis.__fake['POST /api/requests/rateRequest'] = { __error: { status: 409, data: { message: 'You have already rated this request' } } };
    show('/customer/requests/7');
    await screen.findByText('Rate your provider');
    fireEvent.click(screen.getByLabelText('3 stars'));
    fireEvent.click(screen.getByText('Submit rating'));
    expect(await screen.findByText('You have already rated this request')).toBeTruthy();
  });

  it('no rating form while the job is still going on', async () => {
    globalThis.__fake['POST /api/requests/getRequest'] = request({ status: 'IN_PROGRESS', providerId: 3 });
    globalThis.__fake['POST /api/tracking/getProviderLocation'] = { requestId: 7, status: 'IN_PROGRESS', providerId: 3, providerName: 'Yash', providerPhone: '1', latitude: null, longitude: null, updatedAt: null, live: false, averageRating: null, ratingCount: 0 };
    show('/customer/requests/7');
    await screen.findByText('Track your provider');
    expect(screen.queryByText('Rate your provider')).toBeNull();
  });
});

describe('provider ratings page', () => {
  it('shows the average, the bars and the reviews (without customer names)', async () => {
    login('PROVIDER');
    globalThis.__fake['GET /api/requests/getMyRatings'] = {
      average: 4.5, reviewCount: 2, distribution: { 1: 0, 2: 0, 3: 0, 4: 1, 5: 1 },
      reviews: [
        { requestId: 7, serviceName: 'Puncture Repair', rating: 5, comment: 'Great job', createdAt: '2026-12-10T12:00:00' },
        { requestId: 6, serviceName: 'Battery Jumpstart', rating: 4, comment: null, createdAt: '2026-12-09T12:00:00' },
      ],
    };
    show('/provider/ratings');
    expect(await screen.findByText('My ratings')).toBeTruthy();
    expect(await screen.findByText('4.5')).toBeTruthy();
    expect(await screen.findByText('2 reviews')).toBeTruthy();
    expect(await screen.findByText('Great job')).toBeTruthy();
    expect(screen.getByText('No written feedback.')).toBeTruthy();
    expect(screen.getByText('Ratings')).toBeTruthy(); // the new menu item
  });
  it('a new provider with no reviews', async () => {
    login('PROVIDER');
    globalThis.__fake['GET /api/requests/getMyRatings'] = { average: null, reviewCount: 0, distribution: { 1: 0, 2: 0, 3: 0, 4: 0, 5: 0 }, reviews: [] };
    show('/provider/ratings');
    expect(await screen.findByText('0 reviews')).toBeTruthy();
    expect(await screen.findByText('No reviews yet.')).toBeTruthy();
  });
});

describe('admin', () => {
  beforeEach(() => login('ADMIN'));
  it('services table', async () => {
    globalThis.__fake['GET /api/services/getAllServices'] = [service, { ...service, id: 2, name: 'Towing', active: false }];
    show('/admin/services');
    expect(await screen.findByText('Puncture Repair')).toBeTruthy();
    expect(await screen.findByText('Towing')).toBeTruthy();
    expect(await screen.findByText('Activate')).toBeTruthy();
  });
  it('providers table with approval buttons', async () => {
    globalThis.__fake['POST /api/admin/providers/getProviders'] = [profile({ approvalStatus: 'PENDING', available: false })];
    show('/admin/providers');
    expect(await screen.findByText('Yash')).toBeTruthy();
    expect(await screen.findByText('Approve')).toBeTruthy();
    expect(await screen.findByText('Reject')).toBeTruthy();
  });
});

describe('role guard', () => {
  it('a customer opening an admin page is sent to the customer home', async () => {
    login('CUSTOMER');
    Object.assign(globalThis.__fake, {
      'GET /api/users/me': { id: 2, name: 'Asha', email: 'a@test.com', phone: '1', role: 'CUSTOMER' },
      'POST /api/requests/getMyRequests': [],
    });
    show('/admin/services');
    expect(await screen.findByText('No active request')).toBeTruthy();
  });
});
