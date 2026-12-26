export function StackSection() {
  return (
    <section className="max-w-content mx-auto px-6 py-10 border-t border-rule">
      <div className="flex flex-col sm:flex-row sm:items-baseline gap-2 sm:gap-6">
        <span className="label-caps shrink-0">Stack</span>
        <p className="font-mono text-xs text-ink-secondary tracking-[0.02em]">
          Java 17 &middot; Spring &middot; JDBC &middot; MySQL &middot; React &middot; TypeScript &middot; Vite &middot; Tailwind
        </p>
      </div>
    </section>
  );
}
