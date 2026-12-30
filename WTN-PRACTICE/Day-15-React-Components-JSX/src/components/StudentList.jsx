import StudentCard from './StudentCard.jsx';

export default function StudentList({ students, onSelect }) {
  return (
    <div className="grid">
      {students.map((s) => (
        <StudentCard key={s.id} student={s} onSelect={onSelect} />
      ))}
    </div>
  );
}
