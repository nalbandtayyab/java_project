import { useRef } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '@/auth/AuthContext';
import { usePageMeta } from '@/utils/usePageMeta';

export function ForbiddenPage() {
  const headingRef = useRef<HTMLHeadingElement>(null);
  usePageMeta('403 Forbidden', headingRef);
  const { user } = useAuth();

  const target = user?.role === 'admin' ? '/admin' : user?.role === 'student' ? '/student' : '/login';
  const label = user ? 'Go to dashboard' : 'Log in';

  return (
    <section className="max-w-content mx-auto px-6 py-20">
      <p className="label-caps mb-2">Forbidden</p>
      <h1
        ref={headingRef}
        tabIndex={-1}
        className="font-display text-[64px] leading-none text-ink mb-4 focus:outline-none tabular-nums"
      >
        403
      </h1>
      <p className="text-base text-ink-secondary mb-8 max-w-md">
        Your account does not have permission to open this page.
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

export default ForbiddenPage;
