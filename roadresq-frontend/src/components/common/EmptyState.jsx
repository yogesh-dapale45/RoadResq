import { Inbox } from 'lucide-react';

// icon: any lucide icon component (optional)
export default function EmptyState({ icon: Icon = Inbox, message, children }) {
  return (
    <div className="empty-state">
      <div className="empty-icon">
        <Icon size={26} />
      </div>
      <p>{message}</p>
      {children}
    </div>
  );
}
