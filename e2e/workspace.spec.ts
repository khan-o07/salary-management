import { test, expect } from "@playwright/test";

test("HR reviews filtered payroll and revises one salary", async ({ page }) => {
  page.on("pageerror", (err) => console.error(err.message));
  const pause = async () => {
    if (process.env.DEMO) await page.waitForTimeout(2200);
  };
  await page.goto("/");
  await page.getByPlaceholder("Username").fill("hr");
  await page.getByPlaceholder("Password").fill("browser-test-only");
  await page.getByRole("button", { name: "Sign in" }).click();
  await expect(page.getByText("10,000", { exact: true })).toBeVisible();
  await pause();
  await page.getByLabel("Country", { exact: true }).selectOption("India");
  await page.getByLabel("Department", { exact: true }).selectOption("Sales");
  await page.getByText("Apply filters").click();
  await expect(page.getByText("500 staff")).toBeVisible();
  await pause();
  await page.getByLabel("Name or ID").fill("9");
  await page.getByText("Apply filters").click();
  await expect(page.locator("tbody tr")).toHaveCount(1);
  await pause();
  await page.getByText("Review →").click();
  await page.getByLabel("New annual salary").fill("1750000.50");
  await page.getByLabel("Reason").fill("Annual compensation review");
  await pause();
  await page.getByText("Save salary").click();
  await expect(
    page.getByText("Salary updated", { exact: false }),
  ).toBeVisible();
  await expect(page.locator("article strong")).toHaveText("1,750,000.50");
  await pause();
  await page.reload();
  await page.getByLabel("Name or ID").fill("9");
  await page.getByText("Apply filters").click();
  await expect(page.locator("tbody tr")).toHaveCount(1);
  await page.getByText("Review →").click();
  await expect(page.getByText("Annual compensation review")).toBeVisible();
  await expect(page.getByText("Opening balance")).toBeVisible();
  await pause();
});
