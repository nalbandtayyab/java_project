import { lazy, Suspense } from 'react';
import { HeroSection } from './HeroSection';
import { LandingNav } from './LandingNav';

const HowItWorksSection = lazy(() =>
  import('./HowItWorksSection').then((m) => ({ default: m.HowItWorksSection })),
);
const FeaturesSection = lazy(() =>
  import('./FeaturesSection').then((m) => ({ default: m.FeaturesSection })),
);
const RolesSection = lazy(() =>
  import('./RolesSection').then((m) => ({ default: m.RolesSection })),
);
const SecuritySection = lazy(() =>
  import('./SecuritySection').then((m) => ({ default: m.SecuritySection })),
);
const StackSection = lazy(() =>
  import('./StackSection').then((m) => ({ default: m.StackSection })),
);
const FaqSection = lazy(() =>
  import('./FaqSection').then((m) => ({ default: m.FaqSection })),
);
const FinalCtaSection = lazy(() =>
  import('./FinalCtaSection').then((m) => ({ default: m.FinalCtaSection })),
);
const LandingFooter = lazy(() =>
  import('./LandingFooter').then((m) => ({ default: m.LandingFooter })),
);

function SectionFallback() {
  return <div className="max-w-content mx-auto px-6 py-12 border-t border-rule" aria-hidden="true" />;
}

export function LandingPage() {
  return (
    <div className="min-h-screen flex flex-col bg-bg text-ink">
      <a
        href="#main-content"
        className="sr-only focus:not-sr-only focus:fixed focus:top-2 focus:left-2 focus:z-50 focus:px-3 focus:py-2 focus:bg-surface focus:text-ink focus:border focus:border-cyan focus:rounded"
      >
        Skip to content
      </a>

      <LandingNav />

      <main id="main-content" className="flex-1">
        <HeroSection />
        <Suspense fallback={<SectionFallback />}>
          <HowItWorksSection />
          <FeaturesSection />
          <RolesSection />
          <SecuritySection />
          <StackSection />
          <FaqSection />
          <FinalCtaSection />
        </Suspense>
      </main>

      <Suspense fallback={null}>
        <LandingFooter />
      </Suspense>
    </div>
  );
}

export default LandingPage;
