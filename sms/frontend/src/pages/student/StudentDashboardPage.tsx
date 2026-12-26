import { useRef } from 'react';
import { Link } from 'react-router-dom';
import { useProfile, useStudentAttendance } from '@/api/hooks';
import { Button, Skeleton } from '@/components/ui';
import { usePageMeta } from '@/utils/usePageMeta';

export function StudentDashboardPage() {
  const headingRef = useRef<HTMLHeadingElement>(null);
  const { data, isLoading, isError, refetch } = useProfile();
  const { data: attendance } = useStudentAttendance();

  usePageMeta('Dashboard', headingRef);

  if (isLoading) {
    return (
      <div className="space-y-6 max-w-[680px]">
        <Skeleton className="h-3 w-20" />
        <Skeleton className="h-10 w-64" />
        <Skeleton className="h-24 w-full" />
      </div>
    );
  }

  if (isError || !data) {
    return (
      <div className="border-t border-rule pt-6 max-w-md">
        <p className="label-caps mb-2">Student</p>
        <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink mb-3 focus:outline-none">
          Dashboard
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
      <div>
        <p className="label-caps mb-2">Student</p>
        <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink focus:outline-none">
          {data.name}
        </h1>
      </div>

      <dl className="grid grid-cols-1 sm:grid-cols-3 gap-6 border-t border-b border-rule-strong py-6">
        <div>
          <dt className="label-caps mb-1">Course</dt>
          <dd className="text-base text-ink">{data.course}</dd>
        </div>
        <div>
          <dt className="label-caps mb-1">Email</dt>
          <dd className="text-base text-ink break-words">{data.email}</dd>
        </div>
        <div>
          <dt className="label-caps mb-1">Mobile</dt>
          <dd className="font-mono text-base text-ink tabular-nums">{data.mobile}</dd>
        </div>
      </dl>

      <section>
        <div className="flex items-center justify-between mb-4">
          <h2 className="label-caps">Attendance by subject</h2>
          <Link to="/student/attendance" className="text-xs text-ink-secondary hover:text-ink">
            Full history
          </Link>
        </div>
        {!attendance || attendance.bySubject.length === 0 ? (
          <p className="text-xs text-ink-muted">No attendance records yet.</p>
        ) : (
          <div className="space-y-3">
            {attendance.bySubject.map((sub, idx) => (
              <div key={sub.label} className="space-y-1">
                <div className="flex items-baseline justify-between gap-4 text-xs">
                  <span className="text-ink-secondary">{sub.label}</span>
                  <span className="font-mono text-ink tabular-nums">
                    {sub.present}P / {sub.late}L / {sub.absent}A &middot; {sub.percentage}%
                  </span>
                </div>
                <div className="h-1.5 w-full bg-surface rounded-sm overflow-hidden">
                  <div
                    className={`h-full rounded-sm ${idx === 0 ? 'bg-cyan' : 'bg-ink-muted'}`}
                    style={{ width: `${sub.percentage}%` }}
                  />
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      <div className="flex flex-wrap items-center gap-4">
        <Link
          to="/student/profile/edit"
          className="inline-flex items-center h-9 px-4 rounded bg-indigo text-indigo-ink text-base font-medium hover:bg-indigo-hover"
        >
          Edit contact details
        </Link>
        <Link to="/student/profile" className="text-xs text-ink-secondary hover:text-ink underline">
          View profile
        </Link>
      </div>
    </div>
  );
}

export default StudentDashboardPage;
