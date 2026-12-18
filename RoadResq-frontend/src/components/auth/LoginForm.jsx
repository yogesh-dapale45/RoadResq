import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '@/context/AuthContext';
import { getErrorMessage } from '@/utils/errors';
import { HOME_BY_ROLE } from '@/utils/constants';
import Input from '@/components/common/Input';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';
import { takeLogoutReason } from '@/utils/session';

// kind = 'user'      -> customer or admin login
// kind = 'provider'  -> provider login
export default function LoginForm({ kind }) {
  const { loginUser, loginProvider } = useAuth();
  const navigate = useNavigate();

  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [notice] = useState(takeLogoutReason); // e.g. "Your session has expired", shown once

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const login = kind === 'provider' ? loginProvider : loginUser;
      const user = await login({ email: form.email.trim(), password: form.password });
      navigate(HOME_BY_ROLE[user.role], { replace: true });
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <Alert type="warning">{notice}</Alert>
      <Alert>{error}</Alert>
      <Input label="Email" name="email" type="email" value={form.email} onChange={handleChange} required autoFocus />
      <Input label="Password" name="password" type="password" value={form.password} onChange={handleChange} required />
      <Button type="submit" loading={loading} className="btn-block">
        Log in
      </Button>
    </form>
  );
}
