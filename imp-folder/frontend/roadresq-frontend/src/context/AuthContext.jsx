import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import * as authApi from '@/api/authApi';
import { clearTokens, getAccessToken, getRefreshToken, saveTokens } from '@/utils/tokenStorage';
import { getUserFromToken } from '@/utils/jwt';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  // user = { id, email, role } or null. Restored from the saved token when the page reloads.
  const [user, setUser] = useState(() => getUserFromToken(getAccessToken()));

  // Saves the tokens from a login/register response and remembers who is logged in.
  const startSession = useCallback((tokens) => {
    const loggedInUser = getUserFromToken(tokens.accessToken);
    if (!loggedInUser) throw new Error('Login failed: the server returned an unexpected token');
    saveTokens(tokens);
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
    setUser(null);
  }, []);

  // axiosClient fires this when the refresh token no longer works.
  useEffect(() => {
    const onForcedLogout = () => setUser(null);
    window.addEventListener('auth:logout', onForcedLogout);
    return () => window.removeEventListener('auth:logout', onForcedLogout);
  }, []);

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
