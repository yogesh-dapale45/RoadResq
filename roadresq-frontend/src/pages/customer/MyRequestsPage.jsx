import { useState } from 'react';
import { Link } from 'react-router-dom';
import useFetch from '@/hooks/useFetch';
import { getMyRequests } from '@/api/requestApi';
import { REQUEST_STATUSES } from '@/utils/constants';
import PageHeader from '@/components/common/PageHeader';
import Select from '@/components/common/Select';
import DataState from '@/components/common/DataState';
import EmptyState from '@/components/common/EmptyState';
import RequestCard from '@/components/customer/RequestCard';
import CancelRequestModal from '@/components/customer/CancelRequestModal';

export default function MyRequestsPage() {
  const [status, setStatus] = useState('');
  const [cancelTarget, setCancelTarget] = useState(null);

  const { data: requests, loading, error, reload } = useFetch(() => getMyRequests(status), [status]);

  const handleCancelled = () => {
    setCancelTarget(null);
    reload();
  };

  return (
    <>
      <PageHeader
        title="My requests"
        actions={<Link className="btn btn-primary" to="/customer/new-request">New request</Link>}
      />
      <div style={{ maxWidth: 260 }}>
        <Select label="Filter by status" name="status" value={status} onChange={(e) => setStatus(e.target.value)} options={REQUEST_STATUSES} placeholder="All" />
      </div>

      <DataState loading={loading} error={error} onRetry={reload}>
        {requests && requests.length === 0 ? (
          <EmptyState message="No requests found." />
        ) : (
          <div className="request-list">
            {(requests || []).map((request) => (
              <RequestCard key={request.id} request={request} onCancel={setCancelTarget} />
            ))}
          </div>
        )}
      </DataState>

      {cancelTarget && (
        <CancelRequestModal request={cancelTarget} onClose={() => setCancelTarget(null)} onCancelled={handleCancelled} />
      )}
    </>
  );
}
