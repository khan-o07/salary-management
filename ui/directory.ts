import {Component,inject,ChangeDetectorRef,Input,Output,EventEmitter,ViewChild,ElementRef} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {Api,Employee,Entry,Summary,codes} from './api';
import {Dashboard} from './dashboard';
import {SalaryHistory} from './history';
import template from './workspace.html?raw';
@Component({selector:'acme-root', imports:[CommonModule,FormsModule,Dashboard,SalaryHistory],template})
export class Directory {
 private api=inject(Api);
 codes=codes;
  countries = Object.keys(this.codes);
  departments = ["Engineering", "Finance", "Marketing", "Operations", "Sales"];
  rows: Employee[] = [];
  groups: Summary[] = [];
  q = "";
  country = "";
  department = "";
  page = 0;
  total = 0;
  loading = false;
  message = "";
  error = "";

  private sequence = 0;
  private view = inject(ChangeDetectorRef);
  private applied = { q: "", country: "", department: "" };

  ngOnInit() {
    this.load();
  }

  async load(page?: number) {
    if (page === undefined) {
      this.applied = {
        q: this.q,
        country: this.country,
        department: this.department,
      };
      page = 0;
    }
    const id = ++this.sequence;
    this.page = page;
    this.loading = true;
    this.error = this.message = "";
    const params = new URLSearchParams({ ...this.applied, page: String(page) });
    try {
      const data = await (await this.api.request("employees?" + params)).json();
      if (id !== this.sequence) return;
      this.rows = data.rows;
      this.groups = data.groups;
      this.total = this.groups.reduce((n, g) => n + g.people, 0);
    } catch (e) {
      if (id === this.sequence) this.error = (e as Error).message;
    } finally {
      if (id === this.sequence) this.loading = false;
      this.view.markForCheck();
    }
  }


 async refresh(name:string){
   await this.load(this.page);
   this.message='Salary updated for '+name;
   this.view.markForCheck();
 }
}
