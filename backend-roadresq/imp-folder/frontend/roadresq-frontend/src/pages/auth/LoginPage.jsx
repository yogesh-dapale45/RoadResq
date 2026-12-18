import { Link } from 'react-router-dom';
import AuthLayout from '@/components/layout/AuthLayout';
import LoginForm from '@/components/auth/LoginForm';

export default function LoginPage() {
  return (
    <AuthLayout
      title="Welcome back"
      subtitle="Customer and admin login"
      footer={
        <>
          New here? <Link to="/register">Create an account</Link>
          <br />
          Are you a mechanic or tow operator? <Link to="/provider/login">Provider login</Link>
        </>
      }
    >
      <LoginForm kind="user" />
    </AuthLayout>
  );
}
