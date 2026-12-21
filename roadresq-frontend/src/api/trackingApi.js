import client, { unwrap } from './axiosClient';

// Customer only (provider-service)

// Name, phone and the provider's latest position for one of my requests.
export const getProviderLocation = (requestId) =>
  unwrap(client.post('/api/tracking/getProviderLocation', { requestId }));

// Available providers whose own service radius covers this point (optionally for one service).
export const getNearbyProviders = (latitude, longitude, serviceTypeId) =>
  unwrap(client.post('/api/tracking/nearbyProviders', { latitude, longitude, serviceTypeId }));

// A provider as customers see them: services, radius, rating and recent reviews. (providerId = profile id)
export const getProviderPublicProfile = (providerId) =>
  unwrap(client.post('/api/provider/getPublicProfile', { providerId }));
