import { useCallback, useEffect, useState } from "react";
import { apiClient } from "../../api/client";
import { AdminListToolbar } from "../../components/admin/AdminListToolbar";
import { useDebouncedValue } from "../../hooks/useDebouncedValue";
import type { Paged } from "../../types/paged";
import { SUPPORT_STATUSES, supportStatusLabelRu } from "../../utils/adminLabels";

type Row = {
  id: number;
  guestId: number | null;
  guestEmail: string | null;
  roomNumber: string | null;
  subject: string;
  message: string;
  status: string;
  createdAt: string;
};

const SORT_OPTIONS = [
  { value: "createdAt", label: "Дата" },
  { value: "id", label: "ID" },
  { value: "status", label: "Статус" },
  { value: "subject", label: "Тема" },
  { value: "guest.user.email", label: "Email гостя" },
  { value: "room.number", label: "Комната" }
];

export function AdminSupportPage() {
  const [rows, setRows] = useState<Row[]>([]);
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
      const res = await apiClient.get<Paged<Row>>("/admin/support-requests", {
        params: {
          page,
          size,
          sort,
          direction,
          ...(debouncedQ ? { q: debouncedQ } : {})
        }
      });
      setRows(res.data.content);
      setTotalElements(res.data.totalElements);
      setTotalPages(res.data.totalPages);
    } catch (e: unknown) {
      const msg =
        e && typeof e === "object" && "response" in e
          ? (e as { response?: { data?: { message?: string } } }).response?.data?.message
          : undefined;
      setError(msg ?? "Не удалось загрузить обращения");
      setRows([]);
    } finally {
      setLoading(false);
    }
  }, [page, size, sort, direction, debouncedQ]);

  useEffect(() => {
    void load();
  }, [load]);

  const changeStatus = async (id: number, status: string) => {
    setUpdatingId(id);
    setError(null);
    try {
      await apiClient.patch(`/admin/support-requests/${id}/status`, { status });
      await load();
    } catch (e: unknown) {
      const msg =
        e && typeof e === "object" && "response" in e
          ? (e as { response?: { data?: { message?: string } } }).response?.data?.message
          : undefined;
      setError(msg ?? "Ошибка сохранения");
    } finally {
      setUpdatingId(null);
    }
  };

  return (
    <div className="stack">
      <div className="row-between" style={{ alignItems: "center", flexWrap: "wrap", gap: "0.75rem" }}>
        <div className="card-title" style={{ margin: 0 }}>
          Обращения из номеров
        </div>
        <button type="button" className="btn btn-secondary" onClick={() => void load()} disabled={loading}>
          Обновить
        </button>
      </div>
      <AdminListToolbar
        search={search}
        onSearchChange={setSearch}
        searchPlaceholder="Тема, текст, комната, email, статус…"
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
      {error && <div className="error">{error}</div>}
      <div className="card" style={{ overflowX: "auto" }}>
        {loading ? (
          <div className="muted">Загрузка…</div>
        ) : rows.length === 0 ? (
          <div className="muted">Обращений нет</div>
        ) : (
          <table className="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Тема</th>
                <th>Текст</th>
                <th>Комната</th>
                <th>Email</th>
                <th>Статус</th>
                <th>Время</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.id}>
                  <td>{r.id}</td>
                  <td style={{ fontWeight: 600 }}>{r.subject}</td>
                  <td style={{ fontSize: "0.85rem", maxWidth: "280px" }}>{r.message}</td>
                  <td>{r.roomNumber ?? "-"}</td>
                  <td style={{ fontSize: "0.8rem", wordBreak: "break-all", maxWidth: "160px" }}>
                    {r.guestEmail ?? "-"}
                  </td>
                  <td>
                    <select
                      className="select admin-table-select"
                      value={r.status}
                      disabled={updatingId === r.id}
                      onChange={(e) => changeStatus(r.id, e.target.value)}
                      aria-label={`Статус обращения ${r.id}`}
                    >
                      {SUPPORT_STATUSES.map((s) => (
                        <option key={s} value={s}>
                          {supportStatusLabelRu(s)}
                        </option>
                      ))}
                    </select>
                  </td>
                  <td style={{ fontSize: "0.8rem", whiteSpace: "nowrap" }}>
                    {new Date(r.createdAt).toLocaleString("ru-RU", {
                      day: "2-digit",
                      month: "short",
                      hour: "2-digit",
                      minute: "2-digit"
                    })}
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
