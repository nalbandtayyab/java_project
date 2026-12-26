import { useEffect, useRef, useState } from 'react';
import { zodResolver } from '@hookform/resolvers/zod';
import axios from 'axios';
import { useForm } from 'react-hook-form';
import { Link, useNavigate } from 'react-router-dom';
import { extractApiError } from '@/api/client';
import { useProfile, useUpdateContact } from '@/api/hooks';
import { Button, Input, LockIcon, Skeleton, Textarea, useToast } from '@/components/ui';
import { AuthBanner } from '@/pages/auth/components/AuthBanner';
import { usePageMeta } from '@/utils/usePageMeta';
import {
  contactUpdateSchema,
  mapFieldErrors,
  type ContactUpdateValues,
} from '@/validation/studentSchema';

const EDITABLE_FIELDS = ['mobile', 'address'] as const;

export function StudentEditProfilePage() {
  const headingRef = useRef<HTMLHeadingElement>(null);
  usePageMeta('Edit contact details', headingRef);

  const navigate = useNavigate();
  const toast = useToast();
  const [banner, setBanner] = useState<string | null>(null);

  const { data, isLoading, isError, refetch } = useProfile();
  const updateMutation = useUpdateContact();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    setFocus,
    formState: { errors },
  } = useForm<ContactUpdateValues>({
    resolver: zodResolver(contactUpdateSchema),
    mode: 'onBlur',
    reValidateMode: 'onChange',
    defaultValues: {
      mobile: '',
      address: '',
    },
  });

  useEffect(() => {
    if (data) {
      reset({
        mobile: data.mobile,
        address: data.address,
      });
    }
  }, [data, reset]);

  if (isLoading) {
    return (
      <div className="space-y-4 max-w-[640px]">
        <Skeleton className="h-3 w-20" />
        <Skeleton className="h-10 w-64" />
        <Skeleton className="h-48 w-full" />
      </div>
    );
  }

  if (isError || !data) {
    return (
      <div className="border-t border-rule pt-6 max-w-md">
        <p className="label-caps mb-2">Student</p>
        <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink mb-3 focus:outline-none">
          Edit contact details
        </h1>
        <p className="text-base text-danger mb-4">Could not load your profile.</p>
        <Button variant="secondary" onClick={() => void refetch()}>
          Retry
        </Button>
      </div>
    );
  }

  const onSubmit = async (values: ContactUpdateValues) => {
    setBanner(null);
    try {
      await updateMutation.mutateAsync({
        mobile: values.mobile.trim(),
        address: values.address.trim(),
      });
      toast.push('Contact details updated.', 'success');
      navigate('/student/profile', { replace: true });
    } catch (err) {
      if (axios.isAxiosError(err)) {
        const apiErr = extractApiError(err);
        if (err.response?.status === 400 && apiErr) {
          const mapped = mapFieldErrors(apiErr, setError, EDITABLE_FIELDS);
          if (mapped && apiErr.fieldErrors[0]) {
            const field = apiErr.fieldErrors[0].field;
            if ((EDITABLE_FIELDS as ReadonlyArray<string>).includes(field)) {
              setFocus(field as (typeof EDITABLE_FIELDS)[number]);
            }
            return;
          }
          setBanner(apiErr.message);
          return;
        }
      }
      setBanner('Could not save changes. Try again.');
    }
  };

  return (
    <div className="space-y-8 max-w-[640px]">
      <div>
        <p className="label-caps mb-2">Student</p>
        <h1 ref={headingRef} tabIndex={-1} className="font-display text-display text-ink focus:outline-none">
          Edit contact details
        </h1>
      </div>

      <section className="border-t border-b border-rule py-5 bg-surface px-5 rounded">
        <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
          <span className="label-caps">Locked fields</span>
          <span className="text-xs text-ink-muted">Contact an administrator to change this.</span>
        </div>
        <dl className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
          {[
            ['Student ID', `#${data.studentId}`],
            ['Name', data.name],
            ['Age', String(data.age)],
            ['Gender', data.gender],
            ['Email', data.email],
            ['Course', data.course],
            ['Username', data.username],
          ].map(([label, value]) => (
            <div key={label} className="flex items-center justify-between gap-3 border-b border-rule pb-1.5">
              <dt className="inline-flex items-center gap-1.5 text-ink-muted">
                <LockIcon className="w-3 h-3" />
                {label}
              </dt>
              <dd className="text-ink-secondary truncate">{value}</dd>
            </div>
          ))}
        </dl>
      </section>

      {banner ? <AuthBanner tone="error">{banner}</AuthBanner> : null}

      <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-5">
        <Input
          id="edit-mobile"
          label="Mobile number"
          inputMode="numeric"
          maxLength={10}
          hint="10 digits"
          disabled={updateMutation.isPending}
          error={errors.mobile?.message}
          {...register('mobile')}
        />

        <Textarea
          id="edit-address"
          label="Address"
          rows={3}
          maxLength={255}
          disabled={updateMutation.isPending}
          error={errors.address?.message}
          {...register('address')}
        />

        <div className="pt-2 flex items-center gap-4">
          <Button type="submit" variant="primary" loading={updateMutation.isPending}>
            Save changes
          </Button>
          <Link to="/student/profile" className="text-xs text-ink-secondary hover:text-ink">
            Cancel
          </Link>
        </div>
      </form>
    </div>
  );
}

export default StudentEditProfilePage;
