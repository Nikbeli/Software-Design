import type { TicketStatistics } from "../../utils/models/statystic";
import { api } from "../services";

// Скачивает PDF-билет по ID
export const downloadTicketPdf = async (ticketId: number): Promise<Blob> => {
  const response = await api.get(`/report/tickets/${ticketId}/pdf`, {
    responseType: 'blob', // важно для PDF
  });
  return response.data;
};

// Получает статистику по билетам за период
export const fetchTicketStatistics = async (from: string, to: string): Promise<TicketStatistics> => {
  const response = await api.get<TicketStatistics>('/report/statistics', { params: { from, to }, });
  return response.data;
};