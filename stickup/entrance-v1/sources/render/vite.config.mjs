// Vite dev server for the intro-movie renderer.
// Serves the GAME's public/ (models, baked motion) and imports the GAME's own
// source modules (ProceduralStage, StageConfig, BakedMotionBank.clipFromBaked,
// restoreAuthoredTextures) straight from the read-only clone, so the render
// uses the same stage geometry, lighting and clip decoding as the game.
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
export const GAME_ROOT = process.env.GAME_ROOT || '/workspace/vten-main-audit';
const nm = (p) => path.join(here, 'node_modules', p);

export default defineConfig({
  root: here,
  publicDir: path.join(GAME_ROOT, 'public'),
  cacheDir: path.join(here, '.vite-cache'),
  plugins: [react()],
  resolve: {
    alias: [
      { find: '@game', replacement: path.join(GAME_ROOT, 'src') },
      { find: /^three$/, replacement: nm('three') },
      { find: /^three\/(.*)$/, replacement: nm('three') + '/$1' },
      { find: /^react$/, replacement: nm('react') },
      { find: /^react\/(.*)$/, replacement: nm('react') + '/$1' },
      { find: /^react-dom$/, replacement: nm('react-dom') },
      { find: /^react-dom\/(.*)$/, replacement: nm('react-dom') + '/$1' },
      { find: /^@react-three\/fiber$/, replacement: nm('@react-three/fiber') },
      { find: /^simplex-noise$/, replacement: nm('simplex-noise') },
      { find: /^fzstd$/, replacement: nm('fzstd') },
    ],
    dedupe: ['three', 'react', 'react-dom'],
  },
  server: { port: 5199, strictPort: false, fs: { allow: [here, GAME_ROOT, '/workspace/ref-repos/Bannon/assets/moves', '/workspace/rig-repair/sources/bannon/assets/models', path.join(here, '..', 'tex')] }, hmr: false },
  logLevel: 'warn',
});
