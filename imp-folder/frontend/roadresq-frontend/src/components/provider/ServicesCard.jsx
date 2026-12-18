import { useState } from 'react';
import useFetch from '@/hooks/useFetch';
import { getServices } from '@/api/catalogueApi';
import { updateProviderServices } from '@/api/providerApi';
import { getErrorMessage } from '@/utils/errors';
import { formatPrice } from '@/utils/format';
import { useToast } from '@/context/ToastContext';
import Card from '@/components/common/Card';
import Button from '@/components/common/Button';
import DataState from '@/components/common/DataState';
import EmptyState from '@/components/common/EmptyState';
import Alert from '@/components/common/Alert';

// Tick the catalogue services you offer. Saving sends the full list.
export default function ServicesCard({ profile, onUpdated }) {
  const toast = useToast();
  const { data: services, loading, error, reload } = useFetch(() => getServices(), []);
  const [selected, setSelected] = useState(() => new Set(profile.serviceTypeIds));
  const [formError, setFormError] = useState('');
  const [saving, setSaving] = useState(false);

  const toggle = (id) => {
    const next = new Set(selected);
    if (next.has(id)) next.delete(id);
    else next.add(id);
    setSelected(next);
  };

  // group by vehicle type for readability
  const groups = {};
  (services || []).forEach((service) => {
    if (!groups[service.vehicleType]) groups[service.vehicleType] = [];
    groups[service.vehicleType].push(service);
  });

  const handleSave = async () => {
    if (selected.size === 0) {
      setFormError('Select at least one service');
      return;
    }
    setFormError('');
    setSaving(true);
    try {
      onUpdated(await updateProviderServices([...selected]));
      toast.success('Services saved');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <Card title="Services I offer">
      <DataState loading={loading} error={error} onRetry={reload}>
        {services && services.length === 0 ? (
          <EmptyState message="The admin has not added any services yet." />
        ) : (
          <>
            <Alert>{formError}</Alert>
            {Object.entries(groups).map(([vehicleType, list]) => (
              <div key={vehicleType}>
                <div className="group-title">{vehicleType}</div>
                {list.map((service) => (
                  <label key={service.id} className="checkbox-row">
                    <input type="checkbox" checked={selected.has(service.id)} onChange={() => toggle(service.id)} />
                    <span>{service.name} <span className="muted">· base {formatPrice(service.basePrice)}</span></span>
                  </label>
                ))}
              </div>
            ))}
            <div className="spacer" />
            <Button onClick={handleSave} loading={saving}>Save services</Button>
          </>
        )}
      </DataState>
    </Card>
  );
}
