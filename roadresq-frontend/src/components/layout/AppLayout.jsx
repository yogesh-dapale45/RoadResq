import { Outlet, useLocation } from 'react-router-dom';
import Navbar from './Navbar';

// Navbar on top, the current page below. The key makes each page fade in when you navigate.
export default function AppLayout() {
  const { pathname } = useLocation();
  return (
    <>
      <Navbar />
      <main key={pathname} className="container page-enter">
        <Outlet />
      </main>
    </>
  );
}
