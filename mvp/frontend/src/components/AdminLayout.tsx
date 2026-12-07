import { useCallback, useEffect, useRef, useState } from 'react';
import { BarChart3, Lock, LogOut, Settings2, Shield } from 'lucide-react';
import { NavLink, Outlet, useLocation, useOutletContext } from 'react-router-dom';
import { getPeriodStatistics, listCourses } from '../api/adminApi';
import { ApiError } from '../api/client';
import { listPeriods } from '../api/studentApi';
import { useAuth } from '../context/AuthContext';
import type { CourseOptionDTO, PeriodDTO, PeriodStatisticsDTO } from '../types/api';
import { RuleAlertBanner, type BannerMessage } from './RuleAlertBanner';

export interface AdminContextValue {
  periods: PeriodDTO[];
  courses: CourseOptionDTO[];
  selectedPeriodId: string;
  setSelectedPeriodId: (id: string) => void;
  selectedPeriod: PeriodDTO | null;
  statistics: PeriodStatisticsDTO | null;
  loadingStats: boolean;
  refreshAll: (preferredPeriodId?: string) => Promise<void>;
  banner: BannerMessage | null;
  setBanner: (banner: BannerMessage | null) => void;
}

export function useAdmin(): AdminContextValue {
  return useOutletContext<AdminContextValue>();
}

function periodBadgeStyle(status: string): string {
  switch (status) {
    case 'OPEN':
      return 'bg-emerald-100 text-emerald-800 border-emerald-200';
    case 'FINALIZED':
      return 'bg-slate-200 text-slate-700 border-slate-300';
    case 'CLOSED':
      return 'bg-amber-100 text-amber-800 border-amber-200';
    default:
      return 'bg-blue-50 text-blue-700 border-blue-200';
  }
}

