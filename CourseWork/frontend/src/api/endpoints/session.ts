import { api } from '../services';
import type { SessionCreate, SessionGet, SessionUpdate } from '../../utils/models/session';

const BASE = '/sessions';

export const sessionApi = {
  getAll: () => api.get<SessionGet[]>(BASE).then(res => res.data),

  getById: (id: number) => api.get<SessionGet>(`${BASE}/${id}`).then(res => res.data),

  getByOfferingId: (offeringId: number) =>
    api.get<SessionGet[]>(`${BASE}/by-offering/${offeringId}`).then(res => res.data),

  searchByLocation: (location: string, page = 0, size = 10) =>
    api
      .get<{ content: SessionGet[]; totalElements: number }>(
        `${BASE}/search?location=${encodeURIComponent(location)}&page=${page}&size=${size}`
      )
      .then(res => res.data),

  create: (dto: SessionCreate) => api.post<SessionGet>(BASE, dto).then(res => res.data),

  update: (id: number, dto: SessionUpdate) =>
    api.put<SessionGet>(`${BASE}/${id}`, dto).then(res => res.data),

  delete: (id: number) => api.delete(`${BASE}/${id}`).then(res => res.data),
};