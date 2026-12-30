export default function Welcome({ student }) {
  return (
    <div className="card">
      <h2>Welcome to Student Management Portal</h2>
      <p><strong>Student ID:</strong> {student.id}</p>
      <p><strong>Name:</strong> {student.name}</p>
      <p><strong>Department:</strong> {student.department}</p>
      <p><strong>Email:</strong> {student.email}</p>
      <span className="badge pass">Vite + React Ready</span>
    </div>
  );
}
