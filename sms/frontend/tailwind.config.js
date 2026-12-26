/** @type {import('tailwindcss').Config} */
export default {
  darkMode: ['class', '[data-theme="dark"]'],
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    borderRadius: {
      none: '0px',
      sm: '4px',
      DEFAULT: '4px',
      md: '6px',
      full: '9999px',
    },
    extend: {
      fontFamily: {
        display: ['"Instrument Serif"', 'Georgia', 'serif'],
        sans: ['"Geist Sans"', '"Geist"', 'system-ui', 'sans-serif'],
        mono: ['"Geist Mono"', 'ui-monospace', 'SFMono-Regular', 'monospace'],
      },
      fontSize: {
        label: ['11px', { lineHeight: '1.3', letterSpacing: '0.08em' }],
        xs: ['12px', { lineHeight: '1.4' }],
        base: ['14px', { lineHeight: '1.5' }],
        lg: ['18px', { lineHeight: '1.35', letterSpacing: '-0.01em' }],
        display: ['40px', { lineHeight: '1.05', letterSpacing: '-0.025em' }],
      },
      colors: {
        bg: 'var(--bg)',
        surface: 'var(--surface)',
        'surface-hover': 'var(--surface-hover)',
        rule: 'var(--rule)',
        'rule-strong': 'var(--rule-strong)',
        ink: 'var(--ink)',
        'ink-secondary': 'var(--ink-secondary)',
        'ink-muted': 'var(--ink-muted)',
        indigo: {
          DEFAULT: 'var(--indigo)',
          hover: 'var(--indigo-hover)',
          ink: 'var(--indigo-ink)',
        },
        cyan: {
          DEFAULT: 'var(--cyan)',
        },
        danger: 'var(--danger)',
        success: 'var(--success)',
      },
      maxWidth: {
        content: '1100px',
      },
      transitionDuration: {
        DEFAULT: '140ms',
      },
    },
  },
  plugins: [],
};
