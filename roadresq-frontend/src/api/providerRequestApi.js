import client, { unwrap } from './axiosClient';

// Provider only: finding and working on requests (these live in service-request).

// Returns the whole envelope { message, data }: the message explains WHY a list is empty.
export const getNearbyRequests = () =>
  client.get('/api/requests/getNearbyRequests').then((response) => response.data);

// First provider to call this for a SEARCHING request gets it (others get 409).
export const acceptRequest = (id) => unwrap(client.post('/api/requests/acceptRequest', { id }));

export const getMyJobs = (status) =>
  unwrap(client.post('/api/requests/getMyJobs', status ? { status } : {}));

// status: 'ON_THE_WAY' or 'IN_PROGRESS'
export const updateProgress = (id, status) =>
  unwrap(client.patch('/api/requests/updateProgress', { id, status }));

// IN_PROGRESS -> COMPLETED. Returns the final bill.
export const completeRequest = (id, extraCharges, notes) =>
  unwrap(client.patch('/api/requests/completeRequest', { id, extraCharges, notes }));
