import type { ReactNode } from 'react';

interface FieldWrapperProps {
  id: string;
  label: string;
  hint?: string;
  error?: string;
  locked?: boolean;
  children: ReactNode;
}

export function FieldWrapper({ id, label, hint, error, locked, children }: FieldWrapperProps) {
  const descriptionId = error ? `${id}-error` : hint ? `${id}-hint` : undefined;

  return (
    <div className="flex flex-col gap-1.5">
      <div className="flex items-center justify-between gap-2">
        <label htmlFor={id} className="text-xs font-medium text-ink-secondary">
          {label}
        </label>
        {locked ? <span className="label-caps">Locked</span> : null}
      </div>
      {children}
      {error ? (
        <p id={descriptionId} role="alert" className="text-xs text-danger">
          {error}
        </p>
      ) : hint ? (
        <p id={descriptionId} className="text-xs text-ink-muted">
          {hint}
        </p>
      ) : null}
    </div>
  );
}
