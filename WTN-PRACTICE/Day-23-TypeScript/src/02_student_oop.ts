// Exercises 3, 4, 5 & 6: Interface, Class, Inheritance, Student Array Display
interface Evaluable {
  getGrade(): string;
}

class Person {
  public name: string;
  public email: string;
  constructor(name: string, email: string) {
    this.name = name;
    this.email = email;
  }
  getSummary(): string {
    return `${this.name} <${this.email}>`;
  }
}

class Student extends Person implements Evaluable {
  public studentID: number;
  public department: string;
  public marks: number;

  constructor(studentID: number, name: string, email: string, department: string, marks: number) {
    super(name, email);
    this.studentID = studentID;
    this.department = department;
    this.marks = marks;
  }

  getGrade(): string {
    if (this.marks >= 90) return "A+";
    if (this.marks >= 80) return "A";
    if (this.marks >= 70) return "B";
    return this.marks >= 40 ? "PASS" : "FAIL";
  }

  display(): string {
    return `[#${this.studentID}] ${this.getSummary()} | Dept: ${this.department} | Marks: ${this.marks} (${this.getGrade()})`;
  }
}

const students: Student[] = [
  new Student(101, "Aarav Sharma", "aarav@wtn.edu", "CSE", 91),
  new Student(102, "Priya Nair", "priya@wtn.edu", "ECE", 88),
  new Student(103, "Rohan Verma", "rohan@wtn.edu", "IT", 76),
  new Student(104, "Sneha Reddy", "sneha@wtn.edu", "CSE", 95),
  new Student(105, "Vikram Patel", "vikram@wtn.edu", "MECH", 64)
];

console.log("\n=== Student Directory (Inheritance + Interface) ===");
for (const st of students) {
  console.log(st.display());
}
