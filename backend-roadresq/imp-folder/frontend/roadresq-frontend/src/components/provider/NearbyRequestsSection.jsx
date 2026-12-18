import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import useFetch from '@/hooks/useFetch';
import { acceptRequest, getNearbyRequests } from '@/api/providerRequestApi';
import { getErrorMessage } from '@/utils/errors';
import { useToast } from '@/context/ToastContext';
import Card from '@/components/common/Card';
import Alert from '@/components/common/Alert';
import Button from '@/components/common/Button';
import Spinner from '@/components/common/Spinner';
import EmptyState from '@/components/common/EmptyState';
import NearbyRequestCard from './NearbyRequestCard';

const REFRESH_EVERY_MS = 10000;

// Open requests near the provider. Refreshes by itself every 10 seconds.
export default function NearbyRequestsSection({ onAccepted }) {
  const toast = useToast();
  const { data: result, loading, error, reload, silentReload } = useFetch(getNearbyRequests, []);
  const [acceptingId, setAcceptingId] = useState(null);

  useEffect(() => {
    const timer = setInterval(silentReload, REFRESH_EVERY_MS);
    return () => clearInterval(timer);
  }, [silentReload]);

  const handleAccept = async (request) => {
    setAcceptingId(request.id);
    try {
      await acceptRequest(request.id);
      toast.success('Request accepted. Head to the customer!');
      onAccepted();
    } catch (err) {
      toast.error(getErrorMessage(err)); // e.g. "just taken by another provider"
      reload();
    } finally {
      setAcceptingId(null);
    }
  };

  if (loading && !result) return <Spinner text="Looking for requests near you..." />;

  if (error) {
    return (
      <Card title="Nearby requests">
        <Alert type="warning">{error}</Alert>
        <div className="row-actions">
          <Link className="btn btn-secondary" to="/provider">Check my profile settings</Link>
          <Button variant="secondary" onClick={reload}>Try again</Button>
        </div>
      </Card>
    );
  }

  const requests = result?.data || [];
  return (
    <div>
      <div className="page-header">
        <h3>Nearby requests</h3>
        <Button variant="secondary" onClick={reload}>Refresh</Button>
      </div>
      {requests.length === 0 ? (
        <EmptyState message={result?.message || 'No open requests right now.'} />
      ) : (
        <div className="request-list">
          {requests.map((request) => (
            <NearbyRequestCard
              key={request.id}
              request={request}
              onAccept={handleAccept}
              accepting={acceptingId === request.id}
            />
          ))}
        </div>
      )}
    </div>
  );
}
