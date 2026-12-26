export type Role = 'admin' | 'student';
export type Gender = 'Male' | 'Female' | 'Other';

export interface AuthUser {
  userId: number;
  username: string;
  role: Role;
}

export interface Student {
  studentId: number;
  name: string;
  age: number;
  gender: Gender;
  email: string;
  mobile: string;
  course: string;
  address: string;
  username: string;
  createdAt?: string | null;
  updatedAt?: string | null;
}

export interface StudentSummary {
  id: number;
  name: string;
  course: string;
  email: string;
  mobile: string;
  age: number;
  gender: Gender;
  createdAt?: string | null;
}

export interface StudentPage {
  items: StudentSummary[];
  page: number;
  size: number;
  total: number;
  totalPages: number;
}

export interface CourseCount {
  course: string;
  count: number;
}

export interface GenderCount {
  gender: string;
  count: number;
}

export interface DashboardStats {
  total: number;
  courseCount: number;
  newestRegistration: string | null;
  byCourse: CourseCount[];
  byGender: GenderCount[];
  courses: string[];
  recent: StudentSummary[];
}

export interface FieldErrorItem {
  field: string;
  message: string;
}

export interface ApiError {
  timestamp: string;
  status: number;
  code: string;
  message: string;
  fieldErrors: FieldErrorItem[];
  requestId?: string;
  retryAfterSeconds?: number;
}

export interface CsrfResponse {
  csrfToken: string;
  rememberedUsername?: string | null;
}

export interface LoginRequest {
  role: Role;
  username: string;
  password: string;
  remember: boolean;
}

export interface LoginResponse {
  role: Role;
  username: string;
  csrfToken: string;
}

export interface RegisterRequest {
  name: string;
  age: number;
  gender: Gender;
  email: string;
  mobile: string;
  course: string;
  address: string;
  username: string;
  password: string;
}

export interface StudentUpdateRequest {
  name: string;
  age: number;
  gender: Gender;
  email: string;
  mobile: string;
  course: string;
  address: string;
  username: string;
  password?: string;
}

export interface ContactUpdateRequest {
  mobile: string;
  address: string;
}

export interface StudentQueryParams {
  q?: string;
  course?: string;
  sort?: string;
  dir?: 'asc' | 'desc';
  page?: number;
  size?: number;
}

export type AttendanceStatus = 'Present' | 'Absent' | 'Late';

export interface AttendanceRecord {
  attendanceId: number;
  studentId: number;
  studentName: string;
  studentCourse: string;
  subject: string;
  date: string;
  status: AttendanceStatus;
  remarks?: string | null;
}

export interface AttendanceSummary {
  studentId?: number | null;
  course?: string | null;
  label: string;
  total: number;
  present: number;
  late: number;
  absent: number;
  percentage: number;
}

export interface AdminAttendanceOverview {
  overall: AttendanceSummary;
  byCourse: AttendanceSummary[];
  perStudent: AttendanceSummary[];
  subjects: string[];
  records: AttendanceRecord[];
}

export interface StudentAttendanceOverview {
  overall: AttendanceSummary;
  bySubject: AttendanceSummary[];
  records: AttendanceRecord[];
}

export interface AttendanceBatchPayload {
  date: string;
  subject: string;
  entries: Array<{
    studentId: number;
    status: AttendanceStatus;
    remarks?: string;
  }>;
}
