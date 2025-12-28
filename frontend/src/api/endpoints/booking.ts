import type { Booking, BookingCreate, BookingGet, PaymentMethod } from '../../utils/models/booking';
import type { Ticket } from '../../utils/models/ticket';
import { api } from '../services';

// Создание бронирования из фронтенд-запроса
export const createBooking = (data: BookingCreate) =>
  api.post('/bookings', data).then(res => res.data);

export const getBookingsByUser = (userId: number): Promise<BookingGet[]> => {
  return api.get(`/bookings/by-user/${userId}`).then(res => res.data);
};

export const getTicketsByBooking = (bookingId: number): Promise<Ticket[]> =>
  api.get(`/tickets/by-booking/${bookingId}`).then(res => res.data);

export const getBookingById = (id: number): Promise<BookingGet | null> => 
  api.get(`/bookings/${id}`).then(res => res.data);

// Получение списка забронированных мест для сессии (для отображения занятых)
export const getReservedSeats = (sessionId: number) =>
  api.get(`/tickets/by-session/${sessionId}`).then(res => res.data);

export const updateBookingPayment = (bookingId: number, paymentMethod: PaymentMethod): Promise<Booking> =>
  api.put(`/bookings/${bookingId}/payment`, { paymentMethod }).then(res => res.data);