import { Route, Routes } from 'react-router-dom';
import { ROLES } from '@/utils/constants';

import AppLayout from '@/components/layout/AppLayout';
import GuestRoute from '@/components/routing/GuestRoute';
import ProtectedRoute from '@/components/routing/ProtectedRoute';
import RootRedirect from '@/components/routing/RootRedirect';

import LoginPage from '@/pages/auth/LoginPage';
import RegisterPage from '@/pages/auth/RegisterPage';
import ProviderLoginPage from '@/pages/auth/ProviderLoginPage';
import ProviderRegisterPage from '@/pages/auth/ProviderRegisterPage';

import CustomerHomePage from '@/pages/customer/CustomerHomePage';
import NewRequestPage from '@/pages/customer/NewRequestPage';
import MyRequestsPage from '@/pages/customer/MyRequestsPage';
import RequestDetailsPage from '@/pages/customer/RequestDetailsPage';

import ProviderProfilePage from '@/pages/provider/ProviderProfilePage';
import ProviderJobsPage from '@/pages/provider/ProviderJobsPage';
import ProviderRatingsPage from '@/pages/provider/ProviderRatingsPage';

import AdminServicesPage from '@/pages/admin/AdminServicesPage';
import AdminProvidersPage from '@/pages/admin/AdminProvidersPage';

import NotFoundPage from '@/pages/NotFoundPage';

/**
 * All the routes of the app, in four groups:
 *   1. public pages (login / register)        -> GuestRoute: logged-in users are sent to their home
 *   2. customer pages                         -> ProtectedRoute for CUSTOMER
 *   3. provider pages                         -> ProtectedRoute for PROVIDER
 *   4. admin pages                            -> ProtectedRoute for ADMIN
 * The protected groups also show the navbar (AppLayout).
 */
export default function App() {
  return (
    <Routes>
      <Route path="/" element={<RootRedirect />} />

      <Route element={<GuestRoute />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/provider/login" element={<ProviderLoginPage />} />
        <Route path="/provider/register" element={<ProviderRegisterPage />} />
      </Route>

      <Route element={<ProtectedRoute roles={[ROLES.CUSTOMER]} />}>
        <Route element={<AppLayout />}>
          <Route path="/customer" element={<CustomerHomePage />} />
          <Route path="/customer/new-request" element={<NewRequestPage />} />
          <Route path="/customer/requests" element={<MyRequestsPage />} />
          <Route path="/customer/requests/:id" element={<RequestDetailsPage />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute roles={[ROLES.PROVIDER]} />}>
        <Route element={<AppLayout />}>
          <Route path="/provider" element={<ProviderProfilePage />} />
          <Route path="/provider/jobs" element={<ProviderJobsPage />} />
          <Route path="/provider/ratings" element={<ProviderRatingsPage />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute roles={[ROLES.ADMIN]} />}>
        <Route element={<AppLayout />}>
          <Route path="/admin/services" element={<AdminServicesPage />} />
          <Route path="/admin/providers" element={<AdminProvidersPage />} />
        </Route>
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}
