import useFetch from '@/hooks/useFetch';
import { getServices } from '@/api/catalogueApi';
import Card from '@/components/common/Card';
import Button from '@/components/common/Button';
import DataState from '@/components/common/DataState';
import EmptyState from '@/components/common/EmptyState';
import ServiceOptionCard from './ServiceOptionCard';

// Step 2. Loads the services the catalogue offers for the chosen vehicle type.
export default function ServiceStep({ vehicleType, selectedService, onSelect, onBack, onNext }) {
  const { data: services, loading, error, reload } = useFetch(() => getServices(vehicleType), [vehicleType]);

  return (
    <Card title={`Choose a service for your ${vehicleType}`}>
      <DataState loading={loading} error={error} onRetry={reload}>
        {services && services.length === 0 ? (
          <EmptyState message="No services are available for this vehicle type yet." />
        ) : (
          <div className="grid grid-2">
            {(services || []).map((service) => (
              <ServiceOptionCard
                key={service.id}
                service={service}
                selected={selectedService?.id === service.id}
                onSelect={onSelect}
              />
            ))}
          </div>
        )}
      </DataState>
      <div className="wizard-nav">
        <Button variant="secondary" onClick={onBack}>Back</Button>
        <Button onClick={onNext} disabled={!selectedService}>Next: location</Button>
      </div>
    </Card>
  );
}
