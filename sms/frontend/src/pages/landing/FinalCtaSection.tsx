import { Link } from 'react-router-dom';
import { Reveal } from '@/motion';

export function FinalCtaSection() {
  return (
    <section className="max-w-content mx-auto px-6 py-20 md:py-28 border-t border-rule">
      <Reveal>
        <h2 className="font-display text-[40px] md:text-[54px] leading-[1.05] tracking-[-0.03em] text-ink max-w-2xl mb-8">
          Open a student account or sign in to the directory.
        </h2>
        <div className="flex flex-wrap items-center gap-4">
          <Link
            to="/register"
            className="inline-flex items-center h-10 px-5 rounded bg-indigo text-indigo-ink text-base font-medium hover:bg-indigo-hover transition-colors"
          >
            Register
          </Link>
          <Link
            to="/login"
            className="text-base text-ink-secondary hover:text-ink underline underline-offset-4 transition-colors"
          >
            Log in
          </Link>
        </div>
      </Reveal>
    </section>
  );
}
