import { MatButtonModule } from "@angular/material/button";
import { MatProgressBarModule } from "@angular/material/progress-bar";
import {
  Component,
  inject,
  ChangeDetectorRef,
  Output,
  EventEmitter,
  ViewChild,
  ElementRef,
} from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { Api, Employee, Entry, codes } from "./api";
import template from "./salary-history.html?raw";
@Component({
  selector: "salary-history",
  imports: [MatButtonModule, MatProgressBarModule, FormsModule, CommonModule],
  template,
})
export class SalaryHistory {
  @ViewChild("editor") editor!: ElementRef<HTMLDialogElement>;
  @Output() saved = new EventEmitter<string>();
  private api = inject(Api);
  private view = inject(ChangeDetectorRef);
  codes = codes;
  selected?: Employee;
  entries: Entry[] = [];
  amount = "";
  reason = "";
  saving = false;
  dialogError = "";

  loading = false;
  private sequence = 0;

  async open(person: Employee) {
    const id = ++this.sequence;
    this.loading = true;
    this.selected = person;
    this.entries = [];
    this.reason = this.amount = this.dialogError = "";
    this.view.markForCheck();
    this.editor.nativeElement.showModal();
    try {
      const entries = await this.api.history(person.id);
      if (id === this.sequence) this.entries = entries;
    } catch (e) {
      if (id === this.sequence) this.dialogError = (e as Error).message;
    } finally {
      if (id === this.sequence) this.loading = false;
      this.view.markForCheck();
    }
  }

  async save(dialog: HTMLDialogElement) {
    if (this.saving || !this.selected || !this.entries.length) return;
    this.saving = true;
    const person = this.selected;
    try {
      await this.api.changeSalary(person.id, {
        version: this.entries[0].version,
        amount: this.amount,
        reason: this.reason,
      });
      dialog.close();
      this.saved.emit(person.name);
    } catch (e) {
      this.dialogError = (e as Error).message;
    } finally {
      this.saving = false;
      this.view.markForCheck();
    }
  }
}
