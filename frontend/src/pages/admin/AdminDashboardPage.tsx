import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiClient } from "../../api/client";

type Summary = {
  roomsTotal: number;
  guestsTotal: number;
  servicesActive: number;
  servicesTotal: number;
  openSupportRequests: number;
  ordersInProgress: number;
  ordersTotal: number;
};

export function AdminDashboardPage() {
  const [data, setData] = useState<Summary | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const res = await apiClient.get<Summary>("/admin/summary");
        if (!cancelled) setData(res.data);
      } catch {
        if (!cancelled) setError("Не удалось загрузить сводку");
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  if (error) {
    return <div className="error">{error}</div>;
  }

  if (!data) {
    return (
      <div className="card">
        <div className="muted">Загружаем показатели…</div>
      </div>
    );
  }

  const cards: { label: string; value: string | number; to: string }[] = [
    { label: "Номера в фонде", value: data.roomsTotal, to: "/admin/rooms" },
    { label: "Профилей гостей", value: data.guestsTotal, to: "/admin/guests" },
    {
      label: "Услуг активных / всего",
      value: `${data.servicesActive} / ${data.servicesTotal}`,
      to: "/admin/services"
    },
    { label: "Открытых обращений", value: data.openSupportRequests, to: "/admin/support-requests" },
    { label: "Заказов в работе", value: data.ordersInProgress, to: "/admin/orders" },
    { label: "Заказов всего", value: data.ordersTotal, to: "/admin/orders" }
  ];

  return (
    <div className="stack">
      <div className="admin-stat-grid">
        {cards.map((c) => (
          <Link key={c.label} to={c.to} className="card admin-stat-card">
            <div className="admin-stat-value">{c.value}</div>
            <div className="admin-stat-label">{c.label}</div>
          </Link>
        ))}
      </div>
    </div>
  );
}
