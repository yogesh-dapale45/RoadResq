import { Star } from 'lucide-react';
import { formatDateTime } from '@/utils/format';
import EmptyState from '@/components/common/EmptyState';
import StarRating from './StarRating';

// Reviews carry no customer name: just stars, the service and the written feedback.
export default function ReviewList({ reviews }) {
  if (!reviews || reviews.length === 0) {
    return <EmptyState icon={Star} message="No reviews yet." />;
  }
  return (
    <ul className="review-list">
      {reviews.map((review) => (
        <li key={review.requestId} className="review-item">
          <div className="review-top">
            <StarRating value={review.rating} showNumber={false} size={15} />
            <span className="muted">{review.serviceName} · {formatDateTime(review.createdAt)}</span>
          </div>
          {review.comment ? <p>{review.comment}</p> : <p className="muted">No written feedback.</p>}
        </li>
      ))}
    </ul>
  );
}
