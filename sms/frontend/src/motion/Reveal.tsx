import { useEffect, useRef, useState, type ReactNode } from 'react';
import { useReducedMotion } from './useReducedMotion';

interface RevealProps {
  children: ReactNode;
  className?: string;
  /** Delay index within a group (60ms per step). */
  staggerIndex?: number;
}

/**
 * Rises 14px and fades in once when entering the viewport.
 * Falls back immediately to visible under prefers-reduced-motion.
 */
export function Reveal({ children, className = '', staggerIndex = 0 }: RevealProps) {
  const reduced = useReducedMotion();
  const ref = useRef<HTMLDivElement>(null);
  const [visible, setVisible] = useState(reduced);

  useEffect(() => {
    if (reduced || visible) {
      setVisible(true);
      return;
    }
    const el = ref.current;
    if (!el || typeof IntersectionObserver === 'undefined') {
      setVisible(true);
      return;
    }
    const observer = new IntersectionObserver(
      (entries) => {
        if (entries[0]?.isIntersecting) {
          setVisible(true);
          observer.disconnect();
        }
      },
      { threshold: 0.12 },
    );
    observer.observe(el);
    return () => observer.disconnect();
  }, [reduced, visible]);

  const delayMs = staggerIndex > 0 && !reduced ? staggerIndex * 60 : 0;

  return (
    <div
      ref={ref}
      className={`motion-reveal ${visible ? 'is-visible' : ''} ${className}`}
      style={delayMs ? { transitionDelay: `${delayMs}ms` } : undefined}
    >
      {children}
    </div>
  );
}
