import { useCallback, useEffect, useState } from "react";
import { apiClient } from "../../api/client";
import { AdminListToolbar } from "../../components/admin/AdminListToolbar";
import { useDebouncedValue } from "../../hooks/useDebouncedValue";
import type { Paged } from "../../types/paged";
import { ORDER_STATUSES, orderStatusLabelRu } from "../../utils/adminLabels";

type OrderItem = {
  serviceId: number;
  serviceName: string;
  quantity: number;
};

type AdminOrder = {
  id: number;
  guestEmail: string;
  roomNumber: string;
  status: string;
  totalAmount: number;
  createdAt: string;
  items: OrderItem[];
};

const SORT_OPTIONS = [
  { value: "createdAt", label: "Дата создания" },
  { value: "id", label: "ID заказа" },
  { value: "totalAmount", label: "Сумма" },
  { value: "status", label: "Статус" },
  { value: "guest.user.email", label: "Email гостя" },
  { value: "room.number", label: "Номер комнаты" }
];

export function AdminOrdersPage() {
  const [orders, setOrders] = useState<AdminOrder[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [updatingId, setUpdatingId] = useState<number | null>(null);
  const [search, setSearch] = useState("");
  const debouncedQ = useDebouncedValue(search, 350);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [sort, setSort] = useState("createdAt");
  const [direction, setDirection] = useState<"asc" | "desc">("desc");
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    setPage(0);
  }, [debouncedQ]);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<Paged<AdminOrder>>("/admin/orders", {
        params: {
          page,
          size,
          sort,
          direction,
          ...(debouncedQ ? { q: debouncedQ } : {})
        }
      });
      setOrders(res.data.content);
      setTotalElements(res.data.totalElements);
      setTotalPages(res.data.totalPages);
    } catch (e: unknown) {
      const err = e as { response?: { data?: { message?: string } } };
      setError(err.response?.data?.message ?? "Не удалось загрузить заказы");
      setOrders([]);
    } finally {
      setLoading(false);
    }
  }, [page, size, sort, direction, debouncedQ]);

  useEffect(() => {
    void load();
  }, [load]);

  const changeStatus = async (orderId: number, status: string) => {
    setUpdatingId(orderId);
    setError(null);
    try {
      await apiClient.patch("/admin/orders/" + orderId + "/status", { status });
      await load();
    } catch (e: unknown) {
      const err = e as { response?: { data?: { message?: string } } };
      setError(err.response?.data?.message ?? "Недопустимый переход статуса");
    } finally {
      setUpdatingId(null);
    }
  };

  return (
    <div className="stack">
      <div className="row-between" style={{ alignItems: "center", flexWrap: "wrap", gap: "0.75rem" }}>
        <div className="card-title" style={{ margin: 0 }}>Все заказы</div>
        <button type="button" className="btn btn-secondary" onClick={() => void load()} disabled={loading}>
          Обновить
        </button>
      </div>
      <AdminListToolbar
        search={search}
        onSearchChange={setSearch}
        searchPlaceholder="ID, email, комната, статус…"
        sort={sort}
        sortOptions={SORT_OPTIONS}
        onSortChange={(v) => {
          setSort(v);
          setPage(0);
        }}
        direction={direction}
        onDirectionChange={(v) => {
          setDirection(v);
          setPage(0);
        }}
        page={page}
        totalPages={totalPages}
        totalElements={totalElements}
        pageSize={size}
        onPageSizeChange={(n) => {
          setSize(n);
          setPage(0);
        }}
        onPageChange={setPage}
        disabled={loading}
      />
      {error ? <div className="error">{error}</div> : null}
      <div className="card" style={{ overflowX: "auto" }}>
        {loading ? (
          <div className="muted">Загрузка</div>
        ) : orders.length === 0 ? (
          <div className="muted">Заказов пока нет</div>
        ) : (
          <table className="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Комната</th>
                <th>Гость</th>
                <th>Сумма</th>
                <th>Статус</th>
                <th>Состав</th>
                <th>Создан</th>
              </tr>
            </thead>
            <tbody>
              {orders.map((o) => (
                <tr key={o.id}>
                  <td>{o.id}</td>
                  <td>{o.roomNumber}</td>
                  <td style={{ maxWidth: 200, wordBreak: "break-all" }}>{o.guestEmail}</td>
                  <td>{Number(o.totalAmount).toFixed(2)} BYN</td>
                  <td>
                    <select
                      className="select admin-table-select"
                      value={o.status}
                      disabled={updatingId === o.id}
                      onChange={(ev) => changeStatus(o.id, ev.target.value)}
                    >
                      {ORDER_STATUSES.map((s) => (
                        <option key={s} value={s}>{orderStatusLabelRu(s)}</option>
                      ))}
                    </select>
                  </td>
                  <td style={{ fontSize: "0.8rem", maxWidth: 240 }}>
                    {o.items.map((i) => (
                      <div key={o.id + "-" + i.serviceId}>{i.serviceName} x{i.quantity}</div>
                    ))}
                  </td>
                  <td style={{ fontSize: "0.8rem", whiteSpace: "nowrap" }}>
                    {new Date(o.createdAt).toLocaleString("ru-RU")}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
