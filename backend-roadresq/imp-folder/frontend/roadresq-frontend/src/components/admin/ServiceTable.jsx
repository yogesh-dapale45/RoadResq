import { formatPrice } from '@/utils/format';
import Card from '@/components/common/Card';
import StatusBadge from '@/components/common/StatusBadge';
import Button from '@/components/common/Button';
import EmptyState from '@/components/common/EmptyState';

export default function ServiceTable({ services, onEdit, onToggle, togglingId }) {
  if (services.length === 0) {
    return <EmptyState message="No services yet. Add the first one." />;
  }
  return (
    <Card>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Service</th>
              <th>Vehicle</th>
              <th>Base</th>
              <th>Visiting</th>
              <th>Labour</th>
              <th>Per km</th>
              <th>Status</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {services.map((service) => (
              <tr key={service.id}>
                <td>{service.id}</td>
                <td><strong>{service.name}</strong></td>
                <td>{service.vehicleType}</td>
                <td>{formatPrice(service.basePrice)}</td>
                <td>{formatPrice(service.visitingCharge)}</td>
                <td>{formatPrice(service.labourCharge)}</td>
                <td>{formatPrice(service.perKmCharge)}</td>
                <td><StatusBadge status={service.active ? 'ACTIVE' : 'INACTIVE'} /></td>
                <td>
                  <div className="row-actions">
                    <Button variant="secondary" onClick={() => onEdit(service)}>Edit</Button>
                    <Button
                      variant={service.active ? 'danger' : 'primary'}
                      onClick={() => onToggle(service)}
                      loading={togglingId === service.id}
                    >
                      {service.active ? 'Deactivate' : 'Activate'}
                    </Button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </Card>
  );
}
