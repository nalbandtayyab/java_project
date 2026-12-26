import { useQueryClient } from '@tanstack/react-query';
import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react';
import { login as apiLogin } from '@/api/auth';
import { api, fetchCsrfToken, setCsrfToken, setUnauthorizedHandler } from '@/api/client';
import type { AuthUser, LoginRequest, LoginResponse } from '@/api/types';

export type AuthStatus = 'loading' | 'authenticated' | 'anonymous';

interface AuthContextValue {
  user: AuthUser | null;
  status: AuthStatus;
  loading: boolean;
  login: (payload: LoginRequest) => Promise<LoginResponse>;
  logout: () => Promise<void>;
  refresh: () => Promise<AuthUser | null>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient();
  const [user, setUser] = useState<AuthUser | null>(null);
  const [status, setStatus] = useState<AuthStatus>('loading');

  const refresh = useCallback(async (): Promise<AuthUser | null> => {
    try {
      const res = await api.get<AuthUser>('/auth/me');
      setUser(res.data);
      setStatus('authenticated');
      return res.data;
    } catch {
      setUser(null);
      setStatus('anonymous');
      return null;
    }
  }, []);

  const login = useCallback(
    async (payload: LoginRequest): Promise<LoginResponse> => {
      const res = await apiLogin(payload);
      await refresh();
      return res;
    },
    [refresh],
  );

  const logout = useCallback(async () => {
    try {
      await api.post('/auth/logout');
    } finally {
      queryClient.clear();
      setUser(null);
      setStatus('anonymous');
      setCsrfToken(null);
      try {
        await fetchCsrfToken(true);
      } catch {
        /* login page will retry fetching CSRF */
      }
    }
  }, [queryClient]);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      queryClient.clear();
      setUser(null);
      setStatus('anonymous');
    });
    return () => setUnauthorizedHandler(null);
  }, [queryClient]);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  return (
    <AuthContext.Provider
      value={{
        user,
        status,
        loading: status === 'loading',
        login,
        logout,
        refresh,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return ctx;
}
