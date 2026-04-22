/** Подписи enum с бэкенда для админки */

export function orderStatusLabelRu(status: string): string {
  const m: Record<string, string> = {
    CREATED: "Создан",
    PAID: "Оплачен",
    ACCEPTED: "Принят",
    IN_PROGRESS: "Выполняется",
    COMPLETED: "Выполнен",
    CANCELLED: "Отменён"
  };
  return m[status] ?? status;
}

export function supportStatusLabelRu(status: string): string {
  const m: Record<string, string> = {
    OPEN: "Новая",
    IN_PROGRESS: "В работе",
    RESOLVED: "Решена",
    CANCELLED: "Отменена"
  };
  return m[status] ?? status;
}

export function roomStatusLabelRu(status: string): string {
  const m: Record<string, string> = {
    AVAILABLE: "Свободен",
    OCCUPIED: "Занят",
    CLEANING: "Уборка",
    MAINTENANCE: "На ремонте",
    OUT_OF_SERVICE: "Не в продаже"
  };
  return m[status] ?? status;
}

export const ORDER_STATUSES = ["CREATED", "PAID", "ACCEPTED", "IN_PROGRESS", "COMPLETED", "CANCELLED"] as const;

export const SUPPORT_STATUSES = ["OPEN", "IN_PROGRESS", "RESOLVED", "CANCELLED"] as const;
