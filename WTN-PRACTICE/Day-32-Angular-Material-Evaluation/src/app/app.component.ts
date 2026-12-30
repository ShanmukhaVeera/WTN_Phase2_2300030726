import { Component, ViewChild, AfterViewInit } from '@angular/core';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule } from '@angular/material/dialog';

@Component({
  selector: 'app-root', standalone: true,
  imports: [MatToolbarModule, MatSidenavModule, MatTableModule, MatPaginatorModule,
            MatSortModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatDialogModule],
  template: `
    <mat-toolbar color="primary">Student Management Material Dashboard</mat-toolbar>
    <mat-sidenav-container>
      <mat-sidenav mode="side" opened>Navigation: Dashboard • Students • Courses</mat-sidenav>
      <mat-sidenav-content>
        <mat-form-field><mat-label>Search</mat-label><input matInput (keyup)="applyFilter($event)" /></mat-form-field>
        <table mat-table [dataSource]="dataSource" matSort>
          <ng-container matColumnDef="id"><th mat-header-cell *matHeaderCellDef mat-sort-header>ID</th><td mat-cell *matCellDef="let r">{{r.id}}</td></ng-container>
          <ng-container matColumnDef="name"><th mat-header-cell *matHeaderCellDef mat-sort-header>Name</th><td mat-cell *matCellDef="let r">{{r.name}}</td></ng-container>
          <ng-container matColumnDef="dept"><th mat-header-cell *matHeaderCellDef>Dept</th><td mat-cell *matCellDef="let r">{{r.dept}}</td></ng-container>
          <ng-container matColumnDef="marks"><th mat-header-cell *matHeaderCellDef mat-sort-header>Marks</th><td mat-cell *matCellDef="let r">{{r.marks}}</td></ng-container>
          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr mat-row *matRowDef="let row; columns: displayedColumns;"></tr>
        </table>
        <mat-paginator [pageSizeOptions]="[5, 10]"></mat-paginator>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `
})
export class AppComponent implements AfterViewInit {
  displayedColumns = ['id', 'name', 'dept', 'marks'];
  dataSource = new MatTableDataSource([
    { id: 101, name: 'Aarav Sharma', dept: 'CSE', marks: 91 },
    { id: 102, name: 'Priya Nair', dept: 'ECE', marks: 88 },
    { id: 103, name: 'Rohan Verma', dept: 'IT', marks: 76 },
    { id: 104, name: 'Sneha Reddy', dept: 'CSE', marks: 95 }
  ]);
  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;
  ngAfterViewInit() { this.dataSource.paginator = this.paginator; this.dataSource.sort = this.sort; }
  applyFilter(e: Event) { this.dataSource.filter = (e.target as HTMLInputElement).value.trim().toLowerCase(); }
}
