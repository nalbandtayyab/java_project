import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from './client';
import type {
  AdminAttendanceOverview,
  AttendanceBatchPayload,
  ContactUpdateRequest,
  DashboardStats,
  RegisterRequest,
  Student,
  StudentAttendanceOverview,
  StudentPage,
  StudentQueryParams,
  StudentUpdateRequest,
} from './types';

export const queryKeys = {
  stats: ['admin', 'stats'] as const,
  students: (params: StudentQueryParams) => ['admin', 'students', params] as const,
  student: (id: number) => ['admin', 'student', id] as const,
  adminAttendance: (filters: { date?: string; subject?: string; course?: string }) =>
    ['admin', 'attendance', filters] as const,
  profile: ['student', 'profile'] as const,
  studentAttendance: (subject?: string) => ['student', 'attendance', subject ?? ''] as const,
};

export function useStats() {
  return useQuery({
    queryKey: queryKeys.stats,
    queryFn: async () => (await api.get<DashboardStats>('/admin/stats')).data,
  });
}

export function useStudents(params: StudentQueryParams) {
  return useQuery({
    queryKey: queryKeys.students(params),
    queryFn: async () => {
      const searchParams = new URLSearchParams();
      if (params.q) searchParams.set('q', params.q);
      if (params.course) searchParams.set('course', params.course);
      if (params.sort) searchParams.set('sort', params.sort);
      if (params.dir) searchParams.set('dir', params.dir);
      if (params.page) searchParams.set('page', String(params.page));
      if (params.size) searchParams.set('size', String(params.size));
      const res = await api.get<StudentPage>(`/admin/students?${searchParams.toString()}`);
      return res.data;
    },
    placeholderData: keepPreviousData,
  });
}

export function useStudent(id: number | null) {
  return useQuery({
    queryKey: queryKeys.student(id ?? 0),
    enabled: id !== null && Number.isInteger(id) && id > 0,
    queryFn: async () => (await api.get<Student>(`/admin/students/${id}`)).data,
  });
}

export function useCreateStudent() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (payload: RegisterRequest) =>
      (await api.post<Student>('/admin/students', payload)).data,
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: ['admin'] });
    },
  });
}

export function useUpdateStudent(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (payload: StudentUpdateRequest) =>
      (await api.put<Student>(`/admin/students/${id}`, payload)).data,
    onSuccess: (updated) => {
      qc.setQueryData(queryKeys.student(id), updated);
      void qc.invalidateQueries({ queryKey: ['admin', 'students'] });
      void qc.invalidateQueries({ queryKey: queryKeys.stats });
    },
  });
}

export function useDeleteStudent() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (id: number) => {
      await api.delete(`/admin/students/${id}`);
    },
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: ['admin'] });
    },
  });
}

export function useProfile() {
  return useQuery({
    queryKey: queryKeys.profile,
    queryFn: async () => (await api.get<Student>('/student/profile')).data,
  });
}

export function useUpdateContact() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (payload: ContactUpdateRequest) =>
      (await api.patch<Student>('/student/profile', payload)).data,
    onSuccess: (updated) => {
      qc.setQueryData(queryKeys.profile, updated);
    },
  });
}

export function useAdminAttendance(filters: { date?: string; subject?: string; course?: string }) {
  return useQuery({
    queryKey: queryKeys.adminAttendance(filters),
    queryFn: async () => {
      const sp = new URLSearchParams();
      if (filters.date) sp.set('date', filters.date);
      if (filters.subject) sp.set('subject', filters.subject);
      if (filters.course) sp.set('course', filters.course);
      const qs = sp.toString();
      return (await api.get<AdminAttendanceOverview>(`/admin/attendance${qs ? `?${qs}` : ''}`)).data;
    },
  });
}

export function useSaveAttendance() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (payload: AttendanceBatchPayload) =>
      (await api.post<{ saved: number; date: string; subject: string }>('/admin/attendance', payload)).data,
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: ['admin', 'attendance'] });
    },
  });
}

export function useDeleteAttendance() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (id: number) => {
      await api.delete(`/admin/attendance/${id}`);
    },
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: ['admin', 'attendance'] });
    },
  });
}

export function useStudentAttendance(subject?: string) {
  return useQuery({
    queryKey: queryKeys.studentAttendance(subject),
    queryFn: async () => {
      const qs = subject ? `?subject=${encodeURIComponent(subject)}` : '';
      return (await api.get<StudentAttendanceOverview>(`/student/attendance${qs}`)).data;
    },
  });
}
