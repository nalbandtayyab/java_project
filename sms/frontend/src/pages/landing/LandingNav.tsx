import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '@/auth/AuthContext';
import { CloseIcon } from '@/components/ui';
import { ThemeToggle } from '@/theme/ThemeToggle';

const ANCHORS = [
  { href: '#features', label: 'Features' },
  { href: '#roles', label: 'Roles' },
  { href: '#security', label: 'Security' },
];

const FOCUSABLE = 'a[href], button:not([disabled])';

export function LandingNav() {
  const { user } = useAuth();
  const [scrolled, setScrolled] = useState(false);
  const [menuOpen, setMenuOpen] = useState(false);
  const panelRef = useRef<HTMLDivElement>(null);
  const triggerRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 8);
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  useEffect(() => {
    if (!menuOpen) {
      return;
    }
    const prevOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';

    const panel = panelRef.current;
    const focusables = panel ? Array.from(panel.querySelectorAll<HTMLElement>(FOCUSABLE)) : [];
    focusables[0]?.focus();

    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        event.preventDefault();
        setMenuOpen(false);
        return;
      }
      if (event.key === 'Tab' && panel) {
        const items = Array.from(panel.querySelectorAll<HTMLElement>(FOCUSABLE));
        const first = items[0];
        const last = items[items.length - 1];
        if (!first || !last) return;
        if (event.shiftKey && document.activeElement === first) {
          event.preventDefault();
          last.focus();
        } else if (!event.shiftKey && document.activeElement === last) {
          event.preventDefault();
          first.focus();
        }
      }
    };

    document.addEventListener('keydown', onKeyDown);
    return () => {
      document.removeEventListener('keydown', onKeyDown);
      document.body.style.overflow = prevOverflow;
      triggerRef.current?.focus();
    };
  }, [menuOpen]);

  const dashboardPath = user?.role === 'admin' ? '/admin' : '/student';

  return (
    <header
      className={`sticky top-0 z-40 h-14 transition-colors duration-200 ${
        scrolled ? 'bg-surface border-b border-rule' : 'bg-bg border-b border-transparent'
      }`}
    >
      <div className="max-w-content mx-auto h-full px-6 flex items-center justify-between gap-4">
        <Link to="/" className="font-display text-[22px] tracking-[-0.02em] text-ink hover:text-ink">
          Student Ledger
        </Link>

        <nav aria-label="Primary" className="hidden md:flex items-center gap-6">
          {ANCHORS.map((item) => (
            <a
              key={item.href}
              href={item.href}
              className="text-xs text-ink-secondary hover:text-ink transition-colors"
            >
              {item.label}
            </a>
          ))}
          <ThemeToggle />
          {user ? (
            <Link
              to={dashboardPath}
              className="inline-flex items-center h-8 px-3 rounded bg-indigo text-indigo-ink text-xs font-medium hover:bg-indigo-hover transition-colors"
            >
              Go to dashboard
            </Link>
          ) : (
            <>
              <Link to="/login" className="text-xs text-ink-secondary hover:text-ink transition-colors">
                Log in
              </Link>
              <Link
                to="/register"
                className="inline-flex items-center h-8 px-3 rounded bg-indigo text-indigo-ink text-xs font-medium hover:bg-indigo-hover transition-colors"
              >
                Register
              </Link>
            </>
          )}
        </nav>

        <div className="flex md:hidden items-center gap-2">
          <ThemeToggle />
          <button
            ref={triggerRef}
            type="button"
            aria-expanded={menuOpen}
            aria-controls="landing-mobile-menu"
            aria-label="Open menu"
            onClick={() => setMenuOpen(true)}
            className="font-mono text-xs text-ink-secondary hover:text-ink px-2 py-1 border border-rule rounded"
          >
            Menu
          </button>
        </div>
      </div>

      {menuOpen ? (
        <div
          id="landing-mobile-menu"
          ref={panelRef}
          role="dialog"
          aria-modal="true"
          aria-label="Navigation menu"
          className="fixed inset-0 z-50 bg-bg border-t border-rule flex flex-col px-6 py-4 md:hidden"
        >
          <div className="flex items-center justify-between h-10 border-b border-rule pb-4">
            <span className="font-display text-[22px] text-ink">Student Ledger</span>
            <button
              type="button"
              onClick={() => setMenuOpen(false)}
              aria-label="Close menu"
              className="text-ink-muted hover:text-ink p-1"
            >
              <CloseIcon />
            </button>
          </div>
          <nav className="flex flex-col gap-1 pt-6">
            {ANCHORS.map((item) => (
              <a
                key={item.href}
                href={item.href}
                onClick={() => setMenuOpen(false)}
                className="py-3 border-b border-rule text-base text-ink-secondary hover:text-ink"
              >
                {item.label}
              </a>
            ))}
            <div className="flex flex-col gap-3 pt-6">
              {user ? (
                <Link
                  to={dashboardPath}
                  onClick={() => setMenuOpen(false)}
                  className="inline-flex items-center justify-center h-10 rounded bg-indigo text-indigo-ink text-base font-medium hover:bg-indigo-hover"
                >
                  Go to dashboard
                </Link>
              ) : (
                <>
                  <Link
                    to="/register"
                    onClick={() => setMenuOpen(false)}
                    className="inline-flex items-center justify-center h-10 rounded bg-indigo text-indigo-ink text-base font-medium hover:bg-indigo-hover"
                  >
                    Register
                  </Link>
                  <Link
                    to="/login"
                    onClick={() => setMenuOpen(false)}
                    className="inline-flex items-center justify-center h-10 rounded border border-rule-strong text-ink text-base font-medium hover:bg-surface"
                  >
                    Log in
                  </Link>
                </>
              )}
            </div>
          </nav>
        </div>
      ) : null}
    </header>
  );
}
