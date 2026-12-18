import { formatDateTime, formatPrice, mapsLink } from '@/utils/format';
import Card from '@/components/common/Card';
import InfoRow from '@/components/common/InfoRow';
import Button from '@/components/common/Button';

// One open request a provider can accept.
export default function NearbyRequestCard({ request, onAccept, accepting }) {
  const { vehicle, location } = request;
  const vehicleText = [vehicle.vehicleType, vehicle.brand, vehicle.model, vehicle.color].filter(Boolean).join(' · ');

  return (
    <Card
      title={`#${request.id} · ${request.serviceName}`}
      actions={<span className="distance-badge">{request.distanceKm} km away</span>}
    >
      <InfoRow label="Vehicle">{vehicleText}</InfoRow>
      <InfoRow label="Registration">{vehicle.registrationNumber}</InfoRow>
      <InfoRow label="Landmark">{location.address}</InfoRow>
      <InfoRow label="Problem">{request.description}</InfoRow>
      <InfoRow label="Base + visiting + labour">
        {formatPrice(Number(request.basePrice) + Number(request.visitingCharge) + Number(request.labourCharge))}
      </InfoRow>
      <InfoRow label="Requested">{formatDateTime(request.createdAt)}</InfoRow>
      <div className="row-actions">
        <Button onClick={() => onAccept(request)} loading={accepting}>Accept request</Button>
        <a className="btn btn-secondary" href={mapsLink(location.latitude, location.longitude)} target="_blank" rel="noreferrer">
          View on map
        </a>
      </div>
    </Card>
  );
}
