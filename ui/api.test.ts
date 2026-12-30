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
