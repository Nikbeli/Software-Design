import type { Offering } from './offering';

export type SessionCreate = {
  location: string;
  startTime: string;
  endTime: string;
  basePrice: number;
  offering: Offering;
};

export type SessionUpdate = SessionCreate;

export type SessionGet = {
  id: number;
  location: string;
  startTime: string;
  endTime: string;
  basePrice: number;
  offering: Offering;
};

export interface Session {
  id: number;
  location: string;
  startTime: string; // ISO 8601
  endTime: string;
  basePrice: number;
  offering: Offering;
};
