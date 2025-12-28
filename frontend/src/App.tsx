import { Navigate, Outlet, Route, Routes } from "react-router-dom";
import { AuthProvider } from './context/AuthContext';
import { ActivityProvider } from './context/ActivityContext';

// Публичные страницы
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import UnauthorizedPage from "./pages/UnauthorizedPage";

import Header from "./components/navigation/Header";
import { appRoutes } from "./utils/routes/config";
import ProtectedRoute from "./utils/ProtectedRoute";

// Защищённый макет (только UI)
const ProtectedLayout = () => (
  <>
    <div className="mt-4">
      <Outlet />
    </div>
  </>
);

// Публичный макет
const PublicLayout = ({ children }: { children: React.ReactNode }) => (
  <div className="d-flex justify-content-center align-items-center" style={{ minHeight: "100vh" }}>
    {children}
  </div>
);

const App = () => {
  return (
    <AuthProvider>
      <ActivityProvider>
        <Header />
        <Routes>
          {/* Публичные маршруты */}
          <Route
            path="/login"
            element={
              <PublicLayout>
                <LoginPage />
              </PublicLayout>
            }
          />
          <Route
            path="/register"
            element={
              <PublicLayout>
                <RegisterPage />
              </PublicLayout>
            }
          />
          <Route path="/unauthorized" element={<UnauthorizedPage />} />

          {/* Защищённые маршруты */}
          <Route
            element={
              <ProtectedRoute>
                <ProtectedLayout />
              </ProtectedRoute>
            }
          >
            {appRoutes
              .filter((route) => !route.public)
              .map((route) => {
                if (!route.component) {
                  console.warn(`No component for route: ${route.path}`);
                  return null;
                }
                return (
                  <Route
                    key={route.path}
                    path={route.path}
                    element={<route.component />}
                  />
                );
              })}
          </Route>

          {/* Редиректы */}
          <Route path="/" element={<Navigate to="/main" replace />} />
          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </ActivityProvider>
    </AuthProvider>
  );
};

export default App;