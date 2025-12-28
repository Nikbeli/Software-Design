import type { User } from "./user";

export interface BookingCreate {
  user: User;
}

export interface BookingGet {
  id: number;
  bookingDate: string; // ISO-дата, например "2025-12-04T10:00:00"
  totalAmount: number;
  paymentStatus: PaymentStatus;
  paymentMethod: PaymentMethod;
  user: {
    id: number;
    email: string;
    fullName: string;
    phoneNumber: string;
  };
}

export interface Booking {
  id: number;
  bookingDate: string;
  totalAmount?: number;
  paymentStatus?: PaymentStatus;
  paymentMethod: PaymentMethod;
  user: {
    id: number;
    email: string;
    fullName: string;
    phoneNumber: string;
  };
}

export type PaymentMethod = 'Наличные' | 'Карта' | 'Трансфер';

export type PaymentStatus = 'Обработка' | 'Оплачено' | 'Отменено' | 'Возвращено' | 'Ошибка';