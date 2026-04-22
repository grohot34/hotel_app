import { useCallback, useEffect, useRef, useState } from "react";
import { Link, useLocation } from "react-router-dom";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";
import type { GuestNotification } from "../types/guestNotification";
import { getLastReadNotificationId, setLastReadNotificationId } from "../utils/notificationReadState";

const POLL_MS = 5000;
const MAX_SHOWN = 15;

export function NotificationBell() {
  const accessToken = useAuthStore((s) => s.accessToken);
  const email = useAuthStore((s) => s.email);
  const location = useLocation();
  const [items, setItems] = useState<GuestNotification[]>([]);
  const [selectedIds, setSelectedIds] = useState<Set<number>>(() => new Set());
  const [open, setOpen] = useState(false);
  const afterIdRef = useRef(0);
  const [lastReadMaxId, setLastReadMaxId] = useState(0);
  const rootRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    setLastReadMaxId(getLastReadNotificationId(email));
  }, [email, location.pathname]);

  const mergeNew = useCallback((incoming: GuestNotification[]) => {
    if (incoming.length === 0) return;
    setItems((prev) => {
      const byId = new Map<number, GuestNotification>();
      for (const n of prev) byId.set(n.id, n);
      for (const n of incoming) byId.set(n.id, n);
      const merged = Array.from(byId.values()).sort((a, b) => b.id - a.id);
      return merged.slice(0, MAX_SHOWN);
    });
    const maxIncoming = Math.max(...incoming.map((n) => n.id));
    if (maxIncoming > afterIdRef.current) {
      afterIdRef.current = maxIncoming;
    }
  }, []);

  useEffect(() => {
    if (!accessToken) {
      setItems([]);
      setSelectedIds(new Set());
      afterIdRef.current = 0;
      setLastReadMaxId(getLastReadNotificationId(email));
      return;
    }

    let cancelled = false;

    const tick = async () => {
      try {
        const res = await apiClient.get<{ items: GuestNotification[] }>("/notifications", {
          params: { afterId: afterIdRef.current }
        });
        if (cancelled) return;
        mergeNew(res.data.items ?? []);
      } catch {
        /* сеть / 401 обработает axios interceptor */
      }
    };

    void tick();
    const id = window.setInterval(tick, POLL_MS);
    return () => {
      cancelled = true;
      window.clearInterval(id);
    };
  }, [accessToken, email, mergeNew]);

  useEffect(() => {
    if (!open) return;
    const onDoc = (e: MouseEvent) => {
      if (rootRef.current && !rootRef.current.contains(e.target as Node)) {
        setOpen(false);
      }
    };
    document.addEventListener("click", onDoc);
    return () => document.removeEventListener("click", onDoc);
  }, [open]);

  const maxId = items.length ? Math.max(...items.map((n) => n.id)) : 0;
  const unread = items.filter((n) => n.id > lastReadMaxId).length;

  const markAllRead = (e: React.MouseEvent) => {
    e.stopPropagation();
    if (maxId <= 0) return;
    setLastReadNotificationId(email, maxId);
    setLastReadMaxId(getLastReadNotificationId(email));
  };

  const toggleSelectId = (id: number) => {
    setSelectedIds((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const clearSelected = async (e: React.MouseEvent) => {
    e.stopPropagation();
    const ids = Array.from(selectedIds);
    if (ids.length === 0) return;
    try {
      await apiClient.post("/notifications/clear", { ids });
      setItems((prev) => prev.filter((n) => !ids.includes(n.id)));
      setSelectedIds(new Set());
    } catch {
      /* сеть / 401 — interceptor */
    }
  };

  const clearAllNotifications = async (e: React.MouseEvent) => {
    e.stopPropagation();
    if (items.length === 0) return;
    try {
      await apiClient.post("/notifications/clear", { clearAll: true });
      setItems([]);
      setSelectedIds(new Set());
      afterIdRef.current = 0;
    } catch {
      /* сеть / 401 */
    }
  };

  const toggle = () => setOpen((o) => !o);

  if (!accessToken) return null;

  return (
    <div className="notification-bell-wrap" ref={rootRef}>
      <button type="button" className="notification-bell-btn" onClick={toggle} aria-expanded={open} aria-label="Уведомления">
        <span className="notification-bell-icon" aria-hidden>
          🔔
        </span>
        {unread > 0 && <span className="notification-bell-badge">{unread > 9 ? "9+" : unread}</span>}
      </button>
      {open && (
        <div className="notification-dropdown card" onClick={(e) => e.stopPropagation()}>
          <div className="notification-dropdown-title">Уведомления</div>
          <div className="notification-dropdown-actions">
            <button type="button" className="btn btn-secondary btn-compact" disabled={maxId === 0} onClick={markAllRead}>
              Прочитать все
            </button>
            <Link to="/notifications" className="link notification-dropdown-more" onClick={() => setOpen(false)}>
              Все уведомления
            </Link>
          </div>
          {items.length > 0 && (
            <div className="notification-dropdown-actions notification-dropdown-actions-secondary">
              <button
                type="button"
                className="btn btn-ghost btn-compact"
                disabled={selectedIds.size === 0}
                onClick={clearSelected}
              >
                Очистить выбранные
              </button>
              <button type="button" className="btn btn-ghost btn-compact" onClick={clearAllNotifications}>
                Очистить все
              </button>
            </div>
          )}
          {items.length === 0 ? (
            <div className="muted notification-dropdown-empty">Пока нет событий</div>
          ) : (
            <ul className="notification-list">
              {items.map((n) => {
                const isUnread = n.id > lastReadMaxId;
                return (
                  <li key={n.id} className={`notification-item ${isUnread ? "notification-item-unread" : ""}`}>
                    <div className="notification-item-row">
                      <label className="notification-item-check" onClick={(e) => e.stopPropagation()}>
                        <input
                          type="checkbox"
                          checked={selectedIds.has(n.id)}
                          onChange={() => toggleSelectId(n.id)}
                        />
                      </label>
                      <div className="notification-item-body">
                        <div className="notification-item-text">{n.message}</div>
                        <div className="notification-item-meta">
                          {n.orderId != null ? (
                            <Link to="/orders" className="link" onClick={() => setOpen(false)}>
                              Заказы
                            </Link>
                          ) : (
                            <span />
                          )}
                          <span className="muted">
                            {new Date(n.createdAt).toLocaleString("ru-RU", {
                              day: "2-digit",
                              month: "2-digit",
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
      )}
    </div>
  );
}
