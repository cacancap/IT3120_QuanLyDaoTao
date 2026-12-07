import { useState } from 'react';
import {
  AlertTriangle,
  ArrowLeftRight,
  CalendarDays,
  Loader2,
  Lock,
  Trash2,
} from 'lucide-react';
import { ApiError } from '../../api/client';
import { dropSection, switchSection } from '../../api/studentApi';
import { usePortal } from '../../components/PortalLayout';
import { DropConfirmModal, type SectionActionTarget, SwitchSectionModal } from '../../components/SwitchSectionModal';
import type { RegistrationDTO } from '../../types/api';

function toActionTarget(reg: RegistrationDTO, minCredits: number): SectionActionTarget {
  return {
    sectionId: reg.sectionId,
    courseId: reg.courseId,
    courseName: reg.courseName,
    credits: reg.credits,
    remainingCreditsIfDropped: reg.remainingCreditsIfDropped,
    minCredits,
    dropBelowMinCredits: reg.dropBelowMinCredits,
    dropWarningMessage: reg.dropWarningMessage,
  };
}

const DAYS = [
  { dayOfWeek: 2, label: 'Thứ 2' },
  { dayOfWeek: 3, label: 'Thứ 3' },
  { dayOfWeek: 4, label: 'Thứ 4' },
  { dayOfWeek: 5, label: 'Thứ 5' },
  { dayOfWeek: 6, label: 'Thứ 6' },
  { dayOfWeek: 7, label: 'Thứ 7' },
  { dayOfWeek: 8, label: 'Chủ nhật' },
];

const PERIOD_SLOTS = Array.from({ length: 12 }, (_, idx) => idx + 1);

const COURSE_COLORS = [
  'border-blue-200 bg-blue-50 text-blue-900',
  'border-emerald-200 bg-emerald-50 text-emerald-900',
  'border-violet-200 bg-violet-50 text-violet-900',
  'border-amber-200 bg-amber-50 text-amber-900',
  'border-rose-200 bg-rose-50 text-rose-900',
  'border-cyan-200 bg-cyan-50 text-cyan-900',
];

function colorForCourse(courseId: string): string {
  let sum = 0;
  for (let i = 0; i < courseId.length; i++) {
    sum += courseId.charCodeAt(i);
  }
  return COURSE_COLORS[sum % COURSE_COLORS.length];
}

