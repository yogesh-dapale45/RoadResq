import { Link } from 'react-router-dom';
import AuthLayout from '@/components/layout/AuthLayout';
import RegisterForm from '@/components/auth/RegisterForm';

export default function ProviderRegisterPage() {
  return (
    <AuthLayout
      title="Become a provider"
      subtitle="An admin will review and approve your account"
      footer={
        <>
          Already registered? <Link to="/provider/login">Provider login</Link>
        </>
      }
    >
      <RegisterForm kind="provider" />
    </AuthLayout>
  );
}
