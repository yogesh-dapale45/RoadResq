import { useEffect, useState } from 'react';
import { getNearbyProviders } from '@/api/trackingApi';
import useDebounce from '@/hooks/useDebounce';
import { getErrorMessage } from '@/utils/errors';
import { isValidCoordinate } from '@/utils/geo';
import Card from '@/components/common/Card';
import TextArea from '@/components/common/TextArea';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';
import LocationPicker from '@/components/map/LocationPicker';
import NearbyProvidersPanel from '@/components/customer/NearbyProvidersPanel';
import ProviderProfileModal from '@/components/customer/ProviderProfileModal';

// Step 3. Where are you? Search, tap the map, drag the pin, or use your current location.
// Below the map: the providers who are available and would travel to that spot.
export default function LocationStep({ location, onLocationChange, description, onDescriptionChange, serviceId, onBack, onNext }) {
  const [error, setError] = useState('');
  const [providers, setProviders] = useState([]);
  const [loadingProviders, setLoadingProviders] = useState(false);
  const [providersError, setProvidersError] = useState('');
  const [viewingProviderId, setViewingProviderId] = useState(null);

  const hasPoint = isValidCoordinate(location.latitude, location.longitude);

  // look for providers a moment after the point stops changing
  const pointKey = useDebounce(hasPoint ? `${location.latitude},${location.longitude}` : '', 600);
  useEffect(() => {
    if (!pointKey) {
      setProviders([]);
      return undefined;
    }
    let cancelled = false;
    setLoadingProviders(true);
    setProvidersError('');
    const [latitude, longitude] = pointKey.split(',').map(Number);
    getNearbyProviders(latitude, longitude, serviceId)
      .then((list) => !cancelled && setProviders(list))
      .catch((err) => !cancelled && setProvidersError(getErrorMessage(err)))
      .finally(() => !cancelled && setLoadingProviders(false));
    return () => {
      cancelled = true;
    };
  }, [pointKey, serviceId]);

  const handleNext = () => {
    if (!hasPoint) {
      setError('Choose your location: search for it, tap the map, or use “My location”.');
      return;
    }
    setError('');
    onNext();
  };

  return (
    <Card title="Where are you?">
      <Alert>{error}</Alert>
      <LocationPicker value={location} onChange={onLocationChange} providers={providers} />
      <NearbyProvidersPanel providers={providers} loading={loadingProviders} error={providersError} ready={hasPoint} onView={(provider) => setViewingProviderId(provider.providerId)} />

      <div className="spacer" />
      <TextArea label="What happened? (optional)" name="description" value={description} onChange={(e) => onDescriptionChange(e.target.value)} placeholder="Rear left tyre punctured" maxLength={500} />
      <div className="wizard-nav">
        <Button variant="secondary" onClick={onBack}>Back</Button>
        <Button onClick={handleNext}>Next: review</Button>
      </div>
      {viewingProviderId !== null && (
        <ProviderProfileModal providerId={viewingProviderId} onClose={() => setViewingProviderId(null)} />
      )}
    </Card>
  );
}
