import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import useFetch from '@/hooks/useFetch';
import { getRequest } from '@/api/requestApi';
import { ACTIVE_REQUEST_STATUSES, CANCELLABLE_REQUEST_STATUSES } from '@/utils/constants';
import PageHeader from '@/components/common/PageHeader';
import Button from '@/components/common/Button';
import DataState from '@/components/common/DataState';
import RequestDetailsView from '@/components/customer/RequestDetailsView';
import CancelRequestModal from '@/components/customer/CancelRequestModal';
import BillSection from '@/components/customer/BillSection';
import LiveTrackingCard from '@/components/customer/LiveTrackingCard';
import ReviewSection from '@/components/customer/ReviewSection';

const REFRESH_EVERY_MS = 10000;
const TRACKABLE_STATUSES = ['ASSIGNED', 'ON_THE_WAY', 'IN_PROGRESS'];

export default function RequestDetailsPage() {
  const { id } = useParams();
  const [showCancel, setShowCancel] = useState(false);

  const { data: request, loading, error, reload, silentReload } = useFetch(() => getRequest(Number(id)), [id]);

  // While the request is still active, refresh quietly so status changes appear on their own.
  const isActive = request && ACTIVE_REQUEST_STATUSES.includes(request.status);
  useEffect(() => {
    if (!isActive) return undefined;
    const timer = setInterval(silentReload, REFRESH_EVERY_MS);
    return () => clearInterval(timer);
  }, [isActive, silentReload]);

  const canCancel = request && CANCELLABLE_REQUEST_STATUSES.includes(request.status);

  return (
    <>
      <PageHeader
        title="Request details"
        subtitle={<Link to="/customer/requests">← Back to my requests</Link>}
        actions={
          <>
            <Button variant="secondary" onClick={reload}>Refresh</Button>
            {canCancel && <Button variant="danger" onClick={() => setShowCancel(true)}>Cancel request</Button>}
          </>
        }
      />
      <DataState loading={loading && !request} error={error} onRetry={reload}>
        {request && TRACKABLE_STATUSES.includes(request.status) && request.providerId && (
          <div className="section-gap">
            <LiveTrackingCard request={request} />
          </div>
        )}
        {request && <div className="section-gap"><RequestDetailsView request={request} /></div>}
      </DataState>

      {request && request.status === 'COMPLETED' && <BillSection requestId={request.id} />}
      {request && request.status === 'COMPLETED' && <ReviewSection requestId={request.id} />}

      {showCancel && (
        <CancelRequestModal
          request={request}
          onClose={() => setShowCancel(false)}
          onCancelled={() => {
            setShowCancel(false);
            reload();
          }}
        />
      )}
    </>
  );
}
