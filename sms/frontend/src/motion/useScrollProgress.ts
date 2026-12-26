import { useEffect, useState, type RefObject } from 'react';
import { useReducedMotion } from './useReducedMotion';

/**
 * Tracks 0..1 scroll progress of a container element through the viewport.
 * Updates via requestAnimationFrame only while the element intersects the viewport
 * and returns 0 when prefers-reduced-motion is enabled.
 */
export function useScrollProgress(ref: RefObject<HTMLElement | null>): number {
  const reduced = useReducedMotion();
  const [progress, setProgress] = useState(0);

  useEffect(() => {
    const el = ref.current;
    if (!el || reduced || typeof window === 'undefined') {
      setProgress(0);
      return;
    }

    let rafId: number | null = null;
    let active = false;

    const compute = () => {
      rafId = null;
      const rect = el.getBoundingClientRect();
      const total = Math.max(1, el.offsetHeight - window.innerHeight);
      const raw = -rect.top / total;
      const clamped = Math.min(1, Math.max(0, raw));
      setProgress(clamped);
    };

    const schedule = () => {
      if (!active || rafId !== null) {
        return;
      }
      rafId = window.requestAnimationFrame(compute);
    };

    const observer = new IntersectionObserver(
      (entries) => {
        const entry = entries[0];
        active = Boolean(entry?.isIntersecting);
        if (active) {
          schedule();
        }
      },
      { rootMargin: '100px 0px' },
    );

    observer.observe(el);
    window.addEventListener('scroll', schedule, { passive: true });
    window.addEventListener('resize', schedule, { passive: true });

    return () => {
      observer.disconnect();
      window.removeEventListener('scroll', schedule);
      window.removeEventListener('resize', schedule);
      if (rafId !== null) {
        window.cancelAnimationFrame(rafId);
      }
    };
  }, [ref, reduced]);

  return reduced ? 0 : progress;
}
