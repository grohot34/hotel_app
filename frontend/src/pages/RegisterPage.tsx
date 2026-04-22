import { FormEvent, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { apiClient } from "../api/client";
import { useAuthStore } from "../store/authStore";

export function RegisterPage() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [fullName, setFullName] = useState("");
  const [roomNumber, setRoomNumber] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);
  const setToken = useAuthStore((s) => s.setToken);
  const navigate = useNavigate();

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    setSuccess(false);
    
    try {
      const response = await apiClient.post("/auth/register", {
        email,
        password,
        fullName,
        roomNumber: roomNumber.trim()
      });
      
      // После успешной регистрации автоматически логинимся
      const loginResponse = await apiClient.post("/auth/login", { email, password });
      setToken(loginResponse.data.accessToken, email);
      setSuccess(true);
      
      // Перенаправляем через секунду
      setTimeout(() => {
        navigate("/services");
      }, 1500);
    } catch (err: any) {
      console.error(err);
      const errorMessage = err.response?.data?.message || "Ошибка при регистрации. Попробуйте снова.";
      setError(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="card" style={{ maxWidth: 480, margin: "2rem auto" }}>
        <div className="card-header">
          <div>
            <div className="card-title">Регистрация нового гостя</div>
            <div className="card-subtitle">Создайте аккаунт для доступа к услугам отеля</div>
          </div>
        </div>
        
        {success ? (
          <div className="success-message">
            <div className="success-icon">✓</div>
            <h3>Регистрация успешна!</h3>
            <p>Вы будете перенаправлены...</p>
          </div>
        ) : (
          <form onSubmit={handleSubmit}>
            <div className="input-group">
              <label className="input-label">Полное имя</label>
              <input
                className="input"
                type="text"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                placeholder="Иван Иванов"
                required
                minLength={2}
              />
            </div>
            
            <div className="input-group">
              <label className="input-label">Номер комнаты в отеле</label>
              <input
                className="input"
                type="text"
                value={roomNumber}
                onChange={(e) => setRoomNumber(e.target.value)}
                placeholder="Как на двери, например 101"
                required
                maxLength={32}
              />
              <small className="input-hint">Нужен для заказов услуг в ваш номер</small>
            </div>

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
                placeholder="Минимум 6 символов"
                required
                minLength={6}
              />
              <small className="input-hint">Пароль должен содержать минимум 6 символов</small>
            </div>
            
            {error && <div className="error">{error}</div>}
            
            <button className="btn btn-full" type="submit" disabled={loading}>
              {loading ? "Регистрируем..." : "Зарегистрироваться"}
            </button>
            
            <div className="auth-footer">
              <span>Уже есть аккаунт?</span>
              <Link to="/login" className="link">Войти</Link>
            </div>
          </form>
        )}
      </div>
    </div>
  );
}
