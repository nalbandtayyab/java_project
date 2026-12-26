import { useRef } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '@/auth/AuthContext';
import { usePageMeta } from '@/utils/usePageMeta';

export function NotFoundPage() {
  const headingRef = useRef<HTMLHeadingElement>(null);
  usePageMeta('404 Not Found', headingRef);
  const { user } = useAuth();

  const target = user?.role === 'admin' ? '/admin' : user?.role === 'student' ? '/student' : '/';
  const label = user ? 'Go to dashboard' : 'Return home';

  return (
    <section className="max-w-content mx-auto px-6 py-20">
      <p className="label-caps mb-2">Not found</p>
      <h1
        ref={headingRef}
        tabIndex={-1}
        className="font-display text-[64px] leading-none text-ink mb-4 focus:outline-none tabular-nums"
      >
        404
      </h1>
      <p className="text-base text-ink-secondary mb-8 max-w-md">
        The page or student record you requested does not exist.
      </p>
      <Link
        to={target}
        className="inline-flex items-center h-9 px-4 rounded bg-indigo text-indigo-ink text-base font-medium hover:bg-indigo-hover"
      >
        {label}
      </Link>
    </section>
  );
}

export default NotFoundPage;
