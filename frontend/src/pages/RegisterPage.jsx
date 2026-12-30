import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { UserPlus } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../utils/format';

export default function RegisterPage() {
  const { register } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [submitting, setSubmitting] = useState(false);
  const [errors, setErrors] = useState({});
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    phone: '',
    role: 'CUSTOMER',
    city: 'Vijayawada',
    agencyName: '',
  });

  const update = (key, value) => {
    setForm((prev) => ({ ...prev, [key]: value }));
    if (errors[key]) setErrors((prev) => ({ ...prev, [key]: undefined }));
  };

  const validate = () => {
    const next = {};
    if (form.fullName.trim().length < 2) next.fullName = 'Full name must be at least 2 characters';
    if (!/^\S+@\S+\.\S+$/.test(form.email.trim())) next.email = 'Please enter a valid email address';
    if (form.password.length < 6) next.password = 'Password must be at least 6 characters';
    setErrors(next);
    return Object.keys(next).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;
    setSubmitting(true);
    try {
      const res = await register({
        ...form,
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        agencyName: form.role === 'AGENT' ? form.agencyName.trim() : null,
      });
      showToast(`Account created as ${res.user.role}! Welcome event sent via Kafka.`, 'success');
      navigate('/dashboard', { replace: true });
    } catch (err) {
      showToast(extractErrorMessage(err, 'Registration failed'), 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="card auth-card" style={{ maxWidth: 540 }}>
        <div className="mb-3" style={{ textAlign: 'center' }}>
          <h1 style={{ fontSize: '1.85rem', marginBottom: '0.35rem' }}>Create Your Account</h1>
          <p className="text-secondary text-sm">Join as a home seeker (Customer) or Property Owner / Agent</p>
        </div>

        <div className="demo-grid mb-2" style={{ marginTop: 0 }}>
          <button
            type="button"
            className={`btn ${form.role === 'CUSTOMER' ? 'btn-primary' : 'btn-outline'}`}
            onClick={() => update('role', 'CUSTOMER')}
          >
            I am a Customer
          </button>
          <button
            type="button"
            className={`btn ${form.role === 'AGENT' ? 'btn-primary' : 'btn-outline'}`}
            onClick={() => update('role', 'AGENT')}
          >
            I am an Agent / Owner
          </button>
        </div>

        <form onSubmit={handleSubmit} className="stack">
          <div className="form-grid">
            <div className="form-group full">
              <label className="form-label">Full Name *</label>
              <input className="input" value={form.fullName} onChange={(e) => update('fullName', e.target.value)} placeholder="Your full name" />
              {errors.fullName && <span className="field-error">{errors.fullName}</span>}
            </div>
            <div className="form-group full">
              <label className="form-label">Email Address *</label>
              <input className="input" type="email" value={form.email} onChange={(e) => update('email', e.target.value)} placeholder="you@example.com" />
              {errors.email && <span className="field-error">{errors.email}</span>}
            </div>
            <div className="form-group">
              <label className="form-label">Password *</label>
              <input className="input" type="password" value={form.password} onChange={(e) => update('password', e.target.value)} placeholder="Min 6 characters" />
              {errors.password && <span className="field-error">{errors.password}</span>}
            </div>
            <div className="form-group">
              <label className="form-label">Phone</label>
              <input className="input" value={form.phone} onChange={(e) => update('phone', e.target.value)} placeholder="+91-9848012345" />
            </div>
            <div className="form-group">
              <label className="form-label">City</label>
              <input className="input" value={form.city} onChange={(e) => update('city', e.target.value)} placeholder="Vijayawada" />
            </div>
            {form.role === 'AGENT' && (
              <div className="form-group">
                <label className="form-label">Agency / Firm Name</label>
                <input className="input" value={form.agencyName} onChange={(e) => update('agencyName', e.target.value)} placeholder="e.g., Krishna Valley Realty" />
              </div>
            )}
          </div>
          <button type="submit" className="btn btn-primary btn-lg mt-1" disabled={submitting}>
            <UserPlus size={17} /> {submitting ? 'Creating Account...' : `Register as ${form.role}`}
          </button>
        </form>

        <p className="text-sm text-secondary mt-3" style={{ textAlign: 'center' }}>
          Already have an account?{' '}
          <Link to="/login" style={{ color: 'var(--primary)', fontWeight: 700 }}>
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
