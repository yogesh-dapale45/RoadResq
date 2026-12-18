import Card from '@/components/common/Card';
import InfoRow from '@/components/common/InfoRow';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';
import { formatPrice } from '@/utils/format';

// Step 4. Everything in one place before sending.
export default function ReviewStep({ vehicle, service, location, description, submitting, error, onBack, onSubmit }) {
  return (
    <Card title="Review your request">
      <Alert>{error}</Alert>

      <div className="section-title">Service</div>
      <InfoRow label="Service">{service.name}</InfoRow>
      <InfoRow label="Base price">{formatPrice(service.basePrice)}</InfoRow>
      <InfoRow label="Visiting charge">{formatPrice(service.visitingCharge)}</InfoRow>
      <InfoRow label="Labour">{formatPrice(service.labourCharge)}</InfoRow>
      <InfoRow label="Per km">{formatPrice(service.perKmCharge)}</InfoRow>

      <div className="section-title">Vehicle</div>
      <InfoRow label="Type">{vehicle.vehicleType}</InfoRow>
      <InfoRow label="Registration">{vehicle.registrationNumber || undefined}</InfoRow>
      <InfoRow label="Brand / model">{[vehicle.brand, vehicle.model].filter(Boolean).join(' ') || undefined}</InfoRow>
      <InfoRow label="Color">{vehicle.color || undefined}</InfoRow>

      <div className="section-title">Location</div>
      <InfoRow label="Coordinates">{location.latitude}, {location.longitude}</InfoRow>
      <InfoRow label="Landmark">{location.address || undefined}</InfoRow>
      <InfoRow label="Note">{description || undefined}</InfoRow>

      <p className="muted">The final bill is calculated after the work is done.</p>
      <div className="wizard-nav">
        <Button variant="secondary" onClick={onBack} disabled={submitting}>Back</Button>
        <Button onClick={onSubmit} loading={submitting}>Request help</Button>
      </div>
    </Card>
  );
}
