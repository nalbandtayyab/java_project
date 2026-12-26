import { Reveal } from '@/motion';

const MEASURES = [
  {
    name: 'BCrypt password hashing',
    detail: 'Passwords are salted and hashed before insert; plain values are never persisted or returned.',
  },
  {
    name: 'Session auth with ID regeneration',
    detail: 'Login invalidates any prior session, issues a fresh session ID, and expires after 15 minutes.',
  },
  {
    name: 'CSRF token on every write',
    detail: 'A per-session token is sent in X-CSRF-Token and verified on every non-GET request and login.',
  },
  {
    name: 'Login rate limiting',
    detail: 'Five consecutive failed attempts per IP and username lock sign-in for 15 minutes.',
  },
  {
    name: 'Parameterized SQL',
    detail: 'All JDBC queries use PreparedStatement bindings; sort columns and directions are whitelisted.',
  },
  {
    name: 'Security headers',
    detail: 'Responses include X-Content-Type-Options, X-Frame-Options, Referrer-Policy, and API CSP.',
  },
];

export function SecuritySection() {
  return (
    <section id="security" className="max-w-content mx-auto px-6 py-16 md:py-24 border-t border-rule scroll-mt-14">
      <div className="mb-10">
        <p className="label-caps mb-3">Security</p>
        <h2 className="font-display text-[36px] md:text-[44px] leading-[1.06] tracking-[-0.025em] text-ink max-w-xl">
          Controls implemented in the request path.
        </h2>
      </div>

      <dl className="grid grid-cols-1 md:grid-cols-2 gap-x-12 border-t border-rule-strong">
        {MEASURES.map((item, idx) => (
          <Reveal key={item.name} staggerIndex={idx % 2}>
            <div className="py-5 border-b border-rule">
              <dt className="text-base font-medium text-ink mb-1">{item.name}</dt>
              <dd className="text-base text-ink-secondary max-w-[52ch]">{item.detail}</dd>
            </div>
          </Reveal>
        ))}
      </dl>
    </section>
  );
}
