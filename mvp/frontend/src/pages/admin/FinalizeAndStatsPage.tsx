import { useState } from 'react';
import {
  AlertTriangle,
  CheckCircle2,
  Download,
  FileSpreadsheet,
  Loader2,
  Lock,
  ShieldAlert,
  XCircle,
} from 'lucide-react';
import {
  decideUnderEnrolledSection,
  downloadPeriodRosterCsv,
  downloadSectionRosterCsv,
  finalizePeriod,
} from '../../api/adminApi';
import { ApiError } from '../../api/client';
import { useAdmin } from '../../components/AdminLayout';
import type { SectionStatDTO } from '../../types/api';

export function FinalizeAndStatsPage() {
  const { selectedPeriodId, selectedPeriod, statistics, loadingStats, refreshAll, setBanner } = useAdmin();

  const [busyActionId, setBusyActionId] = useState<string | null>(null);
  const [cancelConfirmSection, setCancelConfirmSection] = useState<SectionStatDTO | null>(null);
  const [finalizeConfirmOpen, setFinalizeConfirmOpen] = useState(false);

  const handleKeepOpen = async (sec: SectionStatDTO) => {
    setBusyActionId(sec.sectionId);
    setBanner(null);
    try {
      const res = await decideUnderEnrolledSection(sec.sectionId, true);
      setBanner({ variant: 'success', code: 'SUCCESS', message: res.message });
      await refreshAll(selectedPeriodId);
    } catch (err) {
      if (err instanceof ApiError) {
        setBanner({ variant: 'error', code: err.code, message: err.message });
      } else {
        setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Không thể giữ mở lớp.' });
      }
    } finally {
      setBusyActionId(null);
    }
  };

  const handleConfirmCancelSection = async () => {
    if (!cancelConfirmSection) return;
    setBusyActionId(cancelConfirmSection.sectionId);
    setBanner(null);
    try {
      const res = await decideUnderEnrolledSection(cancelConfirmSection.sectionId, false);
      setBanner({
        variant: 'warning',
        code: 'SUCCESS',
        message: `${res.message} (số phiếu bị hủy: ${res.data.affectedRegistrations}).`,
      });
      setCancelConfirmSection(null);
      await refreshAll(selectedPeriodId);
    } catch (err) {
      if (err instanceof ApiError) {
        setBanner({ variant: 'error', code: err.code, message: err.message });
      } else {
        setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Không thể đóng lớp học phần.' });
      }
    } finally {
      setBusyActionId(null);
    }
  };

  const handleConfirmFinalize = async () => {
    if (!selectedPeriodId) return;
    setBusyActionId('FINALIZE');
    setBanner(null);
    try {
      const res = await finalizePeriod(selectedPeriodId);
      setBanner({
        variant: 'success',
        code: 'SUCCESS',
        message: `Đã chốt đợt ${res.data.periodId} sang FINALIZED (${res.data.confirmedSections} lớp xác nhận, ${res.data.cancelledSections} lớp hủy, ${res.data.totalStudents} lượt SV có danh sách chính thức).`,
      });
      setFinalizeConfirmOpen(false);
      await refreshAll(selectedPeriodId);
    } catch (err) {
      if (err instanceof ApiError) {
        setBanner({ variant: 'error', code: err.code, message: err.message });
      } else {
        setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Không thể chốt đợt đăng ký.' });
      }
    } finally {
      setBusyActionId(null);
    }
  };

  const handleDownloadPeriodCsv = async () => {
    if (!selectedPeriodId) return;
    setBanner(null);
    try {
      await downloadPeriodRosterCsv(selectedPeriodId);
    } catch (err) {
      if (err instanceof ApiError) {
        setBanner({ variant: 'error', code: err.code, message: err.message });
      } else {
        setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Không thể tải CSV toàn đợt.' });
      }
    }
  };

  const handleDownloadSectionCsv = async (sectionId: string) => {
    setBanner(null);
    try {
      await downloadSectionRosterCsv(sectionId);
    } catch (err) {
      if (err instanceof ApiError) {
        setBanner({ variant: 'error', code: err.code, message: err.message });
      } else {
        setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Không thể tải CSV lớp học phần.' });
      }
    }
  };

  if (loadingStats && !statistics) {
    return (
      <div className="flex items-center justify-center rounded-2xl border border-slate-200 bg-white py-16 text-sm text-slate-500">
        <Loader2 className="mr-2 h-5 w-5 animate-spin text-blue-600" />
        Đang tải thống kê đợt đăng ký...
      </div>
    );
  }

  const sections = statistics?.sections ?? [];
  const underEnrolled = sections.filter((s) => s.underEnrolled);
  const isFinalized = selectedPeriod?.status === 'FINALIZED';
  const canFinalize = selectedPeriod?.status === 'CLOSED';

  return (
    <div className="space-y-6">
      {/* KPI Cards */}
      {statistics && (
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-6">
          <KpiCard label="Tổng số lớp" value={statistics.totalSections} tone="slate" />
          <KpiCard label="Lớp đầy (100%)" value={statistics.fullSections} tone="red" />
          <KpiCard label="Thiếu sĩ số (< min)" value={statistics.underEnrolledSections} tone="amber" />
          <KpiCard label="Đã xác nhận" value={statistics.confirmedSections} tone="emerald" />
          <KpiCard label="Đã hủy" value={statistics.cancelledSections} tone="slate" />
          <KpiCard label="Tổng lượt ĐK" value={statistics.totalEnrollments} tone="blue" />
        </div>
      )}

      {/* Finalize Action Bar */}
      <section className="flex flex-col justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm lg:flex-row lg:items-center">
        <div className="space-y-1">
          <div className="flex items-center gap-2">
            {isFinalized ? (
              <Lock className="h-5 w-5 text-slate-600" />
            ) : (
              <FileSpreadsheet className="h-5 w-5 text-blue-600" />
            )}
            <h2 className="text-base font-bold text-slate-900">
              Chốt Đợt &amp; Xuất Danh sách Lớp Chính thức (UC09)
            </h2>
          </div>
          <p className="text-xs text-slate-600">
            {isFinalized
              ? `Đợt ${selectedPeriodId} đã khóa chính thức ở trạng thái FINALIZED (QT08). Có thể xuất lại file CSV bất kỳ lúc nào.`
              : canFinalize
                ? `Đợt ${selectedPeriodId} đang ở trạng thái CLOSED. Sau khi xử lý các lớp thiếu sĩ số, nhấn Chốt đợt để khóa QT08 và xác nhận toàn bộ danh sách.`
                : `Đợt ${selectedPeriodId} đang ở trạng thái ${selectedPeriod?.status ?? 'OPEN'}. Cần chuyển sang CLOSED ở màn hình SCR04 trước khi chốt FINALIZED.`}
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <button
            type="button"
            disabled={!selectedPeriodId}
            onClick={handleDownloadPeriodCsv}
            className="inline-flex items-center gap-2 rounded-xl border border-slate-300 bg-white px-4 py-2.5 text-xs font-semibold text-slate-800 hover:bg-slate-50 disabled:opacity-50"
          >
            <Download className="h-4 w-4 text-emerald-600" />
            Xuất CSV toàn đợt
          </button>

          <button
            type="button"
            disabled={!canFinalize || busyActionId === 'FINALIZE'}
            onClick={() => setFinalizeConfirmOpen(true)}
            className="inline-flex items-center gap-2 rounded-xl bg-slate-900 px-4 py-2.5 text-xs font-semibold text-white hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-45"
          >
            <Lock className="h-4 w-4" />
            {isFinalized ? 'Đã chốt (FINALIZED)' : 'Chốt đợt chính thức (FINALIZED)'}
          </button>
        </div>
      </section>

      {/* Under-enrolled Section Decision Panel */}
      <section className="overflow-hidden rounded-2xl border border-amber-200 bg-white shadow-sm">
        <div className="flex items-center justify-between border-b border-amber-200 bg-amber-50/70 px-5 py-3.5">
          <div className="flex items-center gap-2">
            <AlertTriangle className="h-5 w-5 text-amber-600" />
            <div>
              <h3 className="text-sm font-bold text-amber-950">
                Lớp chưa đạt sĩ số tối thiểu (enrolledCount &lt; minSlots)
              </h3>
              <p className="text-xs text-amber-800">
                Chọn Giữ mở (lớp đặc thù) hoặc Đóng lớp để hủy hàng loạt phiếu đăng ký liên quan trong 1 giao dịch ACID.
              </p>
            </div>
          </div>
          <span className="rounded-full bg-amber-200 px-2.5 py-0.5 text-xs font-bold text-amber-950">
            {underEnrolled.length} lớp
          </span>
        </div>

        {underEnrolled.length === 0 ? (
          <div className="px-5 py-6 text-center text-sm text-slate-500">
            Không còn lớp OPEN nào dưới ngưỡng sĩ số tối thiểu trong đợt {selectedPeriodId}.
          </div>
        ) : (
          <div className="divide-y divide-slate-100">
            {underEnrolled.map((sec) => {
              const busy = busyActionId === sec.sectionId;
              return (
                <div
                  key={sec.sectionId}
                  className="flex flex-col justify-between gap-3 px-5 py-4 sm:flex-row sm:items-center"
                >
                  <div className="space-y-1">
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="rounded bg-slate-100 px-2 py-0.5 font-mono text-xs font-bold text-slate-800">
                        {sec.sectionId}
                      </span>
                      <span className="font-bold text-blue-700">{sec.courseId}</span>
                      <span className="font-semibold text-slate-900">{sec.courseName}</span>
                      <span className="rounded-full bg-amber-100 px-2 py-0.5 text-xs font-semibold text-amber-800">
                        {sec.enrolledCount}/{sec.maxSlots} SV (tối thiểu {sec.minSlots})
                      </span>
                    </div>
                    <p className="text-xs text-slate-500">
                      GV: {sec.instructorName} •{' '}
                      {sec.scheduleSlots.map((s) => s.display).join(' | ')}
                    </p>
                  </div>

                  <div className="flex shrink-0 items-center gap-2">
                    <button
                      type="button"
                      disabled={isFinalized || busy}
                      onClick={() => handleKeepOpen(sec)}
                      className="inline-flex items-center gap-1.5 rounded-lg border border-emerald-300 bg-emerald-50 px-3 py-1.5 text-xs font-semibold text-emerald-800 hover:bg-emerald-100 disabled:opacity-45"
                    >
                      {busy ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : <CheckCircle2 className="h-3.5 w-3.5" />}
                      Giữ mở (CONFIRMED)
                    </button>
                    <button
                      type="button"
                      disabled={isFinalized || busy}
                      onClick={() => setCancelConfirmSection(sec)}
                      className="inline-flex items-center gap-1.5 rounded-lg border border-red-300 bg-red-50 px-3 py-1.5 text-xs font-semibold text-red-700 hover:bg-red-100 disabled:opacity-45"
                    >
                      <XCircle className="h-3.5 w-3.5" />
                      Đóng lớp (CANCELLED)
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </section>

      {/* Full Statistics Table */}
      <section className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
        <div className="border-b border-slate-200 px-5 py-3.5">
          <h3 className="text-sm font-bold text-slate-900">
            Bảng thống kê sĩ số toàn đợt {selectedPeriodId} (UC08)
          </h3>
        </div>
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
            <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-600">
              <tr>
                <th className="px-4 py-3">Mã lớp / Môn học</th>
                <th className="px-4 py-3">Giảng viên</th>
                <th className="px-4 py-3">Tỷ lệ lấp đầy</th>
                <th className="px-4 py-3">Trạng thái</th>
                <th className="px-4 py-3 text-right">Danh sách SV</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {sections.map((sec) => {
                const barTone =
                  sec.status === 'CANCELLED'
                    ? 'bg-slate-400'
                    : sec.full
                      ? 'bg-red-500'
                      : sec.underEnrolled
                        ? 'bg-amber-500'
                        : 'bg-emerald-500';
                return (
                  <tr key={sec.sectionId} className="hover:bg-slate-50/70">
                    <td className="px-4 py-3">
                      <div className="flex items-center gap-2">
                        <span className="rounded bg-slate-100 px-2 py-0.5 font-mono text-xs font-bold text-slate-800">
                          {sec.sectionId}
                        </span>
                        <span className="font-semibold text-blue-700">{sec.courseId}</span>
                        <span className="text-xs text-slate-500">({sec.credits} TC)</span>
                      </div>
                      <p className="mt-0.5 text-xs font-medium text-slate-800">{sec.courseName}</p>
                    </td>
                    <td className="px-4 py-3 text-xs text-slate-700">{sec.instructorName}</td>
                    <td className="px-4 py-3">
                      <div className="w-40 space-y-1">
                        <div className="flex justify-between text-xs">
                          <span className="font-semibold text-slate-800">
                            {sec.enrolledCount}/{sec.maxSlots} (min {sec.minSlots})
                          </span>
                          <span className="font-semibold text-slate-600">{sec.fillRatePercent}%</span>
                        </div>
                        <div className="h-1.5 w-full overflow-hidden rounded-full bg-slate-200">
                          <div
                            className={`h-full rounded-full ${barTone}`}
                            style={{ width: `${Math.min(100, sec.fillRatePercent)}%` }}
                          />
                        </div>
                      </div>
                    </td>
                    <td className="px-4 py-3">
                      <span
                        className={`inline-flex rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                          sec.status === 'CONFIRMED'
                            ? 'bg-emerald-100 text-emerald-800'
                            : sec.status === 'CANCELLED'
                              ? 'bg-red-100 text-red-700'
                              : 'bg-blue-100 text-blue-800'
                        }`}
                      >
                        {sec.status}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-right">
                      <button
                        type="button"
                        disabled={sec.status === 'CANCELLED'}
                        onClick={() => handleDownloadSectionCsv(sec.sectionId)}
                        className="inline-flex items-center gap-1 rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-45"
                      >
                        <Download className="h-3.5 w-3.5 text-emerald-600" />
                        Tải CSV
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </section>

      {/* Two-step Confirmation Modal: Cancel Under-Enrolled Section */}
      {cancelConfirmSection && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-sm">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl">
            <div className="flex items-start gap-3">
              <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-red-100 text-red-600">
                <ShieldAlert className="h-5 w-5" />
              </div>
              <div className="space-y-2">
                <h4 className="text-base font-bold text-slate-900">
                  Xác nhận đóng lớp thiếu sĩ số {cancelConfirmSection.sectionId}
                </h4>
                <p className="text-sm text-slate-600">
                  Lớp <strong>{cancelConfirmSection.courseId} — {cancelConfirmSection.courseName}</strong> hiện mới có{' '}
                  <strong>{cancelConfirmSection.enrolledCount} sinh viên</strong> (dưới mức tối thiểu{' '}
                  {cancelConfirmSection.minSlots}).
                </p>
                <p className="rounded-xl border border-red-200 bg-red-50 p-3 text-xs text-red-800">
                  Thao tác này sẽ chuyển lớp sang <strong>CANCELLED</strong> và đồng thời đánh dấu{' '}
                  <strong>CANCELLED</strong> cho toàn bộ phiếu đăng ký hiệu lực của các sinh viên trong lớp này.
                </p>
              </div>
            </div>
            <div className="mt-5 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setCancelConfirmSection(null)}
                className="rounded-xl border border-slate-300 px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50"
              >
                Quay lại
              </button>
              <button
                type="button"
                disabled={busyActionId === cancelConfirmSection.sectionId}
                onClick={handleConfirmCancelSection}
                className="inline-flex items-center gap-1.5 rounded-xl bg-red-600 px-4 py-2 text-xs font-semibold text-white hover:bg-red-700 disabled:opacity-50"
              >
                {busyActionId === cancelConfirmSection.sectionId && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
                Xác nhận đóng lớp
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Two-step Confirmation Modal: Finalize Period */}
      {finalizeConfirmOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-sm">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl">
            <div className="flex items-start gap-3">
              <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-slate-900 text-white">
                <Lock className="h-5 w-5" />
              </div>
              <div className="space-y-2">
                <h4 className="text-base font-bold text-slate-900">
                  Xác nhận Chốt đợt chính thức ({selectedPeriodId})
                </h4>
                <p className="text-sm text-slate-600">
                  Các lớp còn ở trạng thái <strong>OPEN</strong> sẽ tự động chuyển thành <strong>CONFIRMED</strong>, và đợt{' '}
                  <strong>{selectedPeriodId}</strong> sẽ bị khóa vĩnh viễn ở trạng thái <strong>FINALIZED (QT08)</strong>.
                </p>
                {underEnrolled.length > 0 && (
                  <p className="rounded-xl border border-amber-300 bg-amber-50 p-3 text-xs text-amber-900">
                    Lưu ý: Vẫn còn <strong>{underEnrolled.length} lớp thiếu sĩ số</strong> chưa xử lý. Nếu tiếp tục chốt, các lớp này sẽ được chuyển sang <strong>CONFIRMED</strong>.
                  </p>
                )}
              </div>
            </div>
            <div className="mt-5 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setFinalizeConfirmOpen(false)}
                className="rounded-xl border border-slate-300 px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50"
              >
                Kiểm tra lại
              </button>
              <button
                type="button"
                disabled={busyActionId === 'FINALIZE'}
                onClick={handleConfirmFinalize}
                className="inline-flex items-center gap-1.5 rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 disabled:opacity-50"
              >
                {busyActionId === 'FINALIZE' && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
                Chốt đợt FINALIZED
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function KpiCard({
  label,
  value,
  tone,
}: {
  label: string;
  value: number;
  tone: 'slate' | 'red' | 'amber' | 'emerald' | 'blue';
}) {
  const palette = {
    slate: 'border-slate-200 bg-white text-slate-900',
    red: 'border-red-200 bg-red-50/70 text-red-900',
    amber: 'border-amber-200 bg-amber-50/70 text-amber-900',
    emerald: 'border-emerald-200 bg-emerald-50/70 text-emerald-900',
    blue: 'border-blue-200 bg-blue-50/70 text-blue-900',
  }[tone];

  return (
    <div className={`rounded-2xl border p-4 shadow-sm ${palette}`}>
      <p className="text-xs font-medium opacity-75">{label}</p>
      <p className="mt-1 text-2xl font-bold">{value}</p>
    </div>
  );
}
