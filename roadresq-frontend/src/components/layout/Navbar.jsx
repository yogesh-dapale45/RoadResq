import { useEffect, useRef, useState } from 'react';
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom';
import { Briefcase, Car, ClipboardList, CirclePlus, House, LogOut, Menu, Settings, Star, Users, Wrench, X } from 'lucide-react';
import { useAuth } from '@/context/AuthContext';
import { HOME_BY_ROLE } from '@/utils/constants';

const LINKS = {
  CUSTOMER: [
    { to: '/customer', label: 'Home', icon: House, end: true },
    { to: '/customer/new-request', label: 'New request', icon: CirclePlus },
    { to: '/customer/requests', label: 'My requests', icon: ClipboardList },
  ],
  PROVIDER: [
    { to: '/provider', label: 'My profile', icon: Settings, end: true },
    { to: '/provider/jobs', label: 'Jobs', icon: Briefcase },
    { to: '/provider/ratings', label: 'Ratings', icon: Star },
  ],
  ADMIN: [
    { to: '/admin/services', label: 'Services', icon: Wrench },
    { to: '/admin/providers', label: 'Providers', icon: Users },
  ],
};

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [menuOpen, setMenuOpen] = useState(false);
  const [userMenuOpen, setUserMenuOpen] = useState(false);
  const userMenuRef = useRef(null);

  // close the menus when the page changes
  useEffect(() => {
    setMenuOpen(false);
    setUserMenuOpen(false);
  }, [location.pathname]);

  useEffect(() => {
    const onClick = (event) => {
      if (userMenuRef.current && !userMenuRef.current.contains(event.target)) setUserMenuOpen(false);
    };
    document.addEventListener('mousedown', onClick);
    return () => document.removeEventListener('mousedown', onClick);
  }, []);

  const handleLogout = async () => {
    await logout();
    navigate(user.role === 'PROVIDER' ? '/provider/login' : '/login', { replace: true });
  };

  const initial = (user.email || '?').charAt(0).toUpperCase();

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <Link to={HOME_BY_ROLE[user.role]} className="brand">
          <span className="brand-mark"><Car size={18} /></span>
          RoadResQ
        </Link>

        <button type="button" className="nav-toggle" onClick={() => setMenuOpen(!menuOpen)} aria-label="Menu">
          {menuOpen ? <X size={22} /> : <Menu size={22} />}
        </button>

        <nav className={`nav-links ${menuOpen ? 'open' : ''}`}>
          {(LINKS[user.role] || []).map(({ to, label, icon: Icon, end }) => (
            <NavLink key={to} to={to} end={end}>
              <Icon size={17} />
              {label}
            </NavLink>
          ))}
        </nav>

        <div className="user-menu" ref={userMenuRef}>
          <button type="button" className="avatar" onClick={() => setUserMenuOpen(!userMenuOpen)} aria-label="Account">
            {initial}
          </button>
          {userMenuOpen && (
            <div className="user-dropdown">
              <div className="user-dropdown-info">
                <strong>{user.email}</strong>
                <span className="badge badge-blue">{user.role}</span>
              </div>
              <button type="button" className="dropdown-item" onClick={handleLogout}>
                <LogOut size={16} /> Log out
              </button>
            </div>
          )}
        </div>
      </div>
    </header>
  );
}
