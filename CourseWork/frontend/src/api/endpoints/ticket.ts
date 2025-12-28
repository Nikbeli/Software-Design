import type { Ticket } from "../../utils/models/ticket";
import { api } from "../services";

export const getTicketsBySession = (sessionId: number): Promise<Ticket[]> =>
  api.get(`/tickets/by-session/${sessionId}`).then(res => res.data);

export const createTicket = (dto: Omit<Ticket, 'id'>): Promise<Ticket> =>
  api.post('/tickets', dto).then(res => res.data);

// Получает ТОЛЬКО занятые места (Забронирован + Подтверждён)
export const getReservedTickets = (sessionId: number): Promise<Ticket[]> =>
  api.get(`/tickets/by-session/${sessionId}/reserved`).then(res => res.data);

// Удаление билета
export const deleteTicket = (ticketId: number): Promise<void> =>
  api.delete(`/tickets/${ticketId}`).then(res => res.data);

export const getMyTickets = (params: { startDate?: string; endDate?: string; } = {}): Promise<Ticket[]> => {
  const queryParams = new URLSearchParams();
  if (params.startDate) queryParams.append('startDate', params.startDate);
  if (params.endDate) queryParams.append('endDate', params.endDate);
  
  return api.get(`/tickets/my?${queryParams.toString()}`)
    .then(res => res.data.content); // ← берём .content!
};