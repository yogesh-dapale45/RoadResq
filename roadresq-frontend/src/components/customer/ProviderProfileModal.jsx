import { Car, MapPin, Wrench } from 'lucide-react';
import useFetch from '@/hooks/useFetch';
import { getProviderPublicProfile } from '@/api/trackingApi';
import { getServices } from '@/api/catalogueApi';
import { formatDateTime } from '@/utils/format';
import Modal from '@/components/common/Modal';
import Button from '@/components/common/Button';
import DataState from '@/components/common/DataState';
import RatingSummary from '@/components/reviews/RatingSummary';
import ReviewList from '@/components/reviews/ReviewList';

// A provider as customers see them (no phone, no email): services, radius, rating and recent reviews.
export default function ProviderProfileModal({ providerId, onClose }) {
  const { data: profile, loading, error, reload } = useFetch(() => getProviderPublicProfile(providerId), [providerId]);
  const { data: services } = useFetch(() => getServices(), []);

  const serviceName = (id) => {
    const found = (services || []).find((service) => service.id === id);
    return found ? `${found.name} (${found.vehicleType})` : `Service #${id}`;
  };

  return (
    <Modal title="Provider profile" onClose={onClose} footer={<Button variant="secondary" onClick={onClose}>Close</Button>}>
      <DataState loading={loading} error={error} onRetry={reload}>
        {profile && (
          <>
            <div className="tracking-head">
              <div className="avatar avatar-lg">{profile.name.charAt(0).toUpperCase()}</div>
              <div className="tracking-person">
                <strong>{profile.name}</strong>
                <span className="muted">Member since {formatDateTime(profile.memberSince)}</span>
              </div>
            </div>
            <div className="profile-lines">
              <div><MapPin size={16} /> Travels up to {profile.serviceRadiusKm} km</div>
              <div><Wrench size={16} /> {profile.serviceTypeIds.length === 0 ? 'No services selected' : profile.serviceTypeIds.map(serviceName).join(', ')}</div>
            </div>

            <div className="section-title">Rating</div>
            <RatingSummary average={profile.averageRating} count={profile.ratingCount} distribution={profile.distribution} />

            <div className="section-title">Latest reviews</div>
            <ReviewList reviews={profile.reviews} />
          </>
        )}
      </DataState>
    </Modal>
  );
}
