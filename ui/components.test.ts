// @vitest-environment jsdom
import "@angular/compiler";
import { provideZonelessChangeDetection } from "@angular/core";
import { TestBed } from "@angular/core/testing";
import {
  BrowserTestingModule,
  platformBrowserTesting,
} from "@angular/platform-browser/testing";
import { afterEach, beforeAll, expect, test, vi } from "vitest";
import { Api, Employee } from "./api";
import { Login } from "./login";
import { Dashboard } from "./dashboard";
import { SalaryHistory } from "./salary-history";

beforeAll(() =>
  TestBed.initTestEnvironment(BrowserTestingModule, platformBrowserTesting()),
);
afterEach(() => TestBed.resetTestingModule());

function configure(api: Partial<Api> = {}) {
  TestBed.configureTestingModule({
    providers: [
      provideZonelessChangeDetection(),
      { provide: Api, useValue: api },
    ],
  });
}

test("login shows progress, reports failure and retries with a fresh token", async () => {
  configure({
    token: vi
      .fn()
      .mockRejectedValueOnce(new Error())
      .mockResolvedValue("fresh"),
  });
  const fixture = TestBed.createComponent(Login);
  fixture.detectChanges();
  expect(fixture.nativeElement.querySelector("mat-progress-bar")).toBeTruthy();
  await vi.waitFor(() => expect(fixture.componentInstance.loading()).toBe(false));
  await fixture.whenStable();
  expect(
    fixture.nativeElement.querySelector('[role="alert"]').textContent,
  ).toContain("unavailable");
  fixture.nativeElement.querySelector("button").click();
  await vi.waitFor(() => expect(fixture.componentInstance.loading()).toBe(false));
  await fixture.whenStable();
  expect(fixture.nativeElement.querySelector('[name="_csrf"]').value).toBe(
    "fresh",
  );
  expect(fixture.nativeElement.querySelector('[role="alert"]')).toBeNull();
});

test("dashboard distinguishes empty reports and labels each country's currency", () => {
  configure();
  const fixture = TestBed.createComponent(Dashboard);
  fixture.detectChanges();
  expect(fixture.nativeElement.textContent).toContain("No payroll summaries");
  const amounts = { people: 1, median: 10, mean: 10, payroll: 10 };
  fixture.componentRef.setInput(
    "groups",
    ["India", "Canada"].map((country) => ({ ...amounts, country })),
  );
  fixture.detectChanges();
  const cards = fixture.nativeElement.querySelectorAll("mat-card");
  expect(cards).toHaveLength(2);
  expect(cards[0].textContent).toContain("INR");
  expect(cards[1].textContent).toContain("CAD");
});

const employee: Employee = {
  id: 1,
  name: "Jo",
  country: "Canada",
  department: "Sales",
  title: "Lead",
  amount: 10,
  version: 1,
};

function historyFixture(history: Api["history"]) {
  configure({ history });
  const fixture = TestBed.createComponent(SalaryHistory);
  fixture.detectChanges();
  fixture.componentInstance.editor.nativeElement.showModal = vi.fn();
  return fixture;
}

test("history stops loading on an empty response and hides the salary form", async () => {
  const fixture = historyFixture(async () => []);
  const pending = fixture.componentInstance.open(employee);
  fixture.detectChanges();
  expect(fixture.nativeElement.textContent).toContain("Loading history");
  await pending;
  fixture.detectChanges();
  expect(fixture.nativeElement.textContent).toContain("No salary changes");
  expect(fixture.nativeElement.querySelector("form")).toBeNull();
});

test("failed history lookup ends loading and announces the error", async () => {
  const fixture = historyFixture(
    vi.fn().mockRejectedValue(new Error("Offline")),
  );
  await fixture.componentInstance.open(employee);
  fixture.detectChanges();
  expect(
    fixture.nativeElement.querySelector('[role="alert"]').textContent,
  ).toContain("Offline");
  expect(fixture.nativeElement.querySelector("mat-progress-bar")).toBeNull();
});

test("a late history failure cannot overwrite a newer selection", async () => {
  let rejectFirst!: (error: Error) => void;
  const first = new Promise<never>((_, reject) => {
    rejectFirst = reject;
  });
  const fixture = historyFixture(
    vi.fn().mockReturnValueOnce(first).mockResolvedValue([]),
  );
  const page = fixture.componentInstance;
  const pending = page.open(employee);
  await page.open({ ...employee, id: 2 });
  rejectFirst(new Error("stale"));
  await pending;
  expect(page.dialogError).toBe("");
  expect(page.selected?.id).toBe(2);
});
