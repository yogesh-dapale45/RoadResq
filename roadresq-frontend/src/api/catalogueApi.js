import client, { unwrap } from './axiosClient';

// Any logged-in user: active services, optionally for one vehicle type.
export const getServices = (vehicleType) =>
  unwrap(client.post('/api/services/getServices', vehicleType ? { vehicleType } : {}));

export const getServiceById = (id) => unwrap(client.post('/api/services/getService', { id }));

// Admin only
export const getAllServices = () => unwrap(client.get('/api/services/getAllServices'));
export const addService = (body) => unwrap(client.post('/api/services/addService', body));
export const updateService = (body) => unwrap(client.put('/api/services/updateService', body));
export const changeServiceStatus = (id, active) =>
  unwrap(client.patch('/api/services/changeStatus', { id, active }));