export function AdminLayout() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const [periods, setPeriods] = useState<PeriodDTO[]>([]);
  const [courses, setCourses] = useState<CourseOptionDTO[]>([]);
  const [selectedPeriodId, setSelectedPeriodId] = useState<string>('');
  const [statistics, setStatistics] = useState<PeriodStatisticsDTO | null>(null);
  const [loadingStats, setLoadingStats] = useState(false);
  const [banner, setBanner] = useState<BannerMessage | null>(null);
  const statsReqSeq = useRef(0);

  useEffect(() => {
    setBanner(null);
  }, [location.pathname]);

  const loadMetadata = useCallback(async (preferredPeriodId?: string) => {
    const [periodRes, courseRes] = await Promise.all([listPeriods(), listCourses()]);
    setPeriods(periodRes.data);
    setCourses(courseRes.data);
    setSelectedPeriodId((current) => {
      if (preferredPeriodId && periodRes.data.some((p) => p.periodId === preferredPeriodId)) {
        return preferredPeriodId;
      }
      if (current && periodRes.data.some((p) => p.periodId === current)) {
        return current;
      }
      const openOrClosed =
        periodRes.data.find((p) => p.status === 'CLOSED') ??
        periodRes.data.find((p) => p.status === 'OPEN') ??
        periodRes.data[0];
      return openOrClosed?.periodId ?? '';
    });
  }, []);

  const loadStatistics = useCallback(async (periodId: string) => {
    if (!periodId) {
      setStatistics(null);
      return;
    }
    const seq = ++statsReqSeq.current;
    setLoadingStats(true);
    try {
      const res = await getPeriodStatistics(periodId);
      if (seq === statsReqSeq.current) {
        setStatistics(res.data);
      }
    } catch (err) {
      if (seq === statsReqSeq.current) {
        const msg = err instanceof ApiError ? err.message : 'Không thể tải thống kê đợt đăng ký.';
        setBanner({
          variant: 'error',
          code: err instanceof ApiError ? err.code : 'ERR_SYSTEM',
          message: msg,
        });
      }
    } finally {
      if (seq === statsReqSeq.current) {
        setLoadingStats(false);
      }
    }
  }, []);

  useEffect(() => {
    loadMetadata().catch((err) => {
      const msg = err instanceof ApiError ? err.message : 'Không thể tải dữ liệu quản trị.';
      setBanner({
        variant: 'error',
        code: err instanceof ApiError ? err.code : 'ERR_SYSTEM',
        message: msg,
      });
    });
  }, [loadMetadata]);

  useEffect(() => {
    loadStatistics(selectedPeriodId);
  }, [selectedPeriodId, loadStatistics]);

  const refreshAll = useCallback(
    async (preferredPeriodId?: string) => {
      await loadMetadata(preferredPeriodId);
      const targetId = preferredPeriodId || selectedPeriodId;
      if (targetId) {
        await loadStatistics(targetId);
      }
    },
    [loadMetadata, loadStatistics, selectedPeriodId]
  );

  const selectedPeriod = periods.find((p) => p.periodId === selectedPeriodId) ?? null;

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white shadow-sm">
        <div className="mx-auto flex max-w-7xl flex-col gap-3 px-4 py-3 sm:px-6 lg:flex-row lg:items-center lg:justify-between">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-slate-900 text-white shadow-sm">
              <Shield className="h-5 w-5" />
            </div>
            <div>
              <h1 className="text-base font-bold text-slate-900 sm:text-lg">
                Cổng Quản trị Đào tạo — IT3120
              </h1>
              <p className="text-xs text-slate-500">
                Phân hệ Cán bộ Phòng Đào tạo (UC06–UC09 • Milestone 2)
              </p>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <div className="flex items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 px-3 py-1.5">
              <label htmlFor="admin-period-select" className="text-xs font-medium text-slate-600">
                Đợt thao tác:
              </label>
              <select
                id="admin-period-select"
                value={selectedPeriodId}
                onChange={(e) => {
                  setBanner(null);
                  setSelectedPeriodId(e.target.value);
                }}
                className="bg-transparent text-xs font-semibold text-slate-900 focus:outline-none"
              >
                {periods.map((p) => (
                  <option key={p.periodId} value={p.periodId}>
                    {p.periodId} (HK {p.semesterId}) — {p.status}
                  </option>
                ))}
              </select>
              {selectedPeriod && (
                <span
                  className={`inline-flex items-center gap-1 rounded-md border px-2 py-0.5 text-[11px] font-semibold ${periodBadgeStyle(selectedPeriod.status)}`}
                >
                  {selectedPeriod.status === 'FINALIZED' && <Lock className="h-3 w-3" />}
                  {selectedPeriod.status}
                </span>
              )}
            </div>

            {user && (
              <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-white px-3 py-1.5">
                <div className="text-right">
                  <p className="text-xs font-semibold text-slate-900">
                    {user.fullName} ({user.userId})
                  </p>
                  <p className="text-[11px] text-slate-500">{user.department || 'Phòng Đào tạo'}</p>
                </div>
                <button
                  type="button"
                  onClick={logout}
                  className="inline-flex items-center gap-1 rounded-lg border border-slate-200 px-2.5 py-1.5 text-xs font-medium text-slate-700 transition hover:bg-slate-100"
                >
                  <LogOut className="h-3.5 w-3.5" />
                  Thoát
                </button>
              </div>
            )}
          </div>
        </div>

        <div className="border-t border-slate-100 bg-slate-50/70">
          <div className="mx-auto flex max-w-7xl items-center gap-2 px-4 py-2.5 sm:px-6">
            <NavLink
              to="/admin/periods"
              className={({ isActive }) =>
                `inline-flex items-center gap-2 rounded-lg px-3.5 py-2 text-sm font-medium transition ${
                  isActive
                    ? 'bg-slate-900 text-white shadow-sm'
                    : 'text-slate-600 hover:bg-white hover:text-slate-900'
                }`
              }
            >
              <Settings2 className="h-4 w-4" />
              SCR04 • Đợt đăng ký &amp; Lớp học phần (UC06–UC07)
            </NavLink>
            <NavLink
              to="/admin/finalize"
              className={({ isActive }) =>
                `inline-flex items-center gap-2 rounded-lg px-3.5 py-2 text-sm font-medium transition ${
                  isActive
                    ? 'bg-slate-900 text-white shadow-sm'
                    : 'text-slate-600 hover:bg-white hover:text-slate-900'
                }`
              }
            >
              <BarChart3 className="h-4 w-4" />
              SCR05 • Thống kê, Chốt đợt &amp; CSV (UC08–UC09)
              {(statistics?.underEnrolledSections ?? 0) > 0 && (
                <span className="rounded-full bg-amber-500 px-1.5 py-0.5 text-[10px] font-bold text-white">
                  {statistics?.underEnrolledSections} thiếu
                </span>
              )}
            </NavLink>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl space-y-5 px-4 py-6 sm:px-6">
        {banner && <RuleAlertBanner banner={banner} onDismiss={() => setBanner(null)} />}
        <Outlet
          context={{
            periods,
            courses,
            selectedPeriodId,
            setSelectedPeriodId,
            selectedPeriod,
            statistics,
            loadingStats,
            refreshAll,
            banner,
            setBanner,
          }}
        />
      </main>
    </div>
  );
}
