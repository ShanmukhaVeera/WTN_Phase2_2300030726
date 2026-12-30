import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <header><h1>Day 26: Directives & Pipes</h1></header>
    <main class="container">
      <div class="card">
        <label>Filter Department:
          <select [(ngModel)]="deptFilter">
            <option value="ALL">All Departments</option>
            <option value="CSE">CSE</option>
            <option value="ECE">ECE</option>
            <option value="IT">IT</option>
          </select>
        </label>
        @if (filteredStudents.length > 0) {
          <table>
            <thead><tr><th>Name (uppercase)</th><th>Dept</th><th>Marks (number)</th><th>Fee (currency)</th><th>Joined (date)</th><th>Result</th></tr></thead>
            <tbody>
              @for (s of filteredStudents; track s.id) {
                <tr [ngClass]="{'pass-row': s.marks >= 40, 'fail-row': s.marks < 40}">
                  <td>{{ s.name | uppercase }}</td>
                  <td>{{ s.department | lowercase }}</td>
                  <td [ngStyle]="{'font-weight': 'bold', 'color': s.marks >= 85 ? '#16a34a' : '#334155'}">{{ s.marks | number:'1.1-2' }}</td>
                  <td>{{ s.fee | currency:'INR' }}</td>
                  <td>{{ s.joined | date:'mediumDate' }}</td>
                  <td>
                    @switch (true) {
                      @case (s.marks >= 90) { <span>Distinction</span> }
                      @case (s.marks >= 40) { <span>Pass</span> }
                      @default { <span>Fail</span> }
                    }
                  </td>
                </tr>
              }
            </tbody>
          </table>
        } @else {
          <p>No students found for selected department.</p>
        }
      </div>
      <!-- Legacy structural directive reference (*ngIf, *ngFor, *ngSwitch) also supported via CommonModule -->
      <div class="card" *ngIf="showLegacy">
        <h4>Legacy Structural Directives (*ngFor / *ngSwitch)</h4>
        <span *ngFor="let s of students">{{ s.name }} • </span>
      </div>
    </main>
  `
})
export class AppComponent {
  deptFilter = 'ALL';
  showLegacy = true;
  students = [
    { id: 101, name: 'Aarav Sharma', department: 'CSE', marks: 91.5, fee: 45000, joined: new Date('2025-07-01') },
    { id: 102, name: 'Priya Nair', department: 'ECE', marks: 88.0, fee: 42000, joined: new Date('2025-07-05') },
    { id: 103, name: 'Rohan Verma', department: 'IT', marks: 76.25, fee: 40000, joined: new Date('2025-07-10') }
  ];
  get filteredStudents() {
    return this.deptFilter === 'ALL' ? this.students : this.students.filter(s => s.department === this.deptFilter);
  }
}
