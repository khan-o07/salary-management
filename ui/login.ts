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
import { signal } from "@angular/core";
@Component({
  selector: "acme-root",
  template: ` <main style="max-width:490px;margin:8vh auto">
    <article>
      <small>ACME · PEOPLE OPERATIONS</small>
      <h1>Sign in</h1>
      @if (error()) {
        <p role="alert">{{ error() }}</p>
      }
      @if (token()) {
        <form method="post" action="/login">
          <input type="hidden" name="_csrf" [value]="token()" />
          <label
            >HR account<input
              name="username"
              autocomplete="username"
              placeholder="Username"
              required
          /></label>
          <label
            >Password<input
              type="password"
              name="password"
              autocomplete="current-password"
              placeholder="Password"
              required
          /></label>
          <button class="primary">Sign in</button>
        </form>
      } @else if (!error()) {
        <p>Preparing sign-in…</p>
      }
    </article>
  </main>`,
})
export class Login {
  token = signal("");
  error = signal(
    location.search.includes("error")
      ? "Check your username and password."
      : "",
  );
  private api = inject(Api);
  async ngOnInit() {
    try {
      this.token.set(await (await this.api.request("token")).text());
    } catch {
      this.error.set("Sign-in unavailable. Please reload.");
    }
  }
}
