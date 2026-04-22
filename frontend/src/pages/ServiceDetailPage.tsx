import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { apiClient } from "../api/client";
import { useCartStore } from "../store/cartStore";
import { useAuthStore } from "../store/authStore";
import { useGuestProfile } from "../hooks/useGuestProfile";
import { serviceCategoryLabel } from "../utils/serviceCategoryLabels";

type Service = {
  id: number;
  code: string;
  name: string;
  description: string | null;
  longDescription: string | null;
  category: string;
  basePrice: number;
  active: boolean;
};

function formatBody(text: string | null | undefined, fallback: string) {
  const raw = (text ?? fallback).trim();
  return raw.split(/\n+/).map((para, i) => (
    <p key={i} style={{ margin: "0 0 0.85rem", lineHeight: 1.55 }}>
      {para}
    </p>
  ));
}

export function ServiceDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { addItem, items } = useCartStore();
  const accessToken = useAuthStore((s) => s.accessToken);
  const { guest, loading: guestLoading } = useGuestProfile();

  const [service, setService] = useState<Service | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const hasRoom = Boolean(guest?.roomId);
  const canOrder = Boolean(accessToken && guest && hasRoom && !guestLoading);

  useEffect(() => {
    if (!accessToken || !id) {
      setLoading(false);
      return;
    }
    let cancelled = false;
    (async () => {
      setLoading(true);
      setError(null);
      try {
        const res = await apiClient.get<Service>(`/services/${id}`);
        if (!cancelled) setService(res.data);
      } catch (e: unknown) {
        if (!cancelled) {
          const msg =
            e && typeof e === "object" && "response" in e
              ? (e as { response?: { data?: { message?: string } } }).response?.data?.message
              : undefined;
          setError(msg ?? "Не удалось загрузить услугу");
          setService(null);
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [accessToken, id]);

  const quantity = service ? items.find((i) => i.serviceId === service.id)?.quantity ?? 0 : 0;

  if (!accessToken) {
    return (
      <div className="stack">
        <div className="muted">Войдите, чтобы просматривать услуги.</div>
        <Link className="link" to="/login">
          Вход
        </Link>
      </div>
    );
  }

  if (loading) {
    return (
      <div className="stack">
        <div className="muted">Загружаем услугу…</div>
      </div>
    );
  }

  if (error || !service) {
    return (
      <div className="stack">
        <div className="error">{error ?? "Услуга не найдена"}</div>
        <button type="button" className="btn btn-secondary" onClick={() => navigate("/services")}>
          К каталогу
        </button>
      </div>
    );
  }

  return (
    <div className="stack">
      <div className="row-between" style={{ alignItems: "flex-start", flexWrap: "wrap", gap: "0.75rem" }}>
        <div>
          <button type="button" className="btn-ghost" style={{ padding: "0 0 0.5rem", fontSize: "0.85rem" }} onClick={() => navigate("/services")}>
            ← К каталогу
          </button>
          <div className="page-title" style={{ marginBottom: "0.35rem" }}>
            {service.name}
          </div>
          <div className="row" style={{ gap: "0.5rem", flexWrap: "wrap" }}>
            <span className="badge">{service.basePrice.toFixed(2)} BYN</span>
            <span className="pill-muted">{serviceCategoryLabel(service.category)}</span>
            <span className="muted" style={{ fontSize: "0.8rem" }}>
              {service.code}
            </span>
          </div>
        </div>
        <div className="row" style={{ gap: "0.5rem", alignItems: "center" }}>
          {quantity > 0 ? (
            <>
              <button
                type="button"
                className="btn btn-secondary"
                style={{ padding: "0.35rem 0.75rem" }}
                disabled={!canOrder}
                onClick={() => canOrder && addItem(service.id, service.name, service.basePrice)}
              >
                +
              </button>
              <span style={{ minWidth: "2rem", textAlign: "center" }}>{quantity}</span>
              <button
                type="button"
                className="btn btn-secondary"
                style={{ padding: "0.35rem 0.75rem" }}
                onClick={() => {
                  const item = items.find((i) => i.serviceId === service.id);
                  if (item && item.quantity > 1) {
                    useCartStore.getState().updateQuantity(service.id, item.quantity - 1);
                  } else {
                    useCartStore.getState().removeItem(service.id);
                  }
                }}
              >
                −
              </button>
            </>
          ) : (
            <button
              type="button"
              className="btn"
              disabled={!canOrder}
              title={!canOrder ? "Укажите номер комнаты в профиле" : undefined}
              onClick={() => canOrder && addItem(service.id, service.name, service.basePrice)}
            >
              В корзину
            </button>
          )}
        </div>
      </div>

      <div className="card">
        <div className="card-title" style={{ marginBottom: "0.75rem" }}>
          Описание
        </div>
        <div style={{ fontSize: "0.95rem", color: "#cbd5e1" }}>
          {formatBody(
            service.longDescription ?? service.description,
            "Описание появится позже."
          )}
        </div>
      </div>

      {!hasRoom && guest && !guestLoading && (
        <div className="card" style={{ padding: "0.85rem 1rem", borderColor: "rgba(250, 204, 21, 0.35)" }}>
          <span className="pill-warning" style={{ marginRight: "0.5rem" }}>Номер комнаты</span>
          <span style={{ fontSize: "0.9rem" }}>
            Чтобы заказать услугу, укажите номер в{" "}
            <Link to="/profile" className="link">
              профиле
            </Link>
            .
          </span>
        </div>
      )}
    </div>
  );
}
