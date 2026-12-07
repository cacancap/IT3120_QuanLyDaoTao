import { apiFetch } from './client';
import type {
  ActionResult,
  DropResultDTO,
  PeriodDTO,
  RegistrationDTO,
  SectionDTO,
  TimetableView,
} from '../types/api';

export async function getActivePeriod(): Promise<ActionResult<PeriodDTO>> {
  return apiFetch<PeriodDTO>('/api/v1/periods/active');
}

export async function listPeriods(): Promise<ActionResult<PeriodDTO[]>> {
  return apiFetch<PeriodDTO[]>('/api/v1/periods');
}

export async function searchSections(
  periodId: string,
  keyword = '',
  onlyAvailable = false,
  switchFromSectionId?: string
): Promise<ActionResult<SectionDTO[]>> {
  const params = new URLSearchParams({ periodId });
  if (keyword.trim()) {
    params.set('keyword', keyword.trim());
  }
  if (onlyAvailable) {
    params.set('onlyAvailable', 'true');
  }
  if (switchFromSectionId && switchFromSectionId.trim()) {
    params.set('switchFromSectionId', switchFromSectionId.trim());
  }
  return apiFetch<SectionDTO[]>(`/api/v1/sections?${params.toString()}`);
}

export async function registerSection(
  periodId: string,
  sectionId: string
): Promise<ActionResult<RegistrationDTO>> {
  return apiFetch<RegistrationDTO>('/api/v1/registrations', {
    method: 'POST',
    body: JSON.stringify({ periodId, sectionId }),
  });
}

export async function dropSection(
  periodId: string,
  sectionId: string
): Promise<ActionResult<DropResultDTO>> {
  const params = new URLSearchParams({ periodId });
  return apiFetch<DropResultDTO>(
    `/api/v1/registrations/${encodeURIComponent(sectionId)}?${params.toString()}`,
    { method: 'DELETE' }
  );
}

export async function switchSection(
  periodId: string,
  oldSectionId: string,
  newSectionId: string
): Promise<ActionResult<RegistrationDTO>> {
  return apiFetch<RegistrationDTO>('/api/v1/registrations/switch', {
    method: 'PUT',
    body: JSON.stringify({ periodId, oldSectionId, newSectionId }),
  });
}

export async function getTimetable(periodId: string): Promise<ActionResult<TimetableView>> {
  const params = new URLSearchParams({ periodId });
  return apiFetch<TimetableView>(`/api/v1/registrations/timetable?${params.toString()}`);
}
