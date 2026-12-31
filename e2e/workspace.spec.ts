import { test, expect } from "@playwright/test";

test("HR reviews filtered payroll and revises one salary", async ({ page }) => {
  test.setTimeout(90000);
  page.on("pageerror", (err) => console.error(err.message));
  const pause = async () => {
    if (process.env.DEMO) await page.waitForTimeout(2200);
  };
  await page.goto("/");
  await page.getByPlaceholder("Username").fill("hr");
  await page.getByPlaceholder("Password").fill("browser-test-only");
  await pause();
  await page.getByRole("button", { name: "Sign in" }).click();
  await expect(page.getByText("10,000", { exact: true })).toBeVisible();
  await pause();
  await page
    .locator(".filters")
    .getByLabel("Country", { exact: true })
    .selectOption("India");
  await page
    .locator(".filters")
    .getByLabel("Department", { exact: true })
    .selectOption("Sales");
  await page.getByText("Apply filters").click();
  await expect(page.getByText("500 staff")).toBeVisible();
  await pause();
  await page.locator("summary").click();
  await expect(page.locator("details tbody tr")).toHaveCount(1);
  await pause();
  await page.locator("summary").click();
  await page.getByLabel("Name or ID").fill("9");
  await page.getByText("Apply filters").click();
  await expect(page.locator("main > .scroll tbody tr")).toHaveCount(1);
  await pause();
  await page.getByText("Review →").click();
  await page.getByLabel("New annual salary").fill("1750000.50");
  await page.getByLabel("Reason").fill("Annual compensation review");
  await pause();
  await page.getByText("Save salary").click();
  await expect(
    page.getByRole("status").filter({ hasText: "Salary updated" }),
  ).toBeVisible();
  await expect(page.locator("article strong")).toHaveText("1,750,000.50");
  await pause();
  await page.reload();
  await page.getByLabel("Name or ID").fill("9");
  await page.getByText("Apply filters").click();
  await expect(page.locator("main > .scroll tbody tr")).toHaveCount(1);
  await page.getByText("Review →").click();
  await expect(page.getByText("Annual compensation review")).toBeVisible();
  await expect(page.getByText("Opening balance")).toBeVisible();
  await pause();

  await page.getByRole("button", { name: "Close" }).click();
  await page.getByText("+ Add employee").click();
  await page.getByLabel("Employee ID", { exact: true }).fill("11001");
  await page.getByLabel("Full name").fill("Alice Chen");
  await page.getByLabel("Job title").fill("Account manager");
  await page.getByLabel("Opening salary").fill("95000");
  await pause();
  await page.getByText("Save employee").click();
  await expect(page.getByText("Alice Chen")).toBeVisible();
  await page.getByText("Edit", { exact: true }).click();
  await page.getByLabel("Job title").fill("Regional manager");
  await pause();
  await page.getByText("Save employee").click();
  await expect(
    page
      .locator("main > .scroll")
      .getByText("Regional manager", { exact: false }),
  ).toBeVisible();
  await pause();
  await page.getByText("Export filtered CSV").focus();
  await pause();
  const download = page.waitForEvent("download");
  await page.getByText("Export filtered CSV").click();
  expect((await download).suggestedFilename()).toBe("employees.csv");
  await page.getByText("Edit", { exact: true }).click();
  await pause();
  page.once("dialog", (d) => d.accept());
  await page.getByText("Deactivate", { exact: true }).click();
  await expect(
    page.getByRole("status").filter({ hasText: /Employee deactivated/ }),
  ).toBeVisible();
  await page.getByRole("button", { name: "Import CSV" }).click();
  const upload = (id: string) =>
    page.getByLabel("Choose CSV").setInputFiles({
      name: "people.csv",
      mimeType: "text/csv",
      buffer: Buffer.from(
        "id,name,country,department,title,amount\n" +
          id +
          ",Alex Hill,Canada,Finance,Analyst,78000",
      ),
    });
  await pause();
  await upload("9");
  await expect(page.getByText(/duplicate employee ID/)).toBeVisible();
  await pause();
  await upload("11002");
  await expect(
    page.locator("dialog").getByText(/employees imported/),
  ).toBeVisible();
  await pause();
});
