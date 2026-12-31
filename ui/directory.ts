import { MatButtonModule } from "@angular/material/button";
import { MatProgressBarModule } from "@angular/material/progress-bar";
import { Component, inject, ChangeDetectorRef } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { Api, Employee, Band, Summary, codes } from "./api";
import { Dashboard } from "./dashboard";
import { SalaryHistory } from "./salary-history";
import template from "./directory.html?raw";
@Component({
  selector: "acme-root",
  imports: [
    MatButtonModule,
    MatProgressBarModule,
    CommonModule,
    FormsModule,
    Dashboard,
    SalaryHistory,
  ],
  template,
})
export class Directory {
  private api = inject(Api);
  codes = codes;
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
    try {
      const data = await this.api.search(this.applied, page);
      if (id !== this.sequence) return;
      this.rows = data.rows;
      this.bands = data.bands;
      this.groups = data.groups;
      this.total = this.groups.reduce((n, g) => n + g.people, 0);
    } catch (e) {
      if (id === this.sequence) this.error = (e as Error).message;
    } finally {
      if (id === this.sequence) this.loading = false;
      this.view.markForCheck();
    }
  }

  async refresh(name: string) {
    await this.load(this.page);
    this.message = "Salary updated for " + name;
    this.view.markForCheck();
  }

  bands: Band[] = [];
  get download() {
    return this.api.download(this.applied);
  }
  issues: string[] = [];
  busy = false;
  editing = false;
  draft = {
    id: null as number | null,
    name: "",
    country: "Canada",
    department: "Sales",
    title: "",
    amount: "",
  };
  profileError = "";
  show(dialog: HTMLDialogElement, r?: Employee) {
    this.editing = !!r;
    this.profileError = "";
    this.draft = r
      ? { ...r, amount: String(r.amount) }
      : {
          id: null,
          name: "",
          country: "Canada",
          department: "Sales",
          title: "",
          amount: "",
        };
    dialog.showModal();
  }
  async submit(dialog: HTMLDialogElement, archive = false) {
    if (this.busy) return;
    const { id, name, department, title } = this.draft;
    if (
      archive &&
      !confirm("Deactivate " + name + " and remove them from active payroll?")
    )
      return;
    this.busy = true;
    try {
      if (!this.editing) await this.api.write("employees", "POST", this.draft);
      else
        await this.api.write(
          "employees/" + id,
          archive ? "DELETE" : "PUT",
          archive ? undefined : { name, department, title },
        );
      dialog.close();
      this.q = archive ? "" : String(id);
      this.country = this.department = "";
      await this.load();
      this.message = archive
        ? "Employee deactivated. History retained."
        : "Employee saved.";
    } catch (e) {
      this.profileError =
        (e as Error).message + " Check the employee ID and fields.";
    } finally {
      this.busy = false;
      this.view.markForCheck();
    }
  }
  async upload(input: HTMLInputElement) {
    const file = input.files?.[0];
    if (!file || this.busy) return;
    this.busy = true;
    this.issues = [];
    this.message = "";
    try {
      const report = await this.api.upload(file);
      this.issues = report.errors;
      if (!this.issues.length) {
        await this.load();
        this.message = report.added + " employees imported.";
      }
    } catch (e) {
      this.issues = [(e as Error).message];
    } finally {
      input.value = "";
      this.busy = false;
      this.view.markForCheck();
    }
  }
}
