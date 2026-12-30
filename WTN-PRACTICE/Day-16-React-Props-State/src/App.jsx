import { useState } from 'react';
import StudentCard from './components/StudentCard.jsx';

const STUDENTS = [
  { id: 101, name: 'Aarav Sharma', department: 'CSE', marks: 91 },
  { id: 102, name: 'Priya Nair', department: 'ECE', marks: 88 },
  { id: 103, name: 'Rohan Verma', department: 'IT', marks: 76 },
  { id: 104, name: 'Sneha Reddy', department: 'CSE', marks: 95 }
];

export default function App() {
  const [count, setCount] = useState(0);
  const [scores, setScores] = useState({ java: 85, react: 90, sql: 82 });
  const [query, setQuery] = useState('');

  const total = Number(scores.java) + Number(scores.react) + Number(scores.sql);
  const avg = (total / 3).toFixed(2);
  const passed = total / 3 >= 40;
  const filtered = STUDENTS.filter(s => s.name.toLowerCase().includes(query.toLowerCase()) || s.department.toLowerCase().includes(query.toLowerCase()));

  return (
    <>
      <header className="app-hdr"><h1>Day 16: React Props & State</h1></header>
      <main className="container">
        <div className="grid">
          <div className="card">
            <h3>Counter (useState)</h3>
            <p style={{ fontSize: '2rem', margin: '8px 0' }}>{count}</p>
            <button className="btn" onClick={() => setCount(c => c + 1)}>+1</button>{' '}
            <button className="btn secondary" onClick={() => setCount(c => c - 1)}>-1</button>{' '}
            <button className="btn danger" onClick={() => setCount(0)}>Reset</button>
          </div>
          <div className="card">
            <h3>Marks Calculator</h3>
            <label>Java<input type="number" value={scores.java} onChange={e => setScores({ ...scores, java: e.target.value })} /></label>
            <label>React<input type="number" value={scores.react} onChange={e => setScores({ ...scores, react: e.target.value })} /></label>
            <label>SQL<input type="number" value={scores.sql} onChange={e => setScores({ ...scores, sql: e.target.value })} /></label>
            <p>Total: <strong>{total}</strong> | Avg: <strong>{avg}</strong>{' '}
              <span className={`badge ${passed ? 'pass' : 'fail'}`}>{passed ? 'PASS' : 'FAIL'}</span>
            </p>
          </div>
        </div>
        <div className="card">
          <h3>Student Search (State)</h3>
          <input placeholder="Search by name or department..." value={query} onChange={e => setQuery(e.target.value)} />
          <div className="grid">{filtered.map(s => <StudentCard key={s.id} {...s} />)}</div>
        </div>
      </main>
    </>
  );
}
