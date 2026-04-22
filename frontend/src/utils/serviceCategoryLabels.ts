/** Подписи категорий услуг для UI (код на бэкенде остаётся латиницей). */
const LABELS: Record<string, string> = {
  FOOD: "Еда",
  CLEANING: "Уборка",
  SPA: "SPA",
  TRANSPORT: "Трансфер",
  ENTERTAINMENT: "Развлечения",
  OTHER: "Прочее"
};

export function serviceCategoryLabel(code: string): string {
  return LABELS[code] ?? code;
}
