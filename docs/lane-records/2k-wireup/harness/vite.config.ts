import tailwindcss from '@tailwindcss/vite';
import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';
import path from 'node:path';

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: { port: 5173, host: '127.0.0.1' },
  resolve: {
    alias: {
      // Harness-only runtime stubs; the real app uses the real packages.
      'firebase/firestore': path.resolve('src/bannon/firebase-firestore-stub.ts'),
      'motion/react': path.resolve('src/bannon/motion-react-stub.tsx'),
    },
  },
});
