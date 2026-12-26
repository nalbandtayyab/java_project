import { useEffect, useRef, useState } from 'react';
import { zodResolver } from '@hookform/resolvers/zod';
import axios from 'axios';
import { useForm } from 'react-hook-form';
import { Link, useNavigate } from 'react-router-dom';
import { z } from 'zod';
import { register as registerStudent } from '@/api/auth';
import { extractApiError } from '@/api/client';
import { Button, Input, Select, Textarea } from '@/components/ui';
import {
  GENDER_VALUES,
  mapFieldErrors,
  studentCreateSchema,
} from '@/validation/studentSchema';
import { AuthBanner } from './components/AuthBanner';
import { PasswordField } from './components/PasswordField';

const registerFormSchema = studentCreateSchema
  .extend({
    confirmPassword: z.string().min(1, 'Confirm your password.'),
  })
  .refine((data) => data.password === data.confirmPassword, {
    path: ['confirmPassword'],
    message: 'Passwords do not match.',
  });

type RegisterFormValues = z.infer<typeof registerFormSchema>;

const GENDER_OPTIONS = GENDER_VALUES.map((g) => ({ value: g, label: g }));

const SERVER_FIELDS = [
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

export function RegisterPage() {
  const navigate = useNavigate();
  const headingRef = useRef<HTMLHeadingElement>(null);
  const [banner, setBanner] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    watch,
    setError,
    setFocus,
    formState: { errors, isSubmitting },
  } = useForm<RegisterFormValues>({
    resolver: zodResolver(registerFormSchema),
    mode: 'onBlur',
    reValidateMode: 'onChange',
    shouldFocusError: true,
    defaultValues: {
      name: '',
      gender: undefined,
      email: '',
      mobile: '',
      course: '',
      address: '',
      username: '',
      password: '',
      confirmPassword: '',
    },
  });

  useEffect(() => {
    document.title = 'Register · Student Ledger';
    headingRef.current?.focus();
  }, []);

  const passwordValue = watch('password') ?? '';
  const passwordHint =
    passwordValue.length >= 8 ? 'Long enough' : '8 characters minimum';
  const passwordHintTone = passwordValue.length >= 8 ? 'success' : 'default';

  const onSubmit = async (values: RegisterFormValues) => {
    setBanner(null);
    try {
      await registerStudent({
        name: values.name.trim(),
        age: values.age,
        gender: values.gender,
        email: values.email.trim(),
        mobile: values.mobile.trim(),
        course: values.course.trim(),
        address: values.address.trim(),
        username: values.username.trim(),
        password: values.password,
      });
      navigate('/login?registered=1', { replace: true });
    } catch (err) {
      if (axios.isAxiosError(err)) {
        const status = err.response?.status;
        const apiErr = extractApiError(err);

        if (status === 400 && apiErr) {
          const mapped = mapFieldErrors(apiErr, setError, SERVER_FIELDS);
          if (mapped && apiErr.fieldErrors[0]) {
            const firstField = apiErr.fieldErrors[0].field;
            if ((SERVER_FIELDS as ReadonlyArray<string>).includes(firstField)) {
              setFocus(firstField as (typeof SERVER_FIELDS)[number]);
            }
            return;
          }
          setBanner(apiErr.message || 'Check the highlighted fields and try again.');
          return;
        }

        if (status === 409 && apiErr) {
          const mapped = mapFieldErrors(apiErr, setError, SERVER_FIELDS);
          if (mapped && apiErr.fieldErrors[0]) {
            const field = apiErr.fieldErrors[0].field;
            if ((SERVER_FIELDS as ReadonlyArray<string>).includes(field)) {
              setFocus(field as (typeof SERVER_FIELDS)[number]);
            }
            return;
          }
          const lower = apiErr.message.toLowerCase();
          if (lower.includes('email')) {
            setError('email', { type: 'server', message: 'Email already registered' });
            setFocus('email');
            return;
          }
          if (lower.includes('username')) {
            setError('username', { type: 'server', message: 'Username already taken' });
            setFocus('username');
            return;
          }
          setBanner(apiErr.message);
          return;
        }

        if (status === 429) {
          setBanner('Too many requests. Wait a moment and try again.');
          return;
        }
      }
      setBanner('Could not reach the server. Try again.');
    }
  };

  return (
    <div className="max-w-[640px]">
      <p className="label-caps mb-2">Register</p>
      <h1
        ref={headingRef}
        tabIndex={-1}
        className="font-display text-display text-ink mb-2 focus:outline-none"
      >
        Create a student account
      </h1>
      <p className="text-base text-ink-secondary mb-8">
        Enter your enrollment details. You can edit your mobile number and address later.
      </p>

      {banner ? <AuthBanner tone="error">{banner}</AuthBanner> : null}

      <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-8">
        <fieldset className="border-t border-rule pt-5">
          <legend className="label-caps pr-3">Personal</legend>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="sm:col-span-2">
              <Input
                id="reg-name"
                label="Full name"
                autoComplete="name"
                disabled={isSubmitting}
                error={errors.name?.message}
                {...register('name')}
              />
            </div>

            <Input
              id="reg-age"
              label="Age"
              type="number"
              min={15}
              max={100}
              disabled={isSubmitting}
              error={errors.age?.message}
              {...register('age')}
            />

            <Select
              id="reg-gender"
              label="Gender"
              placeholder="Select gender"
              options={GENDER_OPTIONS}
              disabled={isSubmitting}
              error={errors.gender?.message}
              {...register('gender')}
            />

            <Input
              id="reg-mobile"
              label="Mobile number"
              inputMode="numeric"
              maxLength={10}
              autoComplete="tel"
              hint="10 digits"
              disabled={isSubmitting}
              error={errors.mobile?.message}
              {...register('mobile')}
            />

            <div className="sm:col-span-2">
              <Textarea
                id="reg-address"
                label="Address"
                rows={2}
                maxLength={255}
                autoComplete="street-address"
                disabled={isSubmitting}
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
              id="reg-course"
              label="Course"
              maxLength={100}
              disabled={isSubmitting}
              error={errors.course?.message}
              {...register('course')}
            />

            <Input
              id="reg-email"
              label="Email"
              type="email"
              maxLength={150}
              autoComplete="email"
              disabled={isSubmitting}
              error={errors.email?.message}
              {...register('email')}
            />
          </div>
        </fieldset>

        <fieldset className="border-t border-rule pt-5">
          <legend className="label-caps pr-3">Account</legend>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="sm:col-span-2">
              <Input
                id="reg-username"
                label="Username"
                maxLength={20}
                autoComplete="username"
                hint="4-20 letters or digits"
                disabled={isSubmitting}
                error={errors.username?.message}
                {...register('username')}
              />
            </div>

            <PasswordField
              id="reg-password"
              label="Password"
              autoComplete="new-password"
              hint={passwordHint}
              hintTone={passwordHintTone}
              disabled={isSubmitting}
              error={errors.password?.message}
              {...register('password')}
            />

            <PasswordField
              id="reg-confirm-password"
              label="Confirm password"
              autoComplete="new-password"
              disabled={isSubmitting}
              error={errors.confirmPassword?.message}
              {...register('confirmPassword')}
            />
          </div>
        </fieldset>

        <div className="pt-2 flex items-center gap-4">
          <Button type="submit" variant="primary" loading={isSubmitting}>
            Create account
          </Button>
          <Link to="/login" className="text-xs text-ink-secondary hover:text-ink">
            Already registered? Log in
          </Link>
        </div>
      </form>

      <div className="mt-8 pt-5 border-t border-rule text-xs text-ink-muted">
        <Link to="/" className="text-ink-muted hover:text-ink">
          Back to home
        </Link>
      </div>
    </div>
  );
}

export default RegisterPage;
