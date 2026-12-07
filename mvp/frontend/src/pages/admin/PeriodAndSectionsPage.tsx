import { FormEvent, useEffect, useState } from 'react';
import {
  Edit3,
  Loader2,
  Lock,
  PlayCircle,
  Plus,
  Save,
  SlidersHorizontal,
  StopCircle,
  Trash2,
  X,
} from 'lucide-react';
import {
  createSection,
  updatePeriodStatus,
  updateSection,
  updateSectionCapacity,
  upsertPeriod,
} from '../../api/adminApi';
import { ApiError } from '../../api/client';
import { useAdmin } from '../../components/AdminLayout';
import type { PeriodStatus, ScheduleSlotInput, SectionStatDTO } from '../../types/api';

function toLocalDateTimeInput(isoValue: string): string {
  if (!isoValue) return '';
  return isoValue.slice(0, 16);
}

function defaultPeriodDates() {
  const now = new Date();
  const later = new Date(now.getTime() + 14 * 24 * 60 * 60 * 1000);
  const fmt = (d: Date) => {
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
  };
  return { openAt: fmt(now), closeAt: fmt(later) };
}

export function PeriodAndSectionsPage() {
  const { courses, selectedPeriodId, selectedPeriod, statistics, refreshAll, setBanner } = useAdmin();

  const [createNewMode, setCreateNewMode] = useState(false);
  const [periodIdInput, setPeriodIdInput] = useState('');
  const [semesterId, setSemesterId] = useState('20261');
  const [openAt, setOpenAt] = useState('');
  const [closeAt, setCloseAt] = useState('');
  const [minCredits, setMinCredits] = useState(12);
  const [maxCredits, setMaxCredits] = useState(24);
  const [savingPeriod, setSavingPeriod] = useState(false);

  const [editingCapId, setEditingCapId] = useState<string | null>(null);
  const [capInput, setCapInput] = useState<number>(60);
  const [savingCap, setSavingCap] = useState(false);

  const [sectionModalOpen, setSectionModalOpen] = useState(false);
  const [editingSection, setEditingSection] = useState<SectionStatDTO | null>(null);

  useEffect(() => {
    if (createNewMode) {
      return;
    }
    if (selectedPeriod) {
      setPeriodIdInput(selectedPeriod.periodId);
      setSemesterId(selectedPeriod.semesterId);
      setOpenAt(toLocalDateTimeInput(selectedPeriod.openAt));
      setCloseAt(toLocalDateTimeInput(selectedPeriod.closeAt));
      setMinCredits(selectedPeriod.minCredits);
      setMaxCredits(selectedPeriod.maxCredits);
    }
  }, [selectedPeriod, createNewMode]);

  const handleToggleCreatePeriod = () => {
    if (!createNewMode) {
      const defaults = defaultPeriodDates();
      setCreateNewMode(true);
      setPeriodIdInput('20262_D1');
      setSemesterId('20262');
      setOpenAt(defaults.openAt);
      setCloseAt(defaults.closeAt);
      setMinCredits(12);
      setMaxCredits(24);
    } else {
      setCreateNewMode(false);
    }
  };

  const handleSavePeriod = async (e: FormEvent) => {
    e.preventDefault();
    const targetId = periodIdInput.trim();
    if (!targetId) return;
    setSavingPeriod(true);
    setBanner(null);
    try {
      const normalizedOpen = openAt.length === 16 ? `${openAt}:00` : openAt;
      const normalizedClose = closeAt.length === 16 ? `${closeAt}:00` : closeAt;
      const res = await upsertPeriod(targetId, {
        semesterId: semesterId.trim(),
        openAt: normalizedOpen,
        closeAt: normalizedClose,
        minCredits,
        maxCredits,
        status: createNewMode ? 'DRAFT' : undefined,
      });
      setCreateNewMode(false);
      setBanner({ variant: 'success', code: 'SUCCESS', message: `${res.message}: ${res.data.periodId}` });
      await refreshAll(res.data.periodId);
    } catch (err) {
      if (err instanceof ApiError) {
        setBanner({ variant: 'error', code: err.code, message: err.message });
      } else {
        setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Không thể lưu cấu hình đợt.' });
      }
    } finally {
      setSavingPeriod(false);
    }
  };

  const handleStatusChange = async (status: PeriodStatus) => {
    if (!selectedPeriodId) return;
    setSavingPeriod(true);
    setBanner(null);
    try {
      const res = await updatePeriodStatus(selectedPeriodId, status);
      setBanner({
        variant: 'success',
        code: 'SUCCESS',
        message: `Đợt ${selectedPeriodId} đã chuyển sang trạng thái ${res.data.status}.`,
      });
      await refreshAll(selectedPeriodId);
    } catch (err) {
      if (err instanceof ApiError) {
        setBanner({ variant: 'error', code: err.code, message: err.message });
      } else {
        setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Không thể cập nhật trạng thái đợt.' });
      }
    } finally {
      setSavingPeriod(false);
    }
  };

  const handleSaveCapacity = async (sectionId: string) => {
    setSavingCap(true);
    setBanner(null);
    try {
      const res = await updateSectionCapacity(sectionId, capInput);
      setBanner({
        variant: 'success',
        code: 'SUCCESS',
        message: `Đã cập nhật sĩ số tối đa lớp ${res.data.sectionId} thành ${res.data.maxSlots}.`,
      });
      setEditingCapId(null);
      await refreshAll(selectedPeriodId);
    } catch (err) {
      if (err instanceof ApiError) {
        setBanner({ variant: 'error', code: err.code, message: err.message });
      } else {
        setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Không thể cập nhật sĩ số tối đa.' });
      }
    } finally {
      setSavingCap(false);
    }
  };

  const isFinalized = !createNewMode && selectedPeriod?.status === 'FINALIZED';
  const sections = statistics?.sections ?? [];

  return (
    <div className="space-y-6">
      {isFinalized && (
        <div className="flex items-center gap-3 rounded-xl border border-slate-300 bg-slate-100 px-4 py-3 text-sm text-slate-800">
          <Lock className="h-5 w-5 shrink-0 text-slate-600" />
          <div>
            <strong>Đợt đã chốt chính thức (QT08 — FINALIZED):</strong> Toàn bộ cấu hình đợt và lớp học phần của{' '}
            <strong>{selectedPeriodId}</strong> đã khóa chỉnh sửa.
          </div>
        </div>
      )}

      {/* UC06: Period Configuration */}
      <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="text-base font-bold text-slate-900">
              Cấu hình Đợt đăng ký (UC06)
            </h2>
            <p className="text-xs text-slate-500">
              Thiết lập khung thời gian mở/đóng cổng, giới hạn tín chỉ [minCredits, maxCredits] và trạng thái đợt.
            </p>
          </div>
          <div className="flex flex-wrap items-center gap-2">
            {!createNewMode && selectedPeriod && selectedPeriod.status !== 'FINALIZED' && (
              <>
                {selectedPeriod.status !== 'OPEN' && (
                  <button
                    type="button"
                    disabled={savingPeriod}
                    onClick={() => handleStatusChange('OPEN')}
                    className="inline-flex items-center gap-1.5 rounded-xl bg-emerald-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-emerald-700 disabled:opacity-50"
                  >
                    <PlayCircle className="h-4 w-4" />
                    Mở cổng (OPEN)
                  </button>
                )}
                {selectedPeriod.status === 'OPEN' && (
                  <button
                    type="button"
                    disabled={savingPeriod}
                    onClick={() => handleStatusChange('CLOSED')}
                    className="inline-flex items-center gap-1.5 rounded-xl bg-amber-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-amber-700 disabled:opacity-50"
                  >
                    <StopCircle className="h-4 w-4" />
                    Đóng cổng (CLOSED)
                  </button>
                )}
              </>
            )}
            <button
              type="button"
              onClick={handleToggleCreatePeriod}
              className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 bg-slate-50 px-3.5 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-100"
            >
              {createNewMode ? <X className="h-4 w-4" /> : <Plus className="h-4 w-4" />}
              {createNewMode ? 'Quay lại đợt đang chọn' : 'Tạo đợt đăng ký mới'}
            </button>
          </div>
        </div>

        <form onSubmit={handleSavePeriod} className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-6">
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Mã đợt</label>
            <input
              type="text"
              required
              disabled={!createNewMode || savingPeriod}
              value={periodIdInput}
              onChange={(e) => setPeriodIdInput(e.target.value)}
              className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm disabled:bg-slate-100"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Học kỳ</label>
            <input
              type="text"
              required
              disabled={isFinalized || savingPeriod}
              value={semesterId}
              onChange={(e) => setSemesterId(e.target.value)}
              className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm disabled:bg-slate-100"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Mở cổng</label>
            <input
              type="datetime-local"
              required
              disabled={isFinalized || savingPeriod}
              value={openAt}
              onChange={(e) => setOpenAt(e.target.value)}
              className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm disabled:bg-slate-100"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Đóng cổng</label>
            <input
              type="datetime-local"
              required
              disabled={isFinalized || savingPeriod}
              value={closeAt}
              onChange={(e) => setCloseAt(e.target.value)}
              className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm disabled:bg-slate-100"
            />
          </div>

          <div className="grid grid-cols-2 gap-2">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">TC tối thiểu</label>
              <input
                type="number"
                min={0}
                required
                disabled={isFinalized || savingPeriod}
                value={minCredits}
                onChange={(e) => setMinCredits(Number(e.target.value))}
                className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm disabled:bg-slate-100"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">TC tối đa</label>
              <input
                type="number"
                min={1}
                required
                disabled={isFinalized || savingPeriod}
                value={maxCredits}
                onChange={(e) => setMaxCredits(Number(e.target.value))}
                className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm disabled:bg-slate-100"
              />
            </div>
          </div>

          <div className="flex items-end">
            <button
              type="submit"
              disabled={isFinalized || savingPeriod}
              className="inline-flex w-full items-center justify-center gap-1.5 rounded-xl bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
            >
              {savingPeriod ? <Loader2 className="h-4 w-4 animate-spin" /> : <Save className="h-4 w-4" />}
              {createNewMode ? 'Tạo đợt mới' : 'Lưu cấu hình'}
            </button>
          </div>
        </form>
      </section>

      {/* UC07: Section List & Capacity */}
      <section className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
        <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-200 px-5 py-4">
          <div>
            <h2 className="text-base font-bold text-slate-900">
              Danh sách Lớp học phần — Đợt {selectedPeriodId} (UC07)
            </h2>
            <p className="text-xs text-slate-500">
              Thêm mới lớp mở, cập nhật lịch/giảng viên hoặc tăng/giảm sĩ số tối đa.
            </p>
          </div>
          <button
            type="button"
            disabled={isFinalized || !selectedPeriodId}
            onClick={() => {
              setEditingSection(null);
              setSectionModalOpen(true);
            }}
            className="inline-flex items-center gap-1.5 rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-50"
          >
            <Plus className="h-4 w-4" />
            Thêm lớp học phần mới
          </button>
        </div>

        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
            <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-600">
              <tr>
                <th className="px-4 py-3">Mã lớp / Học phần</th>
                <th className="px-4 py-3 text-center">TC</th>
                <th className="px-4 py-3">Lịch học</th>
                <th className="px-4 py-3">Trạng thái</th>
                <th className="px-4 py-3">Sĩ số (Min / ĐK / Max)</th>
                <th className="px-4 py-3 text-right">Điều chỉnh</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {sections.length === 0 ? (
                <tr>
                  <td colSpan={6} className="px-4 py-10 text-center text-sm text-slate-500">
                    Chưa có lớp học phần nào trong đợt {selectedPeriodId}.
                  </td>
                </tr>
              ) : (
                sections.map((sec) => {
                  const locked = isFinalized || sec.status === 'CANCELLED';
                  return (
                    <tr key={sec.sectionId} className="hover:bg-slate-50/70">
                      <td className="px-4 py-3.5 align-top">
                        <div className="flex items-center gap-2">
                          <span className="rounded bg-slate-100 px-2 py-0.5 font-mono text-xs font-bold text-slate-800">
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
                        <div className="space-y-0.5">
                          {sec.scheduleSlots.map((slot, idx) => (
                            <p key={idx} className="text-xs text-slate-700">
                              {slot.display}
                            </p>
                          ))}
                        </div>
                      </td>
                      <td className="px-4 py-3.5 align-top">
                        <span
                          className={`inline-flex rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                            sec.status === 'CONFIRMED'
                              ? 'bg-emerald-100 text-emerald-800'
                              : sec.status === 'CANCELLED'
                                ? 'bg-red-100 text-red-700'
                                : sec.underEnrolled
                                  ? 'bg-amber-100 text-amber-800'
                                  : 'bg-blue-100 text-blue-800'
                          }`}
                        >
                          {sec.status}
                          {sec.underEnrolled ? ' • Thiếu SV' : ''}
                        </span>
                      </td>
                      <td className="px-4 py-3.5 align-top">
                        {editingCapId === sec.sectionId ? (
                          <div className="flex items-center gap-1.5">
                            <input
                              type="number"
                              min={sec.enrolledCount}
                              value={capInput}
                              onChange={(e) => setCapInput(Number(e.target.value))}
                              className="w-20 rounded-lg border border-blue-400 px-2 py-1 text-xs font-semibold"
                            />
                            <button
                              type="button"
                              disabled={savingCap}
                              onClick={() => handleSaveCapacity(sec.sectionId)}
                              className="rounded-lg bg-blue-600 px-2.5 py-1 text-xs font-semibold text-white hover:bg-blue-700"
                            >
                              Lưu
                            </button>
                            <button
                              type="button"
                              onClick={() => setEditingCapId(null)}
                              className="rounded-lg border border-slate-300 px-2 py-1 text-xs text-slate-600"
                            >
                              Hủy
                            </button>
                          </div>
                        ) : (
                          <div className="text-xs">
                            <span className="font-semibold text-slate-900">
                              {sec.enrolledCount} / {sec.maxSlots}
                            </span>{' '}
                            <span className="text-slate-500">(min {sec.minSlots})</span>
                            <p className="text-[11px] text-slate-500">Tỷ lệ lấp đầy: {sec.fillRatePercent}%</p>
                          </div>
                        )}
                      </td>
                      <td className="px-4 py-3.5 text-right align-top">
                        <div className="flex justify-end gap-1.5">
                          <button
                            type="button"
                            disabled={locked}
                            onClick={() => {
                              setEditingCapId(sec.sectionId);
                              setCapInput(sec.maxSlots);
                            }}
                            className="inline-flex items-center gap-1 rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-45"
                          >
                            <SlidersHorizontal className="h-3.5 w-3.5" />
                            Sĩ số
                          </button>
                          <button
                            type="button"
                            disabled={locked}
                            onClick={() => {
                              setEditingSection(sec);
                              setSectionModalOpen(true);
                            }}
                            className="inline-flex items-center gap-1 rounded-lg border border-blue-200 bg-blue-50 px-2.5 py-1.5 text-xs font-semibold text-blue-700 hover:bg-blue-100 disabled:cursor-not-allowed disabled:opacity-45"
                          >
                            <Edit3 className="h-3.5 w-3.5" />
                            Sửa lớp
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </section>

      {sectionModalOpen && (
        <SectionFormModal
          periodId={selectedPeriodId}
          courses={courses}
          initialSection={editingSection}
          onClose={() => setSectionModalOpen(false)}
          onSaved={async (msg) => {
            setBanner({ variant: 'success', code: 'SUCCESS', message: msg });
            setSectionModalOpen(false);
            await refreshAll(selectedPeriodId);
          }}
        />
      )}
    </div>
  );
}

interface SectionFormModalProps {
  periodId: string;
  courses: { courseId: string; courseName: string; credits: number }[];
  initialSection: SectionStatDTO | null;
  onClose: () => void;
  onSaved: (message: string) => Promise<void>;
}

function SectionFormModal({ periodId, courses, initialSection, onClose, onSaved }: SectionFormModalProps) {
  const isEdit = initialSection !== null;
  const [sectionId, setSectionId] = useState(initialSection?.sectionId ?? '');
  const [courseId, setCourseId] = useState(initialSection?.courseId ?? (courses[0]?.courseId ?? 'IT3120'));
  const [instructorName, setInstructorName] = useState(initialSection?.instructorName ?? '');
  const [minSlots, setMinSlots] = useState(initialSection?.minSlots ?? 15);
  const [maxSlots, setMaxSlots] = useState(initialSection?.maxSlots ?? 60);
  const [slots, setSlots] = useState<ScheduleSlotInput[]>(
    initialSection?.scheduleSlots.map((s) => ({
      dayOfWeek: s.dayOfWeek,
      startPeriod: s.startPeriod,
      endPeriod: s.endPeriod,
      weekPattern: s.weekPattern,
      room: s.room,
    })) ?? [{ dayOfWeek: 2, startPeriod: 1, endPeriod: 3, weekPattern: '2-9,11-18', room: 'D9-301' }]
  );
  const [saving, setSaving] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const handleSlotChange = (idx: number, patch: Partial<ScheduleSlotInput>) => {
    setSlots((prev) => prev.map((item, i) => (i === idx ? { ...item, ...patch } : item)));
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setErrorMsg(null);
    try {
      if (isEdit && initialSection) {
        const res = await updateSection(initialSection.sectionId, {
          periodId,
          courseId: initialSection.courseId,
          instructorName,
          minSlots,
          maxSlots,
          scheduleSlots: slots,
        });
        await onSaved(`Đã cập nhật lớp học phần ${res.data.sectionId}.`);
      } else {
        const res = await createSection({
          sectionId: sectionId.trim(),
          periodId,
          courseId,
          instructorName,
          minSlots,
          maxSlots,
          scheduleSlots: slots,
        });
        await onSaved(`Đã tạo mới lớp học phần ${res.data.sectionId} (${res.data.courseId}).`);
      }
    } catch (err) {
      setErrorMsg(err instanceof ApiError ? `[${err.code}] ${err.message}` : 'Không thể lưu lớp học phần.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-sm">
      <div className="w-full max-w-2xl overflow-hidden rounded-2xl bg-white shadow-2xl">
        <div className="flex items-center justify-between border-b border-slate-200 px-6 py-4">
          <h3 className="text-base font-bold text-slate-900">
            {isEdit ? `Chỉnh sửa lớp ${initialSection?.sectionId}` : `Mở lớp học phần mới (${periodId})`}
          </h3>
          <button type="button" onClick={onClose} className="rounded-lg p-1 text-slate-400 hover:bg-slate-100">
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="max-h-[80vh] space-y-4 overflow-y-auto p-6 text-sm">
          {errorMsg && (
            <div className="rounded-xl border border-red-200 bg-red-50 px-3.5 py-2.5 text-xs font-medium text-red-800">
              {errorMsg}
            </div>
          )}

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Mã lớp học phần</label>
              <input
                type="text"
                required
                disabled={isEdit}
                value={sectionId}
                onChange={(e) => setSectionId(e.target.value)}
                placeholder="VD: 173201"
                className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm disabled:bg-slate-100"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Học phần</label>
              <select
                disabled={isEdit}
                value={courseId}
                onChange={(e) => setCourseId(e.target.value)}
                className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm disabled:bg-slate-100"
              >
                {courses.map((c) => (
                  <option key={c.courseId} value={c.courseId}>
                    {c.courseId} — {c.courseName} ({c.credits} TC)
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Giảng viên phụ trách</label>
              <input
                type="text"
                required
                value={instructorName}
                onChange={(e) => setInstructorName(e.target.value)}
                placeholder="VD: TS. Nguyễn Văn A"
                className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm"
              />
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">Sĩ số tối thiểu</label>
                <input
                  type="number"
                  min={0}
                  required
                  value={minSlots}
                  onChange={(e) => setMinSlots(Number(e.target.value))}
                  className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold text-slate-700">Sĩ số tối đa</label>
                <input
                  type="number"
                  min={Math.max(1, initialSection?.enrolledCount ?? 1)}
                  required
                  value={maxSlots}
                  onChange={(e) => setMaxSlots(Number(e.target.value))}
                  className="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm"
                />
              </div>
            </div>
          </div>

          <div className="space-y-2">
            <div className="flex items-center justify-between">
              <label className="text-xs font-semibold text-slate-700">Khung lịch học (Schedule Slots)</label>
              <button
                type="button"
                onClick={() =>
                  setSlots((prev) => [
                    ...prev,
                    { dayOfWeek: 4, startPeriod: 1, endPeriod: 3, weekPattern: '2-9,11-18', room: 'D9-302' },
                  ])
                }
                className="inline-flex items-center gap-1 rounded-lg border border-slate-300 px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-50"
              >
                <Plus className="h-3.5 w-3.5" />
                Thêm buổi học
              </button>
            </div>

            <div className="space-y-2">
              {slots.map((slot, idx) => (
                <div key={idx} className="grid grid-cols-2 gap-2 rounded-xl border border-slate-200 bg-slate-50 p-3 sm:grid-cols-6">
                  <div>
                    <label className="block text-[11px] text-slate-500">Thứ (2–8)</label>
                    <input
                      type="number"
                      min={2}
                      max={8}
                      required
                      value={slot.dayOfWeek}
                      onChange={(e) => handleSlotChange(idx, { dayOfWeek: Number(e.target.value) })}
                      className="w-full rounded-lg border border-slate-300 bg-white px-2 py-1 text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-[11px] text-slate-500">Từ tiết</label>
                    <input
                      type="number"
                      min={1}
                      max={12}
                      required
                      value={slot.startPeriod}
                      onChange={(e) => handleSlotChange(idx, { startPeriod: Number(e.target.value) })}
                      className="w-full rounded-lg border border-slate-300 bg-white px-2 py-1 text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-[11px] text-slate-500">Đến tiết</label>
                    <input
                      type="number"
                      min={1}
                      max={12}
                      required
                      value={slot.endPeriod}
                      onChange={(e) => handleSlotChange(idx, { endPeriod: Number(e.target.value) })}
                      className="w-full rounded-lg border border-slate-300 bg-white px-2 py-1 text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-[11px] text-slate-500">Tuần học</label>
                    <input
                      type="text"
                      required
                      value={slot.weekPattern}
                      onChange={(e) => handleSlotChange(idx, { weekPattern: e.target.value })}
                      className="w-full rounded-lg border border-slate-300 bg-white px-2 py-1 text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-[11px] text-slate-500">Phòng</label>
                    <input
                      type="text"
                      required
                      value={slot.room}
                      onChange={(e) => handleSlotChange(idx, { room: e.target.value })}
                      className="w-full rounded-lg border border-slate-300 bg-white px-2 py-1 text-xs"
                    />
                  </div>
                  <div className="flex items-end justify-end">
                    <button
                      type="button"
                      disabled={slots.length <= 1}
                      onClick={() => setSlots((prev) => prev.filter((_, i) => i !== idx))}
                      className="inline-flex items-center gap-1 rounded-lg border border-red-200 bg-white px-2.5 py-1 text-xs text-red-600 hover:bg-red-50 disabled:opacity-40"
                    >
                      <Trash2 className="h-3.5 w-3.5" />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="flex justify-end gap-2 border-t border-slate-200 pt-4">
            <button
              type="button"
              onClick={onClose}
              className="rounded-xl border border-slate-300 px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={saving}
              className="inline-flex items-center gap-1.5 rounded-xl bg-blue-600 px-4 py-2 text-xs font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
            >
              {saving && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
              {isEdit ? 'Lưu thay đổi' : 'Tạo lớp học phần'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
