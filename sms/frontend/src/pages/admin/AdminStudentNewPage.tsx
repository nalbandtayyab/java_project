import { useRef } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useCreateStudent } from '@/api/hooks';
import { useToast } from '@/components/ui';
import { usePageMeta } from '@/utils/usePageMeta';
import type { StudentCreateValues } from '@/validation/studentSchema';
import { StudentForm } from './StudentForm';

export function AdminStudentNewPage() {
  const headingRef = useRef<HTMLHeadingElement>(null);
  usePageMeta('Add student', headingRef);

  const location = useLocation();
  const navigate = useNavigate();
  const toast = useToast();
  const createMutation = useCreateStudent();

  const returnSearch = (location.state as { returnSearch?: string } | null)?.returnSearch ?? '';
  const backTo = `/admin/students${returnSearch}`;

  return (
    <div className="space-y-6">
      <div>
        <p className="label-caps mb-2">Admin</p>
        <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink focus:outline-none">
          Add student
        </h1>
      </div>

      <StudentForm
        mode="create"
        backTo={backTo}
        submitting={createMutation.isPending}
        onSubmitValues={async (values) => {
          const v = values as StudentCreateValues;
          await createMutation.mutateAsync({
            name: v.name.trim(),
            age: v.age,
            gender: v.gender,
            email: v.email.trim(),
            mobile: v.mobile.trim(),
            course: v.course.trim(),
            address: v.address.trim(),
            username: v.username.trim(),
            password: v.password,
          });
          toast.push('Student created.', 'success');
          navigate(backTo, { replace: true });
        }}
      />
    </div>
  );
}

export default AdminStudentNewPage;
