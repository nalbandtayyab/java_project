import { useMemo, useRef, useState } from 'react';
import { useStudentAttendance } from '@/api/hooks';
import type { AttendanceRecord } from '@/api/types';
import { Button, EmptyState, Skeleton, Table, Tag, type TableColumn } from '@/components/ui';
import { usePageMeta } from '@/utils/usePageMeta';

const columns: TableColumn<AttendanceRecord>[] = [
  { key: 'date', label: 'Date', mono: true, render: (r) => r.date },
  {
    key: 'status',
    label: 'Status',
    render: (r) => (
      <Tag className={r.status === 'Absent' ? 'text-danger' : r.status === 'Present' ? 'text-success' : ''}>
        {r.status}
      </Tag>
    ),
  },
  { key: 'remarks', label: 'Remarks', render: (r) => r.remarks || '—' },
];

export function StudentAttendancePage() {
  const headingRef = useRef<HTMLHeadingElement>(null);
  usePageMeta('Attendance', headingRef);
  const [subject, setSubject] = useState('');

  const { data, isLoading, isError, refetch } = useStudentAttendance(subject || undefined);

  const groupedByCourse = useMemo(() => {
    const courses = new Map<string, Map<string, AttendanceRecord[]>>();
    for (const rec of data?.records ?? []) {
      const courseKey = rec.studentCourse || 'General';
      let subjectsMap = courses.get(courseKey);
      if (!subjectsMap) {
        subjectsMap = new Map<string, AttendanceRecord[]>();
        courses.set(courseKey, subjectsMap);
      }
      const list = subjectsMap.get(rec.subject) ?? [];
      list.push(rec);
      subjectsMap.set(rec.subject, list);
    }
    return Array.from(courses.entries()).map(([course, subjectsMap]) => ({
      course,
      subjects: Array.from(subjectsMap.entries()).map(([sub, rows]) => ({ subject: sub, rows })),
    }));
  }, [data?.records]);

  if (isLoading) {
    return (
      <div className="space-y-6 max-w-[780px]">
        <Skeleton className="h-3 w-20" />
        <Skeleton className="h-10 w-52" />
        <Skeleton className="h-24 w-full" />
        <Skeleton className="h-44 w-full" />
      </div>
    );
  }

  if (isError || !data) {
    return (
      <div className="border-t border-rule pt-6 max-w-md">
        <p className="label-caps mb-2">Student</p>
        <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink mb-3 focus:outline-none">
          Attendance
        </h1>
        <p className="text-base text-danger mb-4">Could not load your attendance.</p>
        <Button variant="secondary" onClick={() => void refetch()}>
          Retry
        </Button>
      </div>
    );
  }

  const maxPct = data.bySubject.reduce((acc, s) => Math.max(acc, s.percentage), 0);

  return (
    <div className="space-y-8 max-w-[780px]">
      <div>
        <p className="label-caps mb-2">Student</p>
        <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink focus:outline-none">
          Attendance
        </h1>
      </div>

      <section className="grid grid-cols-1 sm:grid-cols-3 border-t border-b border-rule-strong">
        <div className="py-5 sm:pr-6 sm:border-r border-b sm:border-b-0 border-rule">
          <p className="font-display text-[44px] leading-none text-ink tabular-nums">
            {data.overall.percentage}%
          </p>
          <p className="label-caps mt-2">Overall (P + L)</p>
        </div>
        <div className="py-5 sm:px-6 sm:border-r border-b sm:border-b-0 border-rule">
          <p className="font-display text-[44px] leading-none text-ink tabular-nums">
            {data.overall.present + data.overall.late} / {data.overall.total}
          </p>
          <p className="label-caps mt-2">Attended</p>
        </div>
        <div className="py-5 sm:pl-6">
          <p className="font-display text-[44px] leading-none text-ink tabular-nums">
            {data.overall.absent}
          </p>
          <p className="label-caps mt-2">Absent</p>
        </div>
      </section>

      {data.bySubject.length > 0 ? (
        <section>
          <h2 className="label-caps mb-4">By subject</h2>
          <div className="space-y-3">
            {data.bySubject.map((sub) => {
              const isLeader = maxPct > 0 && sub.percentage === maxPct;
              return (
                <div key={sub.label} className="space-y-1">
                  <div className="flex items-baseline justify-between gap-4 text-xs">
                    <span className="text-ink-secondary">{sub.label}</span>
                    <span className="font-mono text-ink tabular-nums">
                      {sub.present}P / {sub.late}L / {sub.absent}A &middot; {sub.percentage}%
                    </span>
                  </div>
                  <div className="h-1.5 w-full bg-surface rounded-sm overflow-hidden">
                    <div
                      className={`h-full rounded-sm ${isLeader ? 'bg-cyan' : 'bg-ink-muted'}`}
                      style={{ width: `${sub.percentage}%` }}
                    />
                  </div>
                </div>
              );
            })}
          </div>
        </section>
      ) : null}

      <section className="space-y-4">
        <div className="flex items-center gap-3 border-t border-b border-rule py-3">
          <select
            aria-label="Filter by subject"
            value={subject}
            onChange={(e) => setSubject(e.target.value)}
            className="h-9 bg-surface text-ink border border-rule-strong rounded px-3 text-xs"
          >
            <option value="">All subjects</option>
            {data.bySubject.map((sub) => (
              <option key={sub.label} value={sub.label}>{sub.label}</option>
            ))}
          </select>
          {subject ? (
            <Button variant="tertiary" size="sm" onClick={() => setSubject('')}>
              Clear
            </Button>
          ) : null}
        </div>

        {groupedByCourse.length === 0 ? (
          <EmptyState message="No attendance records yet." />
        ) : (
          <div className="space-y-4">
            {groupedByCourse.map(({ course, subjects }) => (
              <details
                key={course}
                open
                className="border border-rule-strong rounded bg-bg overflow-hidden"
              >
                <summary className="cursor-pointer list-none px-4 py-3 bg-surface border-b border-rule flex items-center justify-between gap-3">
                  <span className="font-display text-[22px] leading-tight text-ink">{course}</span>
                  <Tag>{subjects.length} subject{subjects.length === 1 ? '' : 's'}</Tag>
                </summary>
                <div className="p-4 space-y-6">
                  {subjects.map(({ subject: subName, rows }) => (
                    <div key={subName} className="space-y-2">
                      <div className="flex items-baseline justify-between gap-3">
                        <h3 className="text-base font-medium text-ink">{subName}</h3>
                        <span className="label-caps tabular-nums">
                          {rows.length} record{rows.length === 1 ? '' : 's'}
                        </span>
                      </div>
                      <Table columns={columns} rows={rows} getRowKey={(r) => r.attendanceId} />
                    </div>
                  ))}
                </div>
              </details>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}

export default StudentAttendancePage;
