import {Injectable} from '@angular/core';
export const codes:Record<string,string> = {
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


@Injectable({providedIn:'root'})
export class Api {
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


}
