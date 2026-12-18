import { useState } from 'react';
import useFetch from '@/hooks/useFetch';
import { getProviders } from '@/api/adminProviderApi';
import { APPROVAL_STATUSES } from '@/utils/constants';
import PageHeader from '@/components/common/PageHeader';
import Select from '@/components/common/Select';
import DataState from '@/components/common/DataState';
import ProviderTable from '@/components/admin/ProviderTable';
import ProviderDetailsModal from '@/components/admin/ProviderDetailsModal';
import ApprovalModal from '@/components/admin/ApprovalModal';

export default function AdminProvidersPage() {
  const [status, setStatus] = useState('PENDING');
  const [viewingId, setViewingId] = useState(null);
  const [change, setChange] = useState(null); // { provider, status } while the approval window is open

  const { data: providers, loading, error, reload } = useFetch(() => getProviders(status), [status]);

  return (
    <>
      <PageHeader title="Providers" subtitle="Review and approve mechanics and tow operators" />
      <div style={{ maxWidth: 260 }}>
        <Select label="Show" name="status" value={status} onChange={(e) => setStatus(e.target.value)} options={APPROVAL_STATUSES} placeholder="All providers" />
      </div>

      <DataState loading={loading} error={error} onRetry={reload}>
        {providers && (
          <ProviderTable
            providers={providers}
            onView={(provider) => setViewingId(provider.providerId)}
            onChangeStatus={(provider, target) => setChange({ provider, status: target })}
          />
        )}
      </DataState>

      {viewingId !== null && <ProviderDetailsModal providerId={viewingId} onClose={() => setViewingId(null)} />}

      {change && (
        <ApprovalModal
          provider={change.provider}
          status={change.status}
          onClose={() => setChange(null)}
          onDone={() => {
            setChange(null);
            reload();
          }}
        />
      )}
    </>
  );
}
