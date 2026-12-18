import { Outlet } from 'react-router-dom';
import Navbar from './Navbar';

// Navbar on top, the current page below.
export default function AppLayout() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Outlet />
      </main>
    </>
  );
}
