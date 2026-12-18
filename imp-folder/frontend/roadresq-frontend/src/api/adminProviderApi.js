import client, { unwrap } from './axiosClient';

// Admin only
export const getProviders = (status) =>
  unwrap(client.post('/api/admin/providers/getProviders', status ? { status } : {}));
export const getProvider = (providerId) =>
  unwrap(client.post('/api/admin/providers/getProvider', { providerId }));
export const changeApprovalStatus = (providerId, status, reason) =>
  unwrap(client.patch('/api/admin/providers/changeApprovalStatus', { providerId, status, reason }));
