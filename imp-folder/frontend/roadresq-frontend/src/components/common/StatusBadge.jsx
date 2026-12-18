import { formatStatus } from '@/utils/format';

const COLORS = {
  // request statuses
  SEARCHING: 'blue',
  ASSIGNED: 'purple',
  ON_THE_WAY: 'purple',
  IN_PROGRESS: 'orange',
  COMPLETED: 'green',
  CANCELLED: 'gray',
  EXPIRED: 'gray',
  // provider approval statuses
  PENDING: 'orange',
  APPROVED: 'green',
  REJECTED: 'red',
  SUSPENDED: 'red',
  // services
  ACTIVE: 'green',
  INACTIVE: 'gray',
  // provider availability
  AVAILABLE: 'green',
  UNAVAILABLE: 'gray',
  // bills
  UNPAID: 'orange',
  PAID: 'green',
};

export default function StatusBadge({ status }) {
  return <span className={`badge badge-${COLORS[status] || 'gray'}`}>{formatStatus(status)}</span>;
}
