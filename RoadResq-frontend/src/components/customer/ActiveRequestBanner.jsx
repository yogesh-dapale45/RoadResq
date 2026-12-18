import { Link } from 'react-router-dom';
import { CirclePlus, ArrowRight } from 'lucide-react';
import Card from '@/components/common/Card';
import StatusBadge from '@/components/common/StatusBadge';
import RequestTimeline from './RequestTimeline';

// The customer's current request (if any). A customer can only have one active request.
export default function ActiveRequestBanner({ request }) {
  if (!request) {
    return (
      <Card title="No active request">
        <p className="muted">Stuck on the road? Start a new request and we will find a provider near you.</p>
        <Link className="btn btn-primary" to="/customer/new-request">
          <CirclePlus size={17} /> Request help
        </Link>
      </Card>
    );
  }
  return (
    <Card title="Your active request" actions={<StatusBadge status={request.status} />} className="active-request">
      <p><strong>#{request.id} · {request.serviceName}</strong></p>
      <RequestTimeline status={request.status} />
      <Link className="btn btn-primary" to={`/customer/requests/${request.id}`}>
        {request.providerId ? 'Track provider' : 'View request'} <ArrowRight size={17} />
      </Link>
    </Card>
  );
}
