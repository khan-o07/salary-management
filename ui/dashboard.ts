import { Component, Input } from "@angular/core";
import { DecimalPipe } from "@angular/common";
import { MatCardModule } from "@angular/material/card";
import { Band, Summary, codes } from "./api";
import template from "./dashboard.html?raw";

@Component({
  selector: "pay-dashboard",
  imports: [DecimalPipe, MatCardModule],
  template,
})
export class Dashboard {
  @Input() groups: Summary[] = [];
  @Input() bands: Band[] = [];
  codes = codes;
}
