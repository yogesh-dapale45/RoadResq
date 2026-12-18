import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '@/context/AuthContext';
import Button from '@/components/common/Button';

const LINKS = {
  CUSTOMER: [
    { to: '/customer', label: 'Home', end: true },
    { to: '/customer/new-request', label: 'New Request' },
    { to: '/customer/requests', label: 'My Requests' },
  ],
  PROVIDER: [
    { to: '/provider', label: 'My profile', end: true },
    { to: '/provider/jobs', label: 'Jobs' },
  ],
  ADMIN: [
    { to: '/admin/services', label: 'Services' },
    { to: '/admin/providers', label: 'Providers' },
  ],
};

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate(user.role === 'PROVIDER' ? '/provider/login' : '/login', { replace: true });
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <span className="brand">🚗 RoadResQ</span>
        <nav className="nav-links">
          {(LINKS[user.role] || []).map((link) => (
            <NavLink key={link.to} to={link.to} end={link.end}>
              {link.label}
            </NavLink>
          ))}
        </nav>
        <div className="nav-user">
          <span className="muted">
            {user.email} · {user.role}
          </span>
          <Button variant="secondary" onClick={handleLogout}>
            Log out
          </Button>
        </div>
      </div>
    </header>
  );
}
