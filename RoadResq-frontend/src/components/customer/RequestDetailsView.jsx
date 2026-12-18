import { formatDateTime, formatPrice, mapsLink } from '@/utils/format';
import Card from '@/components/common/Card';
import InfoRow from '@/components/common/InfoRow';
import StatusBadge from '@/components/common/StatusBadge';
import Alert from '@/components/common/Alert';
import RequestTimeline from './RequestTimeline';

// Read-only view of one request.
export default function RequestDetailsView({ request }) {
  const { vehicle, location } = request;

  return (
    <>
    <Card className="timeline-card">
      <RequestTimeline status={request.status} />
    </Card>
    <div className="grid grid-2 section-gap">
      <Card title={`Request #${request.id}`} actions={<StatusBadge status={request.status} />}>
        {request.status === 'SEARCHING' && <Alert type="info">Searching for a provider near you...</Alert>}
        {request.status === 'CANCELLED' && (
          <Alert type="warning">Cancelled{request.cancelReason ? `: ${request.cancelReason}` : ''}</Alert>
        )}
        <InfoRow label="Created">{formatDateTime(request.createdAt)}</InfoRow>
        <InfoRow label="Accepted by provider">{formatDateTime(request.assignedAt)}</InfoRow>
        <InfoRow label="Completed">{formatDateTime(request.completedAt)}</InfoRow>
        <InfoRow label="Last update">{formatDateTime(request.updatedAt)}</InfoRow>
        <InfoRow label="Provider">{request.providerId ? `Provider #${request.providerId}` : 'Not assigned yet'}</InfoRow>
        <InfoRow label="Note">{request.description}</InfoRow>
      </Card>

      <Card title="Service and price">
        <InfoRow label="Service">{request.serviceName}</InfoRow>
        <InfoRow label="Base price">{formatPrice(request.basePrice)}</InfoRow>
        <InfoRow label="Visiting charge">{formatPrice(request.visitingCharge)}</InfoRow>
        <InfoRow label="Labour">{formatPrice(request.labourCharge)}</InfoRow>
        <InfoRow label="Per km">{formatPrice(request.perKmCharge)}</InfoRow>
        <p className="muted">Prices were fixed when you made the request.</p>
      </Card>

      <Card title="Vehicle">
        <InfoRow label="Type">{vehicle.vehicleType}</InfoRow>
        <InfoRow label="Registration">{vehicle.registrationNumber}</InfoRow>
        <InfoRow label="Brand">{vehicle.brand}</InfoRow>
        <InfoRow label="Model">{vehicle.model}</InfoRow>
        <InfoRow label="Color">{vehicle.color}</InfoRow>
      </Card>

      <Card title="Location">
        <InfoRow label="Landmark">{location.address}</InfoRow>
        <InfoRow label="Coordinates">{location.latitude}, {location.longitude}</InfoRow>
        <a href={mapsLink(location.latitude, location.longitude)} target="_blank" rel="noreferrer">
          Open in Google Maps
        </a>
      </Card>
    </div>
    </>
  );
}
