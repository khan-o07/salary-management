import "@angular/compiler";
import {
  ChangeDetectorRef,
  Injector,
  runInInjectionContext,
} from "@angular/core";
import { test, expect, vi } from "vitest";
import { Directory } from "./directory";
import { Api } from "./api";

function setup(request: ReturnType<typeof vi.fn>) {
  const injector = Injector.create({
    providers: [
      { provide: Api, useValue: { request } },
      { provide: ChangeDetectorRef, useValue: { markForCheck: vi.fn() } },
    ],
  });
  return runInInjectionContext(injector, () => new Directory());
}
test("shows the empty state after a query without matches", async () => {
  const page = setup(
    vi.fn().mockResolvedValue(Response.json({ rows: [], groups: [] })),
  );
  const pending = page.load();
  expect(page.loading).toBe(true);
  await pending;
  expect(page.total).toBe(0);
  expect(page.loading).toBe(false);
});
test("stale failures cannot overwrite the newest result", async () => {
  const api = vi
    .fn()
    .mockRejectedValueOnce(new Error("offline"))
    .mockResolvedValue(Response.json({ rows: [], groups: [{ people: 17 }] }));
  const page = setup(api);
  await Promise.all([page.load(), page.load()]);
  expect(page.error).toBe("");
  expect(page.total).toBe(17);
});
test("shows lookup failures", async () => {
  const page = setup(vi.fn().mockRejectedValue(new Error("offline")));
  await page.load();
  expect(page.error).toBe("offline");
});
