// STUB for typecheck only — motion is a real repo dependency.
declare module 'motion/react' {
  import type { FC, ReactNode } from 'react';
  import type { HTMLAttributes } from 'react';
  type MotionProps<T> = HTMLAttributes<T> & { layout?: boolean; [key: string]: any };
  export const motion: {
    div: FC<MotionProps<HTMLDivElement>>;
    span: FC<MotionProps<HTMLSpanElement>>;
    button: FC<MotionProps<HTMLButtonElement>>;
  };
  export function AnimatePresence(props: { children?: ReactNode; mode?: string }): any;
}
