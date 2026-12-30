import { Injectable } from '@angular/core';

export interface Student { id: number; name: string; department: string; marks: number; }

@Injectable({ providedIn: 'root' })
export class StudentService {
  private students: Student[] = [
    { id: 101, name: 'Aarav Sharma', department: 'CSE', marks: 91 },
    { id: 102, name: 'Priya Nair', department: 'ECE', marks: 88 },
    { id: 103, name: 'Rohan Verma', department: 'IT', marks: 76 }
  ];
  getStudents(): Student[] { return [...this.students]; }
  getStudentById(id: number): Student | undefined { return this.students.find(s => s.id === id); }
  addStudent(s: Student): void { this.students.push(s); }
  updateStudent(id: number, patch: Partial<Student>): void {
    const idx = this.students.findIndex(s => s.id === id);
    if (idx >= 0) this.students[idx] = { ...this.students[idx], ...patch };
  }
  deleteStudent(id: number): void { this.students = this.students.filter(s => s.id !== id); }
}
