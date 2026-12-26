import { useRef, useState } from 'react';
import {
  useAdminAttendance,
  useDeleteAttendance,
  useSaveAttendance,
  useStats,
  useStudents,
} from '@/api/hooks';
import type { AttendanceRecord, AttendanceStatus } from '@/api/types';
import { Button, EmptyState, Modal, Skeleton, Table, Tag, useToast, type TableColumn } from '@/components/ui';
import { usePageMeta } from '@/utils/usePageMeta';

const STATUS_OPTIONS: AttendanceStatus[] = ['Present', 'Absent', 'Late'];

function todayIso(): string {
  return new Date().toISOString().slice(0, 10);
}

export function AdminAttendancePage() {
  const headingRef = useRef<HTMLHeadingElement>(null);
  usePageMeta('Attendance', headingRef);
  const toast = useToast();

  const [dateFilter, setDateFilter] = useState('');
  const [subjectFilter, setSubjectFilter] = useState('');
  const [courseFilter, setCourseFilter] = useState('');

  const [markOpen, setMarkOpen] = useState(false);
  const [markDate, setMarkDate] = useState(todayIso());
  const [markCourse, setMarkCourse] = useState('');
  const [markSubject, setMarkSubject] = useState('');
  const [draft, setDraft] = useState<Record<number, { status: AttendanceStatus; remarks: string }>>({});
  const [deleteTarget, setDeleteTarget] = useState<AttendanceRecord | null>(null);

  const { data: stats } = useStats();
  const { data: studentsPage } = useStudents({
    page: 1,
    size: 50,
    course: markCourse || undefined,
    sort: 'name',
    dir: 'asc',
  });
  const { data, isLoading, isError, refetch } = useAdminAttendance({
    date: dateFilter || undefined,
    subject: subjectFilter || undefined,
    course: courseFilter || undefined,
  });

  const saveMutation = useSaveAttendance();
  const deleteMutation = useDeleteAttendance();

  const openMarkSheet = () => {
    const initial: Record<number, { status: AttendanceStatus; remarks: string }> = {};
    for (const s of studentsPage?.items ?? []) {
      initial[s.id] = { status: 'Present', remarks: '' };
    }
    setDraft(initial);
    setMarkOpen(true);
  };

  const handleSaveBatch = async (event: React.FormEvent) => {
    event.preventDefault();
    const subject = markSubject.trim();
    if (!markDate || !subject) {
      toast.push('Enter both a date and subject.', 'danger');
      return;
    }
    const entries = (studentsPage?.items ?? []).map((s) => ({
      studentId: s.id,
      status: draft[s.id]?.status ?? 'Present',
      remarks: draft[s.id]?.remarks?.trim() || undefined,
    }));
    if (entries.length === 0) {
      toast.push('No students available to mark.', 'danger');
      return;
    }
    try {
      await saveMutation.mutateAsync({ date: markDate, subject, entries });
      toast.push(`Attendance saved for ${subject}.`, 'success');
      setMarkOpen(false);
      setDateFilter(markDate);
      setCourseFilter(markCourse);
      setSubjectFilter(subject);
    } catch {
      toast.push('Could not save attendance.', 'danger');
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    try {
      await deleteMutation.mutateAsync(deleteTarget.attendanceId);
      toast.push('Attendance entry deleted.', 'success');
      setDeleteTarget(null);
    } catch {
      toast.push('Could not delete attendance entry.', 'danger');
    }
  };

  const columns: TableColumn<AttendanceRecord>[] = [
    { key: 'date', label: 'Date', mono: true, render: (r) => r.date },
    { key: 'subject', label: 'Subject', render: (r) => r.subject },
    { key: 'student', label: 'Student', render: (r) => <span className="text-ink">{r.studentName}</span> },
    { key: 'course', label: 'Course', render: (r) => r.studentCourse },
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
    {
      key: 'action',
      label: 'Action',
      align: 'right',
      render: (r) => (
        <button
          type="button"
          onClick={() => setDeleteTarget(r)}
          className="text-xs text-danger hover:underline"
        >
          Delete
        </button>
      ),
    },
  ];

  if (isLoading) {
    return (
      <div className="space-y-6">
        <Skeleton className="h-3 w-20" />
        <Skeleton className="h-10 w-52" />
        <Skeleton className="h-24 w-full" />
        <Skeleton className="h-48 w-full" />
      </div>
    );
  }

  if (isError || !data) {
    return (
      <div className="border-t border-rule pt-6">
        <p className="text-base text-danger mb-3">Could not load attendance.</p>
        <Button variant="secondary" onClick={() => void refetch()}>
          Retry
        </Button>
      </div>
    );
  }

  const maxPct = data.perStudent.reduce((acc, s) => Math.max(acc, s.percentage), 0);

  return (
    <div className="space-y-8">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <p className="label-caps mb-2">Admin</p>
          <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink focus:outline-none">
            Attendance
          </h1>
        </div>
        <Button variant="primary" onClick={openMarkSheet}>
          {markOpen ? 'Reload sheet' : 'Mark attendance'}
        </Button>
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
            {data.overall.present + data.overall.late}
          </p>
          <p className="label-caps mt-2">Attended entries</p>
        </div>
        <div className="py-5 sm:pl-6">
          <p className="font-display text-[44px] leading-none text-ink tabular-nums">
            {data.overall.absent}
          </p>
          <p className="label-caps mt-2">Absent entries</p>
        </div>
      </section>

      {markOpen ? (
        <form onSubmit={(e) => void handleSaveBatch(e)} className="border border-rule-strong bg-surface rounded p-5 space-y-4">
          <div className="flex items-center justify-between border-b border-rule pb-3">
            <h2 className="label-caps">Mark sheet</h2>
            <button type="button" onClick={() => setMarkOpen(false)} className="text-xs text-ink-muted hover:text-ink">
              Close
            </button>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 max-w-2xl">
            <div className="flex flex-col gap-1.5">
              <label htmlFor="att-date" className="text-xs font-medium text-ink-secondary">Date</label>
              <input
                id="att-date"
                type="date"
                required
                value={markDate}
                onChange={(e) => setMarkDate(e.target.value)}
                className="h-9 bg-bg text-ink border border-rule-strong rounded px-3 text-base"
              />
            </div>
            <div className="flex flex-col gap-1.5">
              <label htmlFor="att-course" className="text-xs font-medium text-ink-secondary">Course</label>
              <select
                id="att-course"
                value={markCourse}
                onChange={(e) => setMarkCourse(e.target.value)}
                className="h-9 bg-bg text-ink border border-rule-strong rounded px-3 text-base"
              >
                <option value="">All courses</option>
                {(stats?.courses ?? []).map((c) => (
                  <option key={c} value={c}>{c}</option>
                ))}
              </select>
            </div>
            <div className="flex flex-col gap-1.5">
              <label htmlFor="att-subject" className="text-xs font-medium text-ink-secondary">Subject</label>
              <input
                id="att-subject"
                type="text"
                required
                maxLength={100}
                list="sms-subject-list"
                placeholder="e.g. Data Structures"
                value={markSubject}
                onChange={(e) => setMarkSubject(e.target.value)}
                className="h-9 bg-bg text-ink border border-rule-strong rounded px-3 text-base"
              />
              <datalist id="sms-subject-list">
                {data.subjects.map((sub) => (
                  <option key={sub} value={sub} />
                ))}
              </datalist>
            </div>
          </div>

          <div className="divide-y divide-rule border-t border-b border-rule">
            {(studentsPage?.items ?? []).map((student) => {
              const entry = draft[student.id] ?? { status: 'Present' as AttendanceStatus, remarks: '' };
              return (
                <div key={student.id} className="py-2.5 grid grid-cols-1 sm:grid-cols-12 gap-2 items-center">
                  <div className="sm:col-span-4 text-base text-ink">{student.name}</div>
                  <div className="sm:col-span-3">
                    <select
                      aria-label={`Status for ${student.name}`}
                      value={entry.status}
                      onChange={(e) =>
                        setDraft((prev) => ({
                          ...prev,
                          [student.id]: { ...entry, status: e.target.value as AttendanceStatus },
                        }))
                      }
                      className="w-full h-8 bg-bg text-ink border border-rule-strong rounded px-2 text-xs"
                    >
                      {STATUS_OPTIONS.map((s) => (
                        <option key={s} value={s}>{s}</option>
                      ))}
                    </select>
                  </div>
                  <div className="sm:col-span-5">
                    <input
                      type="text"
                      maxLength={255}
                      placeholder="Optional remark"
                      value={entry.remarks}
                      onChange={(e) =>
                        setDraft((prev) => ({
                          ...prev,
                          [student.id]: { ...entry, remarks: e.target.value },
                        }))
                      }
                      className="w-full h-8 bg-bg text-ink border border-rule-strong rounded px-2 text-xs"
                    />
                  </div>
                </div>
              );
            })}
          </div>

          <div className="flex items-center gap-3">
            <Button type="submit" variant="primary" loading={saveMutation.isPending}>
              Save attendance
            </Button>
            <Button type="button" variant="secondary" onClick={() => setMarkOpen(false)}>
              Cancel
            </Button>
          </div>
        </form>
      ) : null}

      <section className="space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="label-caps">Courses &amp; enrolled students</h2>
          {courseFilter ? (
            <Button variant="tertiary" size="sm" onClick={() => setCourseFilter('')}>
              Show all courses
            </Button>
          ) : null}
        </div>

        <div className="space-y-3">
          {data.byCourse
            .filter((c) => !courseFilter || c.label === courseFilter)
            .map((courseRow) => {
              const enrolled = data.perStudent.filter((s) => s.course === courseRow.label);
              return (
                <details
                  key={courseRow.label}
                  open
                  className="border border-rule-strong rounded bg-bg overflow-hidden"
                >
                  <summary className="cursor-pointer list-none px-4 py-3 bg-surface border-b border-rule flex flex-wrap items-center justify-between gap-3">
                    <div className="flex items-center gap-3">
                      <span className="font-display text-[22px] leading-tight text-ink">{courseRow.label}</span>
                      <Tag>{enrolled.length} student{enrolled.length === 1 ? '' : 's'}</Tag>
                      <span className="font-mono text-xs text-ink-muted tabular-nums">
                        {courseRow.percentage}%
                      </span>
                    </div>
                    <Button
                      type="button"
                      variant="secondary"
                      size="sm"
                      onClick={(e) => {
                        e.preventDefault();
                        setMarkCourse(courseRow.label);
                        openMarkSheet();
                      }}
                    >
                      Mark attendance
                    </Button>
                  </summary>

                  <div className="divide-y divide-rule">
                    {enrolled.map((stu) => {
                      const isLeader = maxPct > 0 && stu.percentage === maxPct;
                      return (
                        <div
                          key={stu.studentId ?? stu.label}
                          className="px-4 py-2.5 flex flex-wrap items-center justify-between gap-3 text-xs"
                        >
                          <span className="text-base text-ink">{stu.label}</span>
                          <div className="flex items-center gap-4">
                            <span className="font-mono text-ink-secondary tabular-nums">
                              {stu.present}P / {stu.late}L / {stu.absent}A
                            </span>
                            <div className="h-1.5 w-24 bg-surface rounded-sm overflow-hidden">
                              <div
                                className={`h-full rounded-sm ${isLeader ? 'bg-cyan' : 'bg-ink-muted'}`}
                                style={{ width: `${stu.percentage}%` }}
                              />
                            </div>
                            <span className="font-mono text-ink tabular-nums w-11 text-right">
                              {stu.percentage}%
                            </span>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                </details>
              );
            })}
        </div>
      </section>

      <section className="space-y-4">
        <div className="flex flex-wrap items-center gap-3 border-t border-b border-rule py-3">
          <input
            type="date"
            aria-label="Filter by date"
            value={dateFilter}
            onChange={(e) => setDateFilter(e.target.value)}
            className="h-9 bg-surface text-ink border border-rule-strong rounded px-3 text-xs"
          />
          <select
            aria-label="Filter by subject"
            value={subjectFilter}
            onChange={(e) => setSubjectFilter(e.target.value)}
            className="h-9 bg-surface text-ink border border-rule-strong rounded px-3 text-xs"
          >
            <option value="">All subjects</option>
            {data.subjects.map((sub) => (
              <option key={sub} value={sub}>{sub}</option>
            ))}
          </select>
          <select
            aria-label="Filter by course"
            value={courseFilter}
            onChange={(e) => setCourseFilter(e.target.value)}
            className="h-9 bg-surface text-ink border border-rule-strong rounded px-3 text-xs"
          >
            <option value="">All courses</option>
            {(stats?.courses ?? []).map((c) => (
              <option key={c} value={c}>{c}</option>
            ))}
          </select>
          {(dateFilter || subjectFilter || courseFilter) ? (
            <Button
              variant="tertiary"
              size="sm"
              onClick={() => {
                setDateFilter('');
                setSubjectFilter('');
                setCourseFilter('');
              }}
            >
              Clear filters
            </Button>
          ) : null}
        </div>

        {data.records.length === 0 ? (
          <EmptyState message="No attendance records match the current filters." />
        ) : (
          <Table columns={columns} rows={data.records} getRowKey={(r) => r.attendanceId} />
        )}
      </section>

      <Modal
        open={Boolean(deleteTarget)}
        title="Delete entry"
        description={
          deleteTarget
            ? `Delete attendance for ${deleteTarget.studentName} (${deleteTarget.subject}, ${deleteTarget.date})?`
            : undefined
        }
        onClose={() => setDeleteTarget(null)}
        footer={
          <>
            <Button variant="secondary" onClick={() => setDeleteTarget(null)} disabled={deleteMutation.isPending}>
              Cancel
            </Button>
            <Button variant="danger" onClick={() => void handleDelete()} loading={deleteMutation.isPending}>
              Delete entry
            </Button>
          </>
        }
      >
        <p className="text-xs text-ink-muted">This removes the record permanently.</p>
      </Modal>
    </div>
  );
}

export default AdminAttendancePage;
