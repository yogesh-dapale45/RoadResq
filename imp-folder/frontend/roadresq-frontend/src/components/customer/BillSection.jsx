import useFetch from '@/hooks/useFetch';
import { getBill } from '@/api/requestApi';
import BillCard from '@/components/billing/BillCard';
import DataState from '@/components/common/DataState';
import Alert from '@/components/common/Alert';

// Loads and shows the bill of a COMPLETED request.
export default function BillSection({ requestId }) {
  const { data: bill, loading, error, reload } = useFetch(() => getBill(requestId), [requestId]);

  return (
    <div className="section-gap">
      <DataState loading={loading} error={error} onRetry={reload}>
        {bill && (
          <>
            <BillCard bill={bill} />
            {bill.paymentStatus === 'UNPAID' && (
              <Alert type="info">Online payment will be available soon. Please keep this bill for reference.</Alert>
            )}
          </>
        )}
      </DataState>
    </div>
  );
}
