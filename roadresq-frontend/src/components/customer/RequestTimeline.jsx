import { CircleCheck, CircleX, Navigation, Search, UserCheck, Wrench } from 'lucide-react';

const STEPS = [
  { status: 'SEARCHING', label: 'Finding a provider', icon: Search },
  { status: 'ASSIGNED', label: 'Provider assigned', icon: UserCheck },
  { status: 'ON_THE_WAY', label: 'On the way', icon: Navigation },
  { status: 'IN_PROGRESS', label: 'Work in progress', icon: Wrench },
  { status: 'COMPLETED', label: 'Completed', icon: CircleCheck },
];

// Where is the request? Done steps are filled, the current one pulses.
export default function RequestTimeline({ status }) {
  if (status === 'CANCELLED' || status === 'EXPIRED') {
    return (
      <div className="timeline-ended">
        <CircleX size={20} /> This request was {status.toLowerCase()}.
      </div>
    );
  }

  const current = STEPS.findIndex((step) => step.status === status);
  return (
    <ol className="timeline">
      {STEPS.map(({ status: stepStatus, label, icon: Icon }, index) => {
        const state = index < current || status === 'COMPLETED' ? 'done' : index === current ? 'current' : '';
        return (
          <li key={stepStatus} className={`timeline-step ${state}`}>
            <span className="timeline-icon"><Icon size={18} /></span>
            <span className="timeline-label">{label}</span>
          </li>
        );
      })}
    </ol>
  );
}
