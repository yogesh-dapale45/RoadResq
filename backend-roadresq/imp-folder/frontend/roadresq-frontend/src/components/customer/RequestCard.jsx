import { Link } from 'react-router-dom';
import { CANCELLABLE_REQUEST_STATUSES } from '@/utils/constants';
import { formatDateTime } from '@/utils/format';
import StatusBadge from '@/components/common/StatusBadge';
import Button from '@/components/common/Button';

// One row in "My Requests".
export default function RequestCard({ request, onCancel }) {
  const canCancel = CANCELLABLE_REQUEST_STATUSES.includes(request.status);
  const { vehicle, location } = request;

  return (
    <div className="card">
      <div className="request-card-top">
        <div>
          <h3>#{request.id} · {request.serviceName}</h3>
          <p className="muted">
            {vehicle.vehicleType}
            {vehicle.registrationNumber ? ` · ${vehicle.registrationNumber}` : ''}
          </p>
        </div>
        <StatusBadge status={request.status} />
      </div>
      <p>📍 {location.address || `${location.latitude}, ${location.longitude}`}</p>
      <p className="muted">{formatDateTime(request.createdAt)}</p>
      <div className="row-actions">
        <Link className="btn btn-secondary" to={`/customer/requests/${request.id}`}>View details</Link>
        {canCancel && (
          <Button variant="danger" onClick={() => onCancel(request)}>Cancel request</Button>
        )}
      </div>
    </div>
  );
}
