import { useEffect, useState } from 'react';
import { fetchStudents, createStudent, updateStudent, deleteStudent } from './services/api.js';

const MOCK = [
  { studentID: 101, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@wtn.edu', marks: 91 },
  { studentID: 102, studentName: 'Priya Nair', department: 'ECE', email: 'priya@wtn.edu', marks: 88 },
  { studentID: 103, studentName: 'Sneha Reddy', department: 'CSE', email: 'sneha@wtn.edu', marks: 95 }
];

export default function App() {
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [form, setForm] = useState({ studentName: '', department: 'CSE', email: '', marks: 0 });
  const [editingId, setEditingId] = useState(null);

  useEffect(() => {
    fetchStudents()
      .then(res => { setStudents(res.data); setLoading(false); })
      .catch(() => { setError('Backend API offline – showing demo records.'); setStudents(MOCK); setLoading(false); });
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      if (editingId) {
        const res = await updateStudent(editingId, form);
        setStudents(students.map(s => s.studentID === editingId ? res.data : s));
        setEditingId(null);
      } else {
        const res = await createStudent(form);
        setStudents([...students, res.data]);
      }
      setForm({ studentName: '', department: 'CSE', email: '', marks: 0 });
    } catch {
      const id = editingId || Math.max(100, ...students.map(s => s.studentID)) + 1;
      const item = { ...form, studentID: id, marks: Number(form.marks) };
      setStudents(editingId ? students.map(s => s.studentID === editingId ? item : s) : [...students, item]);
      setEditingId(null);
      setForm({ studentName: '', department: 'CSE', email: '', marks: 0 });
    }
  };

  const handleDelete = async (id) => {
    try { await deleteStudent(id); } catch {}
    setStudents(students.filter(s => s.studentID !== id));
  };

  const list = students.filter(s => s.studentName.toLowerCase().includes(search.toLowerCase()) || s.department.toLowerCase().includes(search.toLowerCase()));

  return (
    <>
      <header className="app-hdr"><h1>Day 22: React + Spring Boot Integration</h1></header>
      <main className="container">
        {loading && <div className="card">Loading students...</div>}
        {error && <div className="card" style={{ borderLeft: '4px solid #d97706' }}>{error}</div>}
        <form className="card" onSubmit={handleSave}>
          <h3>{editingId ? 'Update Student' : 'Register Student'}</h3>
          <div className="grid">
            <input placeholder="Name" value={form.studentName} onChange={e => setForm({ ...form, studentName: e.target.value })} required />
            <input placeholder="Department" value={form.department} onChange={e => setForm({ ...form, department: e.target.value })} required />
            <input placeholder="Email" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} required />
            <input type="number" placeholder="Marks" value={form.marks} onChange={e => setForm({ ...form, marks: e.target.value })} required />
          </div>
          <button className="btn" type="submit">{editingId ? 'Update' : 'Add Student'}</button>
        </form>
        <div className="card">
          <input placeholder="Search students..." value={search} onChange={e => setSearch(e.target.value)} />
          <table>
            <thead><tr><th>ID</th><th>Name</th><th>Dept</th><th>Email</th><th>Marks</th><th>Actions</th></tr></thead>
            <tbody>{list.map(s => (
              <tr key={s.studentID}>
                <td>{s.studentID}</td><td>{s.studentName}</td><td>{s.department}</td><td>{s.email}</td><td>{s.marks}</td>
                <td>
                  <button className="btn secondary" onClick={() => { setEditingId(s.studentID); setForm(s); }}>Edit</button>{' '}
                  <button className="btn danger" onClick={() => handleDelete(s.studentID)}>Delete</button>
                </td>
              </tr>
            ))}</tbody>
          </table>
        </div>
      </main>
    </>
  );
}
