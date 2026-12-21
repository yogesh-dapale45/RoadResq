import { formatPrice } from '@/utils/format';

// One selectable service in step 2.
export default function ServiceOptionCard({ service, selected, onSelect }) {
  return (
    <div className={`option-card ${selected ? 'selected' : ''}`} onClick={() => onSelect(service)}>
      <h3>{service.name}</h3>
      {service.description && <p className="muted">{service.description}</p>}
      <div className="price-list">
        <div><span>Base price</span><span>{formatPrice(service.basePrice)}</span></div>
        <div><span>Visiting charge</span><span>{formatPrice(service.visitingCharge)}</span></div>
        <div><span>Labour</span><span>{formatPrice(service.labourCharge)}</span></div>
        <div><span>Per km</span><span>{formatPrice(service.perKmCharge)}</span></div>
      </div>
    </div>
  );
}
