import { FormEvent, useCallback, useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { apiClient } from "../api/client";
import { AdminListToolbar } from "../components/admin/AdminListToolbar";
import { useAuthStore } from "../store/authStore";
import { useDebouncedValue } from "../hooks/useDebouncedValue";
import type { Paged } from "../types/paged";
import { serviceCategoryLabel } from "../utils/serviceCategoryLabels";

type ServiceAdmin = {
  id: number;
  code: string;
  name: string;
  description: string | null;
  longDescription: string | null;
  category: string;
  basePrice: number;
  active: boolean;
  availableFrom: string | null;
  availableTo: string | null;
};

const CATEGORIES = ["FOOD", "CLEANING", "SPA", "TRANSPORT", "ENTERTAINMENT", "OTHER"] as const;

const SERVICE_SORT_OPTIONS = [
  { value: "code", label: "Код" },
  { value: "name", label: "Название" },
  { value: "id", label: "ID" },
  { value: "category", label: "Категория" },
  { value: "basePrice", label: "Цена" },
  { value: "active", label: "Активна" }
];

function timeToInput(v: string | null | undefined): string {
  if (!v) return "";
  const m = v.match(/^(\d{2}):(\d{2})/);
  return m ? `${m[1]}:${m[2]}` : "";
}

function inputToTimeOrNull(v: string): string | null {
  const t = v.trim();
  if (!t) return null;
  return t.length === 5 ? `${t}:00` : t;
}

export function AdminServicesPage() {
  const navigate = useNavigate();
  const accessToken = useAuthStore((s) => s.accessToken);
  const roles = useAuthStore((s) => s.roles);
  const isAdminUser = roles.includes("ROLE_ADMIN");
  const [items, setItems] = useState<ServiceAdmin[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [search, setSearch] = useState("");
  const debouncedQ = useDebouncedValue(search, 350);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [sort, setSort] = useState("code");
  const [direction, setDirection] = useState<"asc" | "desc">("asc");
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [editing, setEditing] = useState<ServiceAdmin | null>(null);
  const [creating, setCreating] = useState(false);

  const [form, setForm] = useState({
    code: "",
    name: "",
    description: "",
    longDescription: "",
    category: "FOOD" as (typeof CATEGORIES)[number],
    basePrice: "0",
    active: true,
    availableFrom: "",
    availableTo: ""
  });

  const load = useCallback(async () => {
    if (!accessToken) return;
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get<Paged<ServiceAdmin>>("/admin/services", {
        params: {
          page,
          size,
          sort,
          direction,
          ...(debouncedQ ? { q: debouncedQ } : {})
        }
      });
      setItems(res.data.content);
      setTotalElements(res.data.totalElements);
      setTotalPages(res.data.totalPages);
    } catch (e: unknown) {
      const err = e as { response?: { status?: number; data?: { message?: string } } };
      if (err.response?.status === 403) {
        setError("Нет прав администратора");
      } else {
        setError(err.response?.data?.message || "Не удалось загрузить услуги");
      }
      setItems([]);
    } finally {
      setLoading(false);
    }
  }, [accessToken, page, size, sort, direction, debouncedQ]);

  useEffect(() => {
    setPage(0);
  }, [debouncedQ]);

  useEffect(() => {
    if (!accessToken) {
      navigate("/login");
      return;
    }
    if (!roles.includes("ROLE_ADMIN")) {
      setError("Доступ только для администратора (войдите как admin@hotel.com)");
      setLoading(false);
    }
  }, [accessToken, roles, navigate]);

  useEffect(() => {
    if (!accessToken || !roles.includes("ROLE_ADMIN")) {
      return;
    }
    void load();
  }, [accessToken, roles, load]);

  const openCreate = () => {
    setCreating(true);
    setEditing(null);
    setForm({
      code: "",
      name: "",
      description: "",
      longDescription: "",
      category: "FOOD",
      basePrice: "0",
      active: true,
      availableFrom: "",
      availableTo: ""
    });
  };

  const openEdit = (s: ServiceAdmin) => {
    setCreating(false);
    setEditing(s);
    setForm({
      code: s.code,
      name: s.name,
      description: s.description ?? "",
      longDescription: s.longDescription ?? "",
      category: (CATEGORIES.includes(s.category as (typeof CATEGORIES)[number])
        ? s.category
        : "OTHER") as (typeof CATEGORIES)[number],
      basePrice: String(s.basePrice),
      active: s.active,
      availableFrom: timeToInput(s.availableFrom ?? undefined),
      availableTo: timeToInput(s.availableTo ?? undefined)
    });
  };

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    const payload = {
      code: form.code.trim(),
      name: form.name.trim(),
      description: form.description.trim() || null,
      longDescription: form.longDescription.trim() || null,
      category: form.category,
      basePrice: Number(form.basePrice),
      active: form.active,
      availableFrom: inputToTimeOrNull(form.availableFrom),
      availableTo: inputToTimeOrNull(form.availableTo)
    };
    try {
      if (creating) {
        await apiClient.post("/admin/services", payload);
      } else if (editing) {
        await apiClient.put(`/admin/services/${editing.id}`, payload);
      }
      setCreating(false);
      setEditing(null);
      await load();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e.response?.data?.message || "Ошибка сохранения");
    }
  };

  const remove = async (s: ServiceAdmin) => {
    if (!confirm(`Скрыть услугу «${s.name}» для гостей?`)) return;
    try {
      await apiClient.delete(`/admin/services/${s.id}`);
      await load();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      alert(e.response?.data?.message || "Ошибка");
    }
  };

  if (!accessToken) return null;

  return (
    <div className="stack">
      <div>
        <div className="page-subtitle" style={{ marginBottom: "0.35rem" }}>
          <Link to="/admin" className="link">
            Обзор админки
          </Link>
        </div>
        <div className="page-title">Услуги каталога</div>
        <div className="page-subtitle">CRUD каталога (всего в базе: {totalElements})</div>
      </div>

      {error && <div className="error">{error}</div>}

      <div className="row" style={{ gap: "0.75rem" }}>
        <button type="button" className="btn" onClick={openCreate} disabled={!isAdminUser}>
          Добавить услугу
        </button>
        <button type="button" className="btn btn-secondary" onClick={() => void load()} disabled={loading}>
          Обновить
        </button>
      </div>

      {isAdminUser && (
        <AdminListToolbar
          search={search}
          onSearchChange={setSearch}
          searchPlaceholder="Код, название, описание, категория…"
          sort={sort}
          sortOptions={SERVICE_SORT_OPTIONS}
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
      )}

      {(creating || editing) && (
        <form className="card" onSubmit={submit}>
          <div className="card-title">{creating ? "Новая услуга" : `Редактирование #${editing?.id}`}</div>
          <div className="input-group">
            <label className="input-label">Код (уникальный)</label>
            <input className="input" value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value })} required />
          </div>
          <div className="input-group">
            <label className="input-label">Название</label>
            <input className="input" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
          </div>
          <div className="input-group">
            <label className="input-label">Краткое описание (каталог)</label>
            <textarea
              className="input"
              rows={3}
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
            />
          </div>
          <div className="input-group">
            <label className="input-label">Подробное описание (страница услуги)</label>
            <textarea
              className="input"
              rows={6}
              value={form.longDescription}
              onChange={(e) => setForm({ ...form, longDescription: e.target.value })}
              placeholder="Текст для гостей на странице услуги"
            />
          </div>
          <div className="input-group">
            <label className="input-label">Категория</label>
            <select
              className="input"
              value={form.category}
              onChange={(e) => setForm({ ...form, category: e.target.value as (typeof CATEGORIES)[number] })}
            >
              {CATEGORIES.map((c) => (
                <option key={c} value={c}>
                  {serviceCategoryLabel(c)}
                </option>
              ))}
            </select>
          </div>
          <div className="input-group">
            <label className="input-label">Цена (BYN)</label>
            <input
              className="input"
              type="number"
              min={0}
              step={0.01}
              value={form.basePrice}
              onChange={(e) => setForm({ ...form, basePrice: e.target.value })}
              required
            />
          </div>
          <div className="input-group row" style={{ alignItems: "center", gap: "0.5rem" }}>
            <input
              type="checkbox"
              id="active"
              checked={form.active}
              onChange={(e) => setForm({ ...form, active: e.target.checked })}
            />
            <label htmlFor="active">Активна в каталоге</label>
          </div>
          <div className="row" style={{ gap: "1rem" }}>
            <div className="input-group" style={{ flex: 1 }}>
              <label className="input-label">Доступна с (время)</label>
              <input
                className="input"
                type="time"
                value={form.availableFrom}
                onChange={(e) => setForm({ ...form, availableFrom: e.target.value })}
              />
            </div>
            <div className="input-group" style={{ flex: 1 }}>
              <label className="input-label">Доступна до</label>
              <input className="input" type="time" value={form.availableTo} onChange={(e) => setForm({ ...form, availableTo: e.target.value })} />
            </div>
          </div>
          <div className="row" style={{ gap: "0.75rem", marginTop: "0.5rem" }}>
            <button className="btn" type="submit">
              Сохранить
            </button>
            <button type="button" className="btn btn-secondary" onClick={() => { setCreating(false); setEditing(null); }}>
              Отмена
            </button>
          </div>
        </form>
      )}

      <div className="card">
        {loading ? (
          <div className="muted">Загрузка…</div>
        ) : (
          <div style={{ overflowX: "auto" }}>
            <table style={{ width: "100%", borderCollapse: "collapse", fontSize: "0.9rem" }}>
              <thead>
                <tr style={{ textAlign: "left", borderBottom: "1px solid rgba(148,163,184,0.3)" }}>
                  <th style={{ padding: "0.5rem" }}>ID</th>
                  <th style={{ padding: "0.5rem" }}>Код</th>
                  <th style={{ padding: "0.5rem" }}>Название</th>
                  <th style={{ padding: "0.5rem" }}>Кат.</th>
                  <th style={{ padding: "0.5rem" }}>Цена</th>
                  <th style={{ padding: "0.5rem" }}>Акт.</th>
                  <th style={{ padding: "0.5rem" }} />
                </tr>
              </thead>
              <tbody>
                {items.map((s) => (
                  <tr key={s.id} style={{ borderBottom: "1px solid rgba(148,163,184,0.15)" }}>
                    <td style={{ padding: "0.45rem" }}>{s.id}</td>
                    <td style={{ padding: "0.45rem" }}>{s.code}</td>
                    <td style={{ padding: "0.45rem" }}>{s.name}</td>
                    <td style={{ padding: "0.45rem" }}>{serviceCategoryLabel(s.category)}</td>
                    <td style={{ padding: "0.45rem" }}>{Number(s.basePrice).toFixed(2)}</td>
                    <td style={{ padding: "0.45rem" }}>{s.active ? "да" : "нет"}</td>
                    <td style={{ padding: "0.45rem", whiteSpace: "nowrap" }}>
                      <button type="button" className="btn btn-secondary" style={{ padding: "0.25rem 0.5rem", fontSize: "0.8rem" }} onClick={() => openEdit(s)}>
                        Изм.
                      </button>{" "}
                      <button type="button" className="btn btn-secondary" style={{ padding: "0.25rem 0.5rem", fontSize: "0.8rem" }} onClick={() => remove(s)}>
                        Скрыть
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
