import { formatDateTime, formatPrice } from '@/utils/format';
import Card from '@/components/common/Card';
import InfoRow from '@/components/common/InfoRow';
import StatusBadge from '@/components/common/StatusBadge';

// The final bill. Shown to the customer, and to the provider right after completing the job.
export default function BillCard({ bill }) {
  return (
    <Card title={`Bill · ${bill.serviceName}`} actions={<StatusBadge status={bill.paymentStatus} />}>
      <InfoRow label="Base price">{formatPrice(bill.baseAmount)}</InfoRow>
      <InfoRow label="Visiting charge">{formatPrice(bill.visitingAmount)}</InfoRow>
      <InfoRow label="Labour">{formatPrice(bill.labourAmount)}</InfoRow>
      <InfoRow label={`Distance (${bill.distanceKm} km × ${formatPrice(bill.perKmRate)})`}>
        {formatPrice(bill.distanceAmount)}
      </InfoRow>
      <InfoRow label="Extra charges">{formatPrice(bill.extraAmount)}</InfoRow>
      {bill.notes && <InfoRow label="Provider's note">{bill.notes}</InfoRow>}
      <div className="total-row">
        <span>Total</span>
        <span>{formatPrice(bill.totalAmount)}</span>
      </div>
      <p className="muted">Created {formatDateTime(bill.createdAt)}</p>
    </Card>
  );
}
