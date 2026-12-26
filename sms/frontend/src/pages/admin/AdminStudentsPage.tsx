import { useEffect, useRef, useState } from 'react';
import { Link, useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import { useDeleteStudent, useStats, useStudents } from '@/api/hooks';
import type { StudentSummary } from '@/api/types';
import { Button, EmptyState, Skeleton, Table, useToast, type TableColumn } from '@/components/ui';
import { buildPageList, formatDate } from '@/utils/format';
import { usePageMeta } from '@/utils/usePageMeta';
import { DeleteStudentModal } from './DeleteStudentModal';

export function AdminStudentsPage() {
  const headingRef = useRef<HTMLHeadingElement>(null);
  usePageMeta('Students', headingRef);

  const [searchParams, setSearchParams] = useSearchParams();
  const location = useLocation();
  const navigate = useNavigate();
  const toast = useToast();

  const qParam = searchParams.get('q') ?? '';
  const courseParam = searchParams.get('course') ?? '';
  const sortParam = searchParams.get('sort') ?? 'createdAt';
  const dirParam: 'asc' | 'desc' = searchParams.get('dir') === 'asc' ? 'asc' : 'desc';
  const pageParam = Math.max(1, Number.parseInt(searchParams.get('page') ?? '1', 10) || 1);
  const sizeParam = Math.min(50, Math.max(1, Number.parseInt(searchParams.get('size') ?? '10', 10) || 10));

  const [searchInput, setSearchInput] = useState(qParam);
  const [deleteTarget, setDeleteTarget] = useState<StudentSummary | null>(null);

  useEffect(() => {
    setSearchInput(qParam);
  }, [qParam]);

  // Debounce search text into URL query param (resets page to 1).
  useEffect(() => {
    if (searchInput === qParam) {
      return;
    }
    const timer = window.setTimeout(() => {
      const next = new URLSearchParams(searchParams);
      if (searchInput.trim()) {
        next.set('q', searchInput.trim());
      } else {
        next.delete('q');
      }
      next.set('page', '1');
      setSearchParams(next, { replace: true });
    }, 300);
    return () => window.clearTimeout(timer);
  }, [searchInput, qParam, searchParams, setSearchParams]);

  const { data: stats } = useStats();
  const { data, isLoading, isError, refetch } = useStudents({
    q: qParam || undefined,
    course: courseParam || undefined,
    sort: sortParam,
    dir: dirParam,
    page: pageParam,
    size: sizeParam,
  });

  const deleteMutation = useDeleteStudent();

  const updateParam = (changes: Record<string, string | null>) => {
    const next = new URLSearchParams(searchParams);
    for (const [key, value] of Object.entries(changes)) {
      if (value === null || value === '') {
        next.delete(key);
      } else {
        next.set(key, value);
      }
    }
    setSearchParams(next);
  };

  const handleSort = (sortKey: string) => {
    const nextDir: 'asc' | 'desc' = sortParam === sortKey && dirParam === 'asc' ? 'desc' : 'asc';
    updateParam({ sort: sortKey, dir: nextDir, page: '1' });
  };

  const clearFilters = () => {
    setSearchInput('');
    setSearchParams(new URLSearchParams());
  };

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    try {
      await deleteMutation.mutateAsync(deleteTarget.id);
      toast.push('Student deleted.', 'success');
      const wasLastOnPage = (data?.items.length ?? 0) <= 1 && pageParam > 1;
      setDeleteTarget(null);
      if (wasLastOnPage) {
        updateParam({ page: String(pageParam - 1) });
      }
    } catch {
      toast.push('Could not delete student.', 'danger');
    }
  };

  const listState = { returnSearch: location.search };

  const columns: TableColumn<StudentSummary>[] = [
    { key: 'id', label: 'ID', sortKey: 'studentId', mono: true, render: (r) => `#${r.id}` },
    {
      key: 'name',
      label: 'Name',
      sortKey: 'name',
      render: (r) => (
        <Link to={`/admin/students/${r.id}`} state={listState} className="text-ink hover:text-indigo font-medium">
          {r.name}
        </Link>
      ),
    },
    { key: 'course', label: 'Course', sortKey: 'course', render: (r) => r.course },
    { key: 'email', label: 'Email', sortKey: 'email', render: (r) => r.email },
    { key: 'mobile', label: 'Mobile', mono: true, render: (r) => r.mobile },
    { key: 'createdAt', label: 'Joined', sortKey: 'createdAt', mono: true, render: (r) => formatDate(r.createdAt) },
    {
      key: 'actions',
      label: 'Actions',
      align: 'right',
      render: (r) => (
        <div className="inline-flex items-center gap-3 text-xs">
          <Link to={`/admin/students/${r.id}`} state={listState} className="text-ink-secondary hover:text-ink">
            View
          </Link>
          <Link to={`/admin/students/${r.id}/edit`} state={listState} className="text-indigo hover:text-indigo-hover">
            Edit
          </Link>
          <button
            type="button"
            onClick={() => setDeleteTarget(r)}
            className="text-danger hover:underline"
          >
            Delete
          </button>
        </div>
      ),
    },
  ];

  const hasFilters = Boolean(qParam || courseParam);
  const startItem = data && data.total > 0 ? (data.page - 1) * data.size + 1 : 0;
  const endItem = data ? Math.min(data.page * data.size, data.total) : 0;
  const pageList = data ? buildPageList(data.page, data.totalPages) : [];

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <p className="label-caps mb-2">Admin</p>
          <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink focus:outline-none">
            Students
          </h1>
        </div>
        <Button variant="primary" onClick={() => navigate('/admin/students/new', { state: listState })}>
          Add student
        </Button>
      </div>

      <div className="flex flex-wrap items-end gap-3 border-t border-b border-rule py-4">
        <div className="flex-1 min-w-[200px]">
          <label htmlFor="student-search" className="sr-only">
            Search students
          </label>
          <input
            id="student-search"
            type="search"
            value={searchInput}
            onChange={(e) => setSearchInput(e.target.value)}
            placeholder="Search name, email, course, or username"
            className="w-full h-9 bg-surface text-ink border border-rule-strong rounded px-3 text-base placeholder:text-ink-muted"
          />
        </div>

        <div className="min-w-[200px]">
          <label htmlFor="student-course-filter" className="sr-only">
            Filter by course
          </label>
          <select
            id="student-course-filter"
            value={courseParam}
            onChange={(e) => updateParam({ course: e.target.value || null, page: '1' })}
            className="w-full h-9 bg-surface text-ink border border-rule-strong rounded px-3 text-base"
          >
            <option value="">All courses</option>
            {(stats?.courses ?? []).map((course) => (
              <option key={course} value={course}>
                {course}
              </option>
            ))}
          </select>
        </div>

        {hasFilters ? (
          <Button variant="tertiary" onClick={clearFilters}>
            Clear filters
          </Button>
        ) : null}
      </div>

      {isLoading ? (
        <div className="space-y-2">
          {Array.from({ length: 6 }).map((_, i) => (
            <Skeleton key={i} className="h-10 w-full" />
          ))}
        </div>
      ) : isError ? (
        <div className="border-t border-rule pt-6">
          <p className="text-base text-danger mb-3">Could not load students.</p>
          <Button variant="secondary" onClick={() => void refetch()}>
            Retry
          </Button>
        </div>
      ) : !data || data.items.length === 0 ? (
        hasFilters ? (
          <EmptyState
            message={qParam ? `No students match '${qParam}'.` : `No students in '${courseParam}'.`}
            action={
              <Button variant="secondary" size="sm" onClick={clearFilters}>
                Clear filters
              </Button>
            }
          />
        ) : (
          <EmptyState
            message="No students yet."
            action={
              <Button variant="primary" size="sm" onClick={() => navigate('/admin/students/new')}>
                Add student
              </Button>
            }
          />
        )
      ) : (
        <>
          <Table
            columns={columns}
            rows={data.items}
            getRowKey={(r) => r.id}
            sort={sortParam}
            dir={dirParam}
            onSort={handleSort}
          />

          <div className="flex flex-wrap items-center justify-between gap-4 pt-2 text-xs">
            <span className="font-mono text-ink-muted tabular-nums">
              Showing {startItem}-{endItem} of {data.total}
            </span>

            <nav aria-label="Pagination" className="flex items-center gap-1">
              <Button
                variant="secondary"
                size="sm"
                disabled={data.page <= 1}
                onClick={() => updateParam({ page: String(data.page - 1) })}
              >
                Previous
              </Button>

              {pageList.map((entry, idx) =>
                entry === null ? (
                  <span key={`gap-${idx}`} className="px-2 text-ink-muted">
                    ...
                  </span>
                ) : (
                  <button
                    key={entry}
                    type="button"
                    aria-current={entry === data.page ? 'page' : undefined}
                    onClick={() => updateParam({ page: String(entry) })}
                    className={`h-8 min-w-[32px] px-2 font-mono text-xs rounded border transition-colors ${
                      entry === data.page
                        ? 'bg-indigo text-indigo-ink border-indigo'
                        : 'border-rule text-ink-secondary hover:bg-surface'
                    }`}
                  >
                    {entry}
                  </button>
                ),
              )}

              <Button
                variant="secondary"
                size="sm"
                disabled={data.page >= data.totalPages}
                onClick={() => updateParam({ page: String(data.page + 1) })}
              >
                Next
              </Button>
            </nav>
          </div>
        </>
      )}

      <DeleteStudentModal
        open={Boolean(deleteTarget)}
        studentName={deleteTarget?.name ?? ''}
        studentId={deleteTarget?.id ?? 0}
        loading={deleteMutation.isPending}
        onCancel={() => setDeleteTarget(null)}
        onConfirm={() => void confirmDelete()}
      />
    </div>
  );
}

export default AdminStudentsPage;
