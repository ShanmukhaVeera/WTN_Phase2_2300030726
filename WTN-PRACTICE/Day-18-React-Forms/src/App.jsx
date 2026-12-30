import { useState } from 'react';
import StudentRegistrationForm from './components/StudentRegistrationForm.jsx';

export default function App() {
  const [records, setRecords] = useState([
    { name: 'Aarav Sharma', rollNo: 'WTN-101', email: 'aarav@wtn.edu', department: 'CSE', gender: 'Male', remark: 'Verified' }
  ]);
  return (
    <>
      <header className="app-hdr"><h1>Day 18: Form Handling & Validation</h1></header>
      <main className="container">
        <StudentRegistrationForm onAdd={rec => setRecords([...records, rec])} />
        <div className="card">
          <h3>Submitted Student Details</h3>
          <table>
            <thead><tr><th>Roll No</th><th>Name</th><th>Email</th><th>Dept</th><th>Gender</th><th>Remark</th></tr></thead>
            <tbody>{records.map((r, i) => <tr key={i}><td>{r.rollNo}</td><td>{r.name}</td><td>{r.email}</td><td>{r.department}</td><td>{r.gender}</td><td>{r.remark}</td></tr>)}</tbody>
          </table>
        </div>
      </main>
    </>
  );
}
