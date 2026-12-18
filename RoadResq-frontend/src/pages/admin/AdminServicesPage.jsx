import { useState } from 'react';
import useFetch from '@/hooks/useFetch';
import { changeServiceStatus, getAllServices } from '@/api/catalogueApi';
import { getErrorMessage } from '@/utils/errors';
import { useToast } from '@/context/ToastContext';
import PageHeader from '@/components/common/PageHeader';
import Button from '@/components/common/Button';
import DataState from '@/components/common/DataState';
import ServiceTable from '@/components/admin/ServiceTable';
import ServiceFormModal from '@/components/admin/ServiceFormModal';

export default function AdminServicesPage() {
  const toast = useToast();
  const { data: services, loading, error, reload } = useFetch(getAllServices, []);

  // formOpen: false = closed, true = open.  editing: the service being edited, or null when adding.
  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [togglingId, setTogglingId] = useState(null);

  const openAdd = () => {
    setEditing(null);
    setFormOpen(true);
  };
  const openEdit = (service) => {
    setEditing(service);
    setFormOpen(true);
  };

  const handleToggle = async (service) => {
    setTogglingId(service.id);
    try {
      await changeServiceStatus(service.id, !service.active);
      toast.success(service.active ? 'Service deactivated' : 'Service activated');
      reload();
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setTogglingId(null);
    }
  };

  return (
    <>
      <PageHeader
        title="Services and prices"
        subtitle="What customers can request, and what it costs"
        actions={<Button onClick={openAdd}>+ Add service</Button>}
      />
      <DataState loading={loading} error={error} onRetry={reload}>
        {services && (
          <ServiceTable services={services} onEdit={openEdit} onToggle={handleToggle} togglingId={togglingId} />
        )}
      </DataState>

      {formOpen && (
        <ServiceFormModal
          service={editing}
          onClose={() => setFormOpen(false)}
          onSaved={() => {
            setFormOpen(false);
            reload();
          }}
        />
      )}
    </>
  );
}
