import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { Bell, Building2, LayoutDashboard, LogOut, Menu, ShieldCheck, X } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, isAuthenticated, isAdmin, unreadCount, logout } = useAuth();
  const [menuOpen, setMenuOpen] = useState(false);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    setMenuOpen(false);
    navigate('/');
  };

  const initials = user?.fullName
    ? user.fullName
        .split(' ')
        .map((n) => n[0])
        .slice(0, 2)
        .join('')
        .toUpperCase()
    : 'U';

  return (
    <header className="navbar">
      <div className="container navbar-inner">
        <Link to="/" className="brand" onClick={() => setMenuOpen(false)}>
          <span className="brand-mark">
            <Building2 size={20} />
          </span>
          <span>EstateHub</span>
        </Link>

        <nav className={`nav-links ${menuOpen ? 'open' : ''}`}>
          <NavLink to="/" end className="nav-link" onClick={() => setMenuOpen(false)}>
            Home
          </NavLink>
          <NavLink to="/properties" className="nav-link" onClick={() => setMenuOpen(false)}>
            Explore Properties
          </NavLink>
          <NavLink to="/architecture" className="nav-link" onClick={() => setMenuOpen(false)}>
            Architecture
          </NavLink>
          {isAuthenticated && (
            <NavLink to="/dashboard" className="nav-link" onClick={() => setMenuOpen(false)}>
              <span className="row" style={{ gap: '0.35rem' }}>
                <LayoutDashboard size={15} /> Dashboard
              </span>
            </NavLink>
          )}
          {isAdmin && (
            <NavLink to="/admin" className="nav-link" onClick={() => setMenuOpen(false)}>
              <span className="row" style={{ gap: '0.35rem' }}>
                <ShieldCheck size={15} /> Admin
              </span>
            </NavLink>
          )}
        </nav>

        <div className="nav-actions">
          {isAuthenticated ? (
            <>
              <Link to="/notifications" className="icon-btn" title="Notifications" aria-label="Notifications">
                <Bell size={18} />
                {unreadCount > 0 && <span className="notif-badge">{unreadCount > 99 ? '99+' : unreadCount}</span>}
              </Link>
              <Link to="/dashboard" className="user-pill" title={`${user.fullName} (${user.role})`}>
                <span className="user-avatar">{initials}</span>
                <span>{user.fullName.split(' ')[0]}</span>
                <span className="badge badge-primary" style={{ fontSize: '0.66rem', padding: '0.12rem 0.45rem' }}>
                  {user.role}
                </span>
              </Link>
              <button type="button" className="icon-btn" onClick={handleLogout} title="Sign out" aria-label="Sign out">
                <LogOut size={17} />
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn btn-outline btn-sm">
                Sign In
              </Link>
              <Link to="/register" className="btn btn-primary btn-sm">
                Register
              </Link>
            </>
          )}
          <button
            type="button"
            className="icon-btn mobile-toggle"
            onClick={() => setMenuOpen((o) => !o)}
            aria-label="Toggle menu"
          >
            {menuOpen ? <X size={19} /> : <Menu size={19} />}
          </button>
        </div>
      </div>
    </header>
  );
}
