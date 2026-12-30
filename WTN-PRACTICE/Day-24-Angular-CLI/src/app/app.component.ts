import { Component } from '@angular/core';
import { HeaderComponent } from './header/header.component';
import { FooterComponent } from './footer/footer.component';
import { HomeComponent } from './home/home.component';
import { StudentComponent } from './student/student.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [HeaderComponent, FooterComponent, HomeComponent, StudentComponent],
  template: `
    <app-header></app-header>
    <main class="container">
      <app-home></app-home>
      <app-student></app-student>
    </main>
    <app-footer></app-footer>
  `
})
export class AppComponent {}
