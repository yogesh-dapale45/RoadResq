import { useState } from 'react';
import useFetch from '@/hooks/useFetch';
import { getReview, rateRequest } from '@/api/reviewApi';
import { getErrorMessage } from '@/utils/errors';
import { formatDateTime } from '@/utils/format';
import { useToast } from '@/context/ToastContext';
import Card from '@/components/common/Card';
import TextArea from '@/components/common/TextArea';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';
import DataState from '@/components/common/DataState';
import StarInput from '@/components/reviews/StarInput';
import StarRating from '@/components/reviews/StarRating';

// Shown under the bill of a COMPLETED request: rate the provider once, or see the rating you gave.
export default function ReviewSection({ requestId }) {
  const toast = useToast();
  const { data: review, setData, loading, error, reload } = useFetch(() => getReview(requestId), [requestId]);
  const [rating, setRating] = useState(0);
  const [comment, setComment] = useState('');
  const [formError, setFormError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (rating < 1) {
      setFormError('Please choose a star rating');
      return;
    }
    setFormError('');
    setSubmitting(true);
    try {
      const saved = await rateRequest(requestId, rating, comment.trim() || undefined);
      setData(saved);
      toast.success('Thank you for your feedback!');
    } catch (err) {
      setFormError(getErrorMessage(err));
      if (err?.response?.status === 409) reload(); // already rated (e.g. in another tab)
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="section-gap">
      <DataState loading={loading} error={error} onRetry={reload}>
        {review ? (
          <Card title="Your rating">
            <StarRating value={review.rating} showNumber={false} size={22} />
            {review.comment && <p className="review-quote">“{review.comment}”</p>}
            <p className="muted">Thank you! You rated this job on {formatDateTime(review.createdAt)}.</p>
          </Card>
        ) : (
          <Card title="Rate your provider">
            <form onSubmit={handleSubmit}>
              <Alert>{formError}</Alert>
              <p className="muted">How was the service? Your rating helps other customers choose.</p>
              <StarInput value={rating} onChange={setRating} disabled={submitting} />
              <div className="spacer" />
              <TextArea label="Feedback (optional)" name="comment" value={comment} onChange={(e) => setComment(e.target.value)} maxLength={500} placeholder="What went well? What could be better?" />
              <Button type="submit" loading={submitting}>Submit rating</Button>
            </form>
          </Card>
        )}
      </DataState>
    </div>
  );
}
