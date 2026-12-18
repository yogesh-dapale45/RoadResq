import { useState } from 'react';
import { updateRadius } from '@/api/providerApi';
import { getErrorMessage } from '@/utils/errors';
import { useToast } from '@/context/ToastContext';
import Card from '@/components/common/Card';
import Input from '@/components/common/Input';
import Button from '@/components/common/Button';

export default function RadiusCard({ profile, onUpdated }) {
  const toast = useToast();
  const [value, setValue] = useState(String(profile.serviceRadiusKm));
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSave = async () => {
    const km = Number(value);
    if (Number.isNaN(km) || km < 1 || km > 100) {
      setError('Enter a radius between 1 and 100 km');
      return;
    }
    setError('');
    setLoading(true);
    try {
      onUpdated(await updateRadius(km));
      toast.success('Service radius saved');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card title="Service radius">
      <Input label="How far will you travel? (km)" name="serviceRadiusKm" type="number" min="1" max="100" step="any" value={value} onChange={(e) => setValue(e.target.value)} error={error} />
      <Button onClick={handleSave} loading={loading}>Save radius</Button>
    </Card>
  );
}
