import { Navigate } from 'react-router-dom';
import { useAuth } from '@/context/AuthContext';
import { HOME_BY_ROLE } from '@/utils/constants';

// "/" sends you to your own home, or to the login page.
export default function RootRedirect() {
  const { user } = useAuth();
  return <Navigate to={user ? HOME_BY_ROLE[user.role] : '/login'} replace />;
}
