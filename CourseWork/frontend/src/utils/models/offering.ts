export type TypeOffering = 'Мероприятие' | 'Концерт' | 'Киносеанс';

// Отдельный массив — как источник истины для UI
export const OFFERING_TYPE_LIST: TypeOffering[] = [
  'Мероприятие',
  'Концерт',
  'Киносеанс',
];

export interface Offering {
  id: number;
  title: string;
  description: string;
  typeOffering: TypeOffering;
}

export interface OfferingCreate {
  title: string;
  description: string;
  typeOffering: TypeOffering;
}

export interface OfferingUpdate {
  title: string;
  description: string;
  typeOffering: TypeOffering;
}