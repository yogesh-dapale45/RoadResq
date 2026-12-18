import { Link } from 'react-router-dom';
import useFetch from '@/hooks/useFetch';
import { getMyRequests } from '@/api/requestApi';
import { ACTIVE_REQUEST_STATUSES } from '@/utils/constants';
import Card from '@/components/common/Card';
import StatusBadge from '@/components/common/StatusBadge';
import Spinner from '@/components/common/Spinner';

// Shows the customer's current request (if any). A customer can only have one active request.
export default function ActiveRequestBanner() {
  const { data: requests, loading } = useFetch(() => getMyRequests(), []);

  if (loading) return <Spinner text="Checking your requests..." />;
  const active = (requests || []).find((r) => ACTIVE_REQUEST_STATUSES.includes(r.status));

  if (!active) {
    return (
      <Card title="No active request">
        <p className="muted">Stuck on the road? Start a new request and we will find a provider near you.</p>
        <Link className="btn btn-primary" to="/customer/new-request">Request help</Link>
      </Card>
    );
  }
  return (
    <Card title="Your active request" actions={<StatusBadge status={active.status} />}>
      <p>
        <strong>#{active.id} · {active.serviceName}</strong>
      </p>
      <Link className="btn btn-primary" to={`/customer/requests/${active.id}`}>View request</Link>
    </Card>
  );
}
