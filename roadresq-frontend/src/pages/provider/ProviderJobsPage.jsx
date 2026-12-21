import { useEffect, useState } from 'react';
import useFetch from '@/hooks/useFetch';
import useKeepSessionAlive from '@/hooks/useKeepSessionAlive';
import { getMyJobs } from '@/api/providerRequestApi';
import { ACTIVE_JOB_STATUSES } from '@/utils/constants';
import PageHeader from '@/components/common/PageHeader';
import DataState from '@/components/common/DataState';
import ActiveJobCard from '@/components/provider/ActiveJobCard';
import NearbyRequestsSection from '@/components/provider/NearbyRequestsSection';
import JobHistory from '@/components/provider/JobHistory';
import LocationSharingToggle from '@/components/provider/LocationSharingToggle';

const REFRESH_EVERY_MS = 10000;

/**
 * A provider works on one job at a time:
 *   - with an active job  -> show it, with the next action button
 *   - without one         -> show open requests nearby, to accept
 * Finished jobs are listed at the bottom.
 * This page watches for work on your behalf, so you are not logged out while it is open.
 */
export default function ProviderJobsPage() {
  useKeepSessionAlive(true);
  const { data: jobs, loading, error, reload, silentReload } = useFetch(() => getMyJobs(), []);
  const [sharing, setSharing] = useState(false);

  const activeJob = (jobs || []).find((job) => ACTIVE_JOB_STATUSES.includes(job.status));
  const finishedJobs = (jobs || []).filter((job) => !ACTIVE_JOB_STATUSES.includes(job.status));

  // accepting a job turns live sharing on (the customer needs it to follow you)
  const activeJobId = activeJob ? activeJob.id : null;
  useEffect(() => {
    if (activeJobId !== null) setSharing(true);
  }, [activeJobId]);

  // While a job is active, refresh quietly so a customer cancelling shows up.
  useEffect(() => {
    if (!activeJob) return undefined;
    const timer = setInterval(silentReload, REFRESH_EVERY_MS);
    return () => clearInterval(timer);
  }, [activeJob, silentReload]);

  return (
    <>
      <PageHeader title="Jobs" subtitle="Find a request near you and see it through" />
      <LocationSharingToggle enabled={sharing} onChange={setSharing} hasActiveJob={Boolean(activeJob)} />
      <DataState loading={loading && !jobs} error={error} onRetry={reload}>
        {jobs && (
          <>
            {activeJob ? (
              <ActiveJobCard job={activeJob} onChanged={reload} />
            ) : (
              <NearbyRequestsSection onAccepted={reload} />
            )}
            <div className="section-gap">
              <JobHistory jobs={finishedJobs} />
            </div>
          </>
        )}
      </DataState>
    </>
  );
}
