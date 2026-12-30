import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-student',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="card">
      <h2>Student Profile – Data Binding</h2>
      <p><strong>Interpolation:</strong> {{ studentName }} ({{ department }})</p>
      <p><strong>Property Binding:</strong> <button [disabled]="isLocked">Edit Profile</button></p>
      <p><strong>Event Binding:</strong> <button (click)="incrementMarks()">Add Bonus Mark (+1)</button> — Marks: {{ marks }}</p>
      <label><strong>Two-Way Binding (ngModel):</strong>
        <input [(ngModel)]="studentName" />
      </label>
      <p>Live Preview: <em>{{ studentName }} — {{ email }} — {{ marks }}/100</em></p>
    </div>
  `
})
export class StudentComponent {
  studentName = 'Aarav Sharma';
  department = 'CSE';
  email = 'aarav.sharma@wtn.edu';
  marks = 91;
  isLocked = false;
  incrementMarks() { if (this.marks < 100) this.marks++; }
}
