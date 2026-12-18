import { Link } from 'react-router-dom';
import { Car, Clock, MapPin, Navigation, Search, ShieldCheck, Wrench, Zap } from 'lucide-react';

const STEPS = [
  { icon: MapPin, title: 'Share where you are', text: 'Search an address, tap the map or use your current location.' },
  { icon: Search, title: 'A nearby provider accepts', text: 'Mechanics and tow operators within range see your request instantly.' },
  { icon: Navigation, title: 'Follow them live', text: 'Watch your provider arrive on the map, then pay a clear, itemised bill.' },
];

const FEATURES = [
  { icon: Zap, title: 'Fast matching', text: 'Requests reach only the providers who offer your service and cover your area.' },
  { icon: MapPin, title: 'Live tracking', text: 'See your provider move on the map in real time, with distance and arrival estimate.' },
  { icon: ShieldCheck, title: 'Approved providers', text: 'Every provider is reviewed by an admin before they can take jobs.' },
  { icon: Clock, title: 'Transparent pricing', text: 'You see the prices before you ask, and an itemised bill when the work is done.' },
];

// The page guests see at "/".
export default function LandingPage() {
  return (
    <div className="landing">
      <header className="landing-nav">
        <span className="brand">
          <span className="brand-mark"><Car size={18} /></span>
          RoadResQ
        </span>
        <div className="landing-nav-actions">
          <Link to="/provider/login" className="landing-link">Provider login</Link>
          <Link to="/login" className="btn btn-secondary">Log in</Link>
        </div>
      </header>

      <section className="hero">
        <div className="hero-inner">
          <div className="hero-copy">
            <span className="hero-pill">Roadside assistance, on demand</span>
            <h1>Stuck on the road? Help is minutes away.</h1>
            <p>
              Flat tyre, dead battery or engine trouble: request a nearby mechanic or tow operator,
              follow them live on the map, and pay online.
            </p>
            <div className="hero-actions">
              <Link to="/register" className="btn btn-primary btn-lg">Request help now</Link>
              <Link to="/provider/register" className="btn btn-ghost btn-lg">I'm a provider</Link>
            </div>
          </div>

          <div className="hero-card" aria-hidden="true">
            <div className="hero-card-top">
              <span className="live-dot" /> Provider on the way
            </div>
            <div className="hero-road">
              <span className="hero-car"><Car size={22} /></span>
              <span className="hero-pin"><MapPin size={22} /></span>
            </div>
            <div className="hero-card-stats">
              <div><strong>2.3 km</strong><small>away</small></div>
              <div><strong>6 min</strong><small>arrives in</small></div>
              <div><strong>₹463</strong><small>estimated</small></div>
            </div>
          </div>
        </div>
      </section>

      <section className="landing-section">
        <h2>How it works</h2>
        <div className="steps">
          {STEPS.map(({ icon: Icon, title, text }, index) => (
            <div key={title} className="step-card">
              <span className="step-badge">{index + 1}</span>
              <Icon size={26} />
              <h3>{title}</h3>
              <p className="muted">{text}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="landing-section">
        <h2>Why RoadResQ</h2>
        <div className="feature-grid">
          {FEATURES.map(({ icon: Icon, title, text }) => (
            <div key={title} className="feature">
              <div className="feature-icon"><Icon size={22} /></div>
              <h3>{title}</h3>
              <p className="muted">{text}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="cta-band">
        <Wrench size={30} />
        <div>
          <h2>Are you a mechanic or tow operator?</h2>
          <p>Get nearby jobs, choose your own service area, and grow your business.</p>
        </div>
        <Link to="/provider/register" className="btn btn-light btn-lg">Become a provider</Link>
      </section>

      <footer className="landing-footer">
        © {new Date().getFullYear()} RoadResQ · Maps © OpenStreetMap contributors
      </footer>
    </div>
  );
}
