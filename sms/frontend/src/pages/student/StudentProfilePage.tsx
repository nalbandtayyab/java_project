import { useRef } from 'react';
import { Link } from 'react-router-dom';
import { useProfile } from '@/api/hooks';
import { Button, LockIcon, Skeleton } from '@/components/ui';
import { usePageMeta } from '@/utils/usePageMeta';

function LockedLabel({ label }: { label: string }) {
  return (
    <dt className="text-xs text-ink-muted inline-flex items-center gap-1.5">
      <LockIcon className="w-3 h-3" />
      <span>{label}</span>
    </dt>
  );
}

export function StudentProfilePage() {
  const headingRef = useRef<HTMLHeadingElement>(null);
  const { data, isLoading, isError, refetch } = useProfile();

  usePageMeta('Profile', headingRef);

  if (isLoading) {
    return (
      <div className="space-y-4 max-w-[680px]">
        <Skeleton className="h-3 w-20" />
        <Skeleton className="h-10 w-56" />
        <Skeleton className="h-48 w-full" />
      </div>
    );
  }

  if (isError || !data) {
    return (
      <div className="border-t border-rule pt-6 max-w-md">
        <p className="label-caps mb-2">Student</p>
        <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink mb-3 focus:outline-none">
          Profile
        </h1>
        <p className="text-base text-danger mb-4">Could not load your profile.</p>
        <Button variant="secondary" onClick={() => void refetch()}>
          Retry
        </Button>
      </div>
    );
  }

  return (
    <div className="space-y-8 max-w-[680px]">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <p className="label-caps mb-2">Student</p>
          <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink focus:outline-none">
            Profile
          </h1>
        </div>
        <Link
          to="/student/profile/edit"
          className="inline-flex items-center h-9 px-4 rounded bg-indigo text-indigo-ink text-base font-medium hover:bg-indigo-hover"
        >
          Edit contact details
        </Link>
      </div>

      <section className="border-t border-rule-strong pt-5">
        <div className="flex flex-wrap items-baseline justify-between gap-2 mb-4">
          <h2 className="label-caps">Record details</h2>
          <span className="text-xs text-ink-muted">Contact an administrator to change this.</span>
        </div>
        <dl className="grid grid-cols-1 sm:grid-cols-2 gap-y-4 gap-x-8 text-base">
          <div>
            <LockedLabel label="Student ID" />
            <dd className="font-mono text-ink tabular-nums">#{data.studentId}</dd>
          </div>
          <div>
            <LockedLabel label="Name" />
            <dd className="text-ink">{data.name}</dd>
          </div>
          <div>
            <LockedLabel label="Age" />
            <dd className="font-mono text-ink tabular-nums">{data.age}</dd>
          </div>
          <div>
            <LockedLabel label="Gender" />
            <dd className="text-ink">{data.gender}</dd>
          </div>
          <div>
            <LockedLabel label="Email" />
            <dd className="text-ink break-words">{data.email}</dd>
          </div>
          <div>
            <LockedLabel label="Course" />
            <dd className="text-ink">{data.course}</dd>
          </div>
          <div>
            <LockedLabel label="Username" />
            <dd className="font-mono text-ink">{data.username}</dd>
          </div>
        </dl>
      </section>

      <section className="border-t border-rule pt-5">
        <h2 className="label-caps mb-4">Contact details</h2>
        <dl className="grid grid-cols-1 sm:grid-cols-2 gap-y-4 gap-x-8 text-base">
          <div>
            <dt className="text-xs text-ink-muted">Mobile</dt>
            <dd className="font-mono text-ink tabular-nums">{data.mobile}</dd>
          </div>
          <div className="sm:col-span-2">
            <dt className="text-xs text-ink-muted">Address</dt>
            <dd className="text-ink">{data.address}</dd>
          </div>
        </dl>
      </section>
    </div>
  );
}

export default StudentProfilePage;
