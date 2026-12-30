import { BrowserRouter, Routes, Route, Link, Outlet, useParams } from 'react-router-dom';

const STUDENTS = [
  { id: '101', name: 'Aarav Sharma', dept: 'CSE', marks: 91 },
  { id: '102', name: 'Priya Nair', dept: 'ECE', marks: 88 }
];

function StudentsLayout() {
  return (
    <div className="card">
      <h2>Students (Nested Routing)</h2>
      <div style={{ marginBottom: 12 }}>
        {STUDENTS.map(s => <Link key={s.id} style={{ marginRight: 12 }} to={`/students/${s.id}`}>{s.name}</Link>)}
      </div>
      <Outlet />
    </div>
  );
}

function StudentDetail() {
  const { id } = useParams();
  const s = STUDENTS.find(x => x.id === id);
  return s ? <p>Dynamic Route <code>/students/{id}</code>: <strong>{s.name}</strong> ({s.dept}) – Marks: {s.marks}</p>
           : <p>Student not found</p>;
}

export default function App() {
  return (
    <BrowserRouter>
      <header className="app-hdr"><h1>Day 21: Nested & Dynamic Routing</h1><nav><Link to="/students">Students</Link></nav></header>
      <main className="container">
        <Routes>
          <Route path="/students" element={<StudentsLayout />}>
            <Route index element={<p>Select a student above.</p>} />
            <Route path=":id" element={<StudentDetail />} />
          </Route>
          <Route path="*" element={<StudentsLayout />} />
        </Routes>
      </main>
    </BrowserRouter>
  );
}
