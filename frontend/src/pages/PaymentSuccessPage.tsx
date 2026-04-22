import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";

const isDev = import.meta.env.DEV;

export function PaymentSuccessPage() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const sessionId = params.get("session_id");
  const { accessToken } = useAuthStore();

  const [status, setStatus] = useState<"idle" | "syncing" | "ok" | "err">("idle");
  const [errMsg, setErrMsg] = useState<string | null>(null);

  useEffect(() => {
    if (!sessionId) {
      setStatus("err");
      setErrMsg("Нет session_id в ссылке — не удалось подтвердить оплату.");
      return;
    }
    if (!accessToken) {
      setStatus("err");
      setErrMsg("Нет сессии входа. Войдите и откройте эту страницу снова или проверьте заказы позже.");
      return;
    }

    let cancelled = false;
    setStatus("syncing");
    (async () => {
      try {
        await apiClient.post("/payments/confirm-session", { sessionId });
        if (!cancelled) {
          setStatus("ok");
        }
      } catch (e: unknown) {
        if (!cancelled) {
          setStatus("err");
          const msg =
            e && typeof e === "object" && "response" in e
              ? (e as { response?: { data?: { message?: string } } }).response?.data?.message
              : undefined;
          setErrMsg(msg ?? "Не удалось подтвердить оплату в приложении.");
        }
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [sessionId, accessToken]);

  return (
    <div className="stack">
      <div>
        <div className="page-title">Оплата</div>
        <div className="page-subtitle">
          {status === "syncing" && "Подтверждаем оплату и обновляем заказ…"}
          {status === "ok" && "Оплата учтена, заказ отмечен как оплаченный."}
          {status === "err" && "Проверьте заказы вручную или обратитесь в поддержку."}
          {status === "idle" && !sessionId && "Результат оплаты"}
        </div>
      </div>
      <div className="card">
        {isDev && sessionId && (
          <p className="muted" style={{ fontSize: "0.9rem", wordBreak: "break-all" }}>
            session_id: {sessionId}
          </p>
        )}
        {status === "syncing" && <div className="muted">Синхронизация со Stripe…</div>}
        {status === "ok" && (
          <div className="success-message" style={{ marginTop: "0.75rem" }}>
            Можно перейти к списку заказов — статус «Оплачен».
          </div>
        )}
        {errMsg && (
          <div className="error" style={{ marginTop: "0.75rem" }}>
            {errMsg}
          </div>
        )}
        {isDev ? (
          <p className="muted" style={{ fontSize: "0.85rem", marginTop: "1rem" }}>
            Локально webhook Stripe до бэкенда часто не доходит — заказ подтверждается при открытии этой страницы
            (вызов API). На продакшене настройте публичный endpoint webhook в Stripe Dashboard — тогда оплата
            зафиксируется и без этого экрана.
          </p>
        ) : (
          <p className="muted" style={{ fontSize: "0.85rem", marginTop: "1rem" }}>
            Оплата зафиксирована: заказ переведён в статус «Оплачен». При необходимости обновите список заказов.
            Уведомления о статусе могут прийти на почту и в браузер, если они включены в профиле.
          </p>
        )}
        <div className="row" style={{ gap: "0.75rem", marginTop: "1rem" }}>
          <button className="btn" type="button" onClick={() => navigate("/orders")}>
            К заказам
          </button>
          <button className="btn btn-secondary" type="button" onClick={() => navigate("/services")}>
            К услугам
          </button>
        </div>
      </div>
    </div>
  );
}
