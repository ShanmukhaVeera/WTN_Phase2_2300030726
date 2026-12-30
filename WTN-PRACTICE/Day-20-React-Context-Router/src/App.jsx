import { BrowserRouter, Routes, Route, Link, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext.jsx';

function ProtectedRoute({ children }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/" replace />;
}

function Layout() {
  const { user, login, logout } = useAuth();
  return (
    <>
      <header className="app-hdr">
        <h1>Day 20: Context API & Router</h1>
        <nav>
          <Link to="/">Home</Link>
          <Link to="/students">Student</Link>
          <Link to="/courses">Courses</Link>
          <Link to="/about">About</Link>
          {user ? <button className="btn danger" style={{ marginLeft: 12 }} onClick={logout}>Logout</button>
                : <button className="btn" style={{ marginLeft: 12 }} onClick={() => login('aarav')}>Login</button>}
        </nav>
      </header>
      <main className="container">
        <Routes>
          <Route path="/" element={<div className="card"><h2>Home</h2><p>Status: {user ? `Logged in as ${user.username}` : 'Guest'}</p></div>} />
          <Route path="/students" element={<ProtectedRoute><div className="card"><h2>Protected Student Dashboard</h2><p>Aarav Sharma • Priya Nair • Sneha Reddy</p></div></ProtectedRoute>} />
          <Route path="/courses" element={<div className="card"><h2>Courses</h2><p>Spring Cloud • React • Angular • Kafka</p></div>} />
          <Route path="/about" element={<div className="card"><h2>About</h2><p>Wipro TalentNext Full-Stack React Router + Context API Lab.</p></div>} />
        </Routes>
      </main>
    </>
  );
}

export default function App() {
  return <AuthProvider><BrowserRouter><Layout /></BrowserRouter></AuthProvider>;
}
