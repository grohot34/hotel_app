export type GuestNotification = {
  id: number;
  type: string;
  message: string;
  orderId: number | null;
  createdAt: string;
};
