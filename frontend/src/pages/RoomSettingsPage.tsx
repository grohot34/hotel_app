import { FormEvent, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";
import { useGuestProfile } from "../hooks/useGuestProfile";

type RoomSettings = {
  roomId: number;
  temperatureC: number | null;
  lightingLevel: number | null;
  doNotDisturb: boolean;
  curtainsOpen: boolean | null;
  fanSpeed: number | null;
};

export function RoomSettingsPage() {
  const [settings, setSettings] = useState<RoomSettings | null>(null);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  const { accessToken } = useAuthStore();
  const { guest, loading: guestLoading, error: guestError } = useGuestProfile();

  const roomId = guest?.roomId ?? null;

  const loadSettings = async (id: number) => {
    if (!accessToken) {
      return;
    }

    setLoading(true);
    try {
      const response = await apiClient.get<RoomSettings>(`/rooms/${id}/settings`);
      setSettings(response.data);
    } catch (err: unknown) {
      console.error("Ошибка загрузки настроек:", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!accessToken || roomId == null) {
      setSettings(null);
      return;
    }
    void loadSettings(roomId);
  }, [roomId, accessToken]);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!settings || roomId == null) return;
    setSaving(true);
    try {
      const response = await apiClient.patch<RoomSettings>(`/rooms/${roomId}/settings`, settings);
      setSettings(response.data);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="stack">
      <div>
        <div className="page-title">Настройки номера</div>
        <div className="page-subtitle">
          Комфорт в вашем номере: температура, освещение и режим «Не беспокоить». Номер комнаты задаётся в{" "}
          <Link to="/profile" className="link">
            профиле
          </Link>
          .
        </div>
      </div>

      {guestLoading && (
        <div className="card">
          <div className="muted">Загружаем профиль…</div>
        </div>
      )}

      {!guestLoading && guest && !roomId && (
        <div className="card" style={{ borderColor: "rgba(250, 204, 21, 0.35)" }}>
          <p className="muted" style={{ margin: 0, lineHeight: 1.5 }}>
            Чтобы управлять настройками номера, укажите номер комнаты в{" "}
            <Link to="/profile" className="link">
              профиле гостя
            </Link>
            .
          </p>
        </div>
      )}

      {!guestLoading && !guest && guestError && (
        <div className="card">
          <div className="error">{guestError}</div>
        </div>
      )}

      {roomId != null && (
        <div className="card">
          <div className="row-between" style={{ marginBottom: "1rem" }}>
            <div>
              <div className="muted" style={{ fontSize: "0.85rem" }}>Ваш номер</div>
              <div style={{ fontWeight: 600, fontSize: "1.1rem" }}>
                {guest?.roomNumber ?? `№${roomId}`}
              </div>
            </div>
          </div>

          <form onSubmit={handleSubmit}>
            {loading || !settings ? (
              <div className="muted">Загружаем настройки...</div>
            ) : (
              <>
                <div className="row">
                  <div className="input-group">
                    <label className="input-label">Температура, °C</label>
                    <input
                      className="input"
                      type="number"
                      step="0.5"
                      value={settings.temperatureC ?? ""}
                      onChange={(e) =>
                        setSettings({
                          ...settings,
                          temperatureC: e.target.value === "" ? null : parseFloat(e.target.value)
                        })
                      }
                    />
                  </div>
                  <div className="input-group">
                    <label className="input-label">Освещение, %</label>
                    <input
                      className="input"
                      type="number"
                      min={0}
                      max={100}
                      value={settings.lightingLevel ?? ""}
                      onChange={(e) =>
                        setSettings({
                          ...settings,
                          lightingLevel: e.target.value === "" ? null : parseInt(e.target.value, 10)
                        })
                      }
                    />
                  </div>
                </div>

                <div className="row">
                  <div className="input-group">
                    <label className="input-label">Режим «Не беспокоить»</label>
                    <select
                      className="select"
                      value={settings.doNotDisturb ? "true" : "false"}
                      onChange={(e) =>
                        setSettings({ ...settings, doNotDisturb: e.target.value === "true" })
                      }
                    >
                      <option value="false">Выключен</option>
                      <option value="true">Включен</option>
                    </select>
                  </div>
                  <div className="input-group">
                    <label className="input-label">Шторы</label>
                    <select
                      className="select"
                      value={
                        settings.curtainsOpen === null
                          ? "auto"
                          : settings.curtainsOpen
                            ? "open"
                            : "closed"
                      }
                      onChange={(e) =>
                        setSettings({
                          ...settings,
                          curtainsOpen:
                            e.target.value === "auto"
                              ? null
                              : e.target.value === "open"
                        })
                      }
                    >
                      <option value="auto">Авто</option>
                      <option value="open">Открыты</option>
                      <option value="closed">Закрыты</option>
                    </select>
                  </div>
                </div>

                <div className="input-group" style={{ maxWidth: 200 }}>
                  <label className="input-label">Скорость вентилятора</label>
                  <select
                    className="select"
                    value={settings.fanSpeed ?? ""}
                    onChange={(e) =>
                      setSettings({
                        ...settings,
                        fanSpeed: e.target.value === "" ? null : parseInt(e.target.value, 10)
                      })
                    }
                  >
                    <option value="">Авто</option>
                    <option value="0">0 – Выкл.</option>
                    <option value="1">1 – Тихо</option>
                    <option value="2">2 – Средне</option>
                    <option value="3">3 – Максимум</option>
                  </select>
                </div>

                <button className="btn" type="submit" disabled={saving}>
                  {saving ? "Сохраняем..." : "Сохранить настройки"}
                </button>
              </>
            )}
          </form>
        </div>
      )}
    </div>
  );
}
