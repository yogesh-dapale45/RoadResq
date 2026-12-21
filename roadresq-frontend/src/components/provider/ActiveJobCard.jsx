import { useState } from 'react';
import { updateProgress } from '@/api/providerRequestApi';
import { getErrorMessage } from '@/utils/errors';
import { formatDateTime, mapsLink } from '@/utils/format';
import { useToast } from '@/context/ToastContext';
import Card from '@/components/common/Card';
import InfoRow from '@/components/common/InfoRow';
import StatusBadge from '@/components/common/StatusBadge';
import Button from '@/components/common/Button';
import TrackingMap from '@/components/map/TrackingMap';
import CompleteJobModal from './CompleteJobModal';

// What the provider does next, depending on where the job is.
const NEXT_STEP = {
  ASSIGNED: { label: "I'm on my way", target: 'ON_THE_WAY' },
  ON_THE_WAY: { label: 'Start work', target: 'IN_PROGRESS' },
};

export default function ActiveJobCard({ job, onChanged }) {
  const toast = useToast();
  const [loading, setLoading] = useState(false);
  const [showComplete, setShowComplete] = useState(false);

  const next = NEXT_STEP[job.status];
  const { vehicle, location } = job;

  const handleNext = async () => {
    setLoading(true);
    try {
      await updateProgress(job.id, next.target);
      toast.success(`Status updated: ${next.target.replace(/_/g, ' ')}`);
    } catch (err) {
      toast.error(getErrorMessage(err)); // e.g. the customer cancelled
    } finally {
      setLoading(false);
      onChanged();
    }
  };

  return (
    <>
      <Card title={`Your job #${job.id} · ${job.serviceName}`} actions={<StatusBadge status={job.status} />}>
        <InfoRow label="Vehicle">{[vehicle.vehicleType, vehicle.brand, vehicle.model, vehicle.color].filter(Boolean).join(' · ')}</InfoRow>
        <InfoRow label="Registration">{vehicle.registrationNumber}</InfoRow>
        <InfoRow label="Landmark">{location.address}</InfoRow>
        <InfoRow label="Coordinates">{location.latitude}, {location.longitude}</InfoRow>
        <InfoRow label="Problem">{job.description}</InfoRow>
        <InfoRow label="Accepted">{formatDateTime(job.assignedAt)}</InfoRow>

        <div className="section-gap">
          <TrackingMap customer={[location.latitude, location.longitude]} height={240} />
        </div>

        <div className="job-actions">
          <a className="btn btn-secondary" href={mapsLink(location.latitude, location.longitude)} target="_blank" rel="noreferrer">
            📍 Open in Google Maps
          </a>
          {next && <Button onClick={handleNext} loading={loading}>{next.label}</Button>}
          {job.status === 'IN_PROGRESS' && <Button onClick={() => setShowComplete(true)}>Complete job</Button>}
        </div>
      </Card>

      {showComplete && (
        <CompleteJobModal
          job={job}
          onClose={() => setShowComplete(false)}
          onDone={() => {
            setShowComplete(false);
            onChanged();
          }}
        />
      )}
    </>
  );
}
