import { Mail, Phone, User } from 'lucide-react';
import Card from '@/components/common/Card';

export default function ProfileCard({ profile }) {
  return (
    <Card title="My profile">
      <div className="profile-lines">
        <div><User size={16} /> {profile.name}</div>
        <div><Mail size={16} /> {profile.email}</div>
        <div><Phone size={16} /> {profile.phone}</div>
      </div>
    </Card>
  );
}
