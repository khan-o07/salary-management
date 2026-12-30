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
import template from "./dashboard.html?raw";
@Component({ selector: "pay-dashboard", imports: [CommonModule], template })
export class Dashboard {
  @Input() groups: Summary[] = [];
  @Input() bands: import("./api").Band[] = [];
  codes = codes;
}
