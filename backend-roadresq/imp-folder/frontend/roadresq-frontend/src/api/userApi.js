import client, { unwrap } from './axiosClient';

// Customer or admin: who am I?
export const getMyProfile = () => unwrap(client.get('/api/users/me'));
