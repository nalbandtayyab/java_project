import { useRef } from 'react';
import { Link } from 'react-router-dom';
import { useAdminAttendance, useStats } from '@/api/hooks';
import type { StudentSummary } from '@/api/types';
import { Button, EmptyState, Skeleton, Table, type TableColumn } from '@/components/ui';
import { formatDate } from '@/utils/format';
import { usePageMeta } from '@/utils/usePageMeta';

function BarList({
  rows,
}: {
  rows: ReadonlyArray<{ label: string; count: number }>;
}) {
  const max = rows.reduce((acc, r) => Math.max(acc, r.count), 0);
  if (rows.length === 0) {
    return <p className="text-xs text-ink-muted">No records yet.</p>;
  }
  return (
    <div className="space-y-3">
      {rows.map((row, idx) => {
        const pct = max > 0 ? Math.max(4, Math.round((row.count / max) * 100)) : 0;
        const isLeader = idx === 0;
        return (
          <div key={row.label} className="space-y-1">
            <div className="flex items-baseline justify-between gap-4 text-xs">
              <span className="text-ink-secondary truncate">{row.label}</span>
              <span className="font-mono text-ink tabular-nums shrink-0">{row.count}</span>
            </div>
            <div className="h-1.5 w-full bg-surface rounded-sm overflow-hidden">
              <div
                className={`h-full rounded-sm ${isLeader ? 'bg-cyan' : 'bg-ink-muted'}`}
                style={{ width: `${pct}%` }}
              />
            </div>
          </div>
        );
      })}
    </div>
  );
}

const recentColumns: TableColumn<StudentSummary>[] = [
  { key: 'id', label: 'ID', mono: true, render: (r) => `#${r.id}` },
  {
    key: 'name',
    label: 'Name',
    render: (r) => (
      <Link to={`/admin/students/${r.id}`} className="text-ink hover:text-indigo font-medium">
        {r.name}
      </Link>
    ),
  },
  { key: 'course', label: 'Course', render: (r) => r.course },
  { key: 'gender', label: 'Gender', render: (r) => r.gender },
  { key: 'created', label: 'Joined', mono: true, render: (r) => formatDate(r.createdAt) },
];

export function AdminDashboardPage() {
  const headingRef = useRef<HTMLHeadingElement>(null);
  usePageMeta('Dashboard', headingRef);
  const { data, isLoading, isError, refetch } = useStats();
  const { data: attendanceData } = useAdminAttendance({});

  if (isLoading) {
    return (
      <div className="space-y-8">
        <div>
          <Skeleton className="h-3 w-20 mb-2" />
          <Skeleton className="h-10 w-48" />
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-6 border-t border-b border-rule py-6">
          <Skeleton className="h-14 w-28" />
          <Skeleton className="h-14 w-24" />
          <Skeleton className="h-14 w-40" />
        </div>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-10">
          <Skeleton className="h-32 w-full" />
          <Skeleton className="h-32 w-full" />
        </div>
        <Skeleton className="h-44 w-full" />
      </div>
    );
  }

  if (isError || !data) {
    return (
      <div className="border-t border-rule-strong pt-6 max-w-md">
        <p className="label-caps mb-2">Admin</p>
        <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink mb-3 focus:outline-none">
          Dashboard
        </h1>
        <p className="text-base text-danger mb-4">Could not load dashboard metrics.</p>
        <Button variant="secondary" onClick={() => void refetch()}>
          Retry
        </Button>
      </div>
    );
  }

  return (
    <div className="space-y-10">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <p className="label-caps mb-2">Admin</p>
          <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink focus:outline-none">
            Dashboard
          </h1>
        </div>
        <div className="flex items-center gap-5 text-xs">
          <Link to="/admin/students/new" className="text-indigo hover:text-indigo-hover underline">
            Add student
          </Link>
          <Link to="/admin/students" className="text-ink-secondary hover:text-ink underline">
            View all students
          </Link>
        </div>
      </div>

      {/* Three large serif numerals separated by hairline rules (no icon tiles) */}
      <section aria-label="Summary metrics" className="grid grid-cols-1 sm:grid-cols-3 border-t border-b border-rule-strong">
        <div className="py-6 sm:pr-6 sm:border-r border-b sm:border-b-0 border-rule">
          <p className="font-display text-[48px] leading-none text-ink tabular-nums">
            {data.total}
          </p>
          <p className="label-caps mt-2">Total students</p>
        </div>
        <div className="py-6 sm:px-6 sm:border-r border-b sm:border-b-0 border-rule">
          <p className="font-display text-[48px] leading-none text-ink tabular-nums">
            {data.courseCount}
          </p>
          <p className="label-caps mt-2">Courses</p>
        </div>
        <div className="py-6 sm:pl-6">
          <p className="font-display text-[36px] leading-tight text-ink tabular-nums">
            {formatDate(data.newestRegistration)}
          </p>
          <p className="label-caps mt-2">Newest registration</p>
        </div>
      </section>

      <section className="grid grid-cols-1 md:grid-cols-2 gap-10">
        <div>
          <h2 className="label-caps mb-4">By course</h2>
          <BarList rows={data.byCourse.map((c) => ({ label: c.course, count: c.count }))} />
        </div>
        <div>
          <h2 className="label-caps mb-4">By gender</h2>
          <BarList rows={data.byGender.map((g) => ({ label: g.gender, count: g.count }))} />
        </div>
      </section>

      <section>
        <div className="flex items-center justify-between mb-4">
          <h2 className="label-caps">Attendance by course</h2>
          <Link to="/admin/attendance" className="text-xs text-ink-secondary hover:text-ink">
            Open attendance
          </Link>
        </div>
        {!attendanceData || attendanceData.byCourse.length === 0 ? (
          <p className="text-xs text-ink-muted">No attendance records yet.</p>
        ) : (
          <div className="space-y-3">
            {attendanceData.byCourse.map((row, idx) => (
              <div key={row.label} className="space-y-1">
                <div className="flex items-baseline justify-between gap-4 text-xs">
                  <span className="text-ink-secondary">{row.label}</span>
                  <span className="font-mono text-ink tabular-nums">
                    {row.present}P / {row.late}L / {row.absent}A &middot; {row.percentage}%
                  </span>
                </div>
                <div className="h-1.5 w-full bg-surface rounded-sm overflow-hidden">
                  <div
                    className={`h-full rounded-sm ${idx === 0 ? 'bg-cyan' : 'bg-ink-muted'}`}
                    style={{ width: `${row.percentage}%` }}
                  />
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      <section>
        <div className="flex items-center justify-between mb-3">
          <h2 className="label-caps">Recent students</h2>
          <Link to="/admin/students" className="text-xs text-ink-secondary hover:text-ink">
            All records
          </Link>
        </div>
        {data.recent.length === 0 ? (
          <EmptyState
            message="No students yet."
            action={
              <Link to="/admin/students/new" className="text-xs text-indigo hover:text-indigo-hover underline">
                Add student
              </Link>
            }
          />
        ) : (
          <Table columns={recentColumns} rows={data.recent} getRowKey={(r) => r.id} />
        )}
      </section>
    </div>
  );
}

export default AdminDashboardPage;
