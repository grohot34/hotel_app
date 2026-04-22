import { useCallback, useEffect, useState } from "react";
import { apiClient } from "../../api/client";
import { AdminListToolbar } from "../../components/admin/AdminListToolbar";
import { useDebouncedValue } from "../../hooks/useDebouncedValue";
import type { Paged } from "../../types/paged";
import { roomStatusLabelRu } from "../../utils/adminLabels";

type Room = {
  id: number;
  number: string;
  floor: number;
  type: string;
  status: string;
  basePrice: number | null;
  description: string | null;
};

const SORT_OPTIONS = [
  { value: "floor", label: "Этаж" },
  { value: "number", label: "Номер" },
  { value: "id", label: "ID" },
  { value: "type", label: "Тип" },
  { value: "status", label: "Статус" },
  { value: "basePrice", label: "Базовая цена" }
];

export function AdminRoomsPage() {
  const [rows, setRows] = useState<Room[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [search, setSearch] = useState("");
  const debouncedQ = useDebouncedValue(search, 350);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [sort, setSort] = useState("floor");
  const [direction, setDirection] = useState<"asc" | "desc">("asc");
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    setPage(0);
  }, [debouncedQ]);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<Paged<Room>>("/admin/rooms", {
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
    } catch {
      setError("Не удалось загрузить номера");
      setRows([]);
    } finally {
      setLoading(false);
    }
  }, [page, size, sort, direction, debouncedQ]);

  useEffect(() => {
    void load();
  }, [load]);

  return (
    <div className="stack">
      <div className="card-title" style={{ margin: 0 }}>
        Номерной фонд
      </div>
      <AdminListToolbar
        search={search}
        onSearchChange={setSearch}
        searchPlaceholder="Номер, тип, статус, описание…"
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
        ) : (
          <table className="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Номер</th>
                <th>Этаж</th>
                <th>Тип</th>
                <th>Статус</th>
                <th>Базовая цена</th>
                <th>Описание</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.id}>
                  <td>{r.id}</td>
                  <td style={{ fontWeight: 600 }}>{r.number}</td>
                  <td>{r.floor}</td>
                  <td>{r.type}</td>
                  <td>{roomStatusLabelRu(r.status)}</td>
                  <td>{r.basePrice != null ? `${Number(r.basePrice).toFixed(2)} BYN` : "—"}</td>
                  <td style={{ fontSize: "0.82rem", maxWidth: "280px" }}>{r.description ?? "—"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
