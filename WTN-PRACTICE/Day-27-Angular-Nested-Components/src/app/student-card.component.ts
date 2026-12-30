import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-student-card',
  standalone: true,
  template: `
    <div class="card">
      <h3>{{ student.name }}</h3>
      <p>ID: {{ student.id }} • {{ student.department }} • Marks: {{ student.marks }}</p>
      <button (click)="selectStudent.emit(student)">Select Student</button>
    </div>
  `
})
export class StudentCardComponent {
  @Input({ required: true }) student!: { id: number; name: string; department: string; marks: number };
  @Output() selectStudent = new EventEmitter<any>();
}
