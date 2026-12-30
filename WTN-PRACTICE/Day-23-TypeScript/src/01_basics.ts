// Exercise 2: Variables, data types, arrays, functions, loops, conditions
const courseTitle: string = "Wipro TalentNext Full Stack";
const batchYear: number = 2026;
const isActive: boolean = true;
const scores: number[] = [89, 92, 76, 95, 64];

function calculateGrade(marks: number): string {
  if (marks >= 90) return "A+";
  if (marks >= 80) return "A";
  if (marks >= 70) return "B";
  if (marks >= 40) return "C";
  return "F";
}

console.log(`Course: ${courseTitle} (${batchYear}) | Active: ${isActive}`);
let total: number = 0;
for (const s of scores) {
  total += s;
  console.log(`Score: ${s} -> Grade: ${calculateGrade(s)}`);
}
console.log(`Average Score: ${(total / scores.length).toFixed(2)}`);
