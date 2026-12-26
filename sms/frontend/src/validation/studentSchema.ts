import type { FieldValues, Path, UseFormSetError } from 'react-hook-form';
import { z } from 'zod';
import type { ApiError } from '@/api/types';

export const GENDER_VALUES = ['Male', 'Female', 'Other'] as const;

export const loginSchema = z.object({
  role: z.enum(['student', 'admin']),
  username: z.string().trim().min(1, 'Enter your username.'),
  password: z.string().min(1, 'Enter your password.'),
  remember: z.boolean().optional(),
});

export type LoginFormValues = z.infer<typeof loginSchema>;

const studentBaseFields = {
  name: z.string().trim().min(1, 'Name is required.').max(100, 'Name must be at most 100 characters.'),
  age: z.coerce
    .number({ invalid_type_error: 'Enter a valid age.' })
    .int('Age must be a whole number.')
    .min(15, 'Age must be between 15 and 100.')
    .max(100, 'Age must be between 15 and 100.'),
  gender: z.enum(GENDER_VALUES, {
    errorMap: () => ({ message: 'Select Male, Female, or Other.' }),
  }),
  email: z
    .string()
    .trim()
    .min(1, 'Email is required.')
    .email('Enter a valid email address.')
    .max(150, 'Email must be at most 150 characters.'),
  mobile: z.string().trim().regex(/^[0-9]{10}$/, 'Mobile number must be exactly 10 digits.'),
  course: z.string().trim().min(1, 'Course is required.').max(100, 'Course must be at most 100 characters.'),
  address: z.string().trim().min(1, 'Address is required.').max(255, 'Address must be at most 255 characters.'),
  username: z
    .string()
    .trim()
    .regex(/^[A-Za-z0-9]{4,20}$/, 'Username must be 4-20 alphanumeric characters.'),
};

export const studentCreateSchema = z.object({
  ...studentBaseFields,
  password: z
    .string()
    .min(8, 'Password must be at least 8 characters.')
    .max(72, 'Password must be at most 72 characters.'),
});

export type StudentCreateValues = z.infer<typeof studentCreateSchema>;

export const studentUpdateSchema = z.object({
  ...studentBaseFields,
  password: z
    .string()
    .refine((val) => val === '' || (val.trim().length >= 8 && val.length <= 72), {
      message: 'New password must be between 8 and 72 characters.',
    })
    .optional(),
});

export type StudentUpdateValues = z.infer<typeof studentUpdateSchema>;

export const contactUpdateSchema = z.object({
  mobile: studentBaseFields.mobile,
  address: studentBaseFields.address,
});

export type ContactUpdateValues = z.infer<typeof contactUpdateSchema>;

/**
 * Maps backend ApiError.fieldErrors directly onto React Hook Form fields.
 */
export function mapFieldErrors<T extends FieldValues>(
  apiError: ApiError | null,
  setError: UseFormSetError<T>,
  allowedFields: ReadonlyArray<Path<T>>,
): boolean {
  if (!apiError || !Array.isArray(apiError.fieldErrors) || apiError.fieldErrors.length === 0) {
    return false;
  }
  const allowed = new Set<string>(allowedFields);
  let mapped = false;
  for (const item of apiError.fieldErrors) {
    if (allowed.has(item.field)) {
      setError(item.field as Path<T>, { type: 'server', message: item.message });
      mapped = true;
    }
  }
  return mapped;
}
