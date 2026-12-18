import { useState } from 'react';
import { cancelRequest } from '@/api/requestApi';
import { getErrorMessage } from '@/utils/errors';
import { useToast } from '@/context/ToastContext';
import Modal from '@/components/common/Modal';
import TextArea from '@/components/common/TextArea';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';

export default function CancelRequestModal({ request, onClose, onCancelled }) {
  const toast = useToast();
  const [reason, setReason] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleConfirm = async () => {
    setLoading(true);
    setError('');
    try {
      await cancelRequest(request.id, reason.trim() || undefined);
      toast.success('Request cancelled');
      onCancelled();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal
      title={`Cancel request #${request.id}?`}
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose}>Keep request</Button>
          <Button variant="danger" onClick={handleConfirm} loading={loading}>Yes, cancel</Button>
        </>
      }
    >
      <Alert>{error}</Alert>
      <TextArea label="Reason (optional)" name="reason" value={reason} onChange={(e) => setReason(e.target.value)} maxLength={255} />
    </Modal>
  );
}
