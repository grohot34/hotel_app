import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { apiClient } from "../api/client";
import { useCartStore } from "../store/cartStore";
import { useGuestProfile } from "../hooks/useGuestProfile";
import { useAuthStore } from "../store/authStore";

export function CartPage() {
  const { items, clearCart, getTotal, removeItem, updateQuantity } = useCartStore();
  const { accessToken } = useAuthStore();
  const { guest, loading: guestLoading, error: guestError } = useGuestProfile();
  const [scheduledFor, setScheduledFor] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);
  const navigate = useNavigate();

  const hasRoom = Boolean(guest?.roomId);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (items.length === 0) {
      setError("Корзина пуста");
      return;
    }

    setLoading(true);
    setError(null);
    setSuccess(false);

    if (!accessToken) {
      setError("Войдите в аккаунт, чтобы оформить заказ");
      setLoading(false);
      return;
    }
    if (!guest?.id) {
      setError(guestError ?? "Не удалось определить профиль гостя. Обновите страницу или войдите снова.");
      setLoading(false);
      return;
    }
    if (!hasRoom) {
      setError("Укажите номер комнаты в профиле — заказ будет доставлен в этот номер.");
      setLoading(false);
      return;
    }

    try {
      const orderData = {
        guestId: guest.id,
        scheduledFor: scheduledFor || undefined,
        items: items.map((item) => ({
          serviceId: item.serviceId,
          quantity: item.quantity
        }))
      };

      await apiClient.post("/orders", orderData);
      setSuccess(true);
      clearCart();
      setTimeout(() => navigate("/orders"), 2000);
    } catch (err: unknown) {
      console.error(err);
      const msg =
        err && typeof err === "object" && "response" in err
          ? (err as { response?: { data?: { message?: string } } }).response?.data?.message
          : undefined;
      setError(msg ?? "Ошибка при создании заказа");
    } finally {
      setLoading(false);
    }
  };

  if (items.length === 0) {
    return (
      <div className="stack">
        <div>
          <div className="page-title">Корзина</div>
          <div className="page-subtitle">Ваша корзина пуста</div>
        </div>
        <div className="card">
          <p className="muted">Добавьте услуги из каталога, чтобы создать заказ.</p>
          <button className="btn" type="button" onClick={() => navigate("/services")}>
            Перейти к услугам
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="stack">
      <div>
        <div className="page-title">Оформление заказа</div>
        <div className="page-subtitle">Комната берётся из профиля</div>
      </div>

      <div className="card">
        <div className="card-title" style={{ marginBottom: "1rem" }}>Товары в корзине</div>
        <ul className="list">
          {items.map((item) => (
            <li key={item.serviceId} className="list-item">
              <div className="row-between">
                <div style={{ flex: 1 }}>
                  <div style={{ fontWeight: 500 }}>{item.serviceName}</div>
                  <div className="muted" style={{ fontSize: "0.85rem" }}>
                    {item.price.toFixed(2)} BYN × {item.quantity}
                  </div>
                </div>
                <div className="row" style={{ gap: "0.5rem", alignItems: "center" }}>
                  <button
                    type="button"
                    className="btn btn-secondary"
                    style={{ padding: "0.25rem 0.5rem", fontSize: "0.8rem" }}
                    onClick={() => updateQuantity(item.serviceId, item.quantity - 1)}
                  >
                    −
                  </button>
                  <span style={{ minWidth: "2rem", textAlign: "center" }}>{item.quantity}</span>
                  <button
                    type="button"
                    className="btn btn-secondary"
                    style={{ padding: "0.25rem 0.5rem", fontSize: "0.8rem" }}
                    onClick={() => updateQuantity(item.serviceId, item.quantity + 1)}
                  >
                    +
                  </button>
                  <button
                    type="button"
                    className="btn btn-secondary"
                    style={{ padding: "0.25rem 0.5rem", fontSize: "0.8rem", marginLeft: "0.5rem" }}
                    onClick={() => removeItem(item.serviceId)}
                  >
                    ✕
                  </button>
                </div>
              </div>
            </li>
          ))}
        </ul>
        <div
          className="row-between"
          style={{
            marginTop: "1rem",
            paddingTop: "1rem",
            borderTop: "1px solid rgba(148, 163, 184, 0.2)"
          }}
        >
          <div style={{ fontWeight: 600, fontSize: "1.1rem" }}>Итого:</div>
          <div style={{ fontWeight: 600, fontSize: "1.1rem" }}>{getTotal().toFixed(2)} BYN</div>
        </div>
      </div>

      {success ? (
        <div className="card">
          <div className="success-message">
            <div className="success-icon">✓</div>
            <h3>Заказ успешно создан!</h3>
            <p>Перенаправляем на страницу заказов...</p>
          </div>
        </div>
      ) : (
        <form className="card" onSubmit={handleSubmit}>
          <div className="card-title" style={{ marginBottom: "1rem" }}>Информация о заказе</div>

          <div className="input-group">
            <label className="input-label">Профиль и комната</label>
            <div className="muted" style={{ fontSize: "0.9rem" }}>
              {guestLoading && "Загружаем…"}
              {!guestLoading && guest && hasRoom && (
                <span>
                  Заказ для гостя №{guest.id}, доставка в комнату <strong>{guest.roomNumber}</strong>
                </span>
              )}
              {!guestLoading && guest && !hasRoom && (
                <span>
                  <span className="pill-warning" style={{ marginRight: "0.35rem" }}>Нет номера</span>
                  Укажите номер в{" "}
                  <Link to="/profile" className="link">
                    профиле
                  </Link>
                  .
                </span>
              )}
              {!guestLoading && !guest && (guestError ?? "Войдите в аккаунт как гость.")}
            </div>
          </div>

          <div className="input-group">
            <label className="input-label">Запланировано на (необязательно)</label>
            <input
              className="input"
              type="datetime-local"
              value={scheduledFor}
              onChange={(e) => setScheduledFor(e.target.value)}
            />
            <small className="input-hint">Оставьте пустым для немедленного выполнения</small>
          </div>

          {error && <div className="error">{error}</div>}

          <div className="row" style={{ gap: "0.75rem", marginTop: "1rem" }}>
            <button
              className="btn btn-full"
              type="submit"
              disabled={loading || guestLoading || !guest?.id || !hasRoom}
            >
              {loading ? "Создаём заказ..." : "Создать заказ"}
            </button>
            <button type="button" className="btn btn-secondary" onClick={() => navigate("/services")}>
              Вернуться к услугам
            </button>
          </div>
        </form>
      )}
    </div>
  );
}
