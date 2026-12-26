import { Component, type ErrorInfo, type ReactNode } from 'react';

interface State {
  hasError: boolean;
}

export class ErrorBoundary extends Component<{ children: ReactNode }, State> {
  state: State = { hasError: false };

  static getDerivedStateFromError(): State {
    return { hasError: true };
  }

  componentDidCatch(_error: Error, _info: ErrorInfo) {
    /* Intentional: keep UI clean without exposing error internals */
  }

  render() {
    if (this.state.hasError) {
      return (
        <main className="min-h-screen flex items-center justify-center px-6 bg-bg text-ink">
          <div className="max-w-md w-full border-t border-rule-strong pt-6">
            <p className="label-caps mb-2">Application error</p>
            <h1 className="font-display text-display mb-3">Something broke.</h1>
            <p className="text-base text-ink-secondary mb-6">
              Reload the page to try again. If it keeps happening, check the server log.
            </p>
            <a
              href="/"
              className="inline-flex items-center h-9 px-4 rounded bg-indigo text-indigo-ink text-base font-medium hover:bg-indigo-hover"
            >
              Return home
            </a>
          </div>
        </main>
      );
    }
    return this.props.children;
  }
}
