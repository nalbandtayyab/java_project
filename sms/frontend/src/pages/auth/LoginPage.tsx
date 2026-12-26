import { useEffect, useRef, useState } from 'react';
import { zodResolver } from '@hookform/resolvers/zod';
import axios from 'axios';
import { Controller, useForm } from 'react-hook-form';
import { Link, Navigate, useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import { getCsrf } from '@/api/auth';
import { extractApiError } from '@/api/client';
import type { Role } from '@/api/types';
import { useAuth } from '@/auth/AuthContext';
import { Button, Input, SegmentedControl } from '@/components/ui';
import { loginSchema, type LoginFormValues } from '@/validation/studentSchema';
import { AuthBanner } from './components/AuthBanner';
import { PasswordField } from './components/PasswordField';

const ROLE_OPTIONS = [
  { value: 'student' as const, label: 'Student' },
  { value: 'admin' as const, label: 'Admin' },
];

function formatCountdown(totalSeconds: number): string {
  const mins = Math.floor(totalSeconds / 60);
  const secs = totalSeconds % 60;
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}

export function LoginPage() {
  const { user, loading, login: authLogin } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [searchParams] = useSearchParams();
  const headingRef = useRef<HTMLHeadingElement>(null);

  const [banner, setBanner] = useState<{ tone: 'error' | 'info'; text: string } | null>(null);
  const [lockSeconds, setLockSeconds] = useState(0);

  const {
    register,
    control,
    handleSubmit,
    setValue,
    setFocus,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
    mode: 'onBlur',
    reValidateMode: 'onChange',
    defaultValues: {
      role: 'student',
      username: '',
      password: '',
      remember: false,
    },
  });

  useEffect(() => {
    document.title = 'Log in · Student Ledger';
    headingRef.current?.focus();
  }, []);

  // Fetch CSRF token and optional remembered username from backend (never reads HttpOnly cookie in JS).
  useEffect(() => {
    let active = true;
    getCsrf()
      .then((res) => {
        if (active && res.rememberedUsername) {
          setValue('username', res.rememberedUsername);
          setValue('remember', true);
        }
      })
      .catch(() => {
        /* CSRF will be retried on submit */
      });
    return () => {
      active = false;
    };
  }, [setValue]);

  useEffect(() => {
    if (lockSeconds <= 0) {
      return;
    }
    const timer = window.setInterval(() => {
      setLockSeconds((prev) => (prev <= 1 ? 0 : prev - 1));
    }, 1000);
    return () => window.clearInterval(timer);
  }, [lockSeconds]);

  if (!loading && user) {
    return <Navigate to={user.role === 'admin' ? '/admin' : '/student'} replace />;
  }

  const infoMessage =
    searchParams.get('registered') === '1'
      ? 'Account created. Log in below.'
      : searchParams.get('logout') === '1'
        ? 'You have been logged out.'
        : searchParams.get('expired') === '1'
          ? 'Your session expired. Log in again.'
          : null;

  const isLocked = lockSeconds > 0;
  const lockMinutes = Math.max(1, Math.ceil(lockSeconds / 60));

  const onSubmit = async (values: LoginFormValues) => {
    setBanner(null);
    try {
      const response = await authLogin({
        role: values.role,
        username: values.username.trim(),
        password: values.password,
        remember: Boolean(values.remember),
      });

      const from = (location.state as { from?: string } | null)?.from;
      const roleHome = response.role === 'admin' ? '/admin' : '/student';
      const target =
        from && isPathAllowedForRole(from, response.role) ? from : roleHome;
      navigate(target, { replace: true });
    } catch (err) {
      if (axios.isAxiosError(err)) {
        const status = err.response?.status;
        if (status === 401) {
          setValue('password', '');
          setBanner({ tone: 'error', text: 'Invalid credentials.' });
          window.requestAnimationFrame(() => setFocus('password'));
          return;
        }
        if (status === 429) {
          const retryHeader = err.response?.headers?.['retry-after'];
          const parsedHeader = retryHeader ? Number.parseInt(String(retryHeader), 10) : NaN;
          const seconds = Number.isFinite(parsedHeader) && parsedHeader > 0 ? parsedHeader : 15 * 60;
          setLockSeconds(seconds);
          setValue('password', '');
          return;
        }
        const apiErr = extractApiError(err);
        if (status && status < 500 && apiErr?.message) {
          setBanner({ tone: 'error', text: apiErr.message });
          return;
        }
      }
      setBanner({ tone: 'error', text: 'Could not reach the server. Try again.' });
    }
  };

  return (
    <div className="max-w-[420px]">
      <p className="label-caps mb-2">Log in</p>
      <h1
        ref={headingRef}
        tabIndex={-1}
        className="font-display text-display text-ink mb-2 focus:outline-none"
      >
        Sign in to your account
      </h1>
      <p className="text-base text-ink-secondary mb-7">
        Choose your role and enter your username and password.
      </p>

      {isLocked ? (
        <AuthBanner tone="error">
          {`Too many failed attempts. Try again in ${lockMinutes} minute${lockMinutes === 1 ? '' : 's'}.`}
        </AuthBanner>
      ) : banner ? (
        <AuthBanner tone={banner.tone}>{banner.text}</AuthBanner>
      ) : infoMessage ? (
        <AuthBanner tone="info">{infoMessage}</AuthBanner>
      ) : null}

      <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-5">
        <Controller
          control={control}
          name="role"
          render={({ field }) => (
            <SegmentedControl
              name="role"
              label="Account role"
              value={field.value}
              onChange={field.onChange}
              options={ROLE_OPTIONS}
              disabled={isSubmitting || isLocked}
            />
          )}
        />

        <Input
          id="login-username"
          label="Username"
          autoComplete="username"
          disabled={isSubmitting || isLocked}
          error={errors.username?.message}
          {...register('username')}
        />

        <PasswordField
          id="login-password"
          label="Password"
          autoComplete="current-password"
          disabled={isSubmitting || isLocked}
          error={errors.password?.message}
          {...register('password')}
        />

        <label className="inline-flex items-center gap-2 text-xs text-ink-secondary cursor-pointer select-none">
          <input
            type="checkbox"
            disabled={isSubmitting || isLocked}
            className="w-3.5 h-3.5 accent-indigo rounded-sm"
            {...register('remember')}
          />
          Remember username
        </label>

        <div className="pt-1 flex items-center gap-4">
          <Button
            type="submit"
            variant="primary"
            loading={isSubmitting}
            disabled={isLocked}
          >
            Log in
          </Button>
          {isLocked ? (
            <span className="font-mono text-xs text-ink-muted tabular-nums">
              Locked {formatCountdown(lockSeconds)}
            </span>
          ) : null}
        </div>
      </form>

      <div className="mt-8 pt-5 border-t border-rule flex flex-wrap items-center gap-x-5 gap-y-2 text-xs text-ink-muted">
        <span>
          No account?{' '}
          <Link to="/register" className="text-indigo hover:text-indigo-hover underline">
            Register
          </Link>
        </span>
        <Link to="/" className="text-ink-muted hover:text-ink">
          Back to home
        </Link>
      </div>

      {import.meta.env.DEV ? (
        <div className="mt-6 pt-4 border-t border-rule">
          <p className="label-caps mb-2">Demo accounts (dev only)</p>
          <div className="flex flex-wrap items-center gap-2">
            <Button
              type="button"
              variant="secondary"
              size="sm"
              disabled={isSubmitting || isLocked}
              onClick={() => {
                setBanner(null);
                setValue('role', 'admin', { shouldValidate: true });
                setValue('username', 'admin', { shouldValidate: true });
                setValue('password', 'Admin@123', { shouldValidate: true });
              }}
            >
              Fill admin
            </Button>
            <Button
              type="button"
              variant="secondary"
              size="sm"
              disabled={isSubmitting || isLocked}
              onClick={() => {
                setBanner(null);
                setValue('role', 'student', { shouldValidate: true });
                setValue('username', 'aarav01', { shouldValidate: true });
                setValue('password', 'Student@123', { shouldValidate: true });
              }}
            >
              Fill student
            </Button>
          </div>
          <p className="mt-2 font-mono text-[11px] text-ink-muted">
            admin / Admin@123 &middot; aarav01 / Student@123
          </p>
        </div>
      ) : null}
    </div>
  );
}

function isPathAllowedForRole(path: string, role: Role): boolean {
  if (role === 'admin') {
    return path === '/admin' || path.startsWith('/admin/');
  }
  return path === '/student' || path.startsWith('/student/');
}

export default LoginPage;
