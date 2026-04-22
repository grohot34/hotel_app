import { create } from "zustand";

export type CartItem = {
  serviceId: number;
  serviceName: string;
  price: number;
  quantity: number;
};

interface CartState {
  items: CartItem[];
  addItem: (serviceId: number, serviceName: string, price: number) => void;
  removeItem: (serviceId: number) => void;
  updateQuantity: (serviceId: number, quantity: number) => void;
  clearCart: () => void;
  getTotal: () => number;
  getItemCount: () => number;
}

export const useCartStore = create<CartState>((set, get) => ({
  items: [],
  addItem: (serviceId, serviceName, price) => {
    const items = get().items;
    const existing = items.find((item) => item.serviceId === serviceId);
    if (existing) {
      set({
        items: items.map((item) =>
          item.serviceId === serviceId
            ? { ...item, quantity: item.quantity + 1 }
            : item
        )
      });
    } else {
      set({ items: [...items, { serviceId, serviceName, price, quantity: 1 }] });
    }
  },
  removeItem: (serviceId) => {
    set({ items: get().items.filter((item) => item.serviceId !== serviceId) });
  },
  updateQuantity: (serviceId, quantity) => {
    if (quantity <= 0) {
      get().removeItem(serviceId);
    } else {
      set({
        items: get().items.map((item) =>
          item.serviceId === serviceId ? { ...item, quantity } : item
        )
      });
    }
  },
  clearCart: () => set({ items: [] }),
  getTotal: () => {
    return get().items.reduce((sum, item) => sum + item.price * item.quantity, 0);
  },
  getItemCount: () => {
    return get().items.reduce((sum, item) => sum + item.quantity, 0);
  }
}));
