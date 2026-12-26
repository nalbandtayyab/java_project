interface AuthBannerProps {
  tone: 'error' | 'info';
  children: string;
}

export function AuthBanner({ tone, children }: AuthBannerProps) {
  const toneClasses =
    tone === 'error'
      ? 'border-danger text-danger bg-surface'
      : 'border-rule-strong text-ink-secondary bg-surface';

  return (
    <div
      role={tone === 'error' ? 'alert' : 'status'}
      aria-live={tone === 'error' ? 'assertive' : 'polite'}
      className={`border rounded px-3.5 py-2.5 text-xs mb-5 transition-opacity duration-150 ${toneClasses}`}
    >
      {children}
    </div>
  );
}
