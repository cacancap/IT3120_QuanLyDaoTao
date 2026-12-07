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
  openNow: boolean;
  readOnly: boolean;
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
  periodReadOnly: boolean;
  periodReadOnlyCode: string | null;
  sectionOpen: boolean;
  full: boolean;
  registered: boolean;
  registrationId: string | null;
  registeredSameCourseSectionId: string | null;
  missingPrerequisiteIds: string[];
  canRegister: boolean;
  canSwitchFromSameCourse: boolean;
  canSwitch: boolean;
  canDrop: boolean;
  remainingCreditsIfDropped: number;
  periodMinCredits: number;
  dropBelowMinCredits: boolean;
  dropWarningMessage: string | null;
  blockCode: string | null;
  blockReason: string | null;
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
  enrolledCount: number;
  remainingSlots: number;
  totalCreditsInPeriod: number;
  canDrop: boolean;
  canSwitch: boolean;
  remainingCreditsIfDropped: number;
  dropBelowMinCredits: boolean;
  dropWarningMessage: string | null;
}

export interface DropResultDTO {
  sectionId: string;
  remainingCredits: number;
  minCredits: number;
  belowMinCredits: boolean;
  warningMessage: string | null;
  enrolledCount: number;
  remainingSlots: number;
}

export interface TimetableView {
  periodId: string;
  semesterId: string;
  periodStatus: PeriodStatus;
  openAt: string;
  closeAt: string;
  readOnly: boolean;
  readOnlyCode: string | null;
  totalCredits: number;
  minCredits: number;
  maxCredits: number;
  belowMinCredits: boolean;
  creditWarningMessage: string | null;
  items: RegistrationDTO[];
}

export interface CourseOptionDTO {
  courseId: string;
  courseName: string;
  credits: number;
  prerequisiteCourseIds: string[];
}

export interface PeriodConfigRequest {
  semesterId: string;
  openAt: string;
  closeAt: string;
  minCredits: number;
  maxCredits: number;
  status?: PeriodStatus;
}

export interface ScheduleSlotInput {
  dayOfWeek: number;
  startPeriod: number;
  endPeriod: number;
  weekPattern: string;
  room: string;
}

export interface SectionUpsertRequest {
  sectionId?: string;
  periodId: string;
  courseId: string;
  instructorName: string;
  minSlots: number;
  maxSlots: number;
  scheduleSlots: ScheduleSlotInput[];
}

export interface SectionStatDTO {
  sectionId: string;
  courseId: string;
  courseName: string;
  credits: number;
  instructorName: string;
  minSlots: number;
  maxSlots: number;
  enrolledCount: number;
  fillRatePercent: number;
  status: 'OPEN' | 'CONFIRMED' | 'CANCELLED';
  underEnrolled: boolean;
  full: boolean;
  canEdit: boolean;
  canUpdateCapacity: boolean;
  scheduleSlots: ScheduleSlotDTO[];
}

export interface PeriodStatisticsDTO {
  period: PeriodDTO;
  totalSections: number;
  openSections: number;
  confirmedSections: number;
  cancelledSections: number;
  fullSections: number;
  underEnrolledSections: number;
  totalEnrollments: number;
  sections: SectionStatDTO[];
}

export interface SectionDecisionResultDTO {
  sectionId: string;
  newStatus: string;
  affectedRegistrations: number;
}

export interface RosterStudentDTO {
  studentId: string;
  fullName: string;
  email: string;
  major: string;
  cohort: string;
  registeredAt: string;
}

export interface ClassRosterDTO {
  periodId: string;
  sectionId: string;
  courseId: string;
  courseName: string;
  credits: number;
  instructorName: string;
  status: string;
  enrolledCount: number;
  maxSlots: number;
  students: RosterStudentDTO[];
}

export interface FinalizePeriodResultDTO {
  periodId: string;
  status: PeriodStatus;
  confirmedSections: number;
  cancelledSections: number;
  totalStudents: number;
  rosters: ClassRosterDTO[];
}
