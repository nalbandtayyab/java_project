import { useEffect, useRef, useState } from 'react';
import { zodResolver } from '@hookform/resolvers/zod';
import axios from 'axios';
import { useForm } from 'react-hook-form';
import { Link, useBlocker } from 'react-router-dom';
import { extractApiError } from '@/api/client';
import type { Student } from '@/api/types';
import { Button, Input, Modal, Select, Textarea } from '@/components/ui';
import { AuthBanner } from '@/pages/auth/components/AuthBanner';
import { PasswordField } from '@/pages/auth/components/PasswordField';
import {
  GENDER_VALUES,
  mapFieldErrors,
  studentCreateSchema,
  studentUpdateSchema,
  type StudentCreateValues,
  type StudentUpdateValues,
} from '@/validation/studentSchema';

const GENDER_OPTIONS = GENDER_VALUES.map((g) => ({ value: g, label: g }));

const FIELDS = [
  'name',
  'age',
  'gender',
  'email',
  'mobile',
  'course',
  'address',
  'username',
  'password',
] as const;

interface StudentFormProps {
  mode: 'create' | 'edit';
  initial?: Student;
  backTo: string;
  submitting: boolean;
  onSubmitValues: (values: StudentCreateValues | StudentUpdateValues) => Promise<void>;
}

export function StudentForm({ mode, initial, backTo, submitting, onSubmitValues }: StudentFormProps) {
  const [banner, setBanner] = useState<string | null>(null);
  const bypassGuardRef = useRef(false);

  const schema = mode === 'create' ? studentCreateSchema : studentUpdateSchema;

  const {
    register,
    handleSubmit,
    setError,
    setFocus,
    formState: { errors, isDirty },
  } = useForm<StudentUpdateValues>({
    resolver: zodResolver(schema),
    mode: 'onBlur',
    reValidateMode: 'onChange',
    shouldFocusError: true,
    defaultValues: {
      name: initial?.name ?? '',
      age: initial?.age,
      gender: initial?.gender,
      email: initial?.email ?? '',
      mobile: initial?.mobile ?? '',
      course: initial?.course ?? '',
      address: initial?.address ?? '',
      username: initial?.username ?? '',
      password: '',
    },
  });

  // Unsaved-changes guard on tab close and in-app navigation.
  const blocker = useBlocker(() => isDirty && !submitting && !bypassGuardRef.current);

  useEffect(() => {
    if (!isDirty || submitting) return;
    const onBeforeUnload = (event: BeforeUnloadEvent) => {
      event.preventDefault();
      event.returnValue = '';
    };
    window.addEventListener('beforeunload', onBeforeUnload);
    return () => window.removeEventListener('beforeunload', onBeforeUnload);
  }, [isDirty, submitting]);

  const handleFormSubmit = async (values: StudentUpdateValues) => {
    setBanner(null);
    try {
      bypassGuardRef.current = true;
      await onSubmitValues(values);
    } catch (err) {
      bypassGuardRef.current = false;
      if (axios.isAxiosError(err)) {
        const status = err.response?.status;
        const apiErr = extractApiError(err);
        if ((status === 400 || status === 409) && apiErr) {
          const mapped = mapFieldErrors(apiErr, setError, FIELDS);
          if (mapped && apiErr.fieldErrors[0]) {
            const field = apiErr.fieldErrors[0].field;
            if ((FIELDS as ReadonlyArray<string>).includes(field)) {
              setFocus(field as (typeof FIELDS)[number]);
            }
            return;
          }
          setBanner(apiErr.message);
          return;
        }
      }
      setBanner('Could not save student. Try again.');
    }
  };

  return (
    <div className="max-w-[640px]">
      {banner ? <AuthBanner tone="error">{banner}</AuthBanner> : null}

      <form onSubmit={handleSubmit(handleFormSubmit)} noValidate className="space-y-8">
        <fieldset className="border-t border-rule pt-5">
          <legend className="label-caps pr-3">Personal</legend>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="sm:col-span-2">
              <Input
                id="sf-name"
                label="Full name"
                disabled={submitting}
                error={errors.name?.message}
                {...register('name')}
              />
            </div>

            <Input
              id="sf-age"
              label="Age"
              type="number"
              min={15}
              max={100}
              disabled={submitting}
              error={errors.age?.message}
              {...register('age')}
            />

            <Select
              id="sf-gender"
              label="Gender"
              placeholder="Select gender"
              options={GENDER_OPTIONS}
              disabled={submitting}
              error={errors.gender?.message}
              {...register('gender')}
            />

            <Input
              id="sf-mobile"
              label="Mobile number"
              inputMode="numeric"
              maxLength={10}
              hint="10 digits"
              disabled={submitting}
              error={errors.mobile?.message}
              {...register('mobile')}
            />

            <div className="sm:col-span-2">
              <Textarea
                id="sf-address"
                label="Address"
                rows={2}
                maxLength={255}
                disabled={submitting}
                error={errors.address?.message}
                {...register('address')}
              />
            </div>
          </div>
        </fieldset>

        <fieldset className="border-t border-rule pt-5">
          <legend className="label-caps pr-3">Academic</legend>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Input
              id="sf-course"
              label="Course"
              maxLength={100}
              disabled={submitting}
              error={errors.course?.message}
              {...register('course')}
            />
            <Input
              id="sf-email"
              label="Email"
              type="email"
              maxLength={150}
              disabled={submitting}
              error={errors.email?.message}
              {...register('email')}
            />
          </div>
        </fieldset>

        <fieldset className="border-t border-rule pt-5">
          <legend className="label-caps pr-3">Account</legend>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Input
              id="sf-username"
              label="Username"
              maxLength={20}
              hint="4-20 alphanumeric"
              disabled={submitting}
              error={errors.username?.message}
              {...register('username')}
            />
            <PasswordField
              id="sf-password"
              label={mode === 'edit' ? 'New password' : 'Password'}
              autoComplete="new-password"
              hint={
                mode === 'edit'
                  ? 'Leave blank to keep the current password.'
                  : '8 characters minimum'
              }
              disabled={submitting}
              error={errors.password?.message}
              {...register('password')}
            />
          </div>
        </fieldset>

        <div className="pt-2 flex items-center gap-4">
          <Button type="submit" variant="primary" loading={submitting}>
            {mode === 'edit' ? 'Save changes' : 'Create student'}
          </Button>
          <Link to={backTo} className="text-xs text-ink-secondary hover:text-ink">
            Cancel
          </Link>
        </div>
      </form>

      <Modal
        open={blocker.state === 'blocked'}
        title="Discard changes?"
        description="You have unsaved changes on this form."
        onClose={() => blocker.reset?.()}
        footer={
          <>
            <Button variant="secondary" onClick={() => blocker.reset?.()}>
              Keep editing
            </Button>
            <Button variant="danger" onClick={() => blocker.proceed?.()}>
              Discard
            </Button>
          </>
        }
      >
        <p className="text-xs text-ink-muted">Leaving now will drop anything you typed.</p>
      </Modal>
    </div>
  );
}
