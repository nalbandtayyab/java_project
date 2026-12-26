import { useEffect, useState } from 'react';
import { applyTheme, getStoredTheme, type Theme } from '@/theme/theme';

export function ThemeToggle() {
  const [theme, setTheme] = useState<Theme>(() => getStoredTheme());

  useEffect(() => {
    applyTheme(theme);
  }, [theme]);

  const next: Theme = theme === 'dark' ? 'light' : 'dark';

  return (
    <button
      type="button"
      onClick={() => setTheme(next)}
      aria-label={`Switch to ${next} theme`}
      className="font-mono text-xs text-ink-secondary hover:text-ink px-2 py-1 border border-rule rounded transition-colors"
    >
      {theme === 'dark' ? 'Light' : 'Dark'}
    </button>
  );
}
