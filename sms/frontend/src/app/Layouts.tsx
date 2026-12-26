import { useEffect, useState, type ReactNode } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '@/auth/AuthContext';
import { ThemeToggle } from '@/theme/ThemeToggle';

export function PublicLayout({ children }: { children?: ReactNode }) {
  const { user } = useAuth();
  const [scrolled, setScrolled] = useState(false);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 8);
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  return (
    <div className="min-h-screen flex flex-col bg-bg text-ink">
      <header
        className={`sticky top-0 z-40 h-14 bg-bg transition-colors ${
          scrolled ? 'border-b border-rule' : 'border-b border-transparent'
        }`}
      >
        <div className="max-w-content mx-auto h-full px-6 flex items-center justify-between gap-4">
          <Link to="/" className="font-display text-[22px] tracking-[-0.02em] text-ink hover:text-ink">
            Student Ledger
          </Link>

          <nav aria-label="Primary" className="flex items-center gap-5">
            <a href="/#features" className="hidden sm:inline text-xs text-ink-secondary hover:text-ink">
              Features
            </a>
            <a href="/#roles" className="hidden sm:inline text-xs text-ink-secondary hover:text-ink">
              Roles
            </a>
            <a href="/#security" className="hidden sm:inline text-xs text-ink-secondary hover:text-ink">
              Security
            </a>
            <ThemeToggle />
            {user ? (
              <Link
                to={user.role === 'admin' ? '/admin' : '/student'}
                className="inline-flex items-center h-8 px-3 rounded bg-indigo text-indigo-ink text-xs font-medium hover:bg-indigo-hover"
              >
                Go to dashboard
              </Link>
            ) : (
              <>
                <Link to="/login" className="text-xs text-ink-secondary hover:text-ink">
                  Log in
                </Link>
                <Link
                  to="/register"
                  className="inline-flex items-center h-8 px-3 rounded bg-indigo text-indigo-ink text-xs font-medium hover:bg-indigo-hover"
                >
                  Register
                </Link>
              </>
            )}
          </nav>
        </div>
      </header>

      <main className="flex-1">{children ?? <Outlet />}</main>

      <footer className="border-t border-rule py-8">
        <div className="max-w-content mx-auto px-6 flex flex-wrap items-center justify-between gap-4 text-xs text-ink-muted">
          <span className="font-display text-[17px] text-ink">Student Ledger</span>
          <div className="flex items-center gap-5">
            <Link to="/login" className="text-ink-muted hover:text-ink">
              Log in
            </Link>
            <Link to="/register" className="text-ink-muted hover:text-ink">
              Register
            </Link>
            <a href="/#security" className="text-ink-muted hover:text-ink">
              Security
            </a>
          </div>
        </div>
      </footer>
    </div>
  );
}

export function AuthLayout({ children }: { children?: ReactNode }) {
  return (
    <div className="min-h-screen flex flex-col bg-bg text-ink">
      <header className="h-14 border-b border-rule">
        <div className="max-w-content mx-auto h-full px-6 flex items-center justify-between">
          <Link to="/" className="font-display text-[22px] tracking-[-0.02em] text-ink hover:text-ink">
            Student Ledger
          </Link>
          <ThemeToggle />
        </div>
      </header>

      <main className="flex-1 max-w-content w-full mx-auto px-6 py-12 md:py-16">
        <div className="max-w-[640px]">{children ?? <Outlet />}</div>
      </main>
    </div>
  );
}

export function AppLayout({ role }: { role: 'admin' | 'student' }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const onLogout = async () => {
    await logout();
    navigate('/login?logout=1');
  };

  if (role === 'admin') {
    const linkClass = ({ isActive }: { isActive: boolean }) =>
      `block py-1.5 pl-3 text-base border-l-2 transition-colors ${
        isActive
          ? 'border-cyan text-ink font-medium'
          : 'border-transparent text-ink-secondary hover:text-ink'
      }`;

    return (
      <div className="min-h-screen bg-bg text-ink flex flex-col md:flex-row">
        <aside className="w-full md:w-52 shrink-0 border-b md:border-b-0 md:border-r border-rule px-5 py-5 flex md:flex-col justify-between gap-4">
          <div className="space-y-6">
            <Link to="/admin" className="block font-display text-[22px] tracking-[-0.02em] text-ink hover:text-ink">
              Student Ledger
            </Link>
            <nav aria-label="Admin navigation" className="flex flex-wrap md:flex-col gap-2 md:gap-1">
              <NavLink to="/admin" end className={linkClass}>
                Dashboard
              </NavLink>
              <NavLink to="/admin/students" className={linkClass}>
                Students
              </NavLink>
              <NavLink to="/admin/students/new" className={linkClass}>
                Add student
              </NavLink>
              <NavLink to="/admin/attendance" className={linkClass}>
                Attendance
              </NavLink>
              <NavLink to="/admin/technologies" className={linkClass}>
                Technologies
              </NavLink>
            </nav>
          </div>

          <div className="flex md:flex-col items-center md:items-start gap-3 md:border-t md:border-rule md:pt-4">
            <div className="hidden md:block">
              <p className="font-mono text-xs text-ink">{user?.username ?? 'admin'}</p>
              <p className="label-caps mt-0.5">Administrator</p>
            </div>
            <div className="flex items-center gap-3">
              <ThemeToggle />
              <button
                type="button"
                onClick={() => void onLogout()}
                className="text-xs text-ink-secondary hover:text-ink"
              >
                Log out
              </button>
            </div>
          </div>
        </aside>

        <main className="flex-1 min-w-0 max-w-content px-6 md:px-10 py-8 md:py-10">
          <Outlet />
        </main>
      </div>
    );
  }

  return (
    <div className="min-h-screen flex flex-col bg-bg text-ink">
      <header className="sticky top-0 z-40 h-14 bg-bg border-b border-rule">
        <div className="max-w-content mx-auto h-full px-6 flex items-center justify-between gap-4">
          <Link to="/student" className="font-display text-[22px] tracking-[-0.02em] text-ink hover:text-ink">
            Student Ledger
          </Link>
          <nav aria-label="Student navigation" className="flex items-center gap-5">
            <NavLink
              to="/student"
              end
              className={({ isActive }) =>
                `text-xs pb-0.5 border-b ${isActive ? 'border-cyan text-ink' : 'border-transparent text-ink-secondary hover:text-ink'}`
              }
            >
              Dashboard
            </NavLink>
            <NavLink
              to="/student/attendance"
              className={({ isActive }) =>
                `text-xs pb-0.5 border-b ${isActive ? 'border-cyan text-ink' : 'border-transparent text-ink-secondary hover:text-ink'}`
              }
            >
              Attendance
            </NavLink>
            <NavLink
              to="/student/profile"
              className={({ isActive }) =>
                `text-xs pb-0.5 border-b ${isActive ? 'border-cyan text-ink' : 'border-transparent text-ink-secondary hover:text-ink'}`
              }
            >
              Profile
            </NavLink>
            <ThemeToggle />
            <button
              type="button"
              onClick={() => void onLogout()}
              className="text-xs text-ink-secondary hover:text-ink"
            >
              Log out
            </button>
          </nav>
        </div>
      </header>

      <main className="flex-1 max-w-content w-full mx-auto px-6 py-8 md:py-10">
        <Outlet />
      </main>
    </div>
  );
}
