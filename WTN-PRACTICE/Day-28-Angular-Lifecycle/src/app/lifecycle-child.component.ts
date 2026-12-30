import {
  Component, Input, OnChanges, OnInit, DoCheck,
  AfterContentInit, AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy, SimpleChanges
} from '@angular/core';

@Component({
  selector: 'app-lifecycle-child',
  standalone: true,
  template: `<div class="card"><h3>Child Lifecycle Observer</h3><p>Student Filter: {{ filter }}</p><p>Records Loaded: {{ records.length }}</p></div>`
})
export class LifecycleChildComponent implements OnChanges, OnInit, DoCheck,
  AfterContentInit, AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy {
  @Input() filter = '';
  records: string[] = [];

  ngOnChanges(changes: SimpleChanges) { console.log('[Lifecycle] ngOnChanges', changes); }
  ngOnInit() {
    this.records = ['Aarav Sharma', 'Priya Nair', 'Sneha Reddy'];
    console.log('[Lifecycle] ngOnInit – loaded student records');
  }
  ngDoCheck() { console.log('[Lifecycle] ngDoCheck'); }
  ngAfterContentInit() { console.log('[Lifecycle] ngAfterContentInit'); }
  ngAfterContentChecked() { console.log('[Lifecycle] ngAfterContentChecked'); }
  ngAfterViewInit() { console.log('[Lifecycle] ngAfterViewInit'); }
  ngAfterViewChecked() { console.log('[Lifecycle] ngAfterViewChecked'); }
  ngOnDestroy() { console.log('[Lifecycle] ngOnDestroy – cleanup completed'); }
}
