import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { Loader2 } from 'lucide-react';
import { PortalLayout } from './components/PortalLayout';
import { AdminLayout } from './components/AdminLayout';
import { AuthProvider, useAuth } from './context/AuthContext';
import { FinalizeAndStatsPage } from './pages/admin/FinalizeAndStatsPage';
import { PeriodAndSectionsPage } from './pages/admin/PeriodAndSectionsPage';
import { LoginPage } from './pages/LoginPage';
import { SearchSectionsPage } from './pages/student/SearchSectionsPage';
import { TimetablePage } from './pages/student/TimetablePage';

function HomeRedirect() {
  const { user, loading } = useAuth();
  if (loading) {
    return <FullPageLoader />;
  }
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  return (
    <Navigate
      to={user.role === 'ACADEMIC_STAFF' ? '/admin/periods' : '/student/search'}
      replace
    />
  );
}

function RequireRole({
  role,
  children,
}: {
  role: 'STUDENT' | 'ACADEMIC_STAFF';
  children: JSX.Element;
}) {
  const { user, loading } = useAuth();
  if (loading) {
    return <FullPageLoader />;
  }
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (user.role !== role) {
    return (
      <Navigate
        to={user.role === 'ACADEMIC_STAFF' ? '/admin/periods' : '/student/search'}
        replace
      />
    );
  }
  return children;
}

function FullPageLoader() {
  return (
    <div className="flex min-h-screen items-center justify-center bg-slate-50 text-sm text-slate-600">
      <Loader2 className="mr-2 h-5 w-5 animate-spin text-blue-600" />
      Đang khôi phục phiên đăng nhập...
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route
            path="/student"
            element={
              <RequireRole role="STUDENT">
                <PortalLayout />
              </RequireRole>
            }
          >
            <Route index element={<Navigate to="/student/search" replace />} />
            <Route path="search" element={<SearchSectionsPage />} />
            <Route path="timetable" element={<TimetablePage />} />
          </Route>
          <Route
            path="/admin"
            element={
              <RequireRole role="ACADEMIC_STAFF">
                <AdminLayout />
              </RequireRole>
            }
          >
            <Route index element={<Navigate to="/admin/periods" replace />} />
            <Route path="periods" element={<PeriodAndSectionsPage />} />
            <Route path="finalize" element={<FinalizeAndStatsPage />} />
          </Route>
          <Route path="*" element={<HomeRedirect />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
