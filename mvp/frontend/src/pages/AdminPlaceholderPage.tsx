import { useState } from 'react';
import { CheckCircle2, Construction, LogOut, ShieldCheck } from 'lucide-react';
import { pingAdmin } from '../api/authApi';
import { ApiError } from '../api/client';
import { RuleAlertBanner, type BannerMessage } from '../components/RuleAlertBanner';
import { useAuth } from '../context/AuthContext';

export function AdminPlaceholderPage() {
  const { user, logout } = useAuth();
  const [banner, setBanner] = useState<BannerMessage | null>(null);
  const [loading, setLoading] = useState(false);

  const handleVerifyRbac = async () => {
    setLoading(true);
    setBanner(null);
    try {
      const res = await pingAdmin();
      setBanner({ variant: 'success', code: res.code, message: `${res.message}: "${res.data}"` });
    } catch (err) {
      if (err instanceof ApiError) {
        setBanner({ variant: 'error', code: err.code, message: err.message });
      } else {
        setBanner({ variant: 'error', code: 'ERR_SYSTEM', message: 'Không thể gọi Admin API.' });
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-slate-50 p-4">
      <div className="w-full max-w-xl space-y-5 rounded-2xl border border-slate-200 bg-white p-7 shadow-lg">
        <div className="flex items-start justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-amber-100 text-amber-700">
              <Construction className="h-6 w-6" />
            </div>
            <div>
              <h1 className="text-lg font-bold text-slate-900">Phân hệ Phòng Đào tạo (Milestone 2)</h1>
              <p className="text-xs text-slate-500">
                Đăng nhập với: <strong>{user?.fullName}</strong> ({user?.userId} • {user?.department})
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={logout}
            className="inline-flex items-center gap-1.5 rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-100"
          >
            <LogOut className="h-3.5 w-3.5" />
            Đăng xuất
          </button>
        </div>

        <p className="text-sm leading-relaxed text-slate-600">
          Phân hệ quản trị (SCR04–SCR05: mở/đóng đợt đăng ký UC06, xử lý lớp thiếu sĩ số tối thiểu UC07, chốt đợt FINALIZED QT08 và xuất danh sách CSV UC08–UC09) thuộc phạm vi <strong>Milestone 2</strong>.
        </p>

        {banner && <RuleAlertBanner banner={banner} onDismiss={() => setBanner(null)} />}

        <div className="flex flex-wrap items-center gap-3 pt-1">
          <button
            type="button"
            disabled={loading}
            onClick={handleVerifyRbac}
            className="inline-flex items-center gap-2 rounded-xl bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-blue-700 disabled:opacity-60"
          >
            <ShieldCheck className="h-4 w-4" />
            Kiểm tra kết nối RBAC (/api/v1/admin/ping)
          </button>
          <span className="inline-flex items-center gap-1 text-xs text-emerald-700">
            <CheckCircle2 className="h-4 w-4" />
            JWT Role: {user?.role}
          </span>
        </div>
      </div>
    </div>
  );
}
