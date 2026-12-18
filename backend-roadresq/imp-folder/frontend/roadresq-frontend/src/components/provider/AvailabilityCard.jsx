import { useState } from 'react';
import { Link } from 'react-router-dom';
import { setAvailability } from '@/api/providerApi';
import { getErrorMessage } from '@/utils/errors';
import { useToast } from '@/context/ToastContext';
import Card from '@/components/common/Card';
import Button from '@/components/common/Button';
import StatusBadge from '@/components/common/StatusBadge';

// Going available needs: approved + location + at least one service (the server checks the same things).
export default function AvailabilityCard({ profile, onUpdated }) {
  const toast = useToast();
  const [loading, setLoading] = useState(false);

  const checks = [
    { label: 'Approved by admin', ok: profile.approvalStatus === 'APPROVED' },
    { label: 'Location set', ok: profile.latitude !== null && profile.longitude !== null },
    { label: 'At least one service selected', ok: profile.serviceTypeIds.length > 0 },
  ];
  const ready = checks.every((check) => check.ok);

  const handleToggle = async () => {
    setLoading(true);
    try {
      const updated = await setAvailability(!profile.available);
      onUpdated(updated);
      toast.success(updated.available ? 'You are now available for requests' : 'You are now unavailable');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card
      title="Availability"
      actions={<StatusBadge status={profile.available ? 'AVAILABLE' : 'UNAVAILABLE'} />}
    >
      <ul className="checklist">
        {checks.map((check) => (
          <li key={check.label} className={check.ok ? 'check-ok' : 'check-no'}>
            {check.ok ? '✓' : '○'} {check.label}
          </li>
        ))}
      </ul>
      <div className="row-actions">
        <Button
          variant={profile.available ? 'secondary' : 'primary'}
          onClick={handleToggle}
          loading={loading}
          disabled={!profile.available && !ready}
        >
          {profile.available ? 'Go unavailable' : 'Go available'}
        </Button>
        {profile.available && <Link className="btn btn-primary" to="/provider/jobs">Find jobs</Link>}
      </div>
    </Card>
  );
}
