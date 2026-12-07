import { ApiError, apiFetch, getStoredToken } from './client';
import type {
  ActionResult,
  CourseOptionDTO,
  FinalizePeriodResultDTO,
  PeriodConfigRequest,
  PeriodDTO,
  PeriodStatisticsDTO,
  PeriodStatus,
  SectionDecisionResultDTO,
  SectionDTO,
  SectionStatDTO,
  SectionUpsertRequest,
} from '../types/api';

export async function listCourses(): Promise<ActionResult<CourseOptionDTO[]>> {
  return apiFetch<CourseOptionDTO[]>('/api/v1/admin/courses');
}

export async function upsertPeriod(
  periodId: string,
  req: PeriodConfigRequest
): Promise<ActionResult<PeriodDTO>> {
  return apiFetch<PeriodDTO>(`/api/v1/admin/periods/${encodeURIComponent(periodId)}`, {
    method: 'PUT',
    body: JSON.stringify(req),
  });
}

export async function updatePeriodStatus(
  periodId: string,
  status: PeriodStatus
): Promise<ActionResult<PeriodDTO>> {
  return apiFetch<PeriodDTO>(`/api/v1/admin/periods/${encodeURIComponent(periodId)}/status`, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  });
}

export async function createSection(req: SectionUpsertRequest): Promise<ActionResult<SectionDTO>> {
  return apiFetch<SectionDTO>('/api/v1/admin/sections', {
    method: 'POST',
    body: JSON.stringify(req),
  });
}

export async function updateSection(
  sectionId: string,
  req: SectionUpsertRequest
): Promise<ActionResult<SectionDTO>> {
  return apiFetch<SectionDTO>(`/api/v1/admin/sections/${encodeURIComponent(sectionId)}`, {
    method: 'PUT',
    body: JSON.stringify(req),
  });
}

export async function updateSectionCapacity(
  sectionId: string,
  newMax: number
): Promise<ActionResult<SectionDTO>> {
  return apiFetch<SectionDTO>(`/api/v1/admin/sections/${encodeURIComponent(sectionId)}/capacity`, {
    method: 'PATCH',
    body: JSON.stringify({ newMax }),
  });
}

export async function getPeriodStatistics(
  periodId: string
): Promise<ActionResult<PeriodStatisticsDTO>> {
  return apiFetch<PeriodStatisticsDTO>(
    `/api/v1/admin/periods/${encodeURIComponent(periodId)}/statistics`
  );
}

export async function getUnderEnrolledSections(
  periodId: string
): Promise<ActionResult<SectionStatDTO[]>> {
  return apiFetch<SectionStatDTO[]>(
    `/api/v1/admin/periods/${encodeURIComponent(periodId)}/under-enrolled`
  );
}

export async function decideUnderEnrolledSection(
  sectionId: string,
  keepOpen: boolean
): Promise<ActionResult<SectionDecisionResultDTO>> {
  return apiFetch<SectionDecisionResultDTO>(
    `/api/v1/admin/sections/${encodeURIComponent(sectionId)}/decision`,
    {
      method: 'PATCH',
      body: JSON.stringify({ keepOpen }),
    }
  );
}

export async function finalizePeriod(
  periodId: string
): Promise<ActionResult<FinalizePeriodResultDTO>> {
  return apiFetch<FinalizePeriodResultDTO>(
    `/api/v1/admin/periods/${encodeURIComponent(periodId)}/finalize`,
    { method: 'POST' }
  );
}

async function downloadCsvWithAuth(url: string, fallbackFilename: string): Promise<void> {
  const token = getStoredToken();
  const res = await fetch(url, {
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  });

  if (!res.ok) {
    let errCode = 'ERR_SYSTEM';
    let errMessage = 'Không thể xuất file CSV danh sách lớp.';
    try {
      const json = (await res.json()) as ActionResult<unknown>;
      errCode = json.code || errCode;
      errMessage = json.message || errMessage;
    } catch {
      // ignore non-JSON fallback
    }
    throw new ApiError(errCode, errMessage, res.status);
  }

  const blob = await res.blob();
  const objectUrl = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = objectUrl;
  link.download = fallbackFilename;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(objectUrl);
}

export async function downloadPeriodRosterCsv(periodId: string): Promise<void> {
  await downloadCsvWithAuth(
    `/api/v1/admin/periods/${encodeURIComponent(periodId)}/roster.csv`,
    `danh-sach-lop-${periodId}.csv`
  );
}

export async function downloadSectionRosterCsv(sectionId: string): Promise<void> {
  await downloadCsvWithAuth(
    `/api/v1/admin/sections/${encodeURIComponent(sectionId)}/roster.csv`,
    `danh-sach-lop-${sectionId}.csv`
  );
}
