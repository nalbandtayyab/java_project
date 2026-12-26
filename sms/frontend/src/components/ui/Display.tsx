import type { ReactNode } from 'react';

export function Skeleton({ className = 'h-4 w-full' }: { className?: string }) {
  return <div aria-hidden="true" className={`skeleton-bar ${className}`} />;
}

export function EmptyState({
  message,
  action,
}: {
  message: string;
  action?: ReactNode;
}) {
  return (
    <div className="border-t border-b border-rule py-10 text-left">
      <p className="text-base text-ink-secondary">{message}</p>
      {action ? <div className="mt-4">{action}</div> : null}
    </div>
  );
}

export function Tag({
  children,
  className = '',
}: {
  children: ReactNode;
  className?: string;
}) {
  return (
    <span
      className={`inline-block font-mono text-[11px] leading-none px-1.5 py-1 border border-rule rounded-full text-ink-secondary whitespace-nowrap ${className}`}
    >
      {children}
    </span>
  );
}
