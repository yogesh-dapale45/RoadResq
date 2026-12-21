import { formatDateTime } from '@/utils/format';
import Card from '@/components/common/Card';
import StatusBadge from '@/components/common/StatusBadge';
import EmptyState from '@/components/common/EmptyState';

// Finished jobs (completed or cancelled), newest first.
export default function JobHistory({ jobs }) {
  return (
    <Card title="Job history">
      {jobs.length === 0 ? (
        <EmptyState message="No finished jobs yet." />
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Request</th>
                <th>Service</th>
                <th>Status</th>
                <th>Accepted</th>
                <th>Completed</th>
              </tr>
            </thead>
            <tbody>
              {jobs.map((job) => (
                <tr key={job.id}>
                  <td>#{job.id}</td>
                  <td>{job.serviceName}</td>
                  <td><StatusBadge status={job.status} /></td>
                  <td>{formatDateTime(job.assignedAt)}</td>
                  <td>{formatDateTime(job.completedAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </Card>
  );
}
