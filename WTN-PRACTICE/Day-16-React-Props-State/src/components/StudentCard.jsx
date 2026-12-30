export default function StudentCard({ id, name, department, marks }) {
  return (
    <div className="card">
      <h3>{name}</h3>
      <p>ID: {id} • Dept: {department}</p>
      <p>Marks: <strong>{marks}</strong></p>
    </div>
  );
}
