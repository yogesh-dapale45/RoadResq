import { Navigate } from 'react-router-dom';
import { useAuth } from '@/context/AuthContext';
import { HOME_BY_ROLE } from '@/utils/constants';
import LandingPage from '@/pages/LandingPage';

// "/" : logged-in users go to their own home, guests see the landing page.
export default function RootRedirect() {
  const { user } = useAuth();
  if (user) return <Navigate to={HOME_BY_ROLE[user.role]} replace />;
  return <LandingPage />;
}
