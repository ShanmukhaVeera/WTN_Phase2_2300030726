// Exercises 4 & 6: Basic Node.js HTTP server returning Student JSON
const http = require('http');

const students = [
  { studentID: 101, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@wtn.edu', marks: 91 },
  { studentID: 102, studentName: 'Priya Nair', department: 'ECE', email: 'priya@wtn.edu', marks: 88 },
  { studentID: 103, studentName: 'Sneha Reddy', department: 'CSE', email: 'sneha@wtn.edu', marks: 95 }
];

const server = http.createServer((req, res) => {
  res.setHeader('Access-Control-Allow-Origin', '*');
  if (req.url === '/students' && req.method === 'GET') {
    res.writeHead(200, { 'Content-Type': 'application/json' });
    res.end(JSON.stringify(students, null, 2));
  } else if (req.url.startsWith('/students/')) {
    const id = Number(req.url.split('/')[2]);
    const found = students.find(s => s.studentID === id);
    res.writeHead(found ? 200 : 404, { 'Content-Type': 'application/json' });
    res.end(JSON.stringify(found || { error: 'Student not found' }));
  } else {
    res.writeHead(200, { 'Content-Type': 'text/plain' });
    res.end('Node.js Student HTTP Server is running! Try GET /students');
  }
});

if (require.main === module) {
  const PORT = process.env.PORT || 3001;
  server.listen(PORT, () => console.log(`Node HTTP server listening at http://localhost:${PORT}`));
}
module.exports = server;
