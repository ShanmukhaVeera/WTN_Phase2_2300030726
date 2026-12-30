import { Component } from '@angular/core';
import { StudentComponent } from './student/student.component';
@Component({
  selector: 'app-root', standalone: true, imports: [StudentComponent],
  template: `<header><h1>Day 25: Angular Data Binding</h1></header><main class="container"><app-student></app-student></main>`
})
export class AppComponent {}
