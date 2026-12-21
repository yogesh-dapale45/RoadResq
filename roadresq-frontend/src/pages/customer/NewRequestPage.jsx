import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createRequest } from '@/api/requestApi';
import { getErrorMessage } from '@/utils/errors';
import { removeEmpty } from '@/utils/helpers';
import { useToast } from '@/context/ToastContext';
import PageHeader from '@/components/common/PageHeader';
import Stepper from '@/components/customer/request-wizard/Stepper';
import VehicleStep from '@/components/customer/request-wizard/VehicleStep';
import ServiceStep from '@/components/customer/request-wizard/ServiceStep';
import LocationStep from '@/components/customer/request-wizard/LocationStep';
import ReviewStep from '@/components/customer/request-wizard/ReviewStep';

const STEPS = ['Vehicle', 'Service', 'Location', 'Review'];

/**
 * The page owns ALL the data of the request; each step only edits its own part.
 * Steps: 0 Vehicle -> 1 Service -> 2 Location -> 3 Review (sends createRequest).
 */
export default function NewRequestPage() {
  const navigate = useNavigate();
  const toast = useToast();

  const [step, setStep] = useState(0);
  const [vehicle, setVehicle] = useState({ vehicleType: '', registrationNumber: '', brand: '', model: '', color: '' });
  const [service, setService] = useState(null);
  const [location, setLocation] = useState({ latitude: '', longitude: '', address: '' });
  const [description, setDescription] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleVehicleChange = (next) => {
    // services belong to a vehicle type, so a different type means the chosen service is no longer valid
    if (next.vehicleType !== vehicle.vehicleType) setService(null);
    setVehicle(next);
  };

  const handleSubmit = async () => {
    setSubmitting(true);
    setError('');
    try {
      const payload = {
        serviceTypeId: service.id,
        vehicle: removeEmpty(vehicle), // empty optional fields are left out
        location: {
          latitude: Number(location.latitude),
          longitude: Number(location.longitude),
          ...removeEmpty({ address: location.address.trim() }),
        },
        ...removeEmpty({ description: description.trim() }),
      };
      const created = await createRequest(payload);
      toast.success('Request created. Searching for providers...');
      navigate(`/customer/requests/${created.id}`);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <>
      <PageHeader title="New request" subtitle="Tell us what happened and where you are" />
      <Stepper steps={STEPS} current={step} />

      {step === 0 && (
        <VehicleStep vehicle={vehicle} onChange={handleVehicleChange} onNext={() => setStep(1)} />
      )}
      {step === 1 && (
        <ServiceStep
          vehicleType={vehicle.vehicleType}
          selectedService={service}
          onSelect={setService}
          onBack={() => setStep(0)}
          onNext={() => setStep(2)}
        />
      )}
      {step === 2 && (
        <LocationStep
          location={location}
          onLocationChange={setLocation}
          description={description}
          onDescriptionChange={setDescription}
          serviceId={service ? service.id : undefined}
          onBack={() => setStep(1)}
          onNext={() => setStep(3)}
        />
      )}
      {step === 3 && (
        <ReviewStep
          vehicle={vehicle}
          service={service}
          location={location}
          description={description}
          submitting={submitting}
          error={error}
          onBack={() => setStep(2)}
          onSubmit={handleSubmit}
        />
      )}
    </>
  );
}
