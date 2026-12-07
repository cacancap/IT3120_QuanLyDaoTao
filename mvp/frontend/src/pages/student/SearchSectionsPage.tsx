import { FormEvent, useCallback, useEffect, useRef, useState } from 'react';
import {
  ArrowLeftRight,
  CheckCircle2,
  Loader2,
  Lock,
  PlusCircle,
  RefreshCw,
  Search,
  Trash2,
} from 'lucide-react';
import { ApiError } from '../../api/client';
import { dropSection, registerSection, searchSections, switchSection } from '../../api/studentApi';
import { usePortal } from '../../components/PortalLayout';
import { DropConfirmModal, type SectionActionTarget, SwitchSectionModal } from '../../components/SwitchSectionModal';
import type { SectionDTO } from '../../types/api';

function toActionTarget(sec: SectionDTO): SectionActionTarget {
  return {
    sectionId: sec.sectionId,
    courseId: sec.courseId,
    courseName: sec.courseName,
    credits: sec.credits,
    remainingCreditsIfDropped: sec.remainingCreditsIfDropped,
    minCredits: sec.periodMinCredits,
    dropBelowMinCredits: sec.dropBelowMinCredits,
    dropWarningMessage: sec.dropWarningMessage,
  };
}

export function SearchSectionsPage() {
  const { selectedPeriodId, selectedPeriod, refreshTimetable, setBanner } = usePortal();

  const [keyword, setKeyword] = useState('');
  const [onlyAvailable, setOnlyAvailable] = useState(false);
  const [sections, setSections] = useState<SectionDTO[]>([]);
  const [loading, setLoading] = useState(false);
  const [busySectionId, setBusySectionId] = useState<string | null>(null);

  const [switchTargetReg, setSwitchTargetReg] = useState<SectionActionTarget | null>(null);
  const [dropTargetReg, setDropTargetReg] = useState<SectionActionTarget | null>(null);
  const searchReqSeq = useRef(0);
  const [debouncedKeyword, setDebouncedKeyword] = useState('');

  useEffect(() => {
    const timer = window.setTimeout(() => {
      setDebouncedKeyword(keyword);
    }, 250);
    return () => window.clearTimeout(timer);
  }, [keyword]);

  const fetchSections = useCallback(
    async (kw: string) => {
      if (!selectedPeriodId) {
        return;
      }
      const seq = ++searchReqSeq.current;
      setLoading(true);
      try {
        const res = await searchSections(selectedPeriodId, kw, onlyAvailable);
        if (seq === searchReqSeq.current) {
          setSections(res.data);
        }
      } catch (err) {
        if (seq === searchReqSeq.current) {
          const msg = err instanceof ApiError ? err.message : 'Không thể tải danh sách lớp học phần.';
          setBanner({ variant: 'error', code: err instanceof ApiError ? err.code : 'ERR_SYSTEM', message: msg });
        }
      } finally {
        if (seq === searchReqSeq.current) {
          setLoading(false);
        }
      }
    },
    [selectedPeriodId, onlyAvailable, setBanner]
  );

  const loadSections = useCallback(() => fetchSections(keyword), [fetchSections, keyword]);

  useEffect(() => {
    fetchSections(debouncedKeyword);
  }, [fetchSections, debouncedKeyword]);

  const handleSearchSubmit = (e: FormEvent) => {
    e.preventDefault();
    setDebouncedKeyword(keyword);
    fetchSections(keyword);
  };

  const handleRegister = async (sectionId: string) => {
    if (!selectedPeriodId) return;
    setBusySectionId(sectionId);
    setBanner(null);
    try {
      const res = await registerSection(selectedPeriodId, sectionId);
      setBanner({
        variant: 'success',
        code: 'SUCCESS',
        message: `${res.message}: ${res.data.sectionId} — ${res.data.courseId} (${res.data.courseName})`,
      });
    } catch (err) {
      if (err instanceof ApiError) {
        setBanner({ variant: 'error', code: err.code, message: err.message });
      } else {
        setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Đăng ký lớp thất bại.' });
      }
    } finally {
      await Promise.all([refreshTimetable(), loadSections()]);
      setBusySectionId(null);
    }
  };

  const handleQuickSwitch = async (oldSectionId: string, newSectionId: string, showPageError = true) => {
    if (!selectedPeriodId) return;
    setBusySectionId(newSectionId);
    setBanner(null);
    try {
      const res = await switchSection(selectedPeriodId, oldSectionId, newSectionId);
      setBanner({
        variant: 'success',
        code: 'SUCCESS',
        message: `Đổi lớp thành công: ${oldSectionId} → ${res.data.sectionId} (${res.data.courseId})`,
      });
    } catch (err) {
      if (showPageError) {
        if (err instanceof ApiError) {
          setBanner({ variant: 'error', code: err.code, message: err.message });
        } else {
          setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Đổi lớp thất bại.' });
        }
      }
      throw err;
    } finally {
      await Promise.all([refreshTimetable(), loadSections()]);
      setBusySectionId(null);
    }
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
      await Promise.all([refreshTimetable(), loadSections()]);
    }
  };

  const isPeriodReadOnly = sections[0]?.periodReadOnly ?? selectedPeriod?.readOnly ?? false;
  const readOnlyCode = sections[0]?.periodReadOnlyCode ?? (selectedPeriod?.status === 'FINALIZED' ? 'QT08' : 'QT01');

  return (
    <div className="space-y-4">
      {isPeriodReadOnly && selectedPeriod && (
        <div className="flex items-center gap-3 rounded-xl border border-slate-300 bg-slate-100 px-4 py-3 text-sm text-slate-800">
          <Lock className="h-5 w-5 shrink-0 text-slate-600" />
          <div>
            <strong>Chế độ chỉ đọc ({readOnlyCode}):</strong>{' '}
            Đợt đăng ký <strong>{selectedPeriod.periodId}</strong> đang ở trạng thái{' '}
            <span className="font-semibold">{selectedPeriod.status}</span> (ngoài thời hạn chỉnh sửa). Các thao tác đăng ký, đổi và hủy lớp đã được khóa.
          </div>
        </div>
      )}

      <div className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm sm:p-5">
        <form onSubmit={handleSearchSubmit} className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
          <div className="relative flex-1">
            <Search className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
            <input
              id="section-search-input"
              name="keyword"
              type="text"
              aria-label="Tìm kiếm lớp học phần"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              placeholder="Tìm theo mã lớp (152304), mã môn (IT3120), tên học phần hoặc giảng viên..."
              className="w-full rounded-xl border border-slate-300 py-2.5 pl-10 pr-4 text-sm text-slate-900 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
            />
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <label className="inline-flex cursor-pointer items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-xs font-medium text-slate-700">
              <input
                type="checkbox"
                checked={onlyAvailable}
                onChange={(e) => setOnlyAvailable(e.target.checked)}
                className="h-4 w-4 rounded border-slate-300 text-blue-600 focus:ring-blue-500"
              />
              Chỉ hiện lớp còn chỗ
            </label>

            <button
              type="submit"
              className="inline-flex items-center gap-1.5 rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white transition hover:bg-slate-800"
            >
              <Search className="h-3.5 w-3.5" />
              Tìm kiếm
            </button>

            <button
              type="button"
              onClick={loadSections}
              className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 bg-white px-3 py-2 text-xs font-medium text-slate-700 hover:bg-slate-50"
            >
              <RefreshCw className={`h-3.5 w-3.5 ${loading ? 'animate-spin' : ''}`} />
              Làm mới
            </button>
          </div>
        </form>
      </div>

      <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
            <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-600">
              <tr>
                <th className="px-4 py-3">Mã lớp / Học phần</th>
                <th className="px-4 py-3 text-center">TC</th>
                <th className="px-4 py-3">Tiên quyết (QT02)</th>
                <th className="px-4 py-3">Lịch học &amp; Phòng</th>
                <th className="px-4 py-3">Sĩ số (QT05)</th>
                <th className="px-4 py-3 text-right">Thao tác</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {loading && sections.length === 0 ? (
                <tr>
                  <td colSpan={6} className="px-4 py-10 text-center text-sm text-slate-500">
                    <Loader2 className="mx-auto mb-2 h-5 w-5 animate-spin text-blue-600" />
                    Đang tải danh sách lớp học phần mở...
                  </td>
                </tr>
              ) : sections.length === 0 ? (
                <tr>
                  <td colSpan={6} className="px-4 py-10 text-center text-sm text-slate-500">
                    Không tìm thấy lớp học phần phù hợp trong đợt {selectedPeriodId}.
                  </td>
                </tr>
              ) : (
                sections.map((sec) => {
                  const isRegistered = sec.registered;
                  const sameCourseSectionId = sec.registeredSameCourseSectionId;
                  const hasOtherSectionOfCourse = Boolean(!isRegistered && sameCourseSectionId);
                  const missingPrereqs = new Set(sec.missingPrerequisiteIds ?? []);
                  const isSectionClosed = !sec.sectionOpen;
                  const isFull = sec.full;
                  const fillPercent = sec.maxSlots > 0 ? Math.min(100, Math.round((sec.enrolledCount / sec.maxSlots) * 100)) : 0;
                  const isBusy = busySectionId === sec.sectionId;

                  return (
                    <tr
                      key={sec.sectionId}
                      className={`transition hover:bg-slate-50/80 ${isRegistered ? 'bg-blue-50/40' : ''}`}
                    >
                      <td className="px-4 py-3.5 align-top">
                        <div className="flex flex-wrap items-center gap-2">
                          <span className="rounded-md bg-slate-100 px-2 py-0.5 font-mono text-xs font-bold text-slate-800">
                            {sec.sectionId}
                          </span>
                          <span className="font-semibold text-blue-700">{sec.courseId}</span>
                        </div>
                        <p className="mt-0.5 font-medium text-slate-900">{sec.courseName}</p>
                        <p className="text-xs text-slate-500">GV: {sec.instructorName}</p>
                      </td>

                      <td className="px-4 py-3.5 text-center align-top font-semibold text-slate-800">
                        {sec.credits}
                      </td>

                      <td className="px-4 py-3.5 align-top">
                        {sec.prerequisiteCourseIds.length === 0 ? (
                          <span className="text-xs text-slate-400">Không có</span>
                        ) : (
                          <div className="flex flex-wrap gap-1">
                            {sec.prerequisiteCourseIds.map((pr) => {
                              const passed = !missingPrereqs.has(pr);
                              return (
                                <span
                                  key={pr}
                                  className={`rounded-md border px-1.5 py-0.5 text-[11px] font-semibold ${
                                    passed
                                      ? 'border-emerald-200 bg-emerald-50 text-emerald-700'
                                      : 'border-red-200 bg-red-50 text-red-700'
                                  }`}
                                  title={passed ? 'Đã hoàn thành môn tiên quyết' : 'Chưa đạt môn tiên quyết (sẽ bị chặn QT02)'}
                                >
                                  {pr} {passed ? '✓' : '✗'}
                                </span>
                              );
                            })}
                          </div>
                        )}
                      </td>

                      <td className="px-4 py-3.5 align-top">
                        <div className="space-y-1">
                          {sec.scheduleSlots.map((slot, idx) => (
                            <p key={idx} className="text-xs text-slate-700">
                              {slot.display}
                            </p>
                          ))}
                        </div>
                      </td>

                      <td className="px-4 py-3.5 align-top">
                        <div className="w-32 space-y-1">
                          <div className="flex items-center justify-between text-xs">
                            <span className="font-semibold text-slate-800">
                              {sec.enrolledCount}/{sec.maxSlots}
                            </span>
                            <span
                              className={`font-semibold ${
                                isSectionClosed
                                  ? 'text-slate-600'
                                  : isFull
                                    ? 'text-red-600'
                                    : sec.remainingSlots <= 3
                                      ? 'text-amber-600'
                                      : 'text-emerald-600'
                              }`}
                            >
                              {sec.status === 'CONFIRMED'
                                ? 'Đã chốt'
                                : sec.status === 'CANCELLED'
                                  ? 'Đã hủy'
                                  : isFull
                                    ? 'Hết chỗ'
                                    : `Còn ${sec.remainingSlots}`}
                            </span>
                          </div>
                          <div className="h-1.5 w-full overflow-hidden rounded-full bg-slate-200">
                            <div
                              className={`h-full rounded-full ${
                                isFull ? 'bg-red-500' : sec.remainingSlots <= 3 ? 'bg-amber-500' : 'bg-emerald-500'
                              }`}
                              style={{ width: `${fillPercent}%` }}
                            />
                          </div>
                        </div>
                      </td>

                      <td className="px-4 py-3.5 text-right align-top">
                        {isRegistered ? (
                          <div className="flex flex-wrap justify-end gap-1.5">
                            <span className="inline-flex items-center gap-1 rounded-lg bg-emerald-100 px-2.5 py-1.5 text-xs font-semibold text-emerald-800">
                              <CheckCircle2 className="h-3.5 w-3.5" />
                              Đã ĐK
                            </span>
                            {!sec.periodReadOnly && (sec.canSwitch || sec.canDrop) && (
                              <>
                                {sec.canSwitch && (
                                  <button
                                    type="button"
                                    onClick={() => setSwitchTargetReg(toActionTarget(sec))}
                                    className="inline-flex items-center gap-1 rounded-lg border border-blue-200 bg-blue-50 px-2.5 py-1.5 text-xs font-semibold text-blue-700 hover:bg-blue-100"
                                  >
                                    <ArrowLeftRight className="h-3.5 w-3.5" />
                                    Đổi
                                  </button>
                                )}
                                {sec.canDrop && (
                                  <button
                                    type="button"
                                    onClick={() => setDropTargetReg(toActionTarget(sec))}
                                    className="inline-flex items-center gap-1 rounded-lg border border-red-200 bg-red-50 px-2.5 py-1.5 text-xs font-semibold text-red-700 hover:bg-red-100"
                                  >
                                    <Trash2 className="h-3.5 w-3.5" />
                                    Hủy
                                  </button>
                                )}
                              </>
                            )}
                          </div>
                        ) : hasOtherSectionOfCourse && sameCourseSectionId ? (
                          <button
                            type="button"
                            disabled={isBusy || isPeriodReadOnly || isSectionClosed}
                            onClick={() => handleQuickSwitch(sameCourseSectionId, sec.sectionId).catch(() => {})}
                            className="inline-flex items-center gap-1.5 rounded-lg border border-blue-300 bg-blue-50 px-3 py-1.5 text-xs font-semibold text-blue-700 transition hover:bg-blue-100 disabled:cursor-not-allowed disabled:opacity-50"
                            title={sec.blockReason ?? `Đổi từ lớp ${sameCourseSectionId} sang ${sec.sectionId}`}
                          >
                            {isBusy ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : <ArrowLeftRight className="h-3.5 w-3.5" />}
                            {isSectionClosed ? 'Ngừng mở ĐK' : `Đổi từ ${sameCourseSectionId}`}
                          </button>
                        ) : (
                          <button
                            type="button"
                            disabled={isBusy || isPeriodReadOnly || isSectionClosed}
                            onClick={() => handleRegister(sec.sectionId)}
                            className={`inline-flex items-center gap-1.5 rounded-lg px-3.5 py-1.5 text-xs font-semibold transition disabled:cursor-not-allowed disabled:opacity-50 ${
                              isFull || isSectionClosed || !sec.canRegister
                                ? 'border border-slate-300 bg-slate-100 text-slate-600 hover:bg-slate-200'
                                : 'bg-blue-600 text-white hover:bg-blue-700'
                            }`}
                            title={
                              isSectionClosed
                                ? 'Lớp học phần đã ngừng nhận đăng ký mới'
                                : sec.blockReason
                                  ? `${sec.blockReason} (Bấm để xem phản hồi quy chế từ máy chủ)`
                                  : 'Đăng ký lớp học phần này'
                            }
                          >
                            {isBusy ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : <PlusCircle className="h-3.5 w-3.5" />}
                            {isSectionClosed ? 'Ngừng mở ĐK' : isFull ? 'Thử ĐK (Đầy)' : 'Đăng ký'}
                          </button>
                        )}
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </div>

      <SwitchSectionModal
        isOpen={switchTargetReg !== null}
        periodId={selectedPeriodId}
        oldRegistration={switchTargetReg}
        onClose={() => setSwitchTargetReg(null)}
        onConfirmSwitch={(oldId, newId) => handleQuickSwitch(oldId, newId, false)}
        onSyncAfterFailure={async () => {
          await Promise.all([refreshTimetable(), loadSections()]);
        }}
      />

      <DropConfirmModal
        isOpen={dropTargetReg !== null}
        registration={dropTargetReg}
        onClose={() => setDropTargetReg(null)}
        onConfirmDrop={handleConfirmDrop}
      />
    </div>
  );
}
