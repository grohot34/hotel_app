import axios from "axios";
import { useAuthStore } from "../store/authStore";

export const apiClient = axios.create({
  baseURL: "/api/v1"
});

apiClient.interceptors.request.use((config) => {
  const token = useAuthStore.getState().accessToken;
  if (token) {
    config.headers = config.headers ?? {};
    config.headers.Authorization = `Bearer ${token}`;
  } else {
    const path = config.url ?? "";
    if (!path.includes("/auth/")) {
      console.warn("No token found for request:", config.url);
    }
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    // Не обрабатываем ошибки для эндпоинтов авторизации
    if (error.config?.url?.includes("/auth/")) {
      return Promise.reject(error);
    }
    
    // Обрабатываем только ошибки авторизации
    if (error.response?.status === 401) {
      console.log("Unauthorized error:", error.config?.url);
      const token = useAuthStore.getState().accessToken;
      // Если токен есть, но получили 401, значит он невалидный или истек
      if (token) {
        useAuthStore.getState().logout();
        // Перенаправляем на страницу логина только если мы не на ней
        if (window.location.pathname !== "/login" && window.location.pathname !== "/register") {
          window.location.href = "/login";
        }
      }
    } else if (error.response?.status === 403) {
      // 403 может быть из-за недостаточных прав, не обязательно из-за отсутствия токена
      console.log("Forbidden error:", error.config?.url);
      // Не перенаправляем на логин при 403, просто показываем ошибку
    }
    
    return Promise.reject(error);
  }
);
