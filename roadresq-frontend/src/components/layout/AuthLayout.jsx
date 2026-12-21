import { Link } from 'react-router-dom';
import { Car, MapPin, ShieldCheck, Zap } from 'lucide-react';

// Login / register screens: a colourful side panel and the form card.
export default function AuthLayout({ title, subtitle, children, footer }) {
  return (
    <div className="auth-page">
      <div className="auth-shell">
        <aside className="auth-aside">
          <Link to="/" className="brand brand-light">
            <span className="brand-mark"><Car size={18} /></span>
            RoadResQ
          </Link>
          <h2>Help on the road, in minutes.</h2>
          <ul className="auth-aside-list">
            <li><Zap size={18} /> Nearby providers, found instantly</li>
            <li><MapPin size={18} /> Follow your provider live on the map</li>
            <li><ShieldCheck size={18} /> Approved providers and clear pricing</li>
          </ul>
        </aside>

        <main className="auth-main">
          <div className="auth-card">
            <h2>{title}</h2>
            {subtitle && <p className="muted">{subtitle}</p>}
            {children}
            {footer && <div className="auth-footer">{footer}</div>}
          </div>
        </main>
      </div>
    </div>
  );
}
