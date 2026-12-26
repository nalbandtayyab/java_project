import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import type { Student } from '@/api/types';
import { Table, type TableColumn } from '@/components/ui';
import { useReducedMotion, useScrollProgress } from '@/motion';
import { SAMPLE_STUDENTS } from './sampleData';

const previewColumns: TableColumn<Student>[] = [
  { key: 'id', label: 'ID', mono: true, render: (row) => `#${row.studentId}` },
  { key: 'name', label: 'Name', render: (row) => <span className="text-ink">{row.name}</span> },
  { key: 'course', label: 'Course', render: (row) => row.course },
  { key: 'gender', label: 'Gender', render: (row) => row.gender },
  { key: 'mobile', label: 'Mobile', mono: true, render: (row) => row.mobile },
];

export function HeroSection() {
  const reduced = useReducedMotion();
  const heroRef = useRef<HTMLElement>(null);
  const progress = useScrollProgress(heroRef);
  const [mounted, setMounted] = useState(reduced);
  const [isDesktop, setIsDesktop] = useState<boolean>(() => {
    if (typeof window === 'undefined' || !window.matchMedia) return true;
    return window.matchMedia('(min-width: 768px)').matches;
  });

  useEffect(() => {
    if (reduced) {
      setMounted(true);
      return;
    }
    const raf = window.requestAnimationFrame(() => setMounted(true));
    return () => window.cancelAnimationFrame(raf);
  }, [reduced]);

  useEffect(() => {
    if (typeof window === 'undefined' || !window.matchMedia) return;
    const mq = window.matchMedia('(min-width: 768px)');
    const onChange = (e: MediaQueryListEvent) => setIsDesktop(e.matches);
    setIsDesktop(mq.matches);
    mq.addEventListener('change', onChange);
    return () => mq.removeEventListener('change', onChange);
  }, []);

  // Slight parallax up to 24px on desktop only; zero under reduced motion.
  const shiftY = reduced || !isDesktop ? 0 : Math.round(progress * 24);

  return (
    <section ref={heroRef} className="max-w-content mx-auto px-6 pt-14 md:pt-20 pb-16 md:pb-24">
      <div className="max-w-3xl">
        <p className="label-caps mb-4">Academic record ledger</p>
        <h1 className="font-display text-[44px] sm:text-[58px] md:text-[68px] leading-[1.02] tracking-[-0.03em] text-ink">
          <span className="motion-mask-line block">
            <span className={`motion-mask-inner ${mounted ? 'is-visible' : ''}`}>
              Student records,
            </span>
          </span>
          <span className="motion-mask-line block">
            <span
              className={`motion-mask-inner ${mounted ? 'is-visible' : ''}`}
              style={!reduced ? { transitionDelay: '90ms' } : undefined}
            >
              kept with strict boundaries.
            </span>
          </span>
        </h1>

        <p className="mt-6 text-base md:text-[16px] text-ink-secondary max-w-[54ch] leading-[1.55]">
          Admins manage enrollment, search, sorting, and audit history. Students register once and
          update only their own mobile number and address.
        </p>

        <div className="mt-8 flex flex-wrap items-center gap-3">
          <Link
            to="/register"
            className="inline-flex items-center h-9 px-4 rounded bg-indigo text-indigo-ink text-base font-medium hover:bg-indigo-hover transition-colors"
          >
            Register
          </Link>
          <Link
            to="/login"
            className="inline-flex items-center h-9 px-4 rounded border border-rule-strong text-ink text-base font-medium hover:bg-surface-hover transition-colors"
          >
            Log in
          </Link>
        </div>
      </div>

      {/* Non-interactive miniature of the real Table component */}
      <div
        aria-hidden="true"
        className="mt-12 md:mt-16 border-t border-b border-rule-strong bg-surface px-4 sm:px-6 pt-4 pb-2 min-h-[312px] pointer-events-none select-none transition-transform duration-150"
        style={shiftY > 0 ? { transform: `translateY(-${shiftY}px)` } : undefined}
      >
        <div className="flex items-center justify-between border-b border-rule pb-3 mb-2">
          <span className="label-caps">Admin directory preview</span>
          <span className="label-caps">Sample data — 6 rows</span>
        </div>
        <Table
          columns={previewColumns}
          rows={SAMPLE_STUDENTS}
          getRowKey={(row) => row.studentId}
          sort="id"
          dir="asc"
        />
      </div>
    </section>
  );
}
