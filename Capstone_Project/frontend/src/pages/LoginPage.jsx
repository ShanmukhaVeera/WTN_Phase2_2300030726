import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { LogIn } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../utils/format';

const DEMO_ACCOUNTS = [
  { label: 'Customer (Arjun)', email: 'arjun.customer@estatehub.com', pass: 'Customer@123' },
  { label: 'Agent (Ravi - VJA)', email: 'ravi.agent@estatehub.com', pass: 'Agent@123' },
  { label: 'Agent (Priya - HYD)', email: 'priya.agent@estatehub.com', pass: 'Agent@123' },
  { label: 'Admin', email: 'admin@estatehub.com', pass: 'Admin@123' },
];

export default function LoginPage() {
  const { login } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const res = await login({ email: email.trim(), password });
      showToast(`Welcome back, ${res.user.fullName}!`, 'success');
      const fallback = res.user.role === 'ADMIN' ? '/admin' : '/dashboard';
      navigate(location.state?.from || fallback, { replace: true });
    } catch (err) {
      showToast(extractErrorMessage(err, 'Invalid email or password'), 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="card auth-card">
        <div className="mb-3" style={{ textAlign: 'center' }}>
          <h1 style={{ fontSize: '1.85rem', marginBottom: '0.35rem' }}>Welcome Back</h1>
          <p className="text-secondary text-sm">Sign in with JWT authentication via AuthService</p>
        </div>

        <form onSubmit={handleSubmit} className="stack">
          <div className="form-group">
            <label className="form-label">Email Address</label>
            <input
              className="input"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="arjun.customer@estatehub.com"
              required
            />
          </div>
          <div className="form-group">
            <label className="form-label">Password</label>
            <input
              className="input"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter password"
              required
            />
          </div>
          <button type="submit" className="btn btn-primary btn-lg mt-1" disabled={submitting}>
            <LogIn size={17} /> {submitting ? 'Signing In...' : 'Sign In'}
          </button>
        </form>

        <div style={{ marginTop: '1.5rem', paddingTop: '1.15rem', borderTop: '1px solid var(--border)' }}>
          <p className="text-sm text-muted" style={{ fontWeight: 600 }}>Quick Demo Accounts (click to fill):</p>
          <div className="demo-grid">
            {DEMO_ACCOUNTS.map((acc) => (
              <button
                key={acc.email}
                type="button"
                className="btn btn-outline btn-sm"
                onClick={() => {
                  setEmail(acc.email);
                  setPassword(acc.pass);
                }}
              >
                {acc.label}
              </button>
            ))}
          </div>
        </div>

        <p className="text-sm text-secondary mt-3" style={{ textAlign: 'center' }}>
          New to EstateHub?{' '}
          <Link to="/register" style={{ color: 'var(--primary)', fontWeight: 700 }}>
            Create an account
          </Link>
        </p>
      </div>
    </div>
  );
}
