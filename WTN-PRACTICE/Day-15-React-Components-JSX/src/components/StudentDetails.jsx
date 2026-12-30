export default function StudentDetails({ student }) {
  if (!student) return <div className="card">Select a student card to inspect details.</div>;
  return (
    <div className="card">
      <h3>Selected Student Details</h3>
      <p><strong>Name:</strong> {student.name} (ID {student.id})</p>
      <p><strong>Department:</strong> {student.department}</p>
      <p><strong>Email:</strong> {student.email}</p>
      <p><strong>Marks:</strong> {student.marks}</p>
    </div>
  );
}
