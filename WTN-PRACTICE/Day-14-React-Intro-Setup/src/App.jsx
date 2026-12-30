import Welcome from './components/Welcome.jsx';

export default function App() {
  const student = {
    id: 101,
    name: 'Aarav Sharma',
    department: 'Computer Science & Engineering',
    email: 'aarav.sharma@wtn.edu'
  };
  return (
    <>
      <header className="app-hdr"><h1>WTN – Day 14: React Setup & Welcome</h1></header>
      <main className="container">
        <Welcome student={student} />
        <div className="card">
          <h3>Project Structure Summary</h3>
          <ul>
            <li><code>package.json</code> – dependencies and npm scripts</li>
            <li><code>src/</code> – React components, styles, and entry files</li>
            <li><code>public/</code> – static assets served directly</li>
            <li><code>src/App.jsx</code> – root UI component</li>
            <li><code>src/main.jsx</code> – mounts React app to <code>#root</code></li>
          </ul>
        </div>
      </main>
    </>
  );
}
