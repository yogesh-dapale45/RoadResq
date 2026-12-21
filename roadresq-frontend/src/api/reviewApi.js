import client, { unwrap } from './axiosClient';

// Customer: rate a COMPLETED request once (1 to 5 stars, optional written feedback).
export const rateRequest = (requestId, rating, comment) =>
  unwrap(client.post('/api/requests/rateRequest', { requestId, rating, comment }));

// Customer: my review of one request, or null when I have not rated it yet.
export const getReview = (requestId) => unwrap(client.post('/api/requests/getReview', { id: requestId }));

// Provider: my own rating summary and latest reviews.
export const getMyRatings = () => unwrap(client.get('/api/requests/getMyRatings'));
