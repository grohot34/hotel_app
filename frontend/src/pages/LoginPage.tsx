import { FormEvent, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";

export function LoginPage() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const setToken = useAuthStore((s) => s.setToken);
  const navigate = useNavigate();

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.post("/auth/login", { email, password });
      const token = response.data.accessToken;
      if (token) {
        setToken(token, email);
        // Небольшая задержка, чтобы токен успел сохраниться
        await new Promise(resolve => setTimeout(resolve, 100));
        navigate("/services");
      } else {
        setError("Не удалось получить токен авторизации");
      }
    } catch (err: any) {
      console.error("Login error:", err);
      setError(err.response?.data?.message || "Неверный email или пароль");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="card" style={{ maxWidth: 480, margin: "2rem auto" }}>
        <div className="card-header">
          <div>
            <div className="card-title">Вход в приложение гостя</div>
            <div className="card-subtitle">Используйте данные, выданные при заселении</div>
          </div>
        </div>
        
        <form onSubmit={handleSubmit}>
          <div className="input-group">
            <label className="input-label">Email</label>
            <input
              className="input"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="guest@example.com"
              required
            />
          </div>
          
          <div className="input-group">
            <label className="input-label">Пароль</label>
            <input
              className="input"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Введите пароль"
              required
            />
          </div>
          
          {error && <div className="error">{error}</div>}

          <div className="auth-actions-stack">
            <button className="btn btn-full" type="submit" disabled={loading}>
              {loading ? "Входим..." : "Войти"}
            </button>

            <a
              className="btn btn-secondary btn-full"
              href="/oauth2/authorization/google"
              style={{ textAlign: "center", textDecoration: "none" }}
            >
              Войти через Google
            </a>
          </div>
          
          <div className="auth-footer">
            <span>Нет аккаунта?</span>
            <Link to="/register" className="link">Зарегистрироваться</Link>
          </div>
        </form>
      </div>
    </div>
  );
}

