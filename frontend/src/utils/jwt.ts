/** Декодирование payload JWT (без проверки подписи) для чтения claim `roles`. */
export function parseJwtPayload(token: string): Record<string, unknown> | null {
  try {
    const part = token.split(".")[1];
    if (!part) return null;
    const b64 = part.replace(/-/g, "+").replace(/_/g, "/");
    const pad = b64.length % 4 === 0 ? "" : "=".repeat(4 - (b64.length % 4));
    const json = decodeURIComponent(
      atob(b64 + pad)
        .split("")
        .map((c) => "%" + ("00" + c.charCodeAt(0).toString(16)).slice(-2))
        .join("")
    );
    return JSON.parse(json) as Record<string, unknown>;
  } catch {
    return null;
  }
}

export function parseJwtRoles(token: string): string[] {
  const p = parseJwtPayload(token);
  if (!p || typeof p.roles !== "string") return [];
  return p.roles.split(",").map((r) => r.trim()).filter(Boolean);
}
