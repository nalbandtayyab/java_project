import { Reveal } from '@/motion';

const FEATURES = [
  {
    label: 'Role-based access',
    line1: 'Admins and students live in separate database tables with distinct session roles.',
    line2: 'A server filter rejects missing sessions with 401 and role mismatches with 403.',
  },
  {
    label: 'Search, sort and pagination',
    line1: 'Filter the directory by text or course, sort whitelisted columns, and page through results.',
    line2: 'Every filter value stays bound in a PreparedStatement and mirrors the URL query string.',
  },
  {
    label: 'Locked student fields',
    line1: 'Students read their own profile via session ID only, never a request parameter.',
    line2: 'Only mobile number and address accept updates; academic and identity fields stay locked.',
  },
  {
    label: 'Audit log',
    line1: 'Every student create, register, update, contact change, and delete writes an audit row.',
    line2: 'Each entry records the actor role, ID, username, action, target student, and timestamp.',
  },
  {
    label: 'Two-sided validation',
    line1: 'Zod validates forms immediately in the browser for age, email, mobile, gender, and username.',
    line2: 'Jakarta Bean Validation and MySQL CHECK constraints enforce the same rules on the server.',
  },
];

export function FeaturesSection() {
  return (
    <section id="features" className="max-w-content mx-auto px-6 py-16 md:py-24 border-t border-rule scroll-mt-14">
      <div className="mb-10">
        <p className="label-caps mb-3">Features</p>
        <h2 className="font-display text-[36px] md:text-[44px] leading-[1.06] tracking-[-0.025em] text-ink max-w-xl">
          Built around the rules a real registry needs.
        </h2>
      </div>

      <div className="border-t border-rule-strong">
        {FEATURES.map((item, idx) => (
          <Reveal key={item.label} staggerIndex={idx}>
            <div className="grid grid-cols-1 md:grid-cols-12 gap-3 md:gap-8 py-7 border-b border-rule items-baseline">
              <h3 className="md:col-span-5 font-display text-[28px] leading-[1.12] tracking-[-0.02em] text-ink">
                {item.label}
              </h3>
              <div className="md:col-span-7 text-base text-ink-secondary space-y-1 max-w-[56ch]">
                <p>{item.line1}</p>
                <p className="text-ink-muted">{item.line2}</p>
              </div>
            </div>
          </Reveal>
        ))}
      </div>
    </section>
  );
}
