import useFetch from '@/hooks/useFetch';
import { getMyRatings } from '@/api/reviewApi';
import PageHeader from '@/components/common/PageHeader';
import Card from '@/components/common/Card';
import DataState from '@/components/common/DataState';
import RatingSummary from '@/components/reviews/RatingSummary';
import ReviewList from '@/components/reviews/ReviewList';

// What customers think of your work. Reviews carry no customer name.
export default function ProviderRatingsPage() {
  const { data: ratings, loading, error, reload } = useFetch(getMyRatings, []);

  return (
    <>
      <PageHeader title="My ratings" subtitle="What customers say about your service" />
      <DataState loading={loading} error={error} onRetry={reload}>
        {ratings && (
          <div className="grid">
            <Card title="Overall rating">
              <RatingSummary average={ratings.average} count={ratings.reviewCount} distribution={ratings.distribution} />
            </Card>
            <Card title="Latest reviews">
              <ReviewList reviews={ratings.reviews} />
            </Card>
          </div>
        )}
      </DataState>
    </>
  );
}
