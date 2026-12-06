export interface ActionResult<T> {
  success: boolean;
  code: string;
  message: string;
  data: T;
}

export interface UserInfoDTO {
  userId: string;
  fullName: string;
  email: string;
  role: 'STUDENT' | 'ACADEMIC_STAFF';
  major: string | null;
  cohort: string | null;
  department: string | null;
  passedCourseIds: string[];
}

export interface AuthResponse {
  token: string;
  user: UserInfoDTO;
}

export type PeriodStatus = 'DRAFT' | 'OPEN' | 'CLOSED' | 'FINALIZED';

export interface PeriodDTO {
  periodId: string;
  semesterId: string;
  openAt: string;
  closeAt: string;
  minCredits: number;
  maxCredits: number;
  status: PeriodStatus;
}

export interface ScheduleSlotDTO {
  dayOfWeek: number;
  startPeriod: number;
  endPeriod: number;
  weekPattern: string;
  room: string;
  display: string;
}

export interface SectionDTO {
  sectionId: string;
  periodId: string;
  courseId: string;
  courseName: string;
  credits: number;
  prerequisiteCourseIds: string[];
  instructorName: string;
  minSlots: number;
  maxSlots: number;
  enrolledCount: number;
  remainingSlots: number;
  status: 'OPEN' | 'CONFIRMED' | 'CANCELLED';
  scheduleSlots: ScheduleSlotDTO[];
}

export interface RegistrationDTO {
  registrationId: string;
  sectionId: string;
  courseId: string;
  courseName: string;
  credits: number;
  instructorName: string;
  status: 'REGISTERED' | 'DROPPED' | 'CANCELLED';
  registeredAt: string;
  scheduleSlots: ScheduleSlotDTO[];
}

export interface DropResultDTO {
  sectionId: string;
  remainingCredits: number;
  minCredits: number;
  belowMinCredits: boolean;
  warningMessage: string | null;
}

export interface TimetableView {
  periodId: string;
  semesterId: string;
  periodStatus: PeriodStatus;
  openAt: string;
  closeAt: string;
  readOnly: boolean;
  totalCredits: number;
  minCredits: number;
  maxCredits: number;
  belowMinCredits: boolean;
  items: RegistrationDTO[];
}
