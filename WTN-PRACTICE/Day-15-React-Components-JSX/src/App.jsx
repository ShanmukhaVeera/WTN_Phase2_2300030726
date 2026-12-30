import { useState } from 'react';
import Header from './components/Header.jsx';
import Footer from './components/Footer.jsx';
import StudentList from './components/StudentList.jsx';
import StudentDetails from './components/StudentDetails.jsx';

const STUDENTS = [
  { id: 101, name: 'Aarav Sharma', department: 'CSE', email: 'aarav@wtn.edu', marks: 91 },
  { id: 102, name: 'Priya Nair', department: 'ECE', email: 'priya@wtn.edu', marks: 88 },
  { id: 103, name: 'Rohan Verma', department: 'IT', email: 'rohan@wtn.edu', marks: 76 },
  { id: 104, name: 'Sneha Reddy', department: 'CSE', email: 'sneha@wtn.edu', marks: 95 },
  { id: 105, name: 'Vikram Patel', department: 'MECH', email: 'vikram@wtn.edu', marks: 64 }
];

export default function App() {
  const [selected, setSelected] = useState(STUDENTS[0]);
  return (
    <>
      <Header />
      <main className="container">
        <h2>Student Records (5 Records via Component Composition)</h2>
        <StudentList students={STUDENTS} onSelect={setSelected} />
        <StudentDetails student={selected} />
      </main>
      <Footer />
    </>
  );
}
