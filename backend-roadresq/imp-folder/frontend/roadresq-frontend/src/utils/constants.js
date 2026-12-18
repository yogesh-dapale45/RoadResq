export const ROLES = { CUSTOMER: 'CUSTOMER', PROVIDER: 'PROVIDER', ADMIN: 'ADMIN' };

// Where each role lands after login.
export const HOME_BY_ROLE = {
  CUSTOMER: '/customer',
  PROVIDER: '/provider',
  ADMIN: '/admin/services',
};

export const VEHICLE_TYPES = ['BIKE', 'CAR', 'TRUCK', 'BUS', 'AUTO', 'OTHER'];

export const REQUEST_STATUSES = [
  'SEARCHING', 'ASSIGNED', 'ON_THE_WAY', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED', 'EXPIRED',
];
// A customer can only have one request in these states at a time.
export const ACTIVE_REQUEST_STATUSES = ['SEARCHING', 'ASSIGNED', 'ON_THE_WAY', 'IN_PROGRESS'];
// Statuses a provider is busy with (one job at a time).
export const ACTIVE_JOB_STATUSES = ['ASSIGNED', 'ON_THE_WAY', 'IN_PROGRESS'];
// The backend allows cancelling only until the work starts.
export const CANCELLABLE_REQUEST_STATUSES = ['SEARCHING', 'ASSIGNED', 'ON_THE_WAY'];

export const APPROVAL_STATUSES = ['PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED'];
// Same rules as the backend: current status -> statuses an admin may move it to.
export const ALLOWED_APPROVAL_TRANSITIONS = {
  PENDING: ['APPROVED', 'REJECTED'],
  APPROVED: ['SUSPENDED'],
  REJECTED: ['APPROVED'],
  SUSPENDED: ['APPROVED'],
};
