const FAQS = [
  {
    q: 'Who can register?',
    a: 'Students can self-register from /register. Admin accounts are seeded via Flyway from environment variables and cannot be created publicly.',
  },
  {
    q: 'What can a student edit?',
    a: 'Only their mobile number and address. Name, age, gender, email, course, and username are locked and can only be updated by an admin.',
  },
  {
    q: 'How are passwords stored?',
    a: 'Every password is salted and hashed with BCrypt before being written to MySQL. Plain-text passwords are never stored or logged.',
  },
  {
    q: 'What happens after repeated failed logins?',
    a: 'After 5 failed attempts for the same IP and username combination, login is locked for 15 minutes and returns a generic error message.',
  },
  {
    q: 'Can an admin see student passwords?',
    a: 'No. Password hashes are never included in API responses or DTOs. On edit, leaving the password field blank keeps the existing hash untouched.',
  },
];

export function FaqSection() {
  return (
    <section className="max-w-content mx-auto px-6 py-16 md:py-24 border-t border-rule">
      <div className="grid grid-cols-1 md:grid-cols-12 gap-8">
        <div className="md:col-span-4">
          <p className="label-caps mb-3">FAQ</p>
          <h2 className="font-display text-[36px] leading-[1.06] tracking-[-0.025em] text-ink">
            Common questions.
          </h2>
        </div>

        <div className="md:col-span-8 border-t border-rule-strong">
          {FAQS.map((item) => (
            <details key={item.q} className="group border-b border-rule py-4">
              <summary className="cursor-pointer list-none flex items-center justify-between gap-4 text-base font-medium text-ink hover:text-indigo transition-colors">
                <span>{item.q}</span>
                <span className="font-mono text-xs text-ink-muted shrink-0 group-open:hidden">+</span>
                <span className="font-mono text-xs text-cyan shrink-0 hidden group-open:inline">&minus;</span>
              </summary>
              <p className="mt-3 text-base text-ink-secondary max-w-[60ch]">{item.a}</p>
            </details>
          ))}
        </div>
      </div>
    </section>
  );
}
