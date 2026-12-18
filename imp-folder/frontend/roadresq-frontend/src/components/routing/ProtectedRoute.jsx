import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '@/context/AuthContext';
import { HOME_BY_ROLE } from '@/utils/constants';

// Pages inside this route need a logged-in user with one of the given roles.
export default function ProtectedRoute({ roles }) {
  const { user } = useAuth();
  const location = useLocation();

  if (!user) {
    const loginPath = location.pathname.startsWith('/provider') ? '/provider/login' : '/login';
    return <Navigate to={loginPath} state={{ from: location }} replace />;
  }
  if (roles && !roles.includes(user.role)) {
    return <Navigate to={HOME_BY_ROLE[user.role]} replace />; // wrong role: send them to their own home
  }
  return <Outlet />;
}
