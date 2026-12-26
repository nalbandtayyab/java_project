import { api, fetchCsrfToken, setCsrfToken } from './client';
import type { CsrfResponse, LoginRequest, LoginResponse, RegisterRequest } from './types';

export async function getCsrf(): Promise<CsrfResponse> {
  const res = await api.get<CsrfResponse>('/csrf');
  setCsrfToken(res.data.csrfToken);
  return res.data;
}

export async function login(payload: LoginRequest): Promise<LoginResponse> {
  await fetchCsrfToken(false);
  const res = await api.post<LoginResponse>('/auth/login', payload);
  setCsrfToken(res.data.csrfToken);
  return res.data;
}

export async function register(payload: RegisterRequest): Promise<void> {
  await fetchCsrfToken(false);
  await api.post('/auth/register', payload);
}
