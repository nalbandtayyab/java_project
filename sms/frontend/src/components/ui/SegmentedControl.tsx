import { useRef } from 'react';

export interface SegmentedOption<T extends string> {
  value: T;
  label: string;
}

interface SegmentedControlProps<T extends string> {
  name: string;
  label: string;
  value: T;
  onChange: (next: T) => void;
  options: ReadonlyArray<SegmentedOption<T>>;
  disabled?: boolean;
}

/**
 * Keyboard-accessible segmented radio group (ArrowLeft/Right/Up/Down moves selection).
 */
export function SegmentedControl<T extends string>({
  name,
  label,
  value,
  onChange,
  options,
  disabled = false,
}: SegmentedControlProps<T>) {
  const refs = useRef<Array<HTMLButtonElement | null>>([]);

  const handleKeyDown = (index: number, event: React.KeyboardEvent<HTMLButtonElement>) => {
    if (disabled) return;
    let nextIndex = -1;
    if (event.key === 'ArrowRight' || event.key === 'ArrowDown') {
      nextIndex = (index + 1) % options.length;
    } else if (event.key === 'ArrowLeft' || event.key === 'ArrowUp') {
      nextIndex = (index - 1 + options.length) % options.length;
    }
    if (nextIndex >= 0) {
      event.preventDefault();
      const option = options[nextIndex];
      if (option) {
        onChange(option.value);
        refs.current[nextIndex]?.focus();
      }
    }
  };

  return (
    <div className="flex flex-col gap-1.5">
      <span className="text-xs font-medium text-ink-secondary">{label}</span>
      <div
        role="radiogroup"
        aria-label={label}
        data-name={name}
        className="grid grid-cols-2 border border-rule-strong rounded p-0.5 bg-bg"
      >
        {options.map((opt, idx) => {
          const checked = opt.value === value;
          return (
            <button
              key={opt.value}
              ref={(el) => {
                refs.current[idx] = el;
              }}
              type="button"
              role="radio"
              aria-checked={checked}
              tabIndex={checked ? 0 : -1}
              disabled={disabled}
              onClick={() => onChange(opt.value)}
              onKeyDown={(e) => handleKeyDown(idx, e)}
              className={`h-8 rounded-sm text-xs font-medium transition-colors disabled:opacity-50 ${
                checked ? 'bg-indigo text-indigo-ink' : 'text-ink-secondary hover:text-ink'
              }`}
            >
              {opt.label}
            </button>
          );
        })}
      </div>
    </div>
  );
}
