import type { TypeOffering } from './models/offering';
import type { Seat } from './models/ticket';

export const generateHallLayout = (type: TypeOffering): Seat[] => {
  switch (type) {
    case 'Киносеанс':
      return generateCinemaLayout();
    case 'Концерт':
      return generateConcertLayout();
    case 'Мероприятие':
      return generateEventLayout();
    default:
      return generateCinemaLayout(); // fallback
  }
};

const generateCinemaLayout = (): Seat[] => {
  const rows = ['A', 'B', 'C', 'D', 'E', 'F'];
  const seatsPerRow = 12;
  return rows.flatMap(row =>
    Array.from({ length: seatsPerRow }, (_, i) => ({
      id: `${row}${i + 1}`,
      row,
      number: i + 1,
      isReserved: false,
      isSelected: false,
    }))
  );
};

const generateConcertLayout = (): Seat[] => {
  // Пример: зоны PAR — партер, BAL — балкон
  const zones = ['PAR', 'BAL'];
  const rowsPerZone = 5;
  const seatsPerRow = 20;
  return zones.flatMap(zone =>
    Array.from({ length: rowsPerZone }, (_, r) =>
      Array.from({ length: seatsPerRow }, (_, s) => ({
        id: `${zone}-${String.fromCharCode(65 + r)}${s + 1}`,
        row: `${zone}-${String.fromCharCode(65 + r)}`,
        number: s + 1,
        isReserved: false,
        isSelected: false,
      }))
    ).flat()
  );
};

const generateEventLayout = (): Seat[] => {
  // Пример: круглые столы T1–T5, по 8 мест
  const tables = ['T1', 'T2', 'T3', 'T4', 'T5'];
  const seatsPerTable = 8;
  return tables.flatMap(table =>
    Array.from({ length: seatsPerTable }, (_, i) => ({
      id: `${table}-${i + 1}`,
      row: table,
      number: i + 1,
      isReserved: false,
      isSelected: false,
    }))
  );
};