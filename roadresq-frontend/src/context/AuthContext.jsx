import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import * as authApi from '@/api/authApi';
import { clearTokens, getAccessToken, getRefreshToken, saveTokens } from '@/utils/tokenStorage';
import { getUserFromToken } from '@/utils/jwt';
import { clearActivity, hasKeepAlive, isIdleTooLong, markActivity, setLogoutReason } from '@/utils/session';

const AuthContext = createContext(null);

// user = { id, email, role } or null.
// When the page opens we trust the saved token only if you were active recently; otherwise you log in again.
function restoreUser() {
  const token = getAccessToken();
  if (!token) return null;
  if (isIdleTooLong()) {
    clearTokens();
    clearActivity();
    setLogoutReason('You were away for a while, so we logged you out. Please log in again.');
    return null;
  }
  return getUserFromToken(token);
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(restoreUser);

  // Saves the tokens from a login/register response and remembers who is logged in.
  const startSession = useCallback((tokens) => {
    const loggedInUser = getUserFromToken(tokens.accessToken);
    if (!loggedInUser) throw new Error('Login failed: the server returned an unexpected token');
    saveTokens(tokens);
    markActivity();
    setUser(loggedInUser);
    return loggedInUser;
  }, []);

  const loginUser = useCallback(async (credentials) => startSession(await authApi.loginUser(credentials)), [startSession]);
  const registerUser = useCallback(async (form) => startSession(await authApi.registerUser(form)), [startSession]);
  const loginProvider = useCallback(async (credentials) => startSession(await authApi.loginProvider(credentials)), [startSession]);
  const registerProvider = useCallback(async (form) => startSession(await authApi.registerProvider(form)), [startSession]);

  const logout = useCallback(async () => {
    const refreshToken = getRefreshToken();
    try {
      if (refreshToken) await authApi.logout(refreshToken);
    } catch {
      // ignore: we clear everything locally anyway
    }
    clearTokens();
    clearActivity();
    setUser(null);
  }, []);

  // axiosClient fires this when the refresh token no longer works.
  useEffect(() => {
    const onForcedLogout = () => setUser(null);
    window.addEventListener('auth:logout', onForcedLogout);
    return () => window.removeEventListener('auth:logout', onForcedLogout);
  }, []);

  // Inactivity: remember when the user last did something, and log out after too long without it.
  useEffect(() => {
    if (!user) return undefined;

    let lastWrite = 0;
    const onActivity = () => {
      const now = Date.now();
      if (now - lastWrite > 10000) {
        lastWrite = now;
        markActivity();
      }
    };
    const events = ['mousemove', 'mousedown', 'keydown', 'touchstart', 'scroll'];
    events.forEach((name) => window.addEventListener(name, onActivity, { passive: true }));

    const check = () => {
      if (hasKeepAlive()) {
        markActivity(); // a page that watches for you (live tracking, waiting for jobs) is open
        return;
      }
      if (isIdleTooLong()) {
        setLogoutReason('You were logged out because you were inactive for a while.');
        logout();
      }
    };
    const timer = setInterval(check, 15000);
    document.addEventListener('visibilitychange', check); // e.g. the laptop woke up from sleep

    return () => {
      events.forEach((name) => window.removeEventListener(name, onActivity));
      clearInterval(timer);
      document.removeEventListener('visibilitychange', check);
    };
  }, [user, logout]);

  const value = useMemo(
    () => ({ user, loginUser, registerUser, loginProvider, registerProvider, logout }),
    [user, loginUser, registerUser, loginProvider, registerProvider, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used inside <AuthProvider>');
  return context;
}
