import { expect, test } from "@playwright/test";

test("anonymous viewers can play and seek the walkthrough", async ({
  page,
}) => {
  const clip = await page.request.get("/demo.webm", {
    headers: { Range: "bytes=0-99" },
  });
  expect(clip.status()).toBe(206);
  expect(clip.headers()["content-type"]).toBe("video/webm");
  expect(clip.headers()["content-range"]).toMatch(/^bytes 0-99\/\d+$/);
  expect((await clip.body()).length).toBe(100);
  await page.goto("/demo");
  const video = page.locator("video");
  await video.evaluate((v: HTMLVideoElement) => {
    v.muted = true;
    return v.play();
  });
  const time = () => video.evaluate((v: HTMLVideoElement) => v.currentTime);
  await expect.poll(time).toBeGreaterThan(0.3);
  await video.evaluate((v: HTMLVideoElement) => {
    v.currentTime = 23;
  });
  await expect.poll(time).toBeGreaterThan(23.3);
  await video.evaluate((v: HTMLVideoElement) => {
    v.currentTime = 4;
  });
  await expect.poll(time).toBeLessThan(10);
  await expect.poll(time).toBeGreaterThan(4.3);
});

test("anonymous requests cannot read the app shell, APIs or adjacent files", async ({
  page,
}) => {
  for (const path of [
    "/",
    "/index.html",
    "/assets/app.js",
    "/api/token",
    "/api/employees",
    "/api/employees/9/history",
    "/api/employees/csv",
    "/demo/extra",
    "/demo.webm.bak",
  ]) {
    const response = await page.request.get(path, { maxRedirects: 0 });
    expect(response.status(), path).toBe(302);
    expect(new URL(response.headers().location).pathname).toBe("/login");
  }
  await page.goto("/");
  await expect(page.getByPlaceholder("Password")).toBeVisible();
});
