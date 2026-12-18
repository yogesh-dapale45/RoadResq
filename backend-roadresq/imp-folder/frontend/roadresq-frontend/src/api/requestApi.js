import client, { unwrap } from './axiosClient';

// Customer only
export const createRequest = (body) => unwrap(client.post('/api/requests/createRequest', body));
export const getRequest = (id) => unwrap(client.post('/api/requests/getRequest', { id }));
export const getMyRequests = (status) =>
  unwrap(client.post('/api/requests/getMyRequests', status ? { status } : {}));
export const cancelRequest = (id, reason) =>
  unwrap(client.patch('/api/requests/cancelRequest', { id, reason }));
// Final bill of a completed request (404 until the provider completes the job)
export const getBill = (id) => unwrap(client.post('/api/requests/getBill', { id }));
