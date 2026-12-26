import type { ReactNode } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import type { Role } from '@/api/types';
import { Skeleton } from '@/components/ui';
import { useAuth } from './AuthContext';

interface ProtectedRouteProps {
  role?: Role;
  children: ReactNode;
}

export function ProtectedRoute({ role, children }: ProtectedRouteProps) {
  const { user, status } = useAuth();
  const location = useLocation();

  if (status === 'loading') {
    return (
      <div className="max-w-content mx-auto px-6 py-12 space-y-4">
        <Skeleton className="h-3 w-20" />
        <Skeleton className="h-9 w-64" />
        <Skeleton className="h-4 w-80" />
        <Skeleton className="h-48 w-full mt-4" />
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" state={{ from: `${location.pathname}${location.search}` }} replace />;
  }

  if (role && user.role !== role) {
    return <Navigate to="/403" replace />;
  }

  return <>{children}</>;
}