export function TimetablePage() {
  const { selectedPeriodId, timetable, loadingTimetable, refreshTimetable, setBanner } = usePortal();
  const [switchTargetReg, setSwitchTargetReg] = useState<RegistrationDTO | null>(null);
  const [dropTargetReg, setDropTargetReg] = useState<RegistrationDTO | null>(null);

  const handleConfirmSwitch = async (oldSectionId: string, newSectionId: string) => {
    if (!selectedPeriodId) return;
    setBanner(null);
    const res = await switchSection(selectedPeriodId, oldSectionId, newSectionId);
    setBanner({
      variant: 'success',
      code: 'SUCCESS',
      message: `Đổi lớp thành công: ${oldSectionId} → ${res.data.sectionId} (${res.data.courseId})`,
    });
    await refreshTimetable();
  };

  const handleConfirmDrop = async (sectionId: string) => {
    if (!selectedPeriodId) return;
    setBanner(null);
    try {
      const res = await dropSection(selectedPeriodId, sectionId);
      if (res.data.belowMinCredits && res.data.warningMessage) {
        setBanner({
          variant: 'warning',
          code: 'QT03',
          message: `Đã hủy lớp ${sectionId}. ${res.data.warningMessage}`,
        });
      } else {
        setBanner({
          variant: 'success',
          code: 'SUCCESS',
          message: `Đã hủy lớp ${sectionId}. Tín chỉ còn lại: ${res.data.remainingCredits} TC.`,
        });
      }
    } catch (err) {
      if (err instanceof ApiError) {
        setBanner({ variant: 'error', code: err.code, message: err.message });
      } else {
        setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Hủy lớp thất bại.' });
      }
    } finally {
      await refreshTimetable();
    }
  };

  if (loadingTimetable && !timetable) {
    return (
      <div className="flex items-center justify-center rounded-2xl border border-slate-200 bg-white py-16 text-sm text-slate-500">
        <Loader2 className="mr-2 h-5 w-5 animate-spin text-blue-600" />
        Đang tải thời khóa biểu cá nhân...
      </div>
    );
  }

  const items = timetable?.items ?? [];
  const readOnly = timetable?.readOnly ?? false;

  return (
    <div className="space-y-5">
      {readOnly && timetable && (
        <div className="flex items-center gap-3 rounded-xl border border-slate-300 bg-slate-100 px-4 py-3 text-sm text-slate-800">
          <Lock className="h-5 w-5 shrink-0 text-slate-600" />
          <div>
            <strong>Chế độ chỉ đọc ({timetable.readOnlyCode ?? 'QT01'}):</strong>{' '}
            Kết quả đăng ký đợt <strong>{timetable.periodId}</strong> (HK {timetable.semesterId}) đã được chốt ở trạng thái{' '}
            <span className="font-semibold">{timetable.periodStatus}</span>. Các nút Đổi lớp / Hủy lớp đã bị khóa.
          </div>
        </div>
      )}

      {timetable && timetable.creditWarningMessage && (
        <div className="flex items-start gap-3 rounded-xl border border-amber-300 bg-amber-50 px-4 py-3 text-sm text-amber-900">
          <AlertTriangle className="mt-0.5 h-5 w-5 shrink-0 text-amber-600" />
          <div>
            <strong>Cảnh báo tín chỉ tối thiểu (QT03):</strong> {timetable.creditWarningMessage}
          </div>
        </div>
      )}

      {/* Weekly Timetable Grid */}
      <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
        <div className="flex items-center justify-between border-b border-slate-200 px-5 py-3.5">
          <div className="flex items-center gap-2">
            <CalendarDays className="h-5 w-5 text-blue-600" />
            <h2 className="text-sm font-bold text-slate-900">
              Thời khóa biểu theo tuần — Đợt {timetable?.periodId || selectedPeriodId}
            </h2>
          </div>
          <span className="text-xs font-medium text-slate-500">
            {items.length} lớp học phần • {timetable?.totalCredits ?? 0} tín chỉ
          </span>
        </div>

        <div className="overflow-x-auto">
          <table className="min-w-[820px] w-full border-collapse text-xs">
            <thead>
              <tr className="bg-slate-50 text-slate-600">
                <th className="w-16 border-b border-r border-slate-200 px-2 py-2.5 text-center font-semibold">
                  Tiết
                </th>
                {DAYS.map((day) => (
                  <th key={day.dayOfWeek} className="w-32 border-b border-r border-slate-200 px-2 py-2.5 text-center font-semibold last:border-r-0">
                    {day.label}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {PERIOD_SLOTS.map((periodNum) => (
                <tr key={periodNum} className="h-10 border-b border-slate-100 last:border-b-0">
                  <td className="border-r border-slate-200 bg-slate-50/70 px-2 py-1 text-center font-semibold text-slate-600">
                    Tiết {periodNum}
                  </td>
                  {DAYS.map((day) => {
                    const matched = items.flatMap((reg) =>
                      reg.scheduleSlots
                        .filter((slot) => slot.dayOfWeek === day.dayOfWeek && periodNum >= slot.startPeriod && periodNum <= slot.endPeriod)
                        .map((slot) => ({ reg, slot }))
                    );

                    return (
                      <td key={day.dayOfWeek} className="border-r border-slate-100 p-1 align-top last:border-r-0">
                        <div className="space-y-1">
                          {matched.map(({ reg, slot }, idx) => {
                            const isStart = slot.startPeriod === periodNum;
                            return (
                              <div
                                key={`${reg.sectionId}-${idx}`}
                                className={`rounded-md border px-1.5 py-1 ${colorForCourse(reg.courseId)}`}
                                title={`${reg.courseId} - ${reg.courseName} (${slot.display})`}
                              >
                                {isStart ? (
                                  <>
                                    <p className="font-bold leading-tight">
                                      {reg.courseId} ({reg.sectionId})
                                    </p>
                                    <p className="truncate text-[10px] opacity-85">{reg.courseName}</p>
                                    <p className="text-[10px] font-medium opacity-75">
                                      P.{slot.room} • T.{slot.weekPattern}
                                    </p>
                                  </>
                                ) : (
                                  <p className="text-[10px] font-medium opacity-70">
                                    ↑ {reg.courseId} ({slot.room})
                                  </p>
                                )}
                              </div>
                            );
                          })}
                        </div>
                      </td>
                    );
                  })}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Registered Sections List */}
      <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
        <div className="border-b border-slate-200 px-5 py-3.5">
          <h3 className="text-sm font-bold text-slate-900">Danh sách lớp học phần đã đăng ký</h3>
        </div>
        {items.length === 0 ? (
          <div className="px-5 py-10 text-center text-sm text-slate-500">
            Bạn chưa đăng ký lớp học phần nào trong đợt {timetable?.periodId || selectedPeriodId}.
            {!readOnly && (
              <>
                {' '}Hãy chuyển sang tab <strong>Tra cứu &amp; Đăng ký lớp</strong> để chọn môn học.
              </>
            )}
          </div>
        ) : (
          <div className="divide-y divide-slate-100">
            {items.map((reg) => (
              <div key={reg.registrationId} className="flex flex-col justify-between gap-3 px-5 py-4 sm:flex-row sm:items-center">
                <div className="space-y-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="rounded-md bg-slate-100 px-2 py-0.5 font-mono text-xs font-bold text-slate-800">
                      {reg.sectionId}
                    </span>
                    <span className="text-sm font-bold text-blue-700">{reg.courseId}</span>
                    <span className="text-sm font-semibold text-slate-900">{reg.courseName}</span>
                    <span className="rounded-full bg-slate-100 px-2 py-0.5 text-xs font-semibold text-slate-700">
                      {reg.credits} TC
                    </span>
                  </div>
                  <p className="text-xs text-slate-500">
                    GV: {reg.instructorName} • Mã phiếu: {reg.registrationId}
                  </p>
                  <div className="flex flex-wrap gap-2">
                    {reg.scheduleSlots.map((slot, idx) => (
                      <span key={idx} className="rounded-md bg-slate-50 px-2 py-0.5 text-xs text-slate-700">
                        {slot.display}
                      </span>
                    ))}
                  </div>
                </div>

                {!readOnly && (reg.canSwitch || reg.canDrop) && (
                  <div className="flex shrink-0 items-center gap-2">
                    {reg.canSwitch && (
                      <button
                        type="button"
                        onClick={() => setSwitchTargetReg(reg)}
                        className="inline-flex items-center gap-1.5 rounded-lg border border-blue-200 bg-blue-50 px-3 py-1.5 text-xs font-semibold text-blue-700 transition hover:bg-blue-100"
                      >
                        <ArrowLeftRight className="h-3.5 w-3.5" />
                        Đổi lớp (QT07)
                      </button>
                    )}
                    {reg.canDrop && (
                      <button
                        type="button"
                        onClick={() => setDropTargetReg(reg)}
                        className="inline-flex items-center gap-1.5 rounded-lg border border-red-200 bg-red-50 px-3 py-1.5 text-xs font-semibold text-red-700 transition hover:bg-red-100"
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                        Hủy lớp
                      </button>
                    )}
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </div>

      <SwitchSectionModal
        isOpen={switchTargetReg !== null}
        periodId={selectedPeriodId}
        oldRegistration={switchTargetReg ? toActionTarget(switchTargetReg, timetable?.minCredits ?? 12) : null}
        onClose={() => setSwitchTargetReg(null)}
        onConfirmSwitch={handleConfirmSwitch}
        onSyncAfterFailure={refreshTimetable}
      />

      <DropConfirmModal
        isOpen={dropTargetReg !== null}
        registration={dropTargetReg ? toActionTarget(dropTargetReg, timetable?.minCredits ?? 12) : null}
        onClose={() => setDropTargetReg(null)}
        onConfirmDrop={handleConfirmDrop}
      />
    </div>
  );
}
