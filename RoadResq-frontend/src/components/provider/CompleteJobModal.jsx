import { useState } from 'react';
import { completeRequest } from '@/api/providerRequestApi';
import { getErrorMessage } from '@/utils/errors';
import { useToast } from '@/context/ToastContext';
import Modal from '@/components/common/Modal';
import Input from '@/components/common/Input';
import TextArea from '@/components/common/TextArea';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';
import BillCard from '@/components/billing/BillCard';

// Step 1: optional extra charges. Step 2 (after success): shows the bill that was created.
export default function CompleteJobModal({ job, onClose, onDone }) {
  const toast = useToast();
  const [extra, setExtra] = useState('');
  const [notes, setNotes] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [bill, setBill] = useState(null);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const extraNumber = extra === '' ? 0 : Number(extra);
    if (Number.isNaN(extraNumber) || extraNumber < 0 || extraNumber > 50000) {
      setError('Extra charges must be between 0 and 50000');
      return;
    }
    if (extraNumber > 0 && !notes.trim()) {
      setError('Add a note explaining the extra charges');
      return;
    }
    setError('');
    setLoading(true);
    try {
      const created = await completeRequest(job.id, extraNumber > 0 ? extraNumber : undefined, notes.trim() || undefined);
      setBill(created);
      toast.success('Job completed');
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  // after completion, closing the window must also refresh the page behind it
  const handleClose = () => (bill ? onDone() : onClose());

  return (
    <Modal
      title={bill ? 'Job completed' : `Complete job #${job.id}`}
      onClose={handleClose}
      footer={
        bill ? (
          <Button onClick={onDone}>Done</Button>
        ) : (
          <>
            <Button variant="secondary" onClick={onClose}>Not yet</Button>
            <Button type="submit" form="complete-job-form" loading={loading}>Complete job</Button>
          </>
        )
      }
    >
      {bill ? (
        <BillCard bill={bill} />
      ) : (
        <form id="complete-job-form" onSubmit={handleSubmit}>
          <Alert>{error}</Alert>
          <p className="muted">
            The bill is worked out from the prices the customer saw, plus the distance you travelled.
            Add anything extra below (for example spare parts).
          </p>
          <Input label="Extra charges (₹, optional)" name="extra" type="number" min="0" step="0.01" value={extra} onChange={(e) => setExtra(e.target.value)} />
          <TextArea label="Note for the customer" name="notes" value={notes} onChange={(e) => setNotes(e.target.value)} maxLength={500} hint="Required if you add extra charges" />
        </form>
      )}
    </Modal>
  );
}
