import { useState } from 'react';
import { updateProviderLocation } from '@/api/providerApi';
import { getErrorMessage } from '@/utils/errors';
import { formatDateTime } from '@/utils/format';
import { isValidCoordinate } from '@/utils/geo';
import { useToast } from '@/context/ToastContext';
import Card from '@/components/common/Card';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';
import LocationPicker from '@/components/map/LocationPicker';

// Set your base location by searching, tapping the map or dragging the pin.
// The circle shows the area you cover with your current service radius.
export default function LocationCard({ profile, onUpdated }) {
  const toast = useToast();
  const [location, setLocation] = useState({
    latitude: profile.latitude ?? '',
    longitude: profile.longitude ?? '',
    address: '',
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSave = async () => {
    if (!isValidCoordinate(location.latitude, location.longitude)) {
      setError('Choose a point on the map first');
      return;
    }
    setError('');
    setLoading(true);
    try {
      onUpdated(await updateProviderLocation(Number(location.latitude), Number(location.longitude)));
      toast.success('Location saved');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card title="My location and service area">
      <Alert>{error}</Alert>
      <LocationPicker value={location} onChange={setLocation} radiusKm={profile.serviceRadiusKm} height={300} />
      <p className="muted">Last updated: {formatDateTime(profile.lastLocationUpdate)}</p>
      <Button onClick={handleSave} loading={loading}>Save location</Button>
    </Card>
  );
}
