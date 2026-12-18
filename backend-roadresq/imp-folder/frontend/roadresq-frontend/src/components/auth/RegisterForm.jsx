import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '@/context/AuthContext';
import { getErrorMessage } from '@/utils/errors';
import { HOME_BY_ROLE } from '@/utils/constants';
import Input from '@/components/common/Input';
import Button from '@/components/common/Button';
import Alert from '@/components/common/Alert';

// Same rules as the backend, so the user sees mistakes before the request is sent.
function validate(form) {
  const errors = {};
  if (!form.name.trim()) errors.name = 'Name is required';
  if (!/^\S+@\S+\.\S+$/.test(form.email)) errors.email = 'Enter a valid email';
  if (!/^[6-9]\d{9}$/.test(form.phone)) errors.phone = 'Enter a valid 10-digit Indian mobile number';
  if (form.password.length < 8) errors.password = 'Password must be at least 8 characters';
  return errors;
}

// kind = 'user' -> customer registration,  kind = 'provider' -> provider registration
export default function RegisterForm({ kind }) {
  const { registerUser, registerProvider } = useAuth();
  const navigate = useNavigate();

  const [form, setForm] = useState({ name: '', email: '', phone: '', password: '' });
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    const errors = validate(form);
    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) return;

    setLoading(true);
    try {
      const register = kind === 'provider' ? registerProvider : registerUser;
      const user = await register({
        name: form.name.trim(),
        email: form.email.trim(),
        phone: form.phone,
        password: form.password,
      });
      navigate(HOME_BY_ROLE[user.role], { replace: true });
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} noValidate>
      <Alert>{error}</Alert>
      <Input label={kind === 'provider' ? 'Name / garage name' : 'Full name'} name="name" value={form.name} onChange={handleChange} error={fieldErrors.name} autoFocus />
      <Input label="Email" name="email" type="email" value={form.email} onChange={handleChange} error={fieldErrors.email} />
      <Input label="Mobile number" name="phone" value={form.phone} onChange={handleChange} error={fieldErrors.phone} maxLength={10} />
      <Input label="Password" name="password" type="password" value={form.password} onChange={handleChange} error={fieldErrors.password} hint="At least 8 characters" />
      <Button type="submit" loading={loading} className="btn-block">
        Create account
      </Button>
    </form>
  );
}
