import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";

export function OAuthCallbackPage() {
  const setToken = useAuthStore((s) => s.setToken);
  const navigate = useNavigate();

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const oauth = params.get("oauth");
    const tokenLegacy = params.get("token");
    const emailLegacy = params.get("email");

    if (oauth) {
      let cancelled = false;
      (async () => {
        try {
          const res = await apiClient.post<{ accessToken: string; tokenType: string; email?: string }>(
            "/auth/google-exchange",
            { code: oauth }
          );
          if (cancelled) return;
          if (res.data.accessToken) {
            const email = res.data.email;
            setToken(res.data.accessToken, email ?? undefined);

            if (email) {
              try {
                const userRes = await apiClient.get<{ id: number }>(
                  `/users/by-email/${encodeURIComponent(email)}`
                );
                const guestRes = await apiClient.get<{ roomId: number | null }>(
                  `/guests/by-user/${userRes.data.id}`
                );
                if (!guestRes.data.roomId) {
                  navigate("/profile", { replace: true });
                  return;
                }
              } catch {
                navigate("/profile", { replace: true });
                return;
              }
            }

            navigate("/services", { replace: true });
            return;
          }
        } catch {
          // ignore
        }
        if (!cancelled) navigate("/login", { replace: true });
      })();
      return () => {
        cancelled = true;
      };
    }

    if (tokenLegacy) {
      setToken(tokenLegacy, emailLegacy ?? undefined);
      navigate("/services", { replace: true });
      return;
    }

    navigate("/login", { replace: true });
  }, [navigate, setToken]);

  return (
    <div className="auth-container">
      <div className="card" style={{ maxWidth: 480, margin: "2rem auto" }}>
        <p className="muted">Завершаем вход через Google…</p>
      </div>
    </div>
  );
}
