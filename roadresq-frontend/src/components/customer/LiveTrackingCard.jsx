import { useState } from 'react';
import { Clock, Navigation, Phone, Radio } from 'lucide-react';
import useProviderTracking from '@/hooks/useProviderTracking';
import useKeepSessionAlive from '@/hooks/useKeepSessionAlive';
import useNow from '@/hooks/useNow';
import { distanceKm, estimateEtaMinutes, formatAge, formatDistance } from '@/utils/geo';
import Card from '@/components/common/Card';
import StatTile from '@/components/common/StatTile';
import Alert from '@/components/common/Alert';
import TrackingMap from '@/components/map/TrackingMap';
import StarRating from '@/components/reviews/StarRating';
import ProviderProfileModal from '@/components/customer/ProviderProfileModal';

const STATUS_TEXT = {
  ASSIGNED: 'Accepted your request',
  ON_THE_WAY: 'On the way to you',
  IN_PROGRESS: 'Working on your vehicle',
};

// Shown while a provider is assigned: who they are, how far, and where they are on the map right now.
export default function LiveTrackingCard({ request }) {
  useKeepSessionAlive(true); // you are watching: do not log out for inactivity
  const { info, position, connected, error } = useProviderTracking(request.id, true);
  const now = useNow(1000);
  const [showProfile, setShowProfile] = useState(false);

  const customer = [request.location.latitude, request.location.longitude];
  const provider = position ? [position.latitude, position.longitude] : null;
  const distance = provider ? distanceKm(provider[0], provider[1], customer[0], customer[1]) : null;
  const ageSeconds = position ? Math.max(0, Math.round((now - position.updatedAt) / 1000)) : null;
  const isLive = connected && position && ageSeconds < 30;
  const arrived = request.status === 'IN_PROGRESS';
  const providerName = info?.providerName || 'Your provider';

  return (
    <Card
      title="Track your provider"
      className="tracking-card"
      actions={
        isLive ? (
          <span className="live-badge"><span className="live-dot" /> Live</span>
        ) : (
          <span className="live-badge live-badge-off"><Radio size={14} /> {position ? `Last seen ${formatAge(ageSeconds)}` : connected ? 'Waiting for location' : 'Connecting...'}</span>
        )
      }
    >
      <Alert>{error}</Alert>

      <div className="tracking-head">
        <div className="avatar avatar-lg">{providerName.charAt(0).toUpperCase()}</div>
        <div className="tracking-person">
          <strong>{providerName}</strong>
          <StarRating value={info?.averageRating} count={info?.ratingCount} size={14} />
          <span className="muted">{STATUS_TEXT[request.status] || 'Assigned to you'}</span>
        </div>
        {info?.providerId && (
          <button type="button" className="btn btn-secondary" onClick={() => setShowProfile(true)}>Profile</button>
        )}
        {info?.providerPhone && (
          <a className="btn btn-secondary" href={`tel:${info.providerPhone}`}>
            <Phone size={16} /> Call
          </a>
        )}
      </div>

      {!arrived && (
        <div className="tiles">
          <StatTile icon={Navigation} tone="blue" label="Distance" value={distance !== null ? formatDistance(distance) : '—'} />
          <StatTile icon={Clock} tone="green" label="Arrives in (estimate)" value={distance !== null ? `~${estimateEtaMinutes(distance)} min` : '—'} />
        </div>
      )}

      {!position && (
        <Alert type="info">
          {providerName} has not shared a position yet. The map will update as soon as they do.
        </Alert>
      )}

      <TrackingMap customer={customer} provider={provider} providerName={providerName} />

      {showProfile && <ProviderProfileModal providerId={info.providerId} onClose={() => setShowProfile(false)} />}
    </Card>
  );
}
