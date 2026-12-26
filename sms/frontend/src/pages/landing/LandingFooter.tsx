import { Link } from 'react-router-dom';

export function LandingFooter() {
  const year = new Date().getFullYear();

  return (
    <footer className="border-t border-rule py-8">
      <div className="max-w-content mx-auto px-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4 text-xs text-ink-muted">
        <div className="flex items-center gap-4">
          <span className="font-display text-[18px] text-ink">Student Ledger</span>
          <span className="font-mono tabular-nums">{year}</span>
        </div>

        <nav aria-label="Footer" className="flex flex-wrap items-center gap-5">
          <a href="#features" className="text-ink-muted hover:text-ink transition-colors">
            Features
          </a>
          <a href="#roles" className="text-ink-muted hover:text-ink transition-colors">
            Roles
          </a>
          <a href="#security" className="text-ink-muted hover:text-ink transition-colors">
            Security
          </a>
          <Link to="/login" className="text-ink-muted hover:text-ink transition-colors">
            Log in
          </Link>
          <Link to="/register" className="text-ink-muted hover:text-ink transition-colors">
            Register
          </Link>
        </nav>
      </div>
    </footer>
  );
}
