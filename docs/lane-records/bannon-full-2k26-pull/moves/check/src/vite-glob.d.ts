// Minimal stand-in for vite/client's import.meta.glob (the app ships the real one).
interface ImportMeta {
  glob(pattern: string): Record<string, () => Promise<unknown>>;
}
