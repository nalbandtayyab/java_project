import { forwardRef, useState, type InputHTMLAttributes } from 'react';
import { EyeIcon, EyeOffIcon, FieldWrapper } from '@/components/ui';

export interface PasswordFieldProps extends Omit<InputHTMLAttributes<HTMLInputElement>, 'type'> {
  id: string;
  label: string;
  hint?: string;
  hintTone?: 'default' | 'success';
  error?: string;
}

export const PasswordField = forwardRef<HTMLInputElement, PasswordFieldProps>(function PasswordField(
  { id, label, hint, hintTone = 'default', error, className = '', ...rest },
  ref,
) {
  const [revealed, setRevealed] = useState(false);
  const describedBy = error ? `${id}-error` : hint ? `${id}-hint` : undefined;

  return (
    <FieldWrapper id={id} label={label} error={error}>
      <div className="relative">
        <input
          ref={ref}
          id={id}
          type={revealed ? 'text' : 'password'}
          aria-invalid={error ? 'true' : undefined}
          aria-describedby={describedBy}
          className={`w-full h-9 bg-surface text-ink border rounded pl-3 pr-10 text-base placeholder:text-ink-muted transition-colors disabled:opacity-60 disabled:cursor-not-allowed ${
            error ? 'border-danger' : 'border-rule-strong'
          } ${className}`}
          {...rest}
        />
        <button
          type="button"
          onClick={() => setRevealed((prev) => !prev)}
          aria-label={revealed ? 'Hide password' : 'Show password'}
          aria-pressed={revealed}
          disabled={rest.disabled}
          className="absolute right-2 top-1/2 -translate-y-1/2 text-ink-muted hover:text-ink p-1 rounded disabled:opacity-50"
        >
          {revealed ? <EyeOffIcon className="w-4 h-4" /> : <EyeIcon className="w-4 h-4" />}
        </button>
      </div>
      {!error && hint ? (
        <p
          id={`${id}-hint`}
          className={`text-xs ${hintTone === 'success' ? 'text-success' : 'text-ink-muted'}`}
        >
          {hint}
        </p>
      ) : null}
    </FieldWrapper>
  );
});
