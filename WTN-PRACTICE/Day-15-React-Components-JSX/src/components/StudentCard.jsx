export default function StudentCard({ student, onSelect }) {
  return (
    <div className="card" style={{ cursor: 'pointer' }} onClick={() => onSelect(student)}>
      <h3>{student.name}</h3>
      <p>ID: #{student.id} • {student.department}</p>
      <p>Marks: <strong>{student.marks}</strong> / 100</p>
      <span className={`badge ${student.marks >= 40 ? 'pass' : 'fail'}`}>
        {student.marks >= 40 ? 'PASS' : 'FAIL'}
      </span>
    </div>
  );
}
