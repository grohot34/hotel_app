import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";

type Guest = {
  id: number;
  userId: number;
  phone: string | null;
  preferredLocale: string | null;
  notes: string | null;
  roomId: number | null;
  roomNumber: string | null;
};

type User = {
  id: number;
  email: string;
  fullName: string | null;
  createdAt: string;
};

function urlBase64ToUint8Array(base64String: string): Uint8Array {
  const padding = "=".repeat((4 - (base64String.length % 4)) % 4);
  const base64 = (base64String + padding).replace(/-/g, "+").replace(/_/g, "/");
  const raw = window.atob(base64);
  const outputArray = new Uint8Array(raw.length);
  for (let i = 0; i < raw.length; ++i) {
    outputArray[i] = raw.charCodeAt(i);
  }
  return outputArray;
}

export function ProfilePage() {
  const { email } = useAuthStore();
  const [user, setUser] = useState<User | null>(null);
  const [guest, setGuest] = useState<Guest | null>(null);
  const [loading, setLoading] = useState(false);

  const [fullName, setFullName] = useState("");
  const [roomNumber, setRoomNumber] = useState("");
  const [phone, setPhone] = useState("");
  const [notes, setNotes] = useState("");

  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  const [savingProfile, setSavingProfile] = useState(false);
  const [savingPassword, setSavingPassword] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [vapidPublicKey, setVapidPublicKey] = useState<string | null | undefined>(undefined);
  const [pushBusy, setPushBusy] = useState(false);

  const load = async () => {
    if (!email) return;
    setLoading(true);
    setError(null);
    try {
      const userResponse = await apiClient.get<User>(`/users/by-email/${encodeURIComponent(email)}`);
      setUser(userResponse.data);
      setFullName(userResponse.data.fullName ?? "");

      try {
        const guestResponse = await apiClient.get<Guest>(`/guests/by-user/${userResponse.data.id}`);
        setGuest(guestResponse.data);
        setPhone(guestResponse.data.phone ?? "");
        setNotes(guestResponse.data.notes ?? "");
        setRoomNumber(guestResponse.data.roomNumber ?? "");
      } catch {
        setGuest(null);
      }

      try {
        const vk = await apiClient.get<{ publicKey: string | null }>("/push/vapid-public-key");
        setVapidPublicKey(vk.data.publicKey);
      } catch {
        setVapidPublicKey(null);
      }
    } catch (err: unknown) {
      console.error("Ошибка загрузки профиля:", err);
      if (err && typeof err === "object" && "response" in err) {
        const r = err as { response?: { status?: number } };
        if (r.response?.status === 401) return;
      }
      setError("Не удалось загрузить профиль");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [email]);

  const saveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setSavingProfile(true);
    setMessage(null);
    setError(null);
    try {
      const nameRes = await apiClient.patch<User>("/users/me", { fullName: fullName.trim() });
      setUser(nameRes.data);

      if (guest) {
        const guestRes = await apiClient.patch<Guest>("/guests/me", {
          phone: phone.trim(),
          preferredLocale: (guest.preferredLocale ?? "").trim(),
          notes: notes.trim(),
          roomNumber: roomNumber.trim()
        });
        setGuest(guestRes.data);
        setRoomNumber(guestRes.data.roomNumber ?? "");
      }

      setMessage(guest ? "Профиль сохранён" : "Имя сохранено");
    } catch (err: unknown) {
      const msg =
        err && typeof err === "object" && "response" in err
          ? (err as { response?: { data?: { message?: string } } }).response?.data?.message
          : undefined;
      setError(msg ?? "Не удалось сохранить");
    } finally {
      setSavingProfile(false);
    }
  };

  const savePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage(null);
    setError(null);
    if (newPassword !== confirmPassword) {
      setError("Новые пароли не совпадают");
      return;
    }
    if (newPassword.length < 8) {
      setError("Новый пароль — не менее 8 символов");
      return;
    }
    setSavingPassword(true);
    try {
      await apiClient.post("/users/me/password", {
        currentPassword,
        newPassword
      });
      setCurrentPassword("");
      setNewPassword("");
      setConfirmPassword("");
      setMessage("Пароль изменён");
    } catch (err: unknown) {
      const msg =
        err && typeof err === "object" && "response" in err
          ? (err as { response?: { data?: { message?: string } } }).response?.data?.message
          : undefined;
      setError(msg ?? "Не удалось сменить пароль");
    } finally {
      setSavingPassword(false);
    }
  };

  const enableBrowserPush = async () => {
    if (!vapidPublicKey) return;
    if (!("serviceWorker" in navigator) || !("PushManager" in window)) {
      setError("Браузер не поддерживает push-уведомления");
      return;
    }
    setPushBusy(true);
    setMessage(null);
    setError(null);
    try {
      const reg = await navigator.serviceWorker.register("/push-sw.js");
      const sub = await reg.pushManager.subscribe({
        userVisibleOnly: true,
        applicationServerKey: urlBase64ToUint8Array(vapidPublicKey)
      });
      const j = sub.toJSON();
      if (!j.endpoint || !j.keys?.p256dh || !j.keys?.auth) {
        throw new Error("incomplete subscription");
      }
      await apiClient.post("/push/subscriptions", {
        endpoint: j.endpoint,
        keys: { p256dh: j.keys.p256dh, auth: j.keys.auth }
      });
      setMessage("Браузерные уведомления о заказах включены");
    } catch (err) {
      console.error(err);
      setError("Не удалось включить push (разрешите уведомления или проверьте HTTPS/localhost)");
    } finally {
      setPushBusy(false);
    }
  };

  const disableBrowserPush = async () => {
    if (!("serviceWorker" in navigator)) return;
    setPushBusy(true);
    setMessage(null);
    setError(null);
    try {
      const reg = await navigator.serviceWorker.ready;
      const sub = await reg.pushManager.getSubscription();
      if (sub) {
        const endpoint = sub.endpoint;
        await apiClient.request({ method: "DELETE", url: "/push/subscriptions", data: { endpoint } });
        await sub.unsubscribe();
      }
      setMessage("Браузерные уведомления отключены");
    } catch (err) {
      console.error(err);
      setError("Не удалось отключить push");
    } finally {
      setPushBusy(false);
    }
  };

  if (loading) {
    return (
      <div className="stack">
        <div className="page-title">Профиль</div>
        <div className="muted">Загружаем данные...</div>
      </div>
    );
  }

  return (
    <div className="stack">
      <div>
        <div className="page-title">Мой профиль</div>
        <div className="page-subtitle" style={{ marginBottom: "0.5rem" }}>
          Контакты, номер комнаты и пароль на одном экране
        </div>
      </div>

      {message && <div className="success-message" style={{ padding: "0.5rem 0.75rem" }}>{message}</div>}
      {error && <div className="error" style={{ padding: "0.5rem 0.75rem" }}>{error}</div>}

      {user && (
        <div className="card profile-card">
          <div className="profile-layout">
            <form onSubmit={saveProfile}>
              <div className="profile-section-title">Личные данные</div>
              <div className="input-group input-compact">
                <label className="input-label">Имя и фамилия</label>
                <input
                  className="input"
                  type="text"
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  placeholder="Как к вам обращаться"
                  maxLength={255}
                />
              </div>
              <div className="row-between" style={{ marginBottom: "0.65rem", fontSize: "0.88rem" }}>
                <span className="muted">Email</span>
                <span>{user.email}</span>
              </div>
              <div className="row-between" style={{ marginBottom: "1rem", fontSize: "0.88rem" }}>
                <span className="muted">Регистрация</span>
                <span>{new Date(user.createdAt).toLocaleDateString("be-BY")}</span>
              </div>

              {guest && (
                <>
                  <div className="profile-section-title">Номер и контакты гостя</div>
                  <div className="input-group input-compact">
                    <label className="input-label">Номер комнаты</label>
                    <input
                      className="input"
                      type="text"
                      value={roomNumber}
                      onChange={(e) => setRoomNumber(e.target.value)}
                      placeholder="Как на табличке, например 101"
                      maxLength={32}
                    />
                    <small className="input-hint">
                      Нужен для заказа услуг. Очистите поле только если хотите сбросить привязку.
                    </small>
                  </div>
                  <div className="input-group input-compact">
                    <label className="input-label">Телефон</label>
                    <input
                      className="input"
                      type="tel"
                      value={phone}
                      onChange={(e) => setPhone(e.target.value)}
                      placeholder="+375 …"
                      maxLength={32}
                    />
                  </div>
                  <div className="input-group input-compact">
                    <label className="input-label">Заметки</label>
                    <textarea
                      className="input"
                      style={{ minHeight: "3.25rem", maxHeight: "6rem", resize: "vertical" }}
                      value={notes}
                      onChange={(e) => setNotes(e.target.value)}
                      maxLength={1024}
                      rows={2}
                    />
                  </div>
                </>
              )}

              <button className="btn" type="submit" disabled={savingProfile}>
                {savingProfile ? "Сохраняем…" : "Сохранить данные"}
              </button>
              {!guest && (
                <p className="muted" style={{ marginTop: "0.75rem", fontSize: "0.85rem" }}>
                  Профиль гостя недоступен для этой учётной записи.
                </p>
              )}
            </form>

            <form onSubmit={savePassword}>
              <div className="profile-section-title">Смена пароля</div>
              <p className="muted" style={{ fontSize: "0.8rem", margin: "0 0 0.75rem", lineHeight: 1.45 }}>
                Для входа по email. Если пользуетесь только Google — смена недоступна, пока не задан пароль.
              </p>
              <div className="input-group input-compact">
                <label className="input-label">Текущий пароль</label>
                <input
                  className="input"
                  type="password"
                  autoComplete="current-password"
                  value={currentPassword}
                  onChange={(e) => setCurrentPassword(e.target.value)}
                />
              </div>
              <div className="input-group input-compact">
                <label className="input-label">Новый (от 8 символов)</label>
                <input
                  className="input"
                  type="password"
                  autoComplete="new-password"
                  value={newPassword}
                  onChange={(e) => setNewPassword(e.target.value)}
                />
              </div>
              <div className="input-group input-compact">
                <label className="input-label">Повтор нового</label>
                <input
                  className="input"
                  type="password"
                  autoComplete="new-password"
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                />
              </div>
              <button className="btn btn-secondary" type="submit" disabled={savingPassword}>
                {savingPassword ? "Меняем…" : "Сменить пароль"}
              </button>
            </form>
          </div>

          {vapidPublicKey !== undefined && (
            <div style={{ marginTop: "1.25rem", paddingTop: "1rem", borderTop: "1px solid var(--border, #e5e7eb)" }}>
              <div className="profile-section-title">Уведомления о заказах</div>
              <p className="muted" style={{ fontSize: "0.85rem", margin: "0 0 0.75rem", lineHeight: 1.45 }}>
                После оплаты и когда администратор отметит заказ выполненным, мы дублируем событие на email (если настроен
                SMTP на сервере) и в браузер — если вы включите push ниже.
              </p>
              {vapidPublicKey === null ? (
                <p className="muted" style={{ fontSize: "0.85rem", margin: 0 }}>
                  Web Push на сервере не настроен (нужны переменные APP_VAPID_PUBLIC_KEY / APP_VAPID_PRIVATE_KEY).
                </p>
              ) : (
                <div className="row-between" style={{ flexWrap: "wrap", gap: "0.5rem" }}>
                  <button
                    type="button"
                    className="btn btn-secondary"
                    disabled={pushBusy}
                    onClick={() => void enableBrowserPush()}
                  >
                    {pushBusy ? "…" : "Включить push в этом браузере"}
                  </button>
                  <button
                    type="button"
                    className="btn btn-secondary"
                    disabled={pushBusy}
                    onClick={() => void disableBrowserPush()}
                  >
                    Отключить push
                  </button>
                </div>
              )}
            </div>
          )}
        </div>
      )}

      {!user && (
        <div className="card">
          <div className="muted">Не удалось загрузить данные профиля</div>
        </div>
      )}
    </div>
  );
}
