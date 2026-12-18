import { useState } from 'react';
import { updateProviderLocation } from '@/api/providerApi';
import useGeolocation from '@/hooks/useGeolocation';
import { getErrorMessage } from '@/utils/errors';
import { formatDateTime } from '@/utils/format';
import { useToast } from '@/context/ToastContext';
import Card from '@/components/common/Card';
import Input from '@/components/common/Input';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';

export default function LocationCard({ profile, onUpdated }) {
  const toast = useToast();
  const { getPosition, loading: locating, error: locationError } = useGeolocation();
  const [latitude, setLatitude] = useState(profile.latitude ?? '');
  const [longitude, setLongitude] = useState(profile.longitude ?? '');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const useMyLocation = () => {
    getPosition()
      .then((position) => {
        setLatitude(position.latitude);
        setLongitude(position.longitude);
      })
      .catch(() => {}); // the hook already stores the message
  };

  const handleSave = async () => {
    const lat = Number(latitude);
    const lng = Number(longitude);
    if (latitude === '' || longitude === '' || Number.isNaN(lat) || Number.isNaN(lng) || Math.abs(lat) > 90 || Math.abs(lng) > 180) {
      setError('Enter a valid latitude (-90 to 90) and longitude (-180 to 180)');
      return;
    }
    setError('');
    setLoading(true);
    try {
      onUpdated(await updateProviderLocation(lat, lng));
      toast.success('Location saved');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card title="My location">
      <Alert>{error || locationError}</Alert>
      <Button variant="secondary" onClick={useMyLocation} loading={locating}>📍 Use my current location</Button>
      <div className="spacer" />
      <div className="form-row">
        <Input label="Latitude" name="latitude" type="number" step="any" value={latitude} onChange={(e) => setLatitude(e.target.value)} />
        <Input label="Longitude" name="longitude" type="number" step="any" value={longitude} onChange={(e) => setLongitude(e.target.value)} />
      </div>
      <p className="muted">Last updated: {formatDateTime(profile.lastLocationUpdate)}</p>
      <Button onClick={handleSave} loading={loading}>Save location</Button>
    </Card>
  );
}
