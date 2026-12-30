import {
  Component,
  inject,
  ChangeDetectorRef,
  Input,
  Output,
  EventEmitter,
  ViewChild,
  ElementRef,
} from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { Api, Employee, Entry, Summary, codes } from "./api";
import template from "./history.html?raw";
@Component({
  selector: "salary-history",
  imports: [FormsModule, CommonModule],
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

  async open(person: Employee) {
    this.selected = person;
    this.entries = [];
    this.reason = this.amount = this.dialogError = "";
    this.editor.nativeElement.showModal();
    try {
      const entries = await (
        await this.api.request("employees/" + person.id + "/history")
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
      const token = await (await this.api.request("token")).text();
      await this.api.request("employees/" + person.id + "/history", {
        method: "POST",
        headers: { "Content-Type": "application/json", "X-CSRF-TOKEN": token },
        body: JSON.stringify({
          version: this.entries[0].version,
          amount: this.amount,
          reason: this.reason,
        }),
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
