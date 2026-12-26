import { useEffect, useRef, useState, type ReactNode } from 'react';
import { useReducedMotion } from './useReducedMotion';
import { useScrollProgress } from './useScrollProgress';

export interface PinnedStepItem {
  id: string;
  number: string;
  title: string;
  body: string;
  visual: ReactNode;
}

interface PinnedStepsProps {
  steps: PinnedStepItem[];
  className?: string;
}

/**
 * Desktop scroll-driven pinned story with thin progress rule and crossfade.
 * Collapses to a plain vertical sequence under 768px or prefers-reduced-motion.
 */
export function PinnedSteps({ steps, className = '' }: PinnedStepsProps) {
  const reduced = useReducedMotion();
  const [isDesktop, setIsDesktop] = useState<boolean>(() => {
    if (typeof window === 'undefined' || !window.matchMedia) {
      return true;
    }
    return window.matchMedia('(min-width: 768px)').matches;
  });

  useEffect(() => {
    if (typeof window === 'undefined' || !window.matchMedia) {
      return;
    }
    const mq = window.matchMedia('(min-width: 768px)');
    const onChange = (e: MediaQueryListEvent) => setIsDesktop(e.matches);
    setIsDesktop(mq.matches);
    mq.addEventListener('change', onChange);
    return () => mq.removeEventListener('change', onChange);
  }, []);

  const containerRef = useRef<HTMLDivElement>(null);
  const progress = useScrollProgress(containerRef);
  const activeIndex = Math.min(steps.length - 1, Math.floor(progress * steps.length));

  if (reduced || !isDesktop) {
    return (
      <div className={`space-y-12 ${className}`}>
        {steps.map((step) => (
          <div key={step.id} className="grid grid-cols-1 gap-6 border-t border-rule pt-8">
            <div>
              <p className="label-caps tabular-nums mb-2">Step {step.number}</p>
              <h3 className="font-display text-lg text-ink mb-2">{step.title}</h3>
              <p className="text-base text-ink-secondary max-w-[46ch]">{step.body}</p>
            </div>
            <div>{step.visual}</div>
          </div>
        ))}
      </div>
    );
  }

  return (
    <div
      ref={containerRef}
      className={`relative ${className}`}
      style={{ height: `${steps.length * 85}vh` }}
    >
      <div className="sticky top-20 grid grid-cols-12 gap-10 items-center py-8">
        <div className="col-span-5 flex gap-6">
          <div className="relative w-px bg-rule shrink-0 self-stretch" aria-hidden="true">
            <div
              className="w-px h-full bg-cyan origin-top transition-transform duration-150"
              style={{ transform: `scaleY(${Math.max(0.08, progress)})` }}
            />
          </div>
          <ol className="space-y-8 flex-1">
            {steps.map((step, index) => {
              const isActive = index === activeIndex;
              return (
                <li
                  key={step.id}
                  className="transition-opacity duration-300"
                  style={{ opacity: isActive ? 1 : 0.38 }}
                >
                  <span
                    className={`font-mono text-label block mb-1 tabular-nums ${
                      isActive ? 'text-cyan' : 'text-ink-muted'
                    }`}
                  >
                    {step.number}
                  </span>
                  <h3 className="font-display text-[28px] leading-[1.12] tracking-[-0.02em] text-ink mb-2">
                    {step.title}
                  </h3>
                  <p className="text-base text-ink-secondary max-w-[40ch]">{step.body}</p>
                </li>
              );
            })}
          </ol>
        </div>

        <div className="col-span-7 relative min-h-[340px]">
          {steps.map((step, index) => {
            const isActive = index === activeIndex;
            return (
              <div
                key={step.id}
                aria-hidden={!isActive}
                className="transition-[opacity,transform] duration-500 ease-out"
                style={{
                  position: index === 0 ? 'relative' : 'absolute',
                  inset: index === 0 ? undefined : 0,
                  opacity: isActive ? 1 : 0,
                  transform: isActive ? 'translateY(0)' : 'translateY(8px)',
                  pointerEvents: isActive ? 'auto' : 'none',
                }}
              >
                {step.visual}
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}
