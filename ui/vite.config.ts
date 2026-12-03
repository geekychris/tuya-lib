import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  // esbuild 0.28 (security override) cannot down-level destructuring to Vite's default legacy browser targets.
  build: { target: 'es2022' },
  server: {
    port: 5174,
    strictPort: true,
    proxy: {
      '/api': { target: 'http://localhost:8082', changeOrigin: true },
      '/ws': { target: 'ws://localhost:8082', ws: true, changeOrigin: true },
    },
  },
});
