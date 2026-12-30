import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, FormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-root', standalone: true, imports: [ReactiveFormsModule, FormsModule],
  template: `
    <header><h1>Day 31: Angular Forms & Validation</h1></header>
    <main class="container">
      <form class="card" [formGroup]="form" (ngSubmit)="submit()">
        <h3>Reactive Student Registration Form</h3>
        <input formControlName="studentName" placeholder="Student Name (min 3 chars)" />
        @if (form.get('studentName')?.invalid && form.get('studentName')?.touched) {
          <small style="color:#dc2626">Name is required (min 3 characters).</small>
        }
        <input formControlName="email" placeholder="Email Address" />
        <input formControlName="rollNo" placeholder="WTN-101" />
        <input type="number" formControlName="marks" placeholder="Marks (0-100)" />
        <button [disabled]="form.invalid" type="submit">Submit to REST API</button>
      </form>
    </main>
  `
})
export class AppComponent {
  private fb = inject(FormBuilder);
  private http = inject(HttpClient);
  form = this.fb.group({
    studentName: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    rollNo: ['', [Validators.required, Validators.pattern(/^WTN-\d{3,}$/)]],
    marks: [85, [Validators.required, Validators.min(0), Validators.max(100)]]
  });
  submit() {
    if (this.form.valid) this.http.post('http://localhost:8080/students', this.form.value).subscribe();
  }
}
