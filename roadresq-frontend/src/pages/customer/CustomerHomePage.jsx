import { Link } from 'react-router-dom';
import { CircleCheck, ClipboardList, Clock } from 'lucide-react';
import useFetch from '@/hooks/useFetch';
import { getMyProfile } from '@/api/userApi';
import { getMyRequests } from '@/api/requestApi';
import { ACTIVE_REQUEST_STATUSES } from '@/utils/constants';
import PageHeader from '@/components/common/PageHeader';
import Card from '@/components/common/Card';
import StatTile from '@/components/common/StatTile';
import DataState from '@/components/common/DataState';
import ProfileCard from '@/components/customer/ProfileCard';
import ActiveRequestBanner from '@/components/customer/ActiveRequestBanner';

export default function CustomerHomePage() {
  const { data: profile } = useFetch(getMyProfile, []);
  const { data: requests, loading, error, reload } = useFetch(() => getMyRequests(), []);

  const list = requests || [];
  const active = list.find((request) => ACTIVE_REQUEST_STATUSES.includes(request.status));
  const completed = list.filter((request) => request.status === 'COMPLETED').length;

  return (
    <>
      <PageHeader
        title={profile ? `Hello, ${profile.name.split(' ')[0]} 👋` : 'Hello 👋'}
        subtitle="Roadside help, whenever you need it"
      />
      <DataState loading={loading} error={error} onRetry={reload}>
        <div className="tiles">
          <StatTile icon={ClipboardList} tone="blue" label="Total requests" value={list.length} />
          <StatTile icon={Clock} tone="orange" label="Active now" value={active ? 1 : 0} />
          <StatTile icon={CircleCheck} tone="green" label="Completed" value={completed} />
        </div>
        <div className="section-gap grid grid-2">
          <ActiveRequestBanner request={active} />
          {profile && <ProfileCard profile={profile} />}
          <Card title="Quick links">
            <div className="row-actions">
              <Link className="btn btn-primary" to="/customer/new-request">New request</Link>
              <Link className="btn btn-secondary" to="/customer/requests">My requests</Link>
            </div>
          </Card>
        </div>
      </DataState>
    </>
  );
}
