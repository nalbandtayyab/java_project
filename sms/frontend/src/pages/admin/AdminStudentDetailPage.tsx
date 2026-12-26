import { useRef, useState } from 'react';
import axios from 'axios';
import { Link, Navigate, useLocation, useNavigate, useParams } from 'react-router-dom';
import { useDeleteStudent, useStudent } from '@/api/hooks';
import { Button, Skeleton, useToast } from '@/components/ui';
import { formatDate } from '@/utils/format';
import { usePageMeta } from '@/utils/usePageMeta';
import { DeleteStudentModal } from './DeleteStudentModal';

export function AdminStudentDetailPage() {
  const { id } = useParams();
  const numericId = id && /^\d+$/.test(id) ? Number.parseInt(id, 10) : null;

  const headingRef = useRef<HTMLHeadingElement>(null);
  const location = useLocation();
  const navigate = useNavigate();
  const toast = useToast();
  const [deleteOpen, setDeleteOpen] = useState(false);

  const { data, isLoading, isError, error, refetch } = useStudent(numericId);
  const deleteMutation = useDeleteStudent();

  usePageMeta(data ? data.name : 'Student record', headingRef);

  const returnSearch = (location.state as { returnSearch?: string } | null)?.returnSearch ?? '';
  const listPath = `/admin/students${returnSearch}`;

  if (numericId === null) {
    return <Navigate to="/404" replace />;
  }

  if (isLoading) {
    return (
      <div className="space-y-4 max-w-[680px]">
        <Skeleton className="h-3 w-20" />
        <Skeleton className="h-10 w-64" />
        <Skeleton className="h-48 w-full" />
      </div>
    );
  }

  if (isError) {
    if (axios.isAxiosError(error) && error.response?.status === 404) {
      return <Navigate to="/404" replace />;
    }
    return (
      <div className="border-t border-rule pt-6">
        <p className="text-base text-danger mb-3">Could not load student record.</p>
        <Button variant="secondary" onClick={() => void refetch()}>
          Retry
        </Button>
      </div>
    );
  }

  if (!data) {
    return <Navigate to="/404" replace />;
  }

  const handleDelete = async () => {
    try {
      await deleteMutation.mutateAsync(data.studentId);
      toast.push('Student deleted.', 'success');
      navigate(listPath, { replace: true });
    } catch {
      toast.push('Could not delete student.', 'danger');
    }
  };

  return (
    <div className="space-y-8 max-w-[680px]">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <p className="label-caps tabular-nums mb-2">Student ID #{data.studentId}</p>
          <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink focus:outline-none">
            {data.name}
          </h1>
        </div>
        <div className="flex items-center gap-3">
          <Link
            to={`/admin/students/${data.studentId}/edit`}
            state={{ returnSearch }}
            className="inline-flex items-center h-9 px-4 rounded bg-indigo text-indigo-ink text-base font-medium hover:bg-indigo-hover"
          >
            Edit
          </Link>
          <Button variant="danger" onClick={() => setDeleteOpen(true)}>
            Delete
          </Button>
        </div>
      </div>

      <section className="border-t border-rule-strong pt-5">
        <h2 className="label-caps mb-4">Personal</h2>
        <dl className="grid grid-cols-1 sm:grid-cols-2 gap-y-4 gap-x-8 text-base">
          <div>
            <dt className="text-xs text-ink-muted">Age</dt>
            <dd className="font-mono text-ink tabular-nums">{data.age}</dd>
          </div>
          <div>
            <dt className="text-xs text-ink-muted">Gender</dt>
            <dd className="text-ink">{data.gender}</dd>
          </div>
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

      <section className="border-t border-rule pt-5">
        <h2 className="label-caps mb-4">Academic and account</h2>
        <dl className="grid grid-cols-1 sm:grid-cols-2 gap-y-4 gap-x-8 text-base">
          <div>
            <dt className="text-xs text-ink-muted">Course</dt>
            <dd className="text-ink">{data.course}</dd>
          </div>
          <div>
            <dt className="text-xs text-ink-muted">Email</dt>
            <dd className="text-ink">{data.email}</dd>
          </div>
          <div>
            <dt className="text-xs text-ink-muted">Username</dt>
            <dd className="font-mono text-ink">{data.username}</dd>
          </div>
          <div>
            <dt className="text-xs text-ink-muted">Joined</dt>
            <dd className="font-mono text-ink tabular-nums">{formatDate(data.createdAt)}</dd>
          </div>
        </dl>
      </section>

      <div className="border-t border-rule pt-5">
        <Link to={listPath} className="text-xs text-ink-secondary hover:text-ink underline">
          Back to list
        </Link>
      </div>

      <DeleteStudentModal
        open={deleteOpen}
        studentName={data.name}
        studentId={data.studentId}
        loading={deleteMutation.isPending}
        onCancel={() => setDeleteOpen(false)}
        onConfirm={() => void handleDelete()}
      />
    </div>
  );
}

export default AdminStudentDetailPage;
