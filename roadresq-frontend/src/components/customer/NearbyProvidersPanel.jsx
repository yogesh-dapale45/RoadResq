import { Car, Users } from 'lucide-react';
import { formatDistance } from '@/utils/geo';
import StarRating from '@/components/reviews/StarRating';

// "Who is available around this spot?" shown under the map while choosing the location.
export default function NearbyProvidersPanel({ providers, loading, error, ready, onView }) {
  if (!ready) return null;

  return (
    <div className="nearby-panel">
      <div className="nearby-title">
        <Users size={18} />
        {loading
          ? 'Looking for providers near this spot...'
          : error
            ? 'Could not check nearby providers'
            : providers.length > 0
              ? `${providers.length} provider${providers.length > 1 ? 's' : ''} available near this spot`
              : 'No providers are online near this spot right now'}
      </div>

      {!loading && !error && providers.length > 0 && (
        <ul className="nearby-list">
          {providers.slice(0, 4).map((provider) => (
            <li key={provider.providerId} className="nearby-item">
              <Car size={16} />
              <strong>{provider.name}</strong>
              <StarRating value={provider.averageRating} count={provider.ratingCount} size={14} />
              <span className="muted">{formatDistance(provider.distanceKm)} away · travels up to {provider.serviceRadiusKm} km</span>
              {onView && (
                <button type="button" className="btn-link" onClick={() => onView(provider)}>View profile</button>
              )}
            </li>
          ))}
        </ul>
      )}

      {!loading && !error && providers.length === 0 && (
        <p className="muted">
          You can still send your request. Providers who come online nearby will see it while it is open.
        </p>
      )}
      {error && <p className="muted">{error}</p>}
    </div>
  );
}
