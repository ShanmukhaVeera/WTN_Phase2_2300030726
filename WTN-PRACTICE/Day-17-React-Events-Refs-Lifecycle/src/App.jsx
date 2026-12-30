import { useState, useRef, useEffect } from 'react';
import ClassLifecycleDemo from './components/ClassLifecycleDemo.jsx';

export default function App() {
  const [name, setName] = useState('');
  const [submitted, setSubmitted] = useState('—');
  const [logs, setLogs] = useState(['[useEffect] Component mounted']);
  const [ticks, setTicks] = useState(0);
  const inputRef = useRef(null);
  const boxRef = useRef(null);

  useEffect(() => {
    setLogs(prev => [...prev.slice(-4), `[useEffect] ticks updated -> ${ticks}`]);
  }, [ticks]);

  const handleSubmit = (e) => {
    e.preventDefault();
    setSubmitted(inputRef.current.value || name);
    boxRef.current.style.borderLeft = '4px solid #16a34a';
  };

  return (
    <>
      <header className="app-hdr"><h1>Day 17: Events, Refs & Lifecycle</h1></header>
      <main className="container">
        <div className="card" ref={boxRef}>
          <h3>onChange / onClick / onSubmit + useRef</h3>
          <form onSubmit={handleSubmit}>
            <input ref={inputRef} value={name} onChange={e => setName(e.target.value)} placeholder="Enter student note..." />
            <button type="button" className="btn secondary" onClick={() => inputRef.current.focus()}>Focus Input</button>{' '}
            <button type="submit" className="btn">Submit Note</button>
          </form>
          <p>Submitted Value: <strong>{submitted}</strong></p>
        </div>
        <div className="card">
          <h3>Class Lifecycle vs useEffect</h3>
          <ClassLifecycleDemo value={ticks} />
          <button className="btn" onClick={() => setTicks(t => t + 1)}>Trigger Update</button>
          <ul>{logs.map((l, i) => <li key={i}><code>{l}</code></li>)}</ul>
        </div>
      </main>
    </>
  );
}
