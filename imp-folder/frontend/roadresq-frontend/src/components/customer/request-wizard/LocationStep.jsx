import { useState } from 'react';
import useGeolocation from '@/hooks/useGeolocation';
import Card from '@/components/common/Card';
import Input from '@/components/common/Input';
import TextArea from '@/components/common/TextArea';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';

// Step 3. Where are you? "Use my location" fills latitude/longitude from the browser.
export default function LocationStep({ location, onLocationChange, description, onDescriptionChange, onBack, onNext }) {
  const { getPosition, loading: locating, error: locationError } = useGeolocation();
  const [errors, setErrors] = useState({});

  const handleChange = (e) => onLocationChange({ ...location, [e.target.name]: e.target.value });

  const useMyLocation = () => {
    getPosition()
      .then(({ latitude, longitude }) => onLocationChange({ ...location, latitude, longitude }))
      .catch(() => {}); // the hook already stores the message in locationError
  };

  const handleNext = () => {
    const lat = Number(location.latitude);
    const lng = Number(location.longitude);
    const found = {};
    if (location.latitude === '' || Number.isNaN(lat) || lat < -90 || lat > 90) found.latitude = 'Latitude must be between -90 and 90';
    if (location.longitude === '' || Number.isNaN(lng) || lng < -180 || lng > 180) found.longitude = 'Longitude must be between -180 and 180';
    setErrors(found);
    if (Object.keys(found).length === 0) onNext();
  };

  return (
    <Card title="Where are you?">
      <Button variant="secondary" onClick={useMyLocation} loading={locating}>
        📍 Use my current location
      </Button>
      <div className="spacer" />
      <Alert>{locationError}</Alert>
      <div className="form-row">
        <Input label="Latitude *" name="latitude" type="number" step="any" value={location.latitude} onChange={handleChange} error={errors.latitude} />
        <Input label="Longitude *" name="longitude" type="number" step="any" value={location.longitude} onChange={handleChange} error={errors.longitude} />
      </div>
      <Input label="Landmark / address" name="address" value={location.address} onChange={handleChange} placeholder="Near Shivaji Nagar bridge" maxLength={255} />
      <TextArea label="What happened?" name="description" value={description} onChange={(e) => onDescriptionChange(e.target.value)} placeholder="Rear left tyre punctured" maxLength={500} />
      <div className="wizard-nav">
        <Button variant="secondary" onClick={onBack}>Back</Button>
        <Button onClick={handleNext}>Next: review</Button>
      </div>
    </Card>
  );
}
