import { Component } from '@angular/core';
import { StudentCardComponent } from './student-card.component';

@Component({
  selector: 'app-root', standalone: true, imports: [StudentCardComponent],
  template: `
    <header><h1>Day 27: Parent ↔ Child Communication</h1></header>
    <main class="container">
      <div class="card"><strong>Selected in Parent (@Output EventEmitter):</strong> {{ selected?.name || 'None' }}</div>
      @for (s of students; track s.id) {
        <app-student-card [student]="s" (selectStudent)="onSelect($event)"></app-student-card>
      }
    </main>
  `
})
export class AppComponent {
  students = [
    { id: 101, name: 'Aarav Sharma', department: 'CSE', marks: 91 },
    { id: 102, name: 'Priya Nair', department: 'ECE', marks: 88 },
    { id: 103, name: 'Sneha Reddy', department: 'CSE', marks: 95 }
  ];
  selected: any = this.students[0];
  onSelect(s: any) { this.selected = s; }
}
