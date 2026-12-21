import axios from 'axios';
import { clearTokens, getAccessToken, getRefreshToken, saveTokens } from '@/utils/tokenStorage';
import { getTokenExpiryMs } from '@/utils/jwt';
import { setLogoutReason } from '@/utils/session';

export const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:4080';
// The live-tracking WebSocket goes through the same gateway:  ws://localhost:4080/ws
export const wsUrl = import.meta.env.VITE_WS_URL || `${baseURL.replace(/^http/, 'ws')}/ws`;

const client = axios.create({
  baseURL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

const REFRESH_MARGIN_MS = 30 * 1000; // renew the access token when less than 30 s of life is left

// The refresh token no longer works: the session is over.
function endSession(reason) {
  clearTokens();
  setLogoutReason(reason);
  window.dispatchEvent(new Event('auth:logout'));
}

let refreshPromise = null; // shared, so several calls at once trigger only ONE refresh

function refreshTokens() {
  if (!refreshPromise) {
    refreshPromise = axios
      .post(`${baseURL}/api/auth/refresh`, { refreshToken: getRefreshToken() })
      .then((res) => {
        const tokens = res.data.data;
        saveTokens(tokens);
        return tokens.accessToken;
      })
      .finally(() => {
        refreshPromise = null;
      });
  }
  return refreshPromise;
}

/**
 * Returns an access token that is valid for at least the next 30 seconds, renewing it first if it is
 * about to expire. If renewing fails the session has expired and the user is logged out.
 * Also used by the WebSocket before it connects.
 */
export async function getFreshAccessToken() {
  const token = getAccessToken();
  if (!token) return null;

  const expiresAt = getTokenExpiryMs(token);
  if (expiresAt && expiresAt - Date.now() > REFRESH_MARGIN_MS) return token;
  if (!getRefreshToken()) return token;

  try {
    return await refreshTokens();
  } catch (error) {
    endSession('Your session has expired. Please log in again.');
    throw error;
  }
}

// 1) Before every request: make sure the token has not expired, and attach it.
client.interceptors.request.use(async (config) => {
  const isAuthCall = config.url?.startsWith('/api/auth/');
  if (!isAuthCall) {
    const token = await getFreshAccessToken();
    if (token) config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// 2) Safety net: if the server still says 401 (e.g. the clock differs), renew once and retry.
client.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config;
    const status = error.response?.status;
    const isAuthCall = original?.url?.startsWith('/api/auth/');

    if (status === 401 && original && !original._retried && !isAuthCall && getRefreshToken()) {
      original._retried = true;
      try {
        const newAccessToken = await refreshTokens();
        original.headers.Authorization = `Bearer ${newAccessToken}`;
        return client(original);
      } catch (refreshError) {
        endSession('Your session has expired. Please log in again.');
        return Promise.reject(refreshError);
      }
    }
    return Promise.reject(error);
  }
);

// Every backend response is { message, status, statusCode, success, data }.
// unwrap() hands back just `data`.
export const unwrap = (promise) => promise.then((response) => response.data.data);

export default client;
