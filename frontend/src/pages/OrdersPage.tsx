import { useEffect, useState } from "react";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";
import { useGuestProfile } from "../hooks/useGuestProfile";

type OrderItem = {
  serviceId: number;
  serviceName: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
};

type Order = {
  id: number;
  guestId: number;
  roomId: number;
  status: string;
  totalAmount: number;
  createdAt: string;
  items: OrderItem[];
};

export function OrdersPage() {
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(false);
  const [cancelling, setCancelling] = useState<number | null>(null);
  const [paying, setPaying] = useState<number | null>(null);

  const { accessToken } = useAuthStore();
  const { guest, loading: guestLoading, error: guestError } = useGuestProfile();

  const loadOrders = async (id: number) => {
    if (!accessToken) {
      console.warn("No token, skipping orders load");
      return;
    }
    
    setLoading(true);
    try {
      const response = await apiClient.get<Order[]>(`/orders/by-guest/${id}`);
      setOrders(response.data);
    } catch (err: any) {
      console.error("Ошибка загрузки заказов:", err);
      if (err.response?.status === 401) {
        // Токен невалидный, интерцептор уже обработает это
        return;
      }
      // Для других ошибок просто показываем пустой список
      setOrders([]);
    } finally {
      setLoading(false);
    }
  };

  const canPay = (status: string) => status === "CREATED";

  const payOrder = async (orderId: number) => {
    if (!accessToken) {
      alert("Требуется авторизация");
      return;
    }
    setPaying(orderId);
    try {
      const res = await apiClient.post<{ url: string }>("/payments/checkout-session", { orderId });
      const url = res.data?.url;
      if (url) {
        window.location.href = url;
      } else {
        alert("Не удалось получить ссылку на оплату");
      }
    } catch (err: any) {
      alert(err.response?.data?.message || "Ошибка при создании сессии оплаты");
    } finally {
      setPaying(null);
    }
  };

  const cancelOrder = async (orderId: number) => {
    if (!accessToken) {
      alert("Требуется авторизация");
      return;
    }
    
    if (!confirm("Вы уверены, что хотите отменить этот заказ?")) {
      return;
    }

    setCancelling(orderId);
    try {
      await apiClient.post(`/orders/${orderId}/cancel`);
      if (guest?.id != null) {
        await loadOrders(guest.id);
      }
    } catch (err: any) {
      alert(err.response?.data?.message || "Ошибка при отмене заказа");
    } finally {
      setCancelling(null);
    }
  };

  useEffect(() => {
    if (accessToken && guest?.id != null) {
      loadOrders(guest.id);
    }
  }, [accessToken, guest?.id]);

  const getStatusLabel = (status: string) => {
    const labels: Record<string, string> = {
      CREATED: "Создан",
      PAID: "Оплачен",
      PENDING: "Ожидает",
      ACCEPTED: "Принят",
      IN_PROGRESS: "В работе",
      COMPLETED: "Выполнен",
      CANCELLED: "Отменён"
    };
    return labels[status] || status;
  };

  const getStatusClass = (status: string) => {
    if (status === "COMPLETED") return "pill-success";
    if (status === "IN_PROGRESS") return "pill-warning";
    if (status === "CANCELLED") return "pill-muted";
    return "pill";
  };

  const canCancel = (status: string) => {
    return status === "CREATED" || status === "PENDING" || status === "IN_PROGRESS";
  };

  return (
    <div className="stack">
      <div>
        <div className="page-title">Мои заказы</div>
        <div className="page-subtitle">История заказанных услуг для вашего номера.</div>
      </div>

      <div className="card">
        <div className="row-between" style={{ marginBottom: "0.75rem" }}>
          <div className="muted" style={{ fontSize: "0.9rem" }}>
            {guestLoading && "Загружаем профиль гостя…"}
            {!guestLoading && guest && (
              <span>Ваш профиль гостя: №{guest.id}</span>
            )}
            {!guestLoading && guestError && <span className="error">{guestError}</span>}
            {!accessToken && "Войдите, чтобы видеть свои заказы."}
          </div>
          <button
            className="btn-secondary"
            type="button"
            disabled={!guest?.id || guestLoading}
            onClick={() => guest?.id != null && loadOrders(guest.id)}
          >
            Обновить
          </button>
        </div>

        {loading ? (
          <div className="muted">Загружаем заказы...</div>
        ) : orders.length === 0 ? (
          <div className="muted">Заказов пока нет.</div>
        ) : (
          <div className="stack">
            {orders.map((order) => (
              <div key={order.id} className="card">
                <div className="row-between">
                  <div>
                    <div className="card-title">Заказ #{order.id}</div>
                    <div className="card-subtitle">
                      Номер {order.roomId} ·{" "}
                      {new Date(order.createdAt).toLocaleString("be-BY")}
                    </div>
                  </div>
                  <div className="stack" style={{ alignItems: "flex-end", gap: "0.5rem" }}>
                    <span className="badge">{order.totalAmount.toFixed(2)} BYN</span>
                    <span className={`pill ${getStatusClass(order.status)}`}>
                      {getStatusLabel(order.status)}
                    </span>
                    {canPay(order.status) && (
                      <button
                        className="btn"
                        style={{ padding: "0.35rem 0.75rem", fontSize: "0.85rem" }}
                        onClick={() => payOrder(order.id)}
                        disabled={paying === order.id}
                      >
                        {paying === order.id ? "Переходим..." : "Оплатить (Stripe)"}
                      </button>
                    )}
                    {canCancel(order.status) && (
                      <button
                        className="btn btn-secondary"
                        style={{ padding: "0.35rem 0.75rem", fontSize: "0.85rem" }}
                        onClick={() => cancelOrder(order.id)}
                        disabled={cancelling === order.id}
                      >
                        {cancelling === order.id ? "Отменяем..." : "Отменить"}
                      </button>
                    )}
                  </div>
                </div>
                {order.items.length > 0 && (
                  <ul className="list" style={{ marginTop: "0.5rem" }}>
                    {order.items.map((item, index) => (
                      <li key={index} className="list-item">
                        <div className="row-between">
                          <div>{item.serviceName}</div>
                          <div className="muted">
                            {item.quantity} × {item.unitPrice.toFixed(2)} BYN ={" "}
                            {item.totalPrice.toFixed(2)} BYN
                          </div>
                        </div>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

