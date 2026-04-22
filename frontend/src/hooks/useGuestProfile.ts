import axios from "axios";
import { useEffect, useState } from "react";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";

export type GuestProfile = {
  id: number;
  userId: number;
  phone: string | null;
  preferredLocale: string | null;
  notes: string | null;
  roomId: number | null;
  roomNumber: string | null;
};

/**
 * Профиль гостя для текущего JWT (email → user → guest), без захардкоженного id из сидов.
 */
export function useGuestProfile() {
  const { accessToken, email } = useAuthStore();
  const [guest, setGuest] = useState<GuestProfile | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!accessToken || !email) {
      setGuest(null);
      setError(null);
      return;
    }
    let cancelled = false;
    (async () => {
      setLoading(true);
      setError(null);
      try {
        const userRes = await apiClient.get<{ id: number }>(
          `/users/by-email/${encodeURIComponent(email)}`
        );
        const guestRes = await apiClient.get<GuestProfile>(`/guests/by-user/${userRes.data.id}`);
        if (!cancelled) {
          setGuest(guestRes.data);
        }
      } catch (e: unknown) {
        if (!cancelled) {
          if (axios.isAxiosError(e) && e.response?.status === 404) {
            setGuest(null);
            setError(null);
          } else {
            const msg =
              e && typeof e === "object" && "response" in e
                ? (e as { response?: { data?: { message?: string } } }).response?.data?.message
                : undefined;
            setError(msg ?? "Не удалось загрузить профиль гостя");
            setGuest(null);
          }
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [accessToken, email]);

  return { guest, loading, error };
}
