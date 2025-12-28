import type { SessionGet } from "./session";

export interface Seat {
  id: string;           // "A1"
  row: string;          // "A"
  number: number;       // 1 ← число для отображения, но в API отправим строку
  isReserved: boolean;  // занято ли в этой сессии
  isSelected: boolean;  // выбрано ли пользователем
}

export interface TicketRequest {
  row: string;
  number: string;
  price: number;
}

export interface Ticket {
  id: number;
  seatsRow: string;
  seatsNumber: string;
  price: number;
  status: TicketStatus;
  bookingId: number;
  sessionId: number;
  session?: SessionGet; // опционально, если бэк возвращает вложенный объект
}

type TicketStatus = 'Забронирован' | 'Подтверждён' | 'Отменён' | 'БроньИстекла';