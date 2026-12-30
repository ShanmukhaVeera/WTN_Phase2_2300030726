import { useState, useRef } from 'react';

export default function StudentRegistrationForm({ onAdd }) {
  const [form, setForm] = useState({ name: '', rollNo: '', email: '', department: 'CSE', gender: 'Male' });
  const [errors, setErrors] = useState({});
  const noteRef = useRef(null); // Uncontrolled input ref

  const validate = () => {
    const e = {};
    if (!form.name.trim()) e.name = 'Student name is required';
    if (!/^WTN-\d{3,}$/.test(form.rollNo)) e.rollNo = 'Roll number must match WTN-101 format';
    if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(form.email)) e.email = 'Valid email is required';
    setErrors(e);
    return Object.keys(e).length === 0;
  };

  const handleSubmit = (ev) => {
    ev.preventDefault();
    if (!validate()) return;
    onAdd({ ...form, remark: noteRef.current?.value || 'N/A' });
    setForm({ name: '', rollNo: '', email: '', department: 'CSE', gender: 'Male' });
    if (noteRef.current) noteRef.current.value = '';
  };

  return (
    <form className="card" onSubmit={handleSubmit}>
      <h3>Student Registration Form (Controlled + Uncontrolled)</h3>
      <label>Student Name<input value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} /></label>
      {errors.name && <p style={{ color: '#dc2626' }}>{errors.name}</p>}
      <label>Roll Number<input placeholder="WTN-101" value={form.rollNo} onChange={e => setForm({ ...form, rollNo: e.target.value })} /></label>
      {errors.rollNo && <p style={{ color: '#dc2626' }}>{errors.rollNo}</p>}
      <label>Email<input value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} /></label>
      {errors.email && <p style={{ color: '#dc2626' }}>{errors.email}</p>}
      <label>Department
        <select value={form.department} onChange={e => setForm({ ...form, department: e.target.value })}>
          <option>CSE</option><option>ECE</option><option>IT</option><option>MECH</option>
        </select>
      </label>
      <label>Gender
        <select value={form.gender} onChange={e => setForm({ ...form, gender: e.target.value })}>
          <option>Male</option><option>Female</option><option>Other</option>
        </select>
      </label>
      <label>Uncontrolled Remark (useRef)<input ref={noteRef} placeholder="Optional note..." /></label>
      <button className="btn" type="submit">Register Student</button>
    </form>
  );
}
