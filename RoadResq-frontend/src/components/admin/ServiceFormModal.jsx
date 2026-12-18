import { useState } from 'react';
import { addService, updateService } from '@/api/catalogueApi';
import { getErrorMessage } from '@/utils/errors';
import { VEHICLE_TYPES } from '@/utils/constants';
import { useToast } from '@/context/ToastContext';
import Modal from '@/components/common/Modal';
import Input from '@/components/common/Input';
import Select from '@/components/common/Select';
import TextArea from '@/components/common/TextArea';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';

const PRICE_FIELDS = [
  { name: 'basePrice', label: 'Base price (₹)' },
  { name: 'visitingCharge', label: 'Visiting charge (₹)' },
  { name: 'labourCharge', label: 'Labour charge (₹)' },
  { name: 'perKmCharge', label: 'Per km charge (₹)' },
];

// service = null  -> "Add service";  service = {...} -> "Edit service"
export default function ServiceFormModal({ service, onClose, onSaved }) {
  const toast = useToast();
  const [form, setForm] = useState(() => ({
    name: service?.name ?? '',
    description: service?.description ?? '',
    vehicleType: service?.vehicleType ?? 'CAR',
    basePrice: service ? String(service.basePrice) : '',
    visitingCharge: service ? String(service.visitingCharge) : '',
    labourCharge: service ? String(service.labourCharge) : '',
    perKmCharge: service ? String(service.perKmCharge) : '',
  }));
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const validate = () => {
    const found = {};
    if (!form.name.trim()) found.name = 'Service name is required';
    PRICE_FIELDS.forEach(({ name }) => {
      const value = Number(form[name]);
      if (form[name] === '' || Number.isNaN(value) || value < 0) found[name] = 'Enter a price of 0 or more';
    });
    return found;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const found = validate();
    setErrors(found);
    if (Object.keys(found).length > 0) return;

    const payload = {
      name: form.name.trim(),
      description: form.description.trim() || undefined,
      vehicleType: form.vehicleType,
      basePrice: Number(form.basePrice),
      visitingCharge: Number(form.visitingCharge),
      labourCharge: Number(form.labourCharge),
      perKmCharge: Number(form.perKmCharge),
    };

    setLoading(true);
    setError('');
    try {
      if (service) {
        await updateService({ ...payload, id: service.id });
        toast.success('Service updated');
      } else {
        await addService(payload);
        toast.success('Service added');
      }
      onSaved();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal
      title={service ? `Edit service #${service.id}` : 'Add service'}
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose}>Cancel</Button>
          <Button type="submit" form="service-form" loading={loading}>{service ? 'Save changes' : 'Add service'}</Button>
        </>
      }
    >
      <form id="service-form" onSubmit={handleSubmit} noValidate>
        <Alert>{error}</Alert>
        <Input label="Service name" name="name" value={form.name} onChange={handleChange} error={errors.name} maxLength={100} placeholder="Puncture Repair" />
        <Select label="Vehicle type" name="vehicleType" value={form.vehicleType} onChange={handleChange} options={VEHICLE_TYPES} />
        <TextArea label="Description (optional)" name="description" value={form.description} onChange={handleChange} maxLength={500} />
        <div className="form-row">
          {PRICE_FIELDS.map(({ name, label }) => (
            <Input key={name} label={label} name={name} type="number" min="0" step="0.01" value={form[name]} onChange={handleChange} error={errors[name]} />
          ))}
        </div>
      </form>
    </Modal>
  );
}
