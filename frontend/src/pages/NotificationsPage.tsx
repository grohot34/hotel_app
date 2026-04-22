import { useCallback, useEffect, useState } from "react";
import { Link, useLocation } from "react-router-dom";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";
import type { GuestNotification } from "../types/guestNotification";
import { getLastReadNotificationId, setLastReadNotificationId } from "../utils/notificationReadState";

const POLL_MS = 10000;
const LIMIT = 100;

export function NotificationsPage() {
  const { accessToken, email } = useAuthStore();
  const location = useLocation();
  const [items, setItems] = useState<GuestNotification[]>([]);
  const [selectedIds, setSelectedIds] = useState<Set<number>>(() => new Set());
  const [lastReadId, setLastReadId] = useState(() => getLastReadNotificationId(email));
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    if (!accessToken) return;
    try {
      const res = await apiClient.get<{ items: GuestNotification[] }>("/notifications/recent", {
        params: { limit: LIMIT }
      });
      setItems(res.data.items ?? []);
    } catch {
      setItems([]);
    } finally {
      setLoading(false);
    }
  }, [accessToken]);

  useEffect(() => {
    setLastReadId(getLastReadNotificationId(email));
  }, [email, location.pathname]);

  useEffect(() => {
    if (!accessToken) return;
    void load();
    const id = window.setInterval(load, POLL_MS);
    return () => window.clearInterval(id);
  }, [accessToken, load]);

  useEffect(() => {
    const existing = new Set(items.map((n) => n.id));
    setSelectedIds((prev) => {
      let changed = false;
      const next = new Set<number>();
      for (const id of prev) {
        if (existing.has(id)) next.add(id);
        else changed = true;
      }
      return changed ? next : prev;
    });
  }, [items]);

  const maxId = items.length ? Math.max(...items.map((n) => n.id)) : 0;

  const markAllRead = () => {
    if (maxId <= 0) return;
    setLastReadNotificationId(email, maxId);
    setLastReadId(getLastReadNotificationId(email));
  };

  const toggleSelectId = (id: number) => {
    setSelectedIds((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const clearSelected = async () => {
    const ids = Array.from(selectedIds);
    if (ids.length === 0) return;
    try {
      await apiClient.post("/notifications/clear", { ids });
      setItems((prev) => prev.filter((n) => !ids.includes(n.id)));
      setSelectedIds(new Set());
    } catch {
      void load();
    }
  };

  const clearAllNotifications = async () => {
    if (items.length === 0) return;
    try {
      await apiClient.post("/notifications/clear", { clearAll: true });
      setItems([]);
      setSelectedIds(new Set());
    } catch {
      void load();
    }
  };

  if (!accessToken) {
    return (
      <div className="stack">
        <div className="page-title">Уведомления</div>
        <p className="muted">Войдите, чтобы видеть уведомления.</p>
      </div>
    );
  }

  return (
    <div className="stack">
      <div className="row-between" style={{ flexWrap: "wrap", gap: "0.75rem", alignItems: "flex-start" }}>
        <div>
          <div className="page-title">Уведомления</div>
          <div className="page-subtitle">До {LIMIT} последних событий</div>
        </div>
        <div className="notification-page-actions">
          <button type="button" className="btn btn-secondary" disabled={maxId === 0} onClick={markAllRead}>
            Отметить все как прочитанные
          </button>
          <button type="button" className="btn btn-ghost" disabled={selectedIds.size === 0 || loading} onClick={clearSelected}>
            Очистить выбранные
          </button>
          <button type="button" className="btn btn-ghost" disabled={items.length === 0 || loading} onClick={clearAllNotifications}>
            Очистить все
          </button>
        </div>
      </div>

      <div className="card">
        {loading ? (
          <div className="muted">Загрузка…</div>
        ) : items.length === 0 ? (
          <div className="muted">Пока нет уведомлений</div>
        ) : (
          <ul className="notification-list notification-list-page">
            {items.map((n) => {
              const unread = n.id > lastReadId;
              return (
                <li key={n.id} className={`notification-item ${unread ? "notification-item-unread" : ""}`}>
                  <div className="notification-item-row">
                    <label className="notification-item-check">
                      <input type="checkbox" checked={selectedIds.has(n.id)} onChange={() => toggleSelectId(n.id)} />
                    </label>
                    <div className="notification-item-body">
                      <div className="notification-item-text">{n.message}</div>
                      <div className="notification-item-meta">
                        {n.orderId != null ? (
                          <Link to="/orders" className="link">
                            К заказам
                          </Link>
                        ) : (
                          <span />
                        )}
                        <span className="muted">
                          {new Date(n.createdAt).toLocaleString("ru-RU", {
                            day: "2-digit",
                            month: "2-digit",
                            year: "numeric",
                            hour: "2-digit",
                            minute: "2-digit"
                          })}
                        </span>
                      </div>
                    </div>
                  </div>
                </li>
              );
            })}
          </ul>
        )}
      </div>
    </div>
  );
}
