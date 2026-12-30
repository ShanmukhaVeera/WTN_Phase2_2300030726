import { Component, inject } from '@angular/core';
import { StudentService } from './student.service';

@Component({
  selector: 'app-root', standalone: true,
  template: `
    <header><h1>Day 29: Services & Dependency Injection</h1></header>
    <main class="container">
      <div class="card">
        <h3>Students from Injected StudentService</h3>
        @for (s of svc.getStudents(); track s.id) {
          <p>#{{ s.id }} {{ s.name }} – {{ s.department }} ({{ s.marks }})</p>
        }
      </div>
    </main>
  `
})
export class AppComponent { svc = inject(StudentService); }
