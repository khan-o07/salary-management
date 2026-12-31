import { defineConfig } from "vite";
import { viteSingleFile } from "vite-plugin-singlefile";

// Login must not need anonymous access to the application's asset directory.
export default defineConfig({
  root: "ui",
  plugins: [viteSingleFile()],
  build: {
    outDir: "../dist",
    emptyOutDir: false,
    rollupOptions: { input: "ui/sign-in.html" },
  },
});
