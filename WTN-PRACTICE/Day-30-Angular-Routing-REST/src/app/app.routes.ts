import { Routes } from '@angular/router';
import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';

@Component({ standalone: true, template: `<div class="card"><h2>Home</h2><p>Angular Router + HttpClient REST Integration.</p></div>` })
export class HomePage {}

@Component({ standalone: true, template: `<div class="card"><h2>Students</h2>@if(loading){<p>Loading...</p>}@if(error){<p style="color:#dc2626">{{error}}</p>}@for(s of list; track s.studentID){<p>{{s.studentName}} ({{s.department}})</p>}</div>` })
export class StudentsPage implements OnInit {
  private http = inject(HttpClient);
  loading = true; error = ''; list: any[] = [];
  ngOnInit() {
    this.http.get<any[]>('http://localhost:8080/students').subscribe({
      next: d => { this.list = d; this.loading = false; },
      error: () => { this.error = 'Backend API offline'; this.loading = false; }
    });
  }
}

@Component({ standalone: true, template: `<div class="card"><h2>Student Detail #{{id}}</h2></div>` })
export class StudentDetailPage { id = inject(ActivatedRoute).snapshot.paramMap.get('id'); }

@Component({ standalone: true, template: `<div class="card"><h2>Add Student</h2><p>Submits POST /students via HttpClient.</p></div>` })
export class AddStudentPage {}

export const routes: Routes = [
  { path: 'home', component: HomePage },
  { path: 'students', component: StudentsPage },
  { path: 'students/:id', component: StudentDetailPage },
  { path: 'add-student', component: AddStudentPage },
  { path: '', redirectTo: 'home', pathMatch: 'full' }
];
