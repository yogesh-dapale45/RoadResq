import Card from '@/components/common/Card';
import InfoRow from '@/components/common/InfoRow';
import StatusBadge from '@/components/common/StatusBadge';
import Alert from '@/components/common/Alert';

export default function ProfileSummary({ profile }) {
  const blocked = profile.approvalStatus === 'REJECTED' || profile.approvalStatus === 'SUSPENDED';

  return (
    <Card title="My profile" actions={<StatusBadge status={profile.approvalStatus} />}>
      {profile.approvalStatus === 'PENDING' && (
        <Alert type="info">
          Your account is waiting for admin approval. Meanwhile, choose your services and set your location.
        </Alert>
      )}
      {blocked && (
        <Alert type="warning">
          Your account is {profile.approvalStatus.toLowerCase()}
          {profile.approvalReason ? `: ${profile.approvalReason}` : '.'}
        </Alert>
      )}
      <InfoRow label="Name">{profile.name}</InfoRow>
      <InfoRow label="Email">{profile.email}</InfoRow>
      <InfoRow label="Phone">{profile.phone}</InfoRow>
    </Card>
  );
}
