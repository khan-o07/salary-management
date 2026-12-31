import { test, expect, vi, afterEach } from "vitest";
import { Api } from "./api";
afterEach(() => vi.unstubAllGlobals());
test("signals conflicts without treating a failed write as a success", async () => {
  vi.stubGlobal("fetch", async () => new Response(null, { status: 409 }));
  await expect(new Api().request("employees")).rejects.toThrow(/changed/);
});
test("passes the search query through to the same origin", async () => {
  const fetch = vi.fn(async () => new Response("[]"));
  vi.stubGlobal("fetch", fetch);
  await new Api().request("employees?q=Alex");
  expect(fetch).toHaveBeenCalledWith("/api/employees?q=Alex", undefined);
});

test("salary changes send the original decimal string, version and CSRF token", async () => {
  const fetch = vi
    .fn()
    .mockResolvedValueOnce(new Response("csrf"))
    .mockResolvedValue(new Response(null, { status: 204 }));
  vi.stubGlobal("fetch", fetch);
  const change = { version: 2, amount: "12000.50", reason: "Review" };
  await new Api().changeSalary(9, change);
  expect(fetch.mock.calls[0][0]).toBe("/api/token");
  const [url, options] = fetch.mock.calls[1];
  expect(url).toBe("/api/employees/9/history");
  expect(options.method).toBe("POST");
  expect(options.headers.get("X-CSRF-TOKEN")).toBe("csrf");
  expect(JSON.parse(options.body)).toEqual(change);
});
