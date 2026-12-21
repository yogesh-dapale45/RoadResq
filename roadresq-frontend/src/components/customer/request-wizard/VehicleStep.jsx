import { useState } from 'react';
import { VEHICLE_TYPES } from '@/utils/constants';
import Card from '@/components/common/Card';
import Select from '@/components/common/Select';
import Input from '@/components/common/Input';
import Button from '@/components/common/Button';

// Step 1. Only the vehicle type is required; the rest helps the provider find you.
export default function VehicleStep({ vehicle, onChange, onNext }) {
  const [errors, setErrors] = useState({});

  const handleChange = (e) => onChange({ ...vehicle, [e.target.name]: e.target.value });

  const handleNext = () => {
    const found = {};
    if (!vehicle.vehicleType) found.vehicleType = 'Choose your vehicle type';
    if (vehicle.registrationNumber && !/^[A-Za-z0-9 -]{4,15}$/.test(vehicle.registrationNumber)) {
      found.registrationNumber = '4 to 15 letters, digits, spaces or hyphens';
    }
    setErrors(found);
    if (Object.keys(found).length === 0) onNext();
  };

  return (
    <Card title="Which vehicle broke down?">
      <Select label="Vehicle type *" name="vehicleType" value={vehicle.vehicleType} onChange={handleChange} options={VEHICLE_TYPES} placeholder="Select..." error={errors.vehicleType} />
      <p className="muted">Optional details (helps the provider find you):</p>
      <Input label="Registration number" name="registrationNumber" value={vehicle.registrationNumber} onChange={handleChange} error={errors.registrationNumber} placeholder="MH 12 AB 1234" />
      <div className="form-row">
        <Input label="Brand" name="brand" value={vehicle.brand} onChange={handleChange} placeholder="Maruti" maxLength={50} />
        <Input label="Model" name="model" value={vehicle.model} onChange={handleChange} placeholder="Swift" maxLength={50} />
      </div>
      <Input label="Color" name="color" value={vehicle.color} onChange={handleChange} placeholder="White" maxLength={30} />
      <div className="wizard-nav">
        <span />
        <Button onClick={handleNext}>Next: choose service</Button>
      </div>
    </Card>
  );
}
