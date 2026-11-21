// STUB for typecheck only — the real client lives in the repo.
export const supabase: {
  auth: {
    getSession: () => Promise<{ data: { session: any } }>;
    onAuthStateChange: (
      cb: (event: string, session: any) => void,
    ) => { data: { subscription: { unsubscribe: () => void } } };
  };
  from: (table: string) => any;
} = {
  auth: {
    getSession: async () => ({ data: { session: null } }),
    onAuthStateChange: () => ({ data: { subscription: { unsubscribe: () => {} } } }),
  },
  from: () => ({}),
} as any;
