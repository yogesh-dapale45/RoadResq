// "Session" = the time you stay logged in without doing anything.
//
// The server's refresh token lives 30 minutes (jwt.refresh-ttl-minutes) and is renewed every time the
// app refreshes the access token. So: use the site -> stay logged in; leave for more than ~30 minutes
// -> the server refuses to renew, and you must log in again. This file makes the browser agree with that
// rule, so you are sent to the login page straight away instead of after a failed request.

const ACTIVITY_KEY = 'roadresq_last_activity';
const REASON_KEY = 'roadresq_logout_reason';

// keep this equal to the server's jwt.refresh-ttl-minutes
export const IDLE_LIMIT_MS = 30 * 60 * 1000;

export const markActivity = () => localStorage.setItem(ACTIVITY_KEY, String(Date.now()));
export const getLastActivity = () => Number(localStorage.getItem(ACTIVITY_KEY)) || 0;
export const clearActivity = () => localStorage.removeItem(ACTIVITY_KEY);

// No recorded activity counts as "too long ago" (for example a login made before this check existed).
export const isIdleTooLong = () => Date.now() - getLastActivity() > IDLE_LIMIT_MS;

// Some pages are "watching" without the user touching anything (live tracking, waiting for jobs).
// While one of them is open, the session counts as active.
let keepAliveCount = 0;
export const pushKeepAlive = () => { keepAliveCount += 1; };
export const popKeepAlive = () => { keepAliveCount = Math.max(0, keepAliveCount - 1); };
export const hasKeepAlive = () => keepAliveCount > 0;

// Why was the user logged out? The login page shows this once.
export const setLogoutReason = (reason) => sessionStorage.setItem(REASON_KEY, reason);
export const takeLogoutReason = () => {
  const reason = sessionStorage.getItem(REASON_KEY);
  sessionStorage.removeItem(REASON_KEY);
  return reason;
};
