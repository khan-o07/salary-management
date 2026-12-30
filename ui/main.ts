import "zone.js";
import "@angular/compiler";
import { Component, inject, ChangeDetectorRef } from "@angular/core";
import { bootstrapApplication } from "@angular/platform-browser";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import template from "./workspace.html?raw";
import "./style.css";

interface Employee {
  id: number;
  name: string;
  country: string;
  department: string;
  title: string;
  amount: number;
  version: number;
}
interface Summary {
  country: string;
  people: number;
  payroll: number;
  median: number;
  mean: number;
}
interface Entry {
  version: number;
  amount: number;
  changedAt: string;
  reason: string;
}

async function request(path: string, options?: RequestInit) {
  const response = await fetch("/api/" + path, options);
  if (response.redirected || response.status === 401) {
    location.assign("/login");
    throw new Error("Please sign in again.");
  }
  if (!response.ok)
    throw new Error(
      response.status === 409
        ? "Salary has changed. Close and reopen this record before editing."
        : "Request failed. Check your inputs or refresh the page.",
    );
  return response;
}

@Component({
  selector: "acme-root",
  standalone: true,
  imports: [CommonModule, FormsModule],
  template,
})
class Workspace {
  codes: Record<string, string> = {
    Canada: "CAD",
    India: "INR",
    "United Kingdom": "GBP",
    "United States": "USD",
  };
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
  selected?: Employee;
  entries: Entry[] = [];
  amount = "";
  reason = "";
  saving = false;
  dialogError = "";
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
      const data = await (await request("employees?" + params)).json();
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

  async open(person: Employee, dialog: HTMLDialogElement) {
    this.selected = person;
    this.entries = [];
    this.reason = this.amount = this.dialogError = "";
    dialog.showModal();
    try {
      const entries = await (
        await request("employees/" + person.id + "/history")
      ).json();
      if (this.selected === person) this.entries = entries;
    } catch (e) {
      this.dialogError = (e as Error).message;
    } finally {
      this.view.markForCheck();
    }
  }

  async save(dialog: HTMLDialogElement) {
    if (this.saving || !this.selected || !this.entries.length) return;
    this.saving = true;
    const person = this.selected;
    try {
      const token = await (await request("token")).text();
      await request("employees/" + person.id + "/history", {
        method: "POST",
        headers: { "Content-Type": "application/json", "X-CSRF-TOKEN": token },
        body: JSON.stringify({
          version: this.entries[0].version,
          amount: this.amount,
          reason: this.reason,
        }),
      });
      dialog.close();
      await this.load(this.page);
      this.message = "Salary updated for " + person.name;
    } catch (e) {
      this.dialogError = (e as Error).message;
    } finally {
      this.saving = false;
      this.view.markForCheck();
    }
  }
}
bootstrapApplication(Workspace);
