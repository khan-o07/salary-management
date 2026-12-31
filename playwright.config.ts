import { defineConfig } from "@playwright/test";

export default defineConfig({
  testDir: "./e2e",
  use: {
    channel: "chrome",
    baseURL: "http://127.0.0.1:18442",
    video: process.env.DEMO
      ? { mode: "on", size: { width: 1360, height: 900 } }
      : "on",
    viewport: { width: 1360, height: 900 },
  },
  webServer: {
    command:
      "java -jar target/salary-1.0.jar --server.address=127.0.0.1 --spring.datasource.url=jdbc:h2:mem:browser",
    env: { HR_PASSWORD: "browser-test-only", PORT: "18442" },
    url: "http://127.0.0.1:18442/login",
  },
});
