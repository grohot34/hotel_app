import { Link, NavLink, Navigate, Route, Routes, useNavigate } from "react-router-dom";
import { AdminLayout } from "./pages/admin/AdminLayout";
import { AdminDashboardPage } from "./pages/admin/AdminDashboardPage";
import { AdminOrdersPage } from "./pages/admin/AdminOrdersPage";
import { AdminSupportPage } from "./pages/admin/AdminSupportPage";
import { AdminGuestsPage } from "./pages/admin/AdminGuestsPage";
import { AdminRoomsPage } from "./pages/admin/AdminRoomsPage";
import { useAuthStore } from "./store/authStore";
import { useCartStore } from "./store/cartStore";
import { LoginPage } from "./pages/LoginPage";
import { RegisterPage } from "./pages/RegisterPage";
import { ServicesPage } from "./pages/ServicesPage";
import { ServiceDetailPage } from "./pages/ServiceDetailPage";
import { FaqPage } from "./pages/FaqPage";
import { CartPage } from "./pages/CartPage";
import { RoomSettingsPage } from "./pages/RoomSettingsPage";
import { RoomInfoPage } from "./pages/RoomInfoPage";
import { OrdersPage } from "./pages/OrdersPage";
import { ProfilePage } from "./pages/ProfilePage";
import { OAuthCallbackPage } from "./pages/OAuthCallbackPage";
import { PaymentSuccessPage } from "./pages/PaymentSuccessPage";
import { AdminServicesPage } from "./pages/AdminServicesPage";
import { NotificationBell } from "./components/NotificationBell";
import { QuickHelpPage } from "./pages/QuickHelpPage";
import { NotificationsPage } from "./pages/NotificationsPage";

function AppShell() {
  const { accessToken, logout, roles } = useAuthStore();
  const { getItemCount } = useCartStore();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  const cartCount = getItemCount();

  return (
    <div className="app-shell">
      {accessToken && (
        <header className="app-header">
          <div className="logo" onClick={() => navigate("/services")} style={{ cursor: "pointer" }}>
            <span className="logo-badge" />
            SmartRoom
          </div>
          <div className="row-between">
            <nav className="nav-links">
              <NavLink
                to="/services"
                className={({ isActive }) => (isActive ? "nav-link nav-link-active" : "nav-link")}
              >
                Услуги
              </NavLink>
              <NavLink
                to="/cart"
                className={({ isActive }) => (isActive ? "nav-link nav-link-active" : "nav-link")}
              >
                Корзина {cartCount > 0 && `(${cartCount})`}
              </NavLink>
              <NavLink
                to="/orders"
                className={({ isActive }) => (isActive ? "nav-link nav-link-active" : "nav-link")}
              >
                Заказы
              </NavLink>
              <NavLink
                to="/room"
                className={({ isActive }) => (isActive ? "nav-link nav-link-active" : "nav-link")}
              >
                Номер
              </NavLink>
              <NavLink
                to="/help"
                className={({ isActive }) => (isActive ? "nav-link nav-link-active" : "nav-link")}
              >
                Помощь
              </NavLink>
              <NavLink
                to="/profile"
                className={({ isActive }) => (isActive ? "nav-link nav-link-active" : "nav-link")}
              >
                Профиль
              </NavLink>
              {roles.includes("ROLE_ADMIN") && (
                <NavLink
                  to="/admin"
                  className={({ isActive }) => (isActive ? "nav-link nav-link-active" : "nav-link")}
                >
                  Админка
                </NavLink>
              )}
            </nav>
            <div className="header-user-actions">
              <NotificationBell />
              <button className="btn btn-ghost header-logout-btn" type="button" onClick={handleLogout}>
                Выйти
              </button>
            </div>
          </div>
        </header>
      )}
      
      <main className="app-main">
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/oauth-callback" element={<OAuthCallbackPage />} />
          <Route path="/payment/success" element={<PaymentSuccessPage />} />
          <Route path="/faq" element={<FaqPage />} />
          <Route path="/services/:id" element={<ServiceDetailPage />} />
          <Route path="/services" element={<ServicesPage />} />
          <Route path="/cart" element={<CartPage />} />
          <Route path="/orders" element={<OrdersPage />} />
          <Route path="/notifications" element={<NotificationsPage />} />
          <Route path="/room" element={<RoomSettingsPage />} />
          <Route path="/help" element={<QuickHelpPage />} />
          <Route path="/room-info" element={<RoomInfoPage />} />
          <Route path="/profile" element={<ProfilePage />} />
          <Route path="/admin" element={<AdminLayout />}>
            <Route index element={<AdminDashboardPage />} />
            <Route path="services" element={<AdminServicesPage />} />
            <Route path="orders" element={<AdminOrdersPage />} />
            <Route path="support-requests" element={<AdminSupportPage />} />
            <Route path="guests" element={<AdminGuestsPage />} />
            <Route path="rooms" element={<AdminRoomsPage />} />
            <Route path="*" element={<Navigate to="/admin" replace />} />
          </Route>
          <Route path="*" element={<LoginPage />} />
        </Routes>
      </main>
      
      <footer className="app-footer">
        <div className="footer-content">
          <div className="footer-section">
            <h4>SmartRoom</h4>
            <p>Управление услугами отеля и настройками номера</p>
          </div>
            <div className="footer-section">
              <h4>Поддержка</h4>
              <p>Телефон: +375 (17) 123-45-67</p>
              <p>Email: support@hotel.com</p>
              <p style={{ marginTop: "0.5rem" }}>
                <Link to="/faq" className="link">
                  Частые вопросы
                </Link>
              </p>
            </div>
          <div className="footer-section">
            <h4>О приложении</h4>
            <p>Версия 1.0.0</p>
            <p>&copy; 2025 SmartRoom</p>
          </div>
        </div>
      </footer>
    </div>
  );
}

export default function App() {
  return <AppShell />;
}

