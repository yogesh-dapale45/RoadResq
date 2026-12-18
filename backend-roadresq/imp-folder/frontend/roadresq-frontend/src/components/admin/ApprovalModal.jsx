import { useState } from 'react';
import { changeApprovalStatus } from '@/api/adminProviderApi';
import { getErrorMessage } from '@/utils/errors';
import { useToast } from '@/context/ToastContext';
import Modal from '@/components/common/Modal';
import TextArea from '@/components/common/TextArea';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';

const TITLE = { APPROVED: 'Approve provider', REJECTED: 'Reject provider', SUSPENDED: 'Suspend provider' };
const NEEDS_REASON = ['REJECTED', 'SUSPENDED'];

// status = the status we are moving the provider to
export default function ApprovalModal({ provider, status, onClose, onDone }) {
  const toast = useToast();
  const [reason, setReason] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const needsReason = NEEDS_REASON.includes(status);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (needsReason && !reason.trim()) {
      setError('A reason is required');
      return;
    }
    setLoading(true);
    setError('');
    try {
      await changeApprovalStatus(provider.providerId, status, needsReason ? reason.trim() : undefined);
      toast.success(`${provider.name} is now ${status}`);
      onDone();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal
      title={TITLE[status]}
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose}>Cancel</Button>
          <Button type="submit" form="approval-form" variant={needsReason ? 'danger' : 'primary'} loading={loading}>Confirm</Button>
        </>
      }
    >
      <form id="approval-form" onSubmit={handleSubmit}>
        <Alert>{error}</Alert>
        <p>
          Change <strong>{provider.name}</strong> from <strong>{provider.approvalStatus}</strong> to <strong>{status}</strong>?
        </p>
        {needsReason && (
          <TextArea label="Reason (shown to the provider)" name="reason" value={reason} onChange={(e) => setReason(e.target.value)} maxLength={255} />
        )}
      </form>
    </Modal>
  );
}
