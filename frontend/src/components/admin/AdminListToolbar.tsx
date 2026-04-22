export type AdminSortOption = { value: string; label: string };

type AdminListToolbarProps = {
  searchPlaceholder?: string;
  search: string;
  onSearchChange: (v: string) => void;
  sort: string;
  sortOptions: AdminSortOption[];
  onSortChange: (v: string) => void;
  direction: "asc" | "desc";
  onDirectionChange: (v: "asc" | "desc") => void;
  page: number;
  totalPages: number;
  totalElements: number;
  pageSize: number;
  onPageSizeChange: (n: number) => void;
  onPageChange: (n: number) => void;
  disabled?: boolean;
};

const PAGE_SIZES = [10, 20, 50, 100];

export function AdminListToolbar({
  searchPlaceholder = "Поиск…",
  search,
  onSearchChange,
  sort,
  sortOptions,
  onSortChange,
  direction,
  onDirectionChange,
  page,
  totalPages,
  totalElements,
  pageSize,
  onPageSizeChange,
  onPageChange,
  disabled
}: AdminListToolbarProps) {
  return (
    <div className="admin-list-toolbar card" style={{ padding: "0.75rem 1rem" }}>
      <div className="admin-toolbar-row">
        <input
          type="search"
          className="input admin-toolbar-search"
          placeholder={searchPlaceholder}
          value={search}
          onChange={(e) => onSearchChange(e.target.value)}
          disabled={disabled}
          aria-label="Поиск"
        />
        <label className="admin-toolbar-field">
          <span className="muted" style={{ fontSize: "0.78rem" }}>
            Сортировка
          </span>
          <select
            className="select"
            value={sort}
            disabled={disabled}
            onChange={(e) => onSortChange(e.target.value)}
          >
            {sortOptions.map((o) => (
              <option key={o.value} value={o.value}>
                {o.label}
              </option>
            ))}
          </select>
        </label>
        <label className="admin-toolbar-field">
          <span className="muted" style={{ fontSize: "0.78rem" }}>
            Порядок
          </span>
          <select
            className="select"
            value={direction}
            disabled={disabled}
            onChange={(e) => onDirectionChange(e.target.value as "asc" | "desc")}
          >
            <option value="asc">По возрастанию</option>
            <option value="desc">По убыванию</option>
          </select>
        </label>
        <label className="admin-toolbar-field">
          <span className="muted" style={{ fontSize: "0.78rem" }}>
            На странице
          </span>
          <select
            className="select"
            value={pageSize}
            disabled={disabled}
            onChange={(e) => onPageSizeChange(Number(e.target.value))}
          >
            {PAGE_SIZES.map((n) => (
              <option key={n} value={n}>
                {n}
              </option>
            ))}
          </select>
        </label>
      </div>
      <div className="admin-toolbar-footer row-between" style={{ marginTop: "0.65rem", flexWrap: "wrap", gap: "0.5rem" }}>
        <span className="muted" style={{ fontSize: "0.82rem" }}>
          Найдено: {totalElements}
          {totalPages > 0 && (
            <>
              {" "}
              · стр. {page + 1} из {totalPages}
            </>
          )}
        </span>
        <div className="row" style={{ gap: "0.4rem", alignItems: "center" }}>
          <button
            type="button"
            className="btn btn-secondary btn-compact"
            disabled={disabled || page <= 0}
            onClick={() => onPageChange(page - 1)}
          >
            Назад
          </button>
          <button
            type="button"
            className="btn btn-secondary btn-compact"
            disabled={disabled || page >= totalPages - 1 || totalPages === 0}
            onClick={() => onPageChange(page + 1)}
          >
            Вперёд
          </button>
        </div>
      </div>
    </div>
  );
}
