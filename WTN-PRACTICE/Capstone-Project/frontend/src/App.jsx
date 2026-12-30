import { useState } from 'react';

export default function App() {
  const [token, setToken] = useState(() => sessionStorage.getItem('wtn_jwt') || '');
  const [user, setUser] = useState(null);
  const [tab, setTab] = useState('dashboard');

  const handleLogin = (role) => {
    const demoJwt = 'eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhYXJhdiIsInJvbGUiOiI' + role + 'In0.signature';
    sessionStorage.setItem('wtn_jwt', demoJwt);
    setToken(demoJwt);
    setUser({ name: 'Aarav Sharma', role });
  };

  if (!token) {
    return (
      <div style={{ maxWidth: 420, margin: '80px auto', padding: 24, border: '1px solid #e2e8f0', borderRadius: 12 }}>
        <h2>Capstone Student Portal – Login</h2>
        <p>Authenticate with JWT (Role-Based Access Control):</p>
        <button onClick={() => handleLogin('ADMIN')}>Login as ADMIN</button>{' '}
        <button onClick={() => handleLogin('FACULTY')}>Login as FACULTY</button>{' '}
        <button onClick={() => handleLogin('STUDENT')}>Login as STUDENT</button>
      </div>
    );
  }

  return (
    <div>
      <header style={{ background: '#0f172a', color: '#fff', padding: '14px 24px', display: 'flex', justifyContent: 'space-between' }}>
        <strong>WTN Capstone • Full-Stack Microservices</strong>
        <nav>
          {['dashboard', 'students', 'courses', 'marks'].map(t => (
            <button key={t} onClick={() => setTab(t)} style={{ marginRight: 8 }}>{t.toUpperCase()}</button>
          ))}
          <button onClick={() => { sessionStorage.removeItem('wtn_jwt'); setToken(''); }}>Logout</button>
        </nav>
      </header>
      <main style={{ maxWidth: 1040, margin: '24px auto', padding: 16 }}>
        <h3>Active View: {tab.toUpperCase()} | Role: {user?.role}</h3>
        <p>JWT attached in <code>Authorization: Bearer &lt;token&gt;</code> header for API Gateway calls.</p>
      </main>
    </div>
  );
}
