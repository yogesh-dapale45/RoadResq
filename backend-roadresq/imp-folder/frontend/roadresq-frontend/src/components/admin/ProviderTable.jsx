import { ALLOWED_APPROVAL_TRANSITIONS } from '@/utils/constants';
import { formatDateTime } from '@/utils/format';
import Card from '@/components/common/Card';
import StatusBadge from '@/components/common/StatusBadge';
import Button from '@/components/common/Button';
import EmptyState from '@/components/common/EmptyState';

const ACTION_LABEL = { APPROVED: 'Approve', REJECTED: 'Reject', SUSPENDED: 'Suspend' };

// Buttons shown for each provider follow the same rules as the backend.
export default function ProviderTable({ providers, onView, onChangeStatus }) {
  if (providers.length === 0) {
    return <EmptyState message="No providers found. A provider appears here after opening their profile once." />;
  }
  return (
    <Card>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Provider</th>
              <th>Status</th>
              <th>Available</th>
              <th>Services</th>
              <th>Joined</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {providers.map((provider) => (
              <tr key={provider.providerId}>
                <td>
                  <strong>{provider.name}</strong>
                  <div className="muted">{provider.email} · {provider.phone}</div>
                </td>
                <td><StatusBadge status={provider.approvalStatus} /></td>
                <td>{provider.available ? 'Yes' : 'No'}</td>
                <td>{provider.serviceTypeIds.length}</td>
                <td>{formatDateTime(provider.createdAt)}</td>
                <td>
                  <div className="row-actions">
                    <Button variant="secondary" onClick={() => onView(provider)}>View</Button>
                    {(ALLOWED_APPROVAL_TRANSITIONS[provider.approvalStatus] || []).map((target) => (
                      <Button
                        key={target}
                        variant={target === 'APPROVED' ? 'primary' : 'danger'}
                        onClick={() => onChangeStatus(provider, target)}
                      >
                        {ACTION_LABEL[target]}
                      </Button>
                    ))}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </Card>
  );
}
