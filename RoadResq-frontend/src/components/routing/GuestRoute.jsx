import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '@/context/AuthContext';
import { HOME_BY_ROLE } from '@/utils/constants';

// Login/register pages: a logged-in user is sent to their home instead.
export default function GuestRoute() {
  const { user } = useAuth();
  if (user) return <Navigate to={HOME_BY_ROLE[user.role]} replace />;
  return <Outlet />;
}
