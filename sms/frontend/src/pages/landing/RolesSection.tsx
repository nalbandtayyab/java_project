import { Reveal } from '@/motion';

const ADMIN_CAN = [
  'Sign in via the admin role selector',
  'View dashboard counts, course and gender splits, and recent records',
  'Search, filter, sort, and paginate all student entries',
  'Add, inspect, edit, and delete student records',
  'Replace a student password by typing a new one on edit',
];

const ADMIN_CANNOT = [
  'View or retrieve existing student passwords or BCrypt hashes',
  'Access student self-service endpoints with an admin session',
];

const STUDENT_CAN = [
  'Self-register a new student account with validated details',
  'Sign in with optional username-only remember cookie',
  'View their own complete enrollment record',
  'Update their own mobile number and address',
];

const STUDENT_CANNOT = [
  'View, search, or modify any other student record',
  'Change their own name, age, gender, email, course, or username',
  'Open any /admin route or admin API endpoint',
];

export function RolesSection() {
  return (
    <section id="roles" className="max-w-content mx-auto px-6 py-16 md:py-24 border-t border-rule scroll-mt-14">
      <div className="mb-10">
        <p className="label-caps mb-3">Roles</p>
        <h2 className="font-display text-[36px] md:text-[44px] leading-[1.06] tracking-[-0.025em] text-ink">
          Clear separation between admin and student.
        </h2>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-12 border-t border-rule-strong pt-8">
        <Reveal>
          <h3 className="font-display text-[30px] text-ink mb-5">Admin</h3>
          <p className="label-caps mb-3">Can</p>
          <ul className="space-y-2 text-base text-ink-secondary mb-6">
            {ADMIN_CAN.map((line) => (
              <li key={line} className="border-b border-rule pb-2">
                {line}
              </li>
            ))}
          </ul>
          <p className="label-caps mb-3">Cannot</p>
          <ul className="space-y-2 text-base text-ink-muted">
            {ADMIN_CANNOT.map((line) => (
              <li key={line} className="border-b border-rule pb-2">
                {line}
              </li>
            ))}
          </ul>
        </Reveal>

        <Reveal staggerIndex={1}>
          <h3 className="font-display text-[30px] text-ink mb-5">Student</h3>
          <p className="label-caps mb-3">Can</p>
          <ul className="space-y-2 text-base text-ink-secondary mb-6">
            {STUDENT_CAN.map((line) => (
              <li key={line} className="border-b border-rule pb-2">
                {line}
              </li>
            ))}
          </ul>
          <p className="label-caps mb-3">Cannot</p>
          <ul className="space-y-2 text-base text-ink-muted">
            {STUDENT_CANNOT.map((line) => (
              <li key={line} className="border-b border-rule pb-2">
                {line}
              </li>
            ))}
          </ul>
        </Reveal>
      </div>
    </section>
  );
}
