import { FormEvent, useState } from 'react';
import { GraduationCap, KeyRound, Loader2, UserCheck } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { ApiError } from '../api/client';
import { RuleAlertBanner } from '../components/RuleAlertBanner';
import { useAuth } from '../context/AuthContext';

const DEMO_ACCOUNTS = [
  {
    userId: '20235001',
    label: 'SV Nguyễn Văn An',
    hint: 'Thiếu tiên quyết IT3100 & IT3160 (demo QT02 trên IT3120, IT4409, IT3190) + có TKB 20252_D1 (QT08)',
  },
  {
    userId: '20235002',
    label: 'SV Trần Thị Bình',
    hint: 'Đủ tiên quyết mọi môn (demo đăng ký, đổi lớp QT07, hủy QT03)',
  },
  {
    userId: '20235099',
    label: 'SV Lê Hoàng Cường (22 TC)',
    hint: 'Đã ĐK sẵn 22/24 TC; bấm 1 lớp 3 TC (173105) để test vượt ngưỡng QT03',
  },
  {
    userId: 'staff01',
    label: 'Cán bộ PĐT (staff01)',
    hint: 'Mở/đóng đợt UC06, sửa lớp UC07, xử lý thiếu sĩ số & chốt FINALIZED UC08–UC09',
  },
];

export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [userId, setUserId] = useState('');
  const [password, setPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<{ code?: string; message: string } | null>(null);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    try {
      const user = await login(userId, password);
      if (user.role === 'ACADEMIC_STAFF') {
        navigate('/admin/periods', { replace: true });
      } else {
        navigate('/student/search', { replace: true });
      }
    } catch (err) {
      if (err instanceof ApiError) {
        setError({ code: err.code, message: err.message });
      } else {
        setError({ code: 'ERR_SYSTEM', message: 'Không thể kết nối tới máy chủ.' });
      }
    } finally {
      setSubmitting(false);
    }
  };

  const fillDemo = (demoId: string) => {
    setUserId(demoId);
    setPassword('123456');
    setError(null);
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-slate-100 via-blue-50 to-slate-100 px-4 py-10">
      <div className="w-full max-w-md space-y-6 rounded-2xl border border-slate-200 bg-white p-7 shadow-xl">
        <div className="text-center">
          <div className="mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-2xl bg-blue-600 text-white shadow-md">
            <GraduationCap className="h-7 w-7" />
          </div>
          <h1 className="text-xl font-bold text-slate-900">Hệ thống Đăng ký Tín chỉ Trực tuyến</h1>
          <p className="mt-1 text-xs text-slate-500">
            Đồ án IT3120 — Đăng nhập bằng tài khoản sinh viên hoặc cán bộ Phòng Đào tạo
          </p>
        </div>

        {error && (
          <RuleAlertBanner
            banner={{ variant: 'error', code: error.code, message: error.message }}
            onDismiss={() => setError(null)}
          />
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label htmlFor="userId" className="mb-1 block text-xs font-semibold text-slate-700">
              Mã sinh viên / Tài khoản
            </label>
            <input
              id="userId"
              name="userId"
              type="text"
              autoComplete="username"
              required
              value={userId}
              onChange={(e) => setUserId(e.target.value)}
              placeholder="Ví dụ: 20235001"
              className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm text-slate-900 shadow-sm focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
            />
          </div>

          <div>
            <label htmlFor="password" className="mb-1 block text-xs font-semibold text-slate-700">
              Mật khẩu
            </label>
            <input
              id="password"
              name="password"
              type="password"
              autoComplete="current-password"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••"
              className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm text-slate-900 shadow-sm focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
            />
          </div>

          <button
            type="submit"
            disabled={submitting}
            className="flex w-full items-center justify-center gap-2 rounded-xl bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700 disabled:opacity-60"
          >
            {submitting ? <Loader2 className="h-4 w-4 animate-spin" /> : <KeyRound className="h-4 w-4" />}
            Đăng nhập
          </button>
        </form>

        <div className="space-y-2 border-t border-slate-200 pt-4">
          <p className="flex items-center gap-1.5 text-xs font-semibold text-slate-600">
            <UserCheck className="h-3.5 w-3.5 text-blue-600" />
            Điền nhanh tài khoản demo (mật khẩu chung: <code className="rounded bg-slate-100 px-1 py-0.5">123456</code>):
          </p>
          <div className="space-y-1.5">
            {DEMO_ACCOUNTS.map((acc) => (
              <button
                key={acc.userId}
                type="button"
                onClick={() => fillDemo(acc.userId)}
                className="flex w-full flex-col rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-left transition hover:border-blue-300 hover:bg-blue-50/50"
              >
                <span className="text-xs font-semibold text-slate-900">{acc.label}</span>
                <span className="text-[11px] text-slate-500">{acc.hint}</span>
              </button>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
