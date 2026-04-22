const PREFIX = "smartroom.notifications.lastReadId.";

function keyForUser(email: string | null): string | null {
  if (!email || !email.trim()) return null;
  return PREFIX + encodeURIComponent(email.trim().toLowerCase());
}

export function getLastReadNotificationId(email: string | null): number {
  const k = keyForUser(email);
  if (!k || typeof window === "undefined") return 0;
  try {
    const raw = localStorage.getItem(k);
    if (!raw) return 0;
    const n = Number.parseInt(raw, 10);
    return Number.isFinite(n) && n >= 0 ? n : 0;
  } catch {
    return 0;
  }
}

export function setLastReadNotificationId(email: string | null, maxId: number): void {
  const k = keyForUser(email);
  if (!k || typeof window === "undefined") return;
  try {
    const prev = getLastReadNotificationId(email);
    const next = Math.max(prev, Math.max(0, maxId));
    localStorage.setItem(k, String(next));
  } catch {
    /* ignore */
  }
}
