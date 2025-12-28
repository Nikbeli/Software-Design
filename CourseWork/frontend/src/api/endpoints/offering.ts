import type { Offering, OfferingCreate, OfferingUpdate } from '../../utils/models/offering';
import { api } from '../services';

const BASE = '/offerings';

export const offeringApi = {
  getAll: () => api.get<Offering[]>(BASE).then(res => res.data),

  searchByName: (name: string, page = 0, size = 10) =>
    api.get(`/offerings/search?name=${encodeURIComponent(name)}&page=${page}&size=${size}`)
       .then(res => res.data),

  getByType: (typeName: string) =>
    api.get<Offering[]>(`${BASE}/by-type?typeOffering=${typeName}`).then(res => res.data),

    getById: (id: number) => api.get<Offering>(`${BASE}/${id}`).then(res => res.data),

  create: (dto: OfferingCreate) =>
    api.post<Offering>(BASE, dto).then(res => res.data),

  update: (id: number, dto: OfferingUpdate) =>
    api.put<Offering>(`${BASE}/${id}`, dto).then(res => res.data),

  delete: (id: number) => api.delete(`${BASE}/${id}`).then(res => res.data),
};