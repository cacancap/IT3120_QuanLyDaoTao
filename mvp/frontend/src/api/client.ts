import type { ActionResult } from '../types/api';

export const TOKEN_STORAGE_KEY = 'it3120_token';

export class ApiError extends Error {
  readonly code: string;
  readonly status: number;

  constructor(code: string, message: string, status: number) {
    super(message);
    this.name = 'ApiError';
    this.code = code;
    this.status = status;
  }
}

export function getStoredToken(): string | null {
  return sessionStorage.getItem(TOKEN_STORAGE_KEY);
}

export function setStoredToken(token: string | null): void {
  if (token) {
    sessionStorage.setItem(TOKEN_STORAGE_KEY, token);
  } else {
    sessionStorage.removeItem(TOKEN_STORAGE_KEY);
    localStorage.removeItem(TOKEN_STORAGE_KEY);
  }
}

export async function apiFetch<T>(path: string, options: RequestInit = {}): Promise<ActionResult<T>> {
  const token = getStoredToken();
  const headers = new Headers(options.headers);
  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(path, {
    ...options,
    headers,
  });

  let payload: ActionResult<T> | null = null;
  try {
    payload = (await response.json()) as ActionResult<T>;
  } catch {
    throw new ApiError('ERR_SYSTEM', 'Không thể đọc phản hồi từ máy chủ.', response.status);
  }

  if (!response.ok || !payload.success) {
    throw new ApiError(
      payload?.code || 'ERR_SYSTEM',
      payload?.message || 'Thao tác không thành công.',
      response.status
    );
  }

  return payload;
}
