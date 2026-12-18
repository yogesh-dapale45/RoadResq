import useFetch from '@/hooks/useFetch';
import { getMyProfile } from '@/api/userApi';
import Card from '@/components/common/Card';
import InfoRow from '@/components/common/InfoRow';
import DataState from '@/components/common/DataState';

export default function ProfileCard() {
  const { data: profile, loading, error, reload } = useFetch(getMyProfile, []);

  return (
    <Card title="My profile">
      <DataState loading={loading} error={error} onRetry={reload}>
        {profile && (
          <>
            <InfoRow label="Name">{profile.name}</InfoRow>
            <InfoRow label="Email">{profile.email}</InfoRow>
            <InfoRow label="Phone">{profile.phone}</InfoRow>
          </>
        )}
      </DataState>
    </Card>
  );
}
