import { lazy, Suspense, type ReactNode } from 'react';
import { createBrowserRouter } from 'react-router-dom';
import { ProtectedRoute } from '@/auth/ProtectedRoute';
import { Skeleton } from '@/components/ui';
import { AppLayout, AuthLayout, PublicLayout } from './Layouts';

const LandingPage = lazy(() => import('@/pages/landing/LandingPage'));
const LoginPage = lazy(() => import('@/pages/auth/LoginPage'));
const RegisterPage = lazy(() => import('@/pages/auth/RegisterPage'));

const AdminDashboardPage = lazy(() => import('@/pages/admin/AdminDashboardPage'));
const AdminStudentsPage = lazy(() => import('@/pages/admin/AdminStudentsPage'));
const AdminStudentNewPage = lazy(() => import('@/pages/admin/AdminStudentNewPage'));
const AdminStudentDetailPage = lazy(() => import('@/pages/admin/AdminStudentDetailPage'));
const AdminStudentEditPage = lazy(() => import('@/pages/admin/AdminStudentEditPage'));
const AdminAttendancePage = lazy(() => import('@/pages/admin/AdminAttendancePage'));
const AdminTechnologiesPage = lazy(() => import('@/pages/admin/AdminTechnologiesPage'));

const StudentDashboardPage = lazy(() => import('@/pages/student/StudentDashboardPage'));
const StudentProfilePage = lazy(() => import('@/pages/student/StudentProfilePage'));
const StudentEditProfilePage = lazy(() => import('@/pages/student/StudentEditProfilePage'));
const StudentAttendancePage = lazy(() => import('@/pages/student/StudentAttendancePage'));

const ForbiddenPage = lazy(() => import('@/pages/errors/ForbiddenPage'));
const NotFoundPage = lazy(() => import('@/pages/errors/NotFoundPage'));

function RouteFallback() {
  return (
    <div className="max-w-content mx-auto px-6 py-12 space-y-4">
      <Skeleton className="h-3 w-20" />
      <Skeleton className="h-9 w-56" />
      <Skeleton className="h-36 w-full" />
    </div>
  );
}

function wrap(node: ReactNode) {
  return <Suspense fallback={<RouteFallback />}>{node}</Suspense>;
}

export const router = createBrowserRouter([
  {
    path: '/',
    element: wrap(<LandingPage />),
  },
  {
    element: <PublicLayout />,
    children: [
      { path: '/403', element: wrap(<ForbiddenPage />) },
      { path: '/404', element: wrap(<NotFoundPage />) },
      { path: '*', element: wrap(<NotFoundPage />) },
    ],
  },
  {
    element: <AuthLayout />,
    children: [
      { path: '/login', element: wrap(<LoginPage />) },
      { path: '/register', element: wrap(<RegisterPage />) },
    ],
  },
  {
    path: '/admin',
    element: (
      <ProtectedRoute role="admin">
        <AppLayout role="admin" />
      </ProtectedRoute>
    ),
    children: [
      { index: true, element: wrap(<AdminDashboardPage />) },
      { path: 'students', element: wrap(<AdminStudentsPage />) },
      { path: 'students/new', element: wrap(<AdminStudentNewPage />) },
      { path: 'students/:id', element: wrap(<AdminStudentDetailPage />) },
      { path: 'students/:id/edit', element: wrap(<AdminStudentEditPage />) },
      { path: 'attendance', element: wrap(<AdminAttendancePage />) },
      { path: 'technologies', element: wrap(<AdminTechnologiesPage />) },
    ],
  },
  {
    path: '/student',
    element: (
      <ProtectedRoute role="student">
        <AppLayout role="student" />
      </ProtectedRoute>
    ),
    children: [
      { index: true, element: wrap(<StudentDashboardPage />) },
      { path: 'profile', element: wrap(<StudentProfilePage />) },
      { path: 'profile/edit', element: wrap(<StudentEditProfilePage />) },
      { path: 'attendance', element: wrap(<StudentAttendancePage />) },
    ],
  },
]);
