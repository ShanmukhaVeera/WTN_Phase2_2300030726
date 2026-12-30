import { withLogger } from './components/withLogger.jsx';

const StudentList = ({ items }) => <ul>{items.map(s => <li key={s}>{s}</li>)}</ul>;
const CourseList = ({ items }) => <ul>{items.map(c => <li key={c}>{c}</li>)}</ul>;
const LoggedStudentList = withLogger(StudentList, 'StudentList');
const LoggedCourseList = withLogger(CourseList, 'CourseList');

function DataProvider({ items, render }) {
  return <div className="card">{render(items)}</div>;
}

export default function App() {
  return (
    <>
      <header className="app-hdr"><h1>Day 19: HOC & Render Props</h1></header>
      <main className="container">
        <div className="grid">
          <div className="card"><h3>LoggedStudentList</h3><LoggedStudentList items={['Aarav Sharma', 'Priya Nair', 'Sneha Reddy']} /></div>
          <div className="card"><h3>LoggedCourseList</h3><LoggedCourseList items={['Spring Boot', 'Microservices', 'React JS']} /></div>
        </div>
        <DataProvider items={['Java 21', 'Docker', 'Kafka']} render={(list) => (
          <><h3>Render Props Example</h3><p>Total Technologies: {list.length} — {list.join(', ')}</p></>
        )} />
        <div className="card">
          <h3>Comparison: Normal vs HOC vs Render Props</h3>
          <table>
            <thead><tr><th>Pattern</th><th>Reuse Mechanism</th><th>Pros</th><th>Cons</th></tr></thead>
            <tbody>
              <tr><td>Normal Component</td><td>Direct JSX composition</td><td>Simple & readable</td><td>Duplicated cross-cutting logic</td></tr>
              <tr><td>HOC (withLogger)</td><td>Function wrapping component</td><td>Clean logging/auth reuse</td><td>Wrapper hell / prop collision</td></tr>
              <tr><td>Render Props</td><td>Function prop returning JSX</td><td>Explicit data flow</td><td>Nested callback indentation</td></tr>
            </tbody>
          </table>
        </div>
      </main>
    </>
  );
}
