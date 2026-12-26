import axios, { AxiosError, type InternalAxiosRequestConfig } from 'axios';
import type { ApiError, CsrfResponse } from './types';

const API_BASE = import.meta.env.VITE_API_BASE || '/api/v1';
const SAFE_METHODS = new Set(['get', 'head', 'options']);

let cachedCsrfToken: string | null = null;
let pendingCsrfRequest: Promise<string> | null = null;
let onUnauthorizedHandler: (() => void) | null = null;

export const api = axios.create({
  baseURL: API_BASE,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
});

export function setCsrfToken(token: string | null): void {
  cachedCsrfToken = token;
}

export function setUnauthorizedHandler(handler: (() => void) | null): void {
  onUnauthorizedHandler = handler;
}

export async function fetchCsrfToken(forceRefresh = false): Promise<string> {
  if (cachedCsrfToken && !forceRefresh) {
    return cachedCsrfToken;
  }
  if (pendingCsrfRequest && !forceRefresh) {
    return pendingCsrfRequest;
  }
  pendingCsrfRequest = api
    .get<CsrfResponse>('/csrf')
    .then((res) => {
      cachedCsrfToken = res.data.csrfToken;
      return cachedCsrfToken;
    })
    .finally(() => {
      pendingCsrfRequest = null;
    });
  return pendingCsrfRequest;
}

interface RetriableConfig extends InternalAxiosRequestConfig {
  _csrfRetried?: boolean;
}

api.interceptors.request.use(async (config: RetriableConfig) => {
  const method = (config.method ?? 'get').toLowerCase();
  if (!SAFE_METHODS.has(method)) {
    const token = await fetchCsrfToken(false);
    config.headers.set('X-CSRF-Token', token);
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<ApiError>) => {
    const status = error.response?.status;
    const config = error.config as RetriableConfig | undefined;
    const requestUrl = config?.url ?? '';

    // Refresh CSRF token once if server reports a stale/missing token
    if (
      status === 403 &&
      config &&
      !config._csrfRetried &&
      !SAFE_METHODS.has((config.method ?? 'get').toLowerCase()) &&
      error.response?.data?.code === 'CSRF_INVALID'
    ) {
      config._csrfRetried = true;
      const fresh = await fetchCsrfToken(true);
      config.headers.set('X-CSRF-Token', fresh);
      return api.request(config);
    }

    const isAuthProbeOrLogin =
      requestUrl.endsWith('/auth/me') || requestUrl.endsWith('/auth/login');

    if (status === 401 && !isAuthProbeOrLogin) {
      setCsrfToken(null);
      onUnauthorizedHandler?.();
      if (typeof window !== 'undefined' && window.location.pathname !== '/login') {
        window.location.assign('/login?expired=1');
      }
    }

    return Promise.reject(error);
  },
);

export function extractApiError(error: unknown): ApiError | null {
  if (axios.isAxiosError<ApiError>(error) && error.response?.data) {
    return error.response.data;
  }
  return null;
}
