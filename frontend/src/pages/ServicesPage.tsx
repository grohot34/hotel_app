import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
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

type ServicePageResponse = {
  content: Service[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};

function previewText(s: string | null | undefined, max = 140) {
  if (!s) return "Краткое описание появится позже.";
  const t = s.replace(/\s+/g, " ").trim();
  return t.length <= max ? t : t.slice(0, max).trim() + "…";
}

const SORT_OPTIONS = [
  { value: "name_asc", label: "Название А→Я" },
  { value: "name_desc", label: "Название Я→А" },
  { value: "price_asc", label: "Цена по возрастанию" },
  { value: "price_desc", label: "Цена по убыванию" }
];

export function ServicesPage() {
  const [data, setData] = useState<ServicePageResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [category, setCategory] = useState("");
  const [sort, setSort] = useState("name_asc");
  const [page, setPage] = useState(0);
  const [searchInput, setSearchInput] = useState("");
  const [debouncedQ, setDebouncedQ] = useState("");

  const { addItem, items, getItemCount } = useCartStore();
  const { guest, loading: guestLoading } = useGuestProfile();

  const accessToken = useAuthStore((s) => s.accessToken);
  const hasRoom = Boolean(guest?.roomId);
  const canOrder = Boolean(accessToken && guest && hasRoom && !guestLoading);

  useEffect(() => {
    const t = setTimeout(() => setDebouncedQ(searchInput.trim()), 400);
    return () => clearTimeout(t);
  }, [searchInput]);

  useEffect(() => {
    setPage(0);
  }, [category, sort, debouncedQ]);

  useEffect(() => {
    const fetchServices = async () => {
      if (!accessToken) {
        return;
      }

      setLoading(true);
      try {
        const params: Record<string, string | number> = {
          page,
          size: 10,
          sort
        };
        if (category) params.category = category;
        if (debouncedQ) params.q = debouncedQ;

        const response = await apiClient.get<ServicePageResponse>("/services", { params });
        setData(response.data);
      } catch (error) {
        console.error("Failed to fetch services:", error);
        setData(null);
      } finally {
        setLoading(false);
      }
    };
    fetchServices();
  }, [category, sort, page, debouncedQ, accessToken]);

  const getItemQuantity = (serviceId: number) => {
    const item = items.find((i) => i.serviceId === serviceId);
    return item?.quantity || 0;
  };

  const services = data?.content ?? [];
  const totalPages = data?.totalPages ?? 0;

  return (
    <div className="stack">
      <div>
        <div className="page-title">Каталог услуг</div>
        <div className="page-subtitle">
          Заказывайте еду, уборку, SPA и другие сервисы прямо из приложения.
          {getItemCount() > 0 && (
            <span style={{ marginLeft: "0.5rem", color: "#38bdf8" }}>
              В корзине: {getItemCount()} {getItemCount() === 1 ? "товар" : "товаров"}
            </span>
          )}
        </div>
      </div>

      {accessToken && !guestLoading && guest && !hasRoom && (
        <div className="card" style={{ padding: "0.85rem 1rem", borderColor: "rgba(250, 204, 21, 0.35)" }}>
          <div className="row-between" style={{ alignItems: "flex-start", gap: "1rem" }}>
            <div style={{ fontSize: "0.9rem", lineHeight: 1.5 }}>
              <span className="pill-warning" style={{ marginRight: "0.5rem" }}>Номер комнаты</span>
              Укажите номер в{" "}
              <Link to="/profile" className="link">
                профиле
              </Link>
              , чтобы заказы доставлялись в ваш номер.
            </div>
            <Link className="btn btn-secondary" to="/profile" style={{ flexShrink: 0, fontSize: "0.85rem" }}>
              Профиль
            </Link>
          </div>
        </div>
      )}

      <div className="card">
        <div className="card-title" style={{ marginBottom: "0.75rem" }}>
          Поиск и фильтры
        </div>
        <div className="services-toolbar">
          <div className="input-group" style={{ marginBottom: 0, flex: "1 1 200px" }}>
            <label className="input-label">Поиск</label>
            <input
              className="input"
              type="search"
              placeholder="Название, описание, код…"
              value={searchInput}
              onChange={(e) => setSearchInput(e.target.value)}
            />
          </div>
          <div className="input-group" style={{ marginBottom: 0, flex: "0 1 180px" }}>
            <label className="input-label">Категория</label>
            <select className="select" value={category} onChange={(e) => setCategory(e.target.value)}>
              <option value="">Все</option>
              <option value="FOOD">Еда</option>
              <option value="CLEANING">Уборка</option>
              <option value="SPA">SPA</option>
              <option value="TRANSPORT">Трансфер</option>
              <option value="ENTERTAINMENT">Развлечения</option>
              <option value="OTHER">Прочее</option>
            </select>
          </div>
          <div className="input-group" style={{ marginBottom: 0, flex: "0 1 200px" }}>
            <label className="input-label">Сортировка</label>
            <select className="select" value={sort} onChange={(e) => setSort(e.target.value)}>
              {SORT_OPTIONS.map((o) => (
                <option key={o.value} value={o.value}>
                  {o.label}
                </option>
              ))}
            </select>
          </div>
        </div>
        {data !== null && (
          <p className="muted" style={{ marginTop: "0.75rem", fontSize: "0.85rem" }}>
            Найдено: {data.totalElements}{" "}
            {data.totalPages > 1 && `· страница ${data.page + 1} из ${data.totalPages}`}
          </p>
        )}
      </div>

      <div className="card">
        {loading ? (
          <div className="muted">Загружаем услуги...</div>
        ) : services.length === 0 ? (
          <div className="muted">Нет услуг по заданным условиям.</div>
        ) : (
          <div className="grid">
            {services.map((service) => {
              const quantity = getItemQuantity(service.id);
              return (
                <div key={service.id} className="card">
                  <div className="row-between" style={{ marginBottom: "0.5rem" }}>
                    <div style={{ flex: 1 }}>
                      <Link
                        to={`/services/${service.id}`}
                        className="link"
                        style={{ fontWeight: 600, fontSize: "1.02rem", display: "inline-block", marginBottom: "0.35rem" }}
                      >
                        {service.name}
                      </Link>
                      <div className="muted" style={{ fontSize: "0.85rem", marginBottom: "0.5rem" }}>
                        {previewText(service.description)}
                      </div>
                      <div className="row" style={{ gap: "0.5rem", marginTop: "0.5rem", flexWrap: "wrap" }}>
                        <span className="badge" style={{ fontSize: "0.9rem" }}>
                          {service.basePrice.toFixed(2)} BYN
                        </span>
                        <span className="pill-muted" style={{ fontSize: "0.75rem" }}>
                          {serviceCategoryLabel(service.category)}
                        </span>
                        <Link to={`/services/${service.id}`} className="muted" style={{ fontSize: "0.8rem" }}>
                          Подробнее →
                        </Link>
                      </div>
                    </div>
                  </div>
                  <div className="row-between">
                    {quantity > 0 ? (
                      <div className="row" style={{ gap: "0.5rem", alignItems: "center" }}>
                        <button
                          type="button"
                          className="btn btn-secondary"
                          style={{ padding: "0.35rem 0.75rem", fontSize: "0.85rem" }}
                          disabled={!canOrder}
                          onClick={() => canOrder && addItem(service.id, service.name, service.basePrice)}
                        >
                          +
                        </button>
                        <span style={{ minWidth: "2rem", textAlign: "center" }}>{quantity}</span>
                        <button
                          type="button"
                          className="btn btn-secondary"
                          style={{ padding: "0.35rem 0.75rem", fontSize: "0.85rem" }}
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
                      </div>
                    ) : (
                      <button
                        type="button"
                        className="btn"
                        style={{ padding: "0.4rem 1rem", fontSize: "0.85rem" }}
                        disabled={!canOrder}
                        title={!canOrder ? "Сначала укажите номер комнаты в профиле" : undefined}
                        onClick={() => canOrder && addItem(service.id, service.name, service.basePrice)}
                      >
                        Добавить в корзину
                      </button>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        )}

        {!loading && totalPages > 1 && (
          <div className="pagination" style={{ marginTop: "1.25rem" }}>
            <button
              type="button"
              className="btn btn-secondary"
              disabled={page <= 0}
              onClick={() => setPage((p) => Math.max(0, p - 1))}
            >
              Назад
            </button>
            <span className="muted" style={{ fontSize: "0.9rem" }}>
              {page + 1} / {totalPages}
            </span>
            <button
              type="button"
              className="btn btn-secondary"
              disabled={page >= totalPages - 1}
              onClick={() => setPage((p) => p + 1)}
            >
              Вперёд
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
