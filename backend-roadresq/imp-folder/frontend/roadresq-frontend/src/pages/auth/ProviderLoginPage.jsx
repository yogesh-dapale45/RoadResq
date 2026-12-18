import { Link } from 'react-router-dom';
import AuthLayout from '@/components/layout/AuthLayout';
import LoginForm from '@/components/auth/LoginForm';

export default function ProviderLoginPage() {
  return (
    <AuthLayout
      title="Provider login"
      subtitle="For mechanics and tow operators"
      footer={
        <>
          New provider? <Link to="/provider/register">Register</Link>
          <br />
          Need help on the road? <Link to="/login">Customer login</Link>
        </>
      }
    >
      <LoginForm kind="provider" />
    </AuthLayout>
  );
}
