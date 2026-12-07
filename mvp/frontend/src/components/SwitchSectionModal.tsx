import { useCallback, useEffect, useState } from 'react';
import { AlertTriangle, ArrowLeftRight, Loader2, ShieldCheck, Trash2, X } from 'lucide-react';
import { ApiError } from '../api/client';
import { searchSections } from '../api/studentApi';
import type { SectionDTO } from '../types/api';
import { RuleAlertBanner } from './RuleAlertBanner';

export interface SectionActionTarget {
  sectionId: string;
  courseId: string;
  courseName: string;
  credits: number;
  remainingCreditsIfDropped: number;
  minCredits: number;
  dropBelowMinCredits: boolean;
  dropWarningMessage: string | null;
}

interface SwitchSectionModalProps {
  isOpen: boolean;
  periodId: string;
  oldRegistration: SectionActionTarget | null;
  onClose: () => void;
  onConfirmSwitch: (oldSectionId: string, newSectionId: string) => Promise<void>;
  onSyncAfterFailure?: () => Promise<void>;
}

export function SwitchSectionModal({
  isOpen,
  periodId,
  oldRegistration,
  onClose,
  onConfirmSwitch,
  onSyncAfterFailure,
}: SwitchSectionModalProps) {
  const [candidates, setCandidates] = useState<SectionDTO[]>([]);
  const [loading, setLoading] = useState(false);
  const [submittingId, setSubmittingId] = useState<string | null>(null);
  const [errorBanner, setErrorBanner] = useState<{ code?: string; message: string } | null>(null);

  const loadCandidates = useCallback(async () => {
    if (!isOpen || !oldRegistration) {
      return;
    }
    setLoading(true);
    try {
      const res = await searchSections(periodId, '', false, oldRegistration.sectionId);
      setCandidates(res.data);
    } catch (err) {
      const msg = err instanceof ApiError ? err.message : 'Không thể tải danh sách lớp cùng học phần.';
      setErrorBanner({ code: err instanceof ApiError ? err.code : 'ERR_SYSTEM', message: msg });
    } finally {
      setLoading(false);
    }
  }, [isOpen, periodId, oldRegistration]);

  useEffect(() => {
    if (!isOpen || !oldRegistration) {
      return;
    }
    setErrorBanner(null);
    loadCandidates();
  }, [isOpen, oldRegistration, loadCandidates]);

  if (!isOpen || !oldRegistration) {
    return null;
  }

  const handleSelect = async (newSectionId: string) => {
    setSubmittingId(newSectionId);
    setErrorBanner(null);
    try {
      await onConfirmSwitch(oldRegistration.sectionId, newSectionId);
      onClose();
    } catch (err) {
      if (err instanceof ApiError) {
        setErrorBanner({ code: err.code, message: err.message });
      } else {
        setErrorBanner({ code: 'ERR_SYSTEM', message: 'Không thể đổi lớp học phần.' });
      }
      await Promise.all([loadCandidates(), onSyncAfterFailure?.()]);
    } finally {
      setSubmittingId(null);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-sm">
      <div className="w-full max-w-2xl overflow-hidden rounded-2xl bg-white shadow-2xl">
        <div className="flex items-center justify-between border-b border-slate-200 px-6 py-4">
          <div className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-blue-50 text-blue-600">
              <ArrowLeftRight className="h-5 w-5" />
            </div>
            <div>
              <h3 className="text-base font-semibold text-slate-900">
                Đổi lớp học phần ({oldRegistration.courseId})
              </h3>
              <p className="text-xs text-slate-500">
                {oldRegistration.courseName} • Lớp hiện tại: <span className="font-semibold text-slate-700">{oldRegistration.sectionId}</span>
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Đóng"
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-700"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="space-y-4 p-6">
          <div className="flex items-start gap-2.5 rounded-xl border border-blue-200 bg-blue-50 px-3.5 py-2.5 text-xs text-blue-900">
            <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-blue-600" />
            <p>
              <strong>Bảo toàn chỗ nguyên tử (QT07):</strong> Hệ thống chỉ hủy lớp cũ{' '}
              <span className="font-semibold">{oldRegistration.sectionId}</span> khi đã giữ được chỗ ở lớp mới và không trùng lịch (QT04). Nếu lớp mới đầy (QT05), lớp cũ vẫn được giữ nguyên.
            </p>
          </div>

          {errorBanner && (
            <RuleAlertBanner
              banner={{ variant: 'error', code: errorBanner.code, message: errorBanner.message }}
              onDismiss={() => setErrorBanner(null)}
            />
          )}

          {loading ? (
            <div className="flex items-center justify-center py-8 text-sm text-slate-500">
              <Loader2 className="mr-2 h-4 w-4 animate-spin" />
              Đang tìm các lớp học phần cùng môn...
            </div>
          ) : candidates.length === 0 ? (
            <div className="rounded-xl border border-dashed border-slate-300 py-8 text-center text-sm text-slate-500">
              Hiện không có lớp học phần nào khác cho môn {oldRegistration.courseId} trong đợt {periodId}.
            </div>
          ) : (
            <div className="max-h-80 space-y-2.5 overflow-y-auto pr-1">
              {candidates.map((sec) => {
                const isFull = sec.full;
                const isBusy = submittingId === sec.sectionId;
                return (
                  <div
                    key={sec.sectionId}
                    className="flex flex-col justify-between gap-3 rounded-xl border border-slate-200 p-4 transition hover:border-blue-300 sm:flex-row sm:items-center"
                  >
                    <div className="space-y-1">
                      <div className="flex items-center gap-2">
                        <span className="font-semibold text-slate-900">Mã lớp: {sec.sectionId}</span>
                        <span
                          className={`rounded-full px-2 py-0.5 text-xs font-medium ${
                            isFull
                              ? 'bg-red-100 text-red-700'
                              : sec.remainingSlots <= 3
                                ? 'bg-amber-100 text-amber-800'
                                : 'bg-emerald-100 text-emerald-700'
                          }`}
                        >
                          {sec.enrolledCount}/{sec.maxSlots} SV {isFull ? '(Hết chỗ)' : `(Còn ${sec.remainingSlots})`}
                        </span>
                      </div>
                      <p className="text-xs text-slate-600">Giảng viên: {sec.instructorName}</p>
                      <div className="space-y-0.5">
                        {sec.scheduleSlots.map((slot, idx) => (
                          <p key={idx} className="text-xs font-medium text-slate-700">
                            {slot.display}
                          </p>
                        ))}
                      </div>
                      {sec.blockCode && sec.blockReason && (
                        <p className="text-xs font-medium text-red-700">
                          [{sec.blockCode}] {sec.blockReason}
                        </p>
                      )}
                    </div>

                    <button
                      type="button"
                      disabled={submittingId !== null}
                      onClick={() => handleSelect(sec.sectionId)}
                      className={`inline-flex shrink-0 items-center justify-center gap-1.5 rounded-lg px-3.5 py-2 text-xs font-semibold transition ${
                        !sec.canSwitchFromSameCourse
                          ? 'border border-slate-300 bg-slate-100 text-slate-600 hover:bg-slate-200'
                          : 'bg-blue-600 text-white hover:bg-blue-700'
                      } disabled:opacity-50`}
                      title={
                        sec.blockReason
                          ? `${sec.blockReason} (Bấm để kiểm chứng phản hồi máy chủ)`
                          : 'Chuyển sang lớp này'
                      }
                    >
                      {isBusy ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : <ArrowLeftRight className="h-3.5 w-3.5" />}
                      {isFull ? 'Thử đổi (Đầy)' : !sec.canSwitchFromSameCourse && sec.blockCode ? `Thử đổi (${sec.blockCode})` : 'Đổi sang lớp này'}
                    </button>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        <div className="flex justify-end border-t border-slate-200 bg-slate-50 px-6 py-3">
          <button
            type="button"
            onClick={onClose}
            className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Đóng
          </button>
        </div>
      </div>
    </div>
  );
}

interface DropConfirmModalProps {
  isOpen: boolean;
  registration: SectionActionTarget | null;
  onClose: () => void;
  onConfirmDrop: (sectionId: string) => Promise<void>;
}

export function DropConfirmModal({
  isOpen,
  registration,
  onClose,
  onConfirmDrop,
}: DropConfirmModalProps) {
  const [submitting, setSubmitting] = useState(false);

  if (!isOpen || !registration) {
    return null;
  }

  const remainingCredits = registration.remainingCreditsIfDropped;
  const willDropBelowMin = registration.dropBelowMinCredits;

  const handleConfirm = async () => {
    setSubmitting(true);
    try {
      await onConfirmDrop(registration.sectionId);
      onClose();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-sm">
      <div className="w-full max-w-md overflow-hidden rounded-2xl bg-white shadow-2xl">
        <div className="flex items-center justify-between border-b border-slate-200 px-6 py-4">
          <div className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-red-50 text-red-600">
              <Trash2 className="h-5 w-5" />
            </div>
            <h3 className="text-base font-semibold text-slate-900">Xác nhận hủy lớp học phần</h3>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Đóng"
            className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-700"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="space-y-4 p-6 text-sm text-slate-700">
          <p>
            Bạn có chắc chắn muốn hủy lớp{' '}
            <strong className="text-slate-900">
              {registration.sectionId} — {registration.courseId} ({registration.courseName})
            </strong>{' '}
            ({registration.credits} TC)?
          </p>

          <div className="rounded-xl bg-slate-50 p-3 text-xs text-slate-600">
            Tổng tín chỉ sau khi hủy: <strong className="text-slate-900">{remainingCredits} TC</strong> (yêu cầu tối thiểu: {registration.minCredits} TC)
          </div>

          {willDropBelowMin && registration.dropWarningMessage && (
            <div className="flex items-start gap-2.5 rounded-xl border border-amber-300 bg-amber-50 p-3 text-xs text-amber-900">
              <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0 text-amber-600" />
              <p>
                <strong>Cảnh báo mềm (QT03):</strong> {registration.dropWarningMessage}
              </p>
            </div>
          )}
        </div>

        <div className="flex justify-end gap-2.5 border-t border-slate-200 bg-slate-50 px-6 py-3">
          <button
            type="button"
            disabled={submitting}
            onClick={onClose}
            className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Giữ lại lớp
          </button>
          <button
            type="button"
            disabled={submitting}
            onClick={handleConfirm}
            className="inline-flex items-center gap-1.5 rounded-lg bg-red-600 px-4 py-2 text-sm font-semibold text-white hover:bg-red-700 disabled:opacity-50"
          >
            {submitting && <Loader2 className="h-4 w-4 animate-spin" />}
            Xác nhận hủy lớp
          </button>
        </div>
      </div>
    </div>
  );
}
