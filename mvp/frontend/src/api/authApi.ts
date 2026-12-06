import { apiFetch } from './client';
import type { ActionResult, AuthResponse, UserInfoDTO } from '../types/api';

export async function login(userId: string, password: string): Promise<ActionResult<AuthResponse>> {
  return apiFetch<AuthResponse>('/api/v1/auth/login', {
    method: 'POST',
    body: JSON.stringify({ userId, password }),
  });
}

export async function fetchMe(): Promise<ActionResult<UserInfoDTO>> {
  return apiFetch<UserInfoDTO>('/api/v1/auth/me');
}

export async function pingAdmin(): Promise<ActionResult<string>> {
  return apiFetch<string>('/api/v1/admin/ping');
}
