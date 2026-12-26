import { useRef } from 'react';
import axios from 'axios';
import { Navigate, useLocation, useNavigate, useParams } from 'react-router-dom';
import { useStudent, useUpdateStudent } from '@/api/hooks';
import { Button, Skeleton, useToast } from '@/components/ui';
import { usePageMeta } from '@/utils/usePageMeta';
import { StudentForm } from './StudentForm';

export function AdminStudentEditPage() {
  const { id } = useParams();
  const numericId = id && /^\d+$/.test(id) ? Number.parseInt(id, 10) : null;

  const headingRef = useRef<HTMLHeadingElement>(null);
  usePageMeta('Edit student', headingRef);

  const location = useLocation();
  const navigate = useNavigate();
  const toast = useToast();

  const { data, isLoading, isError, error, refetch } = useStudent(numericId);
  const updateMutation = useUpdateStudent(numericId ?? 0);

  const returnSearch = (location.state as { returnSearch?: string } | null)?.returnSearch ?? '';
  const backTo = `/admin/students${returnSearch}`;

  if (numericId === null) {
    return <Navigate to="/404" replace />;
  }

  if (isLoading) {
    return (
      <div className="space-y-4 max-w-[640px]">
        <Skeleton className="h-3 w-20" />
        <Skeleton className="h-10 w-52" />
        <Skeleton className="h-64 w-full" />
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

  return (
    <div className="space-y-6">
      <div>
        <p className="label-caps mb-2">
          Admin &middot; <span className="tabular-nums">#{data.studentId}</span>
        </p>
        <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink focus:outline-none">
          Edit {data.name}
        </h1>
      </div>

      <StudentForm
        mode="edit"
        initial={data}
        backTo={backTo}
        submitting={updateMutation.isPending}
        onSubmitValues={async (values) => {
          await updateMutation.mutateAsync({
            name: values.name.trim(),
            age: values.age,
            gender: values.gender,
            email: values.email.trim(),
            mobile: values.mobile.trim(),
            course: values.course.trim(),
            address: values.address.trim(),
            username: values.username.trim(),
            password: values.password && values.password.length > 0 ? values.password : undefined,
          });
          toast.push('Student updated.', 'success');
          navigate(backTo, { replace: true });
        }}
      />
    </div>
  );
}

export default AdminStudentEditPage;
