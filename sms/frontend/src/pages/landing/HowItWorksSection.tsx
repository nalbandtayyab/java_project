import type { Student } from '@/api/types';
import { Button, Input, LockIcon, Select, Table, Tag, type TableColumn } from '@/components/ui';
import { PinnedSteps, type PinnedStepItem } from '@/motion';
import { SAMPLE_STUDENTS } from './sampleData';

const compactColumns: TableColumn<Student>[] = [
  { key: 'id', label: 'ID', mono: true, render: (r) => `#${r.studentId}` },
  { key: 'name', label: 'Name', render: (r) => <span className="text-ink">{r.name}</span> },
  { key: 'course', label: 'Course', render: (r) => r.course },
];

function RegisterPreview() {
  return (
    <div
      aria-hidden="true"
      className="border border-rule-strong bg-surface rounded p-5 space-y-4 pointer-events-none select-none"
    >
      <p className="label-caps">Sample form — Account registration</p>
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <Input id="pv-name" label="Full name" value="Aarav Sharma" readOnly tabIndex={-1} />
        <Select
          id="pv-gender"
          label="Gender"
          value="Male"
          readOnly
          disabled
          tabIndex={-1}
          options={[{ value: 'Male', label: 'Male' }]}
        />
        <Input id="pv-course" label="Course" value="B.Tech Computer Science" readOnly tabIndex={-1} />
        <Input id="pv-user" label="Username" value="aarav01" readOnly tabIndex={-1} />
      </div>
      <div className="pt-1">
        <Button variant="primary" tabIndex={-1} disabled>
          Create account
        </Button>
      </div>
    </div>
  );
}

function AdminTablePreview() {
  return (
    <div
      aria-hidden="true"
      className="border border-rule-strong bg-surface rounded px-4 pt-4 pb-2 pointer-events-none select-none"
    >
      <div className="flex items-center justify-between border-b border-rule pb-2 mb-2">
        <span className="label-caps">Sample directory — Filtered by CS</span>
        <span className="label-caps tabular-nums">4 rows</span>
      </div>
      <Table
        columns={compactColumns}
        rows={SAMPLE_STUDENTS.slice(0, 4)}
        getRowKey={(r) => r.studentId}
        sort="name"
        dir="asc"
      />
    </div>
  );
}

function ProfilePreview() {
  return (
    <div
      aria-hidden="true"
      className="border border-rule-strong bg-surface rounded p-5 space-y-4 pointer-events-none select-none"
    >
      <div className="flex items-center justify-between border-b border-rule pb-3">
        <div>
          <p className="label-caps mb-1">Student record</p>
          <p className="font-display text-[26px] leading-tight text-ink">Aarav Sharma</p>
        </div>
        <Tag>B.Tech CS</Tag>
      </div>
      <div className="grid grid-cols-2 gap-3 text-xs">
        <div className="flex items-center justify-between border-b border-rule pb-2">
          <span className="text-ink-muted">Name</span>
          <LockIcon className="w-3.5 h-3.5 text-ink-muted" />
        </div>
        <div className="flex items-center justify-between border-b border-rule pb-2">
          <span className="text-ink-muted">Course</span>
          <LockIcon className="w-3.5 h-3.5 text-ink-muted" />
        </div>
      </div>
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <Input id="pv-mobile" label="Mobile (editable)" value="9876543210" readOnly tabIndex={-1} />
        <Input id="pv-addr" label="Address (editable)" value="14 MG Road, Bengaluru" readOnly tabIndex={-1} />
      </div>
    </div>
  );
}

const STEPS: PinnedStepItem[] = [
  {
    id: 'register',
    number: '01',
    title: 'Student registers once',
    body: 'Self-registration validates every field on client and server, checks username and email uniqueness, and stores a BCrypt hash.',
    visual: <RegisterPreview />,
  },
  {
    id: 'manage',
    number: '02',
    title: 'Admin reviews and manages records',
    body: 'Admins search by name, email, or course, sort whitelisted columns, edit or delete entries, and leave an audit trail behind.',
    visual: <AdminTablePreview />,
  },
  {
    id: 'update',
    number: '03',
    title: 'Student updates contact details',
    body: 'Students resolve identity solely from their session cookie. Core academic fields remain locked; only mobile and address change.',
    visual: <ProfilePreview />,
  },
];

export function HowItWorksSection() {
  return (
    <section className="max-w-content mx-auto px-6 py-16 md:py-24 border-t border-rule">
      <p className="label-caps mb-3">How it works</p>
      <h2 className="font-display text-[36px] md:text-[44px] leading-[1.06] tracking-[-0.025em] text-ink mb-10 max-w-xl">
        Three steps from enrollment to upkeep.
      </h2>
      <PinnedSteps steps={STEPS} />
    </section>
  );
}
