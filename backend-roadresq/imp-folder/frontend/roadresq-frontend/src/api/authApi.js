import client, { unwrap } from './axiosClient';

// Customer and admin share the "user" endpoints; providers have their own.
export const registerUser = (body) => unwrap(client.post('/api/auth/register', body));
export const loginUser = (body) => unwrap(client.post('/api/auth/login', body));
export const registerProvider = (body) => unwrap(client.post('/api/auth/provider/register', body));
export const loginProvider = (body) => unwrap(client.post('/api/auth/provider/login', body));
export const logout = (refreshToken) => unwrap(client.post('/api/auth/logout', { refreshToken }));
