import useFetch from '@/hooks/useFetch';
import { getProvider } from '@/api/adminProviderApi';
import { getAllServices } from '@/api/catalogueApi';
import { formatDateTime, mapsLink } from '@/utils/format';
import Modal from '@/components/common/Modal';
import InfoRow from '@/components/common/InfoRow';
import StatusBadge from '@/components/common/StatusBadge';
import DataState from '@/components/common/DataState';
import Button from '@/components/common/Button';

// Fresh details of one provider, with the names of the services they offer.
export default function ProviderDetailsModal({ providerId, onClose }) {
  const { data: provider, loading, error, reload } = useFetch(() => getProvider(providerId), [providerId]);
  const { data: services } = useFetch(getAllServices, []);

  const serviceName = (id) => {
    const found = (services || []).find((service) => service.id === id);
    return found ? `${found.name} (${found.vehicleType})` : `Service #${id}`;
  };

  return (
    <Modal title="Provider details" onClose={onClose} footer={<Button variant="secondary" onClick={onClose}>Close</Button>}>
      <DataState loading={loading} error={error} onRetry={reload}>
        {provider && (
          <>
            <InfoRow label="Name">{provider.name}</InfoRow>
            <InfoRow label="Email">{provider.email}</InfoRow>
            <InfoRow label="Phone">{provider.phone}</InfoRow>
            <InfoRow label="Approval"><StatusBadge status={provider.approvalStatus} /></InfoRow>
            <InfoRow label="Reason">{provider.approvalReason}</InfoRow>
            <InfoRow label="Available">{provider.available ? 'Yes' : 'No'}</InfoRow>
            <InfoRow label="Service radius">{provider.serviceRadiusKm} km</InfoRow>
            <InfoRow label="Location">
              {provider.latitude !== null && provider.longitude !== null ? (
                <a href={mapsLink(provider.latitude, provider.longitude)} target="_blank" rel="noreferrer">
                  {provider.latitude}, {provider.longitude}
                </a>
              ) : undefined}
            </InfoRow>
            <InfoRow label="Location updated">{formatDateTime(provider.lastLocationUpdate)}</InfoRow>
            <InfoRow label="Joined">{formatDateTime(provider.createdAt)}</InfoRow>
            <div className="section-title">Services offered</div>
            {provider.serviceTypeIds.length === 0 ? (
              <p className="muted">None selected yet.</p>
            ) : (
              <ul>
                {provider.serviceTypeIds.map((id) => <li key={id}>{serviceName(id)}</li>)}
              </ul>
            )}
          </>
        )}
      </DataState>
    </Modal>
  );
}
