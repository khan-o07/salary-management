import { Injectable } from "@angular/core";
export const codes: Record<string, string> = {
  Canada: "CAD",
  India: "INR",
  "United Kingdom": "GBP",
  "United States": "USD",
};

export interface Employee {
  id: number;
  name: string;
  country: string;
  department: string;
  title: string;
  amount: number;
  version: number;
}
export interface Summary {
  country: string;
  people: number;
  payroll: number;
  median: number;
  mean: number;
}
export interface Entry {
  version: number;
  amount: number;
  changedAt: string;
  reason: string;
}

@Injectable({ providedIn: "root" })
export class Api {
  async token(): Promise<string> {
    const response =
      globalThis.location?.pathname === "/login"
        ? await fetch("/login?csrf")
        : await this.request("token");
    if (!response.ok || response.redirected)
      throw new Error("Sign-in unavailable.");
    const token = await response.text();
    if (!token.trim()) throw new Error("Missing sign-in token.");
    return token;
  }

  async search(filters: Filters, page: number): Promise<DirectoryResult> {
    const params = new URLSearchParams({ ...filters, page: String(page) });
    return (await this.request("employees?" + params)).json();
  }

  download(filters: Filters) {
    return "/api/employees/csv?" + new URLSearchParams(filters);
  }

  async history(id: number): Promise<Entry[]> {
    return (await this.request("employees/" + id + "/history")).json();
  }

  changeSalary(
    id: number,
    change: { version: number; amount: string; reason: string },
  ) {
    return this.write("employees/" + id + "/history", "POST", change);
  }

  async upload(file: File): Promise<{ added: number; errors: string[] }> {
    const body = new FormData();
    body.append("file", file);
    return (await this.write("employees/csv", "POST", body)).json();
  }

  async request(path: string, options?: RequestInit) {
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

  async write(path: string, method: string, body?: object) {
    const token = await this.token();
    const headers = new Headers({ "X-CSRF-TOKEN": token });
    if (!(body instanceof FormData))
      headers.set("Content-Type", "application/json");
    return this.request(path, {
      method,
      headers,
      body: body instanceof FormData ? body : JSON.stringify(body),
    });
  }
}
export interface Band {
  country: string;
  department: string;
  title: string;
  minimum: number;
  maximum: number;
  median: number;
  floorPay: number;
  ceilingPay: number;
  lowCount: number;
  midCount: number;
  highCount: number;
}

type Filters = { q: string; country: string; department: string };
interface DirectoryResult {
  rows: Employee[];
  groups: Summary[];
  bands: Band[];
}
