import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";
import { useGuestProfile } from "../hooks/useGuestProfile";

type Room = {
  id: number;
  number: string;
  floor: number;
  type: string;
  status: string;
  basePrice: number | null;
  description: string | null;
};

export function RoomInfoPage() {
  const [room, setRoom] = useState<Room | null>(null);
  const [loading, setLoading] = useState(false);

  const { accessToken } = useAuthStore();
  const { guest, loading: guestLoading, error: guestError } = useGuestProfile();

  const roomId = guest?.roomId ?? null;

  useEffect(() => {
    const fetchRoom = async () => {
      if (!accessToken || roomId == null) {
        setRoom(null);
        return;
      }

      setLoading(true);
      try {
        const response = await apiClient.get<Room>(`/rooms/${roomId}`);
        setRoom(response.data);
      } catch (err: unknown) {
        console.error("Ошибка загрузки информации о номере:", err);
        setRoom(null);
      } finally {
        setLoading(false);
      }
    };
    if (accessToken) {
      void fetchRoom();
    }
  }, [roomId, accessToken]);

  const getStatusLabel = (status: string) => {
    const labels: Record<string, string> = {
      AVAILABLE: "Доступен",
      OCCUPIED: "Занят",
      CLEANING: "Уборка",
      MAINTENANCE: "На ремонте",
      OUT_OF_SERVICE: "Не в продаже",
      RESERVED: "Забронирован"
    };
    return labels[status] || status;
  };

  const getStatusClass = (status: string) => {
    if (status === "OCCUPIED") return "pill-warning";
    if (status === "AVAILABLE") return "pill-success";
    return "pill-muted";
  };

  return (
    <div className="stack">
      <div>
        <div className="page-title">Информация о номере</div>
        <div className="page-subtitle">
          Данные о номере, закреплённом за вами в{" "}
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
            Укажите номер комнаты в{" "}
            <Link to="/profile" className="link">
              профиле
            </Link>
            , чтобы увидеть информацию о номере.
          </p>
        </div>
      )}

      {!guestLoading && !guest && guestError && (
        <div className="card">
          <div className="error">{guestError}</div>
        </div>
      )}

      {roomId != null && loading && (
        <div className="card">
          <div className="muted">Загружаем информацию...</div>
        </div>
      )}

      {roomId != null && !loading && room && (
        <div className="card">
          <div className="row-between" style={{ marginBottom: "1rem" }}>
            <div>
              <div className="card-title">Номер {room.number}</div>
              <div className="card-subtitle">
                Этаж {room.floor} · {room.type}
              </div>
            </div>
            <span className={`pill ${getStatusClass(room.status)}`}>{getStatusLabel(room.status)}</span>
          </div>

          {room.description && (
            <div style={{ marginBottom: "1rem" }}>
              <div className="muted" style={{ marginBottom: "0.5rem" }}>
                Описание:
              </div>
              <div>{room.description}</div>
            </div>
          )}

          {room.basePrice != null && room.basePrice > 0 && (
            <div className="row-between">
              <span className="muted">Базовая цена за ночь:</span>
              <span className="badge">{room.basePrice.toFixed(2)} BYN</span>
            </div>
          )}
        </div>
      )}

      {roomId != null && !loading && !room && (
        <div className="card">
          <div className="muted">Не удалось загрузить данные номера.</div>
        </div>
      )}
    </div>
  );
}
