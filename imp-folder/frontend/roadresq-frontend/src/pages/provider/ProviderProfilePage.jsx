import { Link } from 'react-router-dom';
import useFetch from '@/hooks/useFetch';
import { getMyProviderProfile } from '@/api/providerApi';
import PageHeader from '@/components/common/PageHeader';
import DataState from '@/components/common/DataState';
import ProfileSummary from '@/components/provider/ProfileSummary';
import AvailabilityCard from '@/components/provider/AvailabilityCard';
import RadiusCard from '@/components/provider/RadiusCard';
import LocationCard from '@/components/provider/LocationCard';
import ServicesCard from '@/components/provider/ServicesCard';

/**
 * Provider settings. The first call to getMyProviderProfile also creates the profile on the server,
 * so every provider should land here after login. Each card saves on its own and hands back the
 * updated profile, which replaces the one on screen.
 */
export default function ProviderProfilePage() {
  const { data: profile, setData: setProfile, loading, error, reload } = useFetch(getMyProviderProfile, []);

  return (
    <>
      <PageHeader
        title="My profile and settings"
        subtitle="Set your services and location, then go available"
        actions={<Link className="btn btn-primary" to="/provider/jobs">Go to jobs</Link>}
      />
      <DataState loading={loading} error={error} onRetry={reload}>
        {profile && (
          <div className="grid grid-2">
            <ProfileSummary profile={profile} />
            <AvailabilityCard profile={profile} onUpdated={setProfile} />
            <ServicesCard profile={profile} onUpdated={setProfile} />
            <div className="grid">
              <LocationCard profile={profile} onUpdated={setProfile} />
              <RadiusCard profile={profile} onUpdated={setProfile} />
            </div>
          </div>
        )}
      </DataState>
    </>
  );
}
