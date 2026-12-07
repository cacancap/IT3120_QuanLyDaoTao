import { useCallback, useEffect, useRef, useState } from 'react';
import { CalendarDays, GraduationCap, Lock, LogOut, Search } from 'lucide-react';
import { NavLink, Outlet, useLocation, useOutletContext } from 'react-router-dom';
import { ApiError } from '../api/client';
import { getTimetable, listPeriods } from '../api/studentApi';
import { useAuth } from '../context/AuthContext';
import type { PeriodDTO, TimetableView } from '../types/api';
import { RuleAlertBanner, type BannerMessage } from './RuleAlertBanner';

export interface PortalContextValue {
  periods: PeriodDTO[];
  selectedPeriodId: string;
  setSelectedPeriodId: (id: string) => void;
  selectedPeriod: PeriodDTO | null;
  timetable: TimetableView | null;
  loadingTimetable: boolean;
  refreshTimetable: () => Promise<void>;
  banner: BannerMessage | null;
  setBanner: (banner: BannerMessage | null) => void;
}

export function usePortal(): PortalContextValue {
  return useOutletContext<PortalContextValue>();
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
      return 'bg-slate-100 text-slate-600 border-slate-200';
  }
}

export function PortalLayout() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const [periods, setPeriods] = useState<PeriodDTO[]>([]);
  const [selectedPeriodId, setSelectedPeriodId] = useState<string>('');
  const [timetable, setTimetable] = useState<TimetableView | null>(null);
  const [loadingTimetable, setLoadingTimetable] = useState(false);
  const [banner, setBanner] = useState<BannerMessage | null>(null);
  const timetableReqSeq = useRef(0);
  const periodStorageKey = user ? `it3120_student_period_${user.userId}` : null;

  useEffect(() => {
    setBanner(null);
  }, [location.pathname]);

  useEffect(() => {
    let cancelled = false;
    listPeriods()
      .then((res) => {
        if (!cancelled) {
          setPeriods(res.data);
          const storedId = periodStorageKey ? sessionStorage.getItem(periodStorageKey) : null;
          const storedMatch = storedId ? res.data.find((p) => p.periodId === storedId) : undefined;
          const open = res.data.find((p) => p.status === 'OPEN') ?? res.data[0];
          const initial = storedMatch ?? open;
          if (initial) {
            setSelectedPeriodId(initial.periodId);
          }
        }
      })
      .catch((err) => {
        if (!cancelled) {
          const msg = err instanceof ApiError ? err.message : 'Không thể tải danh sách đợt đăng ký.';
          setBanner({ variant: 'error', code: err instanceof ApiError ? err.code : 'ERR_SYSTEM', message: msg });
        }
      });

    return () => {
      cancelled = true;
    };
  }, [periodStorageKey]);

  const handleSelectPeriod = useCallback(
    (nextPeriodId: string) => {
      setBanner(null);
      setTimetable((prev) => (prev && prev.periodId === nextPeriodId ? prev : null));
      setSelectedPeriodId(nextPeriodId);
      if (periodStorageKey) {
        sessionStorage.setItem(periodStorageKey, nextPeriodId);
      }
    },
    [periodStorageKey]
  );

  const refreshTimetable = useCallback(async () => {
    if (!selectedPeriodId) {
      return;
    }
    const seq = ++timetableReqSeq.current;
    const targetPeriodId = selectedPeriodId;
    setLoadingTimetable(true);
    try {
      const [ttRes, periodsRes] = await Promise.all([getTimetable(targetPeriodId), listPeriods()]);
      if (seq === timetableReqSeq.current) {
        setTimetable(ttRes.data);
        setPeriods(periodsRes.data);
      }
    } catch (err) {
      if (seq === timetableReqSeq.current) {
        const msg = err instanceof ApiError ? err.message : 'Không thể tải thời khóa biểu.';
        setBanner({ variant: 'error', code: err instanceof ApiError ? err.code : 'ERR_SYSTEM', message: msg });
      }
    } finally {
      if (seq === timetableReqSeq.current) {
        setLoadingTimetable(false);
      }
    }
  }, [selectedPeriodId]);

  useEffect(() => {
    refreshTimetable();
  }, [refreshTimetable]);

  const selectedPeriod = periods.find((p) => p.periodId === selectedPeriodId) ?? null;
  const totalCredits = timetable?.totalCredits ?? 0;
  const minCredits = timetable?.minCredits ?? selectedPeriod?.minCredits ?? 12;
  const maxCredits = timetable?.maxCredits ?? selectedPeriod?.maxCredits ?? 24;
  const progressPct = maxCredits > 0 ? Math.min(100, Math.round((totalCredits / maxCredits) * 100)) : 0;
  const minMarkerPct = maxCredits > 0 ? Math.min(100, Math.round((minCredits / maxCredits) * 100)) : 50;

  let barColor = 'bg-emerald-500';
  if (totalCredits > maxCredits) {
    barColor = 'bg-red-500';
  } else if (totalCredits > 0 && totalCredits < minCredits) {
    barColor = 'bg-amber-500';
  } else if (totalCredits === 0) {
    barColor = 'bg-slate-400';
  }

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white shadow-sm">
        <div className="mx-auto flex max-w-7xl flex-col gap-3 px-4 py-3 sm:px-6 lg:flex-row lg:items-center lg:justify-between">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-blue-600 text-white shadow-sm">
              <GraduationCap className="h-6 w-6" />
            </div>
            <div>
              <h1 className="text-base font-bold text-slate-900 sm:text-lg">
                Cổng Đăng ký Tín chỉ Trực tuyến
              </h1>
              <p className="text-xs text-slate-500">IT3120 • Phân hệ Sinh viên (MVP Milestone 1)</p>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <div className="flex items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 px-3 py-1.5">
              <label htmlFor="period-select" className="text-xs font-medium text-slate-600">
                Đợt đăng ký:
              </label>
              <select
                id="period-select"
                value={selectedPeriodId}
                onChange={(e) => handleSelectPeriod(e.target.value)}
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
                  <p className="text-[11px] text-slate-500">
                    {user.major} {user.cohort ? `• ${user.cohort}` : ''}
                  </p>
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
          <div className="mx-auto flex max-w-7xl flex-col gap-3 px-4 py-2.5 sm:px-6 md:flex-row md:items-center md:justify-between">
            <nav className="flex items-center gap-2">
              <NavLink
                to="/student/search"
                className={({ isActive }) =>
                  `inline-flex items-center gap-2 rounded-lg px-3.5 py-2 text-sm font-medium transition ${
                    isActive
                      ? 'bg-blue-600 text-white shadow-sm'
                      : 'text-slate-600 hover:bg-white hover:text-slate-900'
                  }`
                }
              >
                <Search className="h-4 w-4" />
                Tra cứu &amp; Đăng ký lớp
              </NavLink>
              <NavLink
                to="/student/timetable"
                className={({ isActive }) =>
                  `inline-flex items-center gap-2 rounded-lg px-3.5 py-2 text-sm font-medium transition ${
                    isActive
                      ? 'bg-blue-600 text-white shadow-sm'
                      : 'text-slate-600 hover:bg-white hover:text-slate-900'
                  }`
                }
              >
                <CalendarDays className="h-4 w-4" />
                Thời khóa biểu &amp; Kết quả ({timetable?.items.length ?? 0})
              </NavLink>
            </nav>

            <div className="w-full md:w-80">
              <div className="mb-1 flex items-center justify-between text-xs">
                <span className="font-medium text-slate-600">Tín chỉ tích lũy đợt này (QT03):</span>
                <span className="font-bold text-slate-900">
                  {totalCredits} / {maxCredits} TC{' '}
                  <span className="font-normal text-slate-500">(tối thiểu {minCredits})</span>
                </span>
              </div>
              <div className="relative h-2.5 w-full overflow-hidden rounded-full bg-slate-200">
                <div
                  className={`h-full rounded-full transition-all duration-300 ${barColor}`}
                  style={{ width: `${progressPct}%` }}
                />
                <div
                  className="absolute top-0 h-full w-0.5 bg-slate-700/70"
                  style={{ left: `${minMarkerPct}%` }}
                  title={`Ngưỡng tối thiểu ${minCredits} TC`}
                />
              </div>
            </div>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl space-y-4 px-4 py-6 sm:px-6">
        {banner && <RuleAlertBanner banner={banner} onDismiss={() => setBanner(null)} />}
        <Outlet
          context={{
            periods,
            selectedPeriodId,
            setSelectedPeriodId: handleSelectPeriod,
            selectedPeriod,
            timetable,
            loadingTimetable,
            refreshTimetable,
            banner,
            setBanner,
          }}
        />
      </main>
    </div>
  );
}
