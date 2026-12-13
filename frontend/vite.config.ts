import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig(({ mode }) => ({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: mode === 'mock' ? 'http://localhost:3333' : 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (caminho: string) => caminho.replace(/^\/api/, ''),
      },
    },
  },
}));
