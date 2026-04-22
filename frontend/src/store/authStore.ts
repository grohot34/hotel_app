import { create } from "zustand";
import { parseJwtRoles } from "../utils/jwt";

interface AuthState {
  accessToken: string | null;
  email: string | null;
  roles: string[];
  setToken: (token: string | null, email?: string | null) => void;
  logout: () => void;
  isAdmin: () => boolean;
}

const loadFromStorage = () => {
  if (typeof window !== "undefined") {
    const token = localStorage.getItem("accessToken");
    const email = localStorage.getItem("email");
    let roles: string[] = [];
    try {
      const raw = localStorage.getItem("roles");
      if (raw) roles = JSON.parse(raw) as string[];
    } catch {
      roles = [];
    }
    if (token && roles.length === 0) {
      roles = parseJwtRoles(token);
    }
    return { token, email, roles };
  }
  return { token: null, email: null, roles: [] as string[] };
};

const { token: initialToken, email: initialEmail, roles: initialRoles } = loadFromStorage();

export const useAuthStore = create<AuthState>((set, get) => ({
  accessToken: initialToken,
  email: initialEmail,
  roles: initialRoles,
  setToken: (token, email) => {
    const roles = token ? parseJwtRoles(token) : [];
    if (typeof window !== "undefined") {
      if (token) {
        localStorage.setItem("accessToken", token);
        localStorage.setItem("roles", JSON.stringify(roles));
        if (email) {
          localStorage.setItem("email", email);
        }
      } else {
        localStorage.removeItem("accessToken");
        localStorage.removeItem("email");
        localStorage.removeItem("roles");
      }
    }
    set({
      accessToken: token,
      email: email ?? null,
      roles
    });
  },
  logout: () => {
    if (typeof window !== "undefined") {
      localStorage.removeItem("accessToken");
      localStorage.removeItem("email");
      localStorage.removeItem("roles");
    }
    set({
      accessToken: null,
      email: null,
      roles: []
    });
  },
  isAdmin: () => get().roles.includes("ROLE_ADMIN")
}));
