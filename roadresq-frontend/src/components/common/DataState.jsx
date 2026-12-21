import Skeleton from './Skeleton';
import Alert from './Alert';
import Button from './Button';

// Wrap anything that loads data:   <DataState loading={loading} error={error} onRetry={reload}> ... </DataState>
export default function DataState({ loading, error, onRetry, children }) {
  if (loading) return <Skeleton rows={4} />;
  if (error) {
    return (
      <div>
        <Alert>{error}</Alert>
        {onRetry && (
          <Button variant="secondary" onClick={onRetry}>
            Try again
          </Button>
        )}
      </div>
    );
  }
  return children;
}
