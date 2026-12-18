import { Link } from 'react-router-dom';
import PageHeader from '@/components/common/PageHeader';
import Card from '@/components/common/Card';
import ProfileCard from '@/components/customer/ProfileCard';
import ActiveRequestBanner from '@/components/customer/ActiveRequestBanner';

export default function CustomerHomePage() {
  return (
    <>
      <PageHeader title="Home" subtitle="Roadside help, whenever you need it" />
      <div className="grid grid-2">
        <ActiveRequestBanner />
        <ProfileCard />
        <Card title="Quick links">
          <div className="row-actions">
            <Link className="btn btn-primary" to="/customer/new-request">New request</Link>
            <Link className="btn btn-secondary" to="/customer/requests">My requests</Link>
          </div>
        </Card>
      </div>
    </>
  );
}
