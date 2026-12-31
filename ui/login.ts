import { MatButtonModule } from "@angular/material/button";
import { MatProgressBarModule } from "@angular/material/progress-bar";
import { Component, inject, signal } from "@angular/core";
import { Api } from "./api";
import template from "./login.html?raw";

@Component({
  selector: "acme-root",
  imports: [MatButtonModule, MatProgressBarModule],
  template,
})
export class Login {
  private api = inject(Api);
  token = signal("");
  error = signal("");
  loading = signal(true);

  ngOnInit() {
    return this.prepare(new URLSearchParams(location.search).has("error"));
  }

  async prepare(rejected = false) {
    this.loading.set(true);
    this.error.set(rejected ? "Check your username and password." : "");
    try {
      this.token.set(await this.api.token());
    } catch {
      this.error.set("Sign-in unavailable. Please retry.");
    } finally {
      this.loading.set(false);
    }
  }
}
