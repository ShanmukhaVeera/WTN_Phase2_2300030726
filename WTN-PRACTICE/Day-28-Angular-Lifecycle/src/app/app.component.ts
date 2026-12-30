import { Component } from '@angular/core';
import { LifecycleChildComponent } from './lifecycle-child.component';
@Component({
  selector: 'app-root', standalone: true, imports: [LifecycleChildComponent],
  template: `
    <header><h1>Day 28: Angular Lifecycle Methods</h1></header>
    <main class="container">
      <button (click)="dept = dept === 'CSE' ? 'ECE' : 'CSE'">Change @Input ({{ dept }})</button>
      <button (click)="visible = !visible">{{ visible ? 'Destroy Child' : 'Create Child' }}</button>
      @if (visible) { <app-lifecycle-child [filter]="dept"></app-lifecycle-child> }
    </main>
  `
})
export class AppComponent { dept = 'CSE'; visible = true; }
