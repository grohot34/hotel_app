import { useCallback, useEffect, useState } from "react";
import { apiClient } from "../../api/client";
import { AdminListToolbar } from "../../components/admin/AdminListToolbar";
import { useDebouncedValue } from "../../hooks/useDebouncedValue";
import type { Paged } from "../../types/paged";

type Guest = {
  id: number;
  userId: number;
  email: string;
  fullName: string | null;
  phone: string | null;
  roomNumber: string | null;
  preferredLocale: string | null;
};

const SORT_OPTIONS = [
  { value: "id", label: "ID гостя" },
  { value: "user.email", label: "Email" },
  { value: "user.fullName", label: "Имя" },
  { value: "phone", label: "Телефон" },
  { value: "room.number", label: "Комната" },
  { value: "preferredLocale", label: "Локаль" }
];

export function AdminGuestsPage() {
  const [rows, setRows] = useState<Guest[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [search, setSearch] = useState("");
  const debouncedQ = useDebouncedValue(search, 350);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [sort, setSort] = useState("id");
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
      const res = await apiClient.get<Paged<Guest>>("/admin/guests", {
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
      setError("Не удалось загрузить гостей");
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
        Гости (профили)
      </div>
      <AdminListToolbar
        search={search}
        onSearchChange={setSearch}
        searchPlaceholder="Email, имя, телефон, комната, локаль…"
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
                <th>Email</th>
                <th>Имя</th>
                <th>Телефон</th>
                <th>Комната</th>
                <th>Локаль</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((g) => (
                <tr key={g.id}>
                  <td>{g.id}</td>
                  <td style={{ wordBreak: "break-all" }}>{g.email}</td>
                  <td>{g.fullName ?? "-"}</td>
                  <td>{g.phone ?? "-"}</td>
                  <td>{g.roomNumber ?? "-"}</td>
                  <td>{g.preferredLocale ?? "-"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
