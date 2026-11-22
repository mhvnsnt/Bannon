// Runtime stub for the harness only — motion is a real repo dependency.
// Animations are dropped; layout and clicks still work.
import React from 'react';

function stripMotionProps(props: Record<string, any>) {
  const { layout, initial, animate, exit, transition, whileHover, whileTap, ...rest } = props;
  return rest;
}

export const motion: any = new Proxy(
  {},
  {
    get: (_t, tag: string) => {
      const C = (props: Record<string, any>) => React.createElement(tag, stripMotionProps(props));
      C.displayName = `motion.${tag}`;
      return C;
    },
  },
);

export function AnimatePresence({ children }: { children?: React.ReactNode }) {
  return <>{children}</>;
}
