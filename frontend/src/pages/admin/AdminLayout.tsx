import { useEffect } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuthStore } from "../../store/authStore";

const links = [
  { to: "/admin", end: true, label: "Обзор" },
  { to: "/admin/orders", label: "Заказы" },
  { to: "/admin/support-requests", label: "Обращения" },
  { to: "/admin/guests", label: "Гости" },
  { to: "/admin/rooms", label: "Номера" },
  { to: "/admin/services", label: "Услуги" }
];

export function AdminLayout() {
  const accessToken = useAuthStore((s) => s.accessToken);
  const roles = useAuthStore((s) => s.roles);
  const navigate = useNavigate();
  const isAdmin = roles.includes("ROLE_ADMIN");

  useEffect(() => {
    if (!accessToken) {
      navigate("/login", { replace: true });
      return;
    }
    if (!isAdmin) {
      navigate("/services", { replace: true });
    }
  }, [accessToken, isAdmin, navigate]);

  if (!accessToken || !isAdmin) {
    return (
      <div className="stack">
        <div className="muted">Проверка доступа…</div>
      </div>
    );
  }

  return (
    <div className="admin-layout stack">
      <div className="admin-layout-head">
        <div>
          <div className="page-title">Панель администратора</div>
          <div className="page-subtitle">Управление заказами, обращениями гостей и каталогом</div>
        </div>
      </div>
      <nav className="admin-subnav" aria-label="Админ-разделы">
        {links.map(({ to, end, label }) => (
          <NavLink
            key={to}
            to={to}
            end={end}
            className={({ isActive }) => (isActive ? "admin-subnav-link admin-subnav-link-active" : "admin-subnav-link")}
          >
            {label}
          </NavLink>
        ))}
      </nav>
      <Outlet />
    </div>
  );
}
