import client, { unwrap } from './axiosClient';

// Provider only. getMyProviderProfile also creates the profile the first time it is called.
export const getMyProviderProfile = () => unwrap(client.get('/api/provider/getMyProfile'));
export const updateRadius = (serviceRadiusKm) =>
  unwrap(client.put('/api/provider/updateRadius', { serviceRadiusKm }));
export const updateProviderServices = (serviceTypeIds) =>
  unwrap(client.put('/api/provider/updateServices', { serviceTypeIds }));
export const updateProviderLocation = (latitude, longitude) =>
  unwrap(client.put('/api/provider/updateLocation', { latitude, longitude }));
export const setAvailability = (available) =>
  unwrap(client.patch('/api/provider/setAvailability', { available }));

// "I am here" ping. Saved now and then, and broadcast live to the customer while I have a job.
export const shareLocation = (latitude, longitude) =>
  unwrap(client.post('/api/provider/shareLocation', { latitude, longitude }));
