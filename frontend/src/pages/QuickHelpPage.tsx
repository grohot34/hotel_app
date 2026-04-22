import { FormEvent, useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";

type HelpCategory = {
  id: string;
  label: string;
  hint: string;
  emoji: string;
};

const CATEGORIES: HelpCategory[] = [
  { id: "TOWELS", label: "Полотенца и вода", hint: "Дополнительные полотенца, вода, принадлежности", emoji: "🛁" },
  { id: "HOUSEKEEPING", label: "Уборка", hint: "Убрать номер, сменить бельё", emoji: "✨" },
  { id: "MAINTENANCE", label: "Не работает", hint: "Техника, сантехника, свет", emoji: "🔧" },
  { id: "NOISE", label: "Тишина", hint: "Шум соседей, коридора", emoji: "🔕" },
  { id: "CHECKOUT", label: "Выезд", hint: "Поздний выезд, счёт, трансфер", emoji: "🧳" },
  { id: "OTHER", label: "Другое", hint: "Любой другой вопрос", emoji: "💬" }
];

type SupportRequestItem = {
  id: number;
  subject: string;
  message: string;
  status: string;
  roomNumber: string | null;
  createdAt: string;
};

const STATUS_LABELS: Record<string, string> = {
  OPEN: "Принято",
  IN_PROGRESS: "В работе",
  RESOLVED: "Решено",
  CANCELLED: "Отменено"
};

export function QuickHelpPage() {
  const accessToken = useAuthStore((s) => s.accessToken);
  const [selected, setSelected] = useState<string | null>(null);
  const [details, setDetails] = useState("");
  const [list, setList] = useState<SupportRequestItem[]>([]);
  const [loadingList, setLoadingList] = useState(false);
  const [sending, setSending] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const loadList = useCallback(async () => {
    if (!accessToken) return;
    setLoadingList(true);
    try {
      const res = await apiClient.get<SupportRequestItem[]>("/support-requests/me");
      setList(res.data);
    } catch {
      setList([]);
    } finally {
      setLoadingList(false);
    }
  }, [accessToken]);

  useEffect(() => {
    void loadList();
  }, [loadList]);

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    if (!selected || !accessToken) {
      setError("Выберите тему обращения");
      return;
    }
    setSending(true);
    setError(null);
    setMessage(null);
    try {
      await apiClient.post("/support-requests", {
        category: selected,
        details: details.trim() || null
      });
      setDetails("");
      setSelected(null);
      setMessage("Запрос отправлен. Ресепшен увидит его в системе и свяжется с вами при необходимости.");
      await loadList();
    } catch (err: unknown) {
      const msg =
        err && typeof err === "object" && "response" in err
          ? (err as { response?: { data?: { message?: string } } }).response?.data?.message
          : undefined;
      setError(msg ?? "Не удалось отправить запрос");
    } finally {
      setSending(false);
    }
  };

  if (!accessToken) {
    return (
      <div className="stack">
        <div className="muted">Войдите, чтобы отправить запрос в отель.</div>
        <Link className="link" to="/login">
          Вход
        </Link>
      </div>
    );
  }

  return (
    <div className="stack">
      <div>
        <div className="page-title">Помощь в номер</div>
        <div className="page-subtitle">
          Один тап по теме — и ресепшен получит заявку. Добавьте детали, если нужно: номер поломки, время уборки и т.д.
        </div>
      </div>

      {message && <div className="success-message help-banner">{message}</div>}
      {error && <div className="error help-banner">{error}</div>}

      <form className="card help-form-card" onSubmit={submit}>
        <div className="card-title" style={{ marginBottom: "0.75rem" }}>
          Что нужно?
        </div>
        <div className="help-category-grid">
          {CATEGORIES.map((c) => (
            <button
              key={c.id}
              type="button"
              className={`help-category-card ${selected === c.id ? "help-category-card-active" : ""}`}
              onClick={() => {
                setSelected(c.id);
                setError(null);
              }}
            >
              <span className="help-category-emoji" aria-hidden>
                {c.emoji}
              </span>
              <span className="help-category-label">{c.label}</span>
              <span className="help-category-hint">{c.hint}</span>
            </button>
          ))}
        </div>

        <div className="input-group input-compact" style={{ marginTop: "1rem" }}>
          <label className="input-label">Комментарий (необязательно)</label>
          <textarea
            className="input"
            rows={3}
            maxLength={1800}
            value={details}
            onChange={(e) => setDetails(e.target.value)}
            placeholder="Например: нужны большие полотенца к 18:00"
          />
        </div>

        <button className="btn" type="submit" disabled={sending || !selected} style={{ marginTop: "0.5rem" }}>
          {sending ? "Отправляем…" : "Отправить в отель"}
        </button>
      </form>

      <div className="card">
        <div className="card-title" style={{ marginBottom: "0.65rem" }}>
          Мои обращения
        </div>
        {loadingList ? (
          <div className="muted">Загружаем…</div>
        ) : list.length === 0 ? (
          <div className="muted">Пока ни одного запроса — выберите тему выше, если что-то понадобится.</div>
        ) : (
          <ul className="help-request-list">
            {list.map((r) => (
              <li key={r.id} className="help-request-item">
                <div className="row-between" style={{ alignItems: "flex-start", gap: "0.75rem" }}>
                  <div>
                    <div style={{ fontWeight: 600, fontSize: "0.95rem" }}>{r.subject}</div>
                    <div className="muted" style={{ fontSize: "0.82rem", marginTop: "0.35rem", lineHeight: 1.45 }}>
                      {r.message}
                    </div>
                    <div className="help-request-meta">
                      {r.roomNumber && <span>Комната {r.roomNumber}</span>}
                      <span>
                        {new Date(r.createdAt).toLocaleString("ru-RU", {
                          day: "2-digit",
                          month: "short",
                          hour: "2-digit",
                          minute: "2-digit"
                        })}
                      </span>
                    </div>
                  </div>
                  <span className={`help-status help-status-${r.status.toLowerCase()}`}>
                    {STATUS_LABELS[r.status] ?? r.status}
                  </span>
                </div>
              </li>
            ))}
          </ul>
        )}
      </div>

      <p className="muted" style={{ fontSize: "0.85rem" }}>
        Срочная ситуация? Позвоните на стойку регистрации — в приложении заявка дополняет, но не заменяет экстренную линию.
      </p>
    </div>
  );
}
