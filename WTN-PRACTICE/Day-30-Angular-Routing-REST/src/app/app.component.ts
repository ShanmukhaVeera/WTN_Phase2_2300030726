import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
@Component({
  selector: 'app-root', standalone: true, imports: [RouterLink, RouterOutlet],
  template: `
    <header><h1>Day 30: Routing & REST API</h1>
      <nav>
        <a routerLink="/home">Home</a> |
        <a routerLink="/students">Students</a> |
        <a routerLink="/students/101">Detail #101</a> |
        <a routerLink="/add-student">Add Student</a>
      </nav>
    </header>
    <main class="container"><router-outlet></router-outlet></main>
  `
})
export class AppComponent {}
