import React from 'react';
import { Button, Tooltip } from 'antd';
import type { Seat } from '../utils/models/ticket';

interface HallLayoutProps {
  seats: Seat[];
  onSeatSelect: (seatId: string) => void;
}

// Группировка мест по рядам
const groupSeatsByRow = (seats: Seat[]) => {
  const rows: Record<string, Seat[]> = {};
  seats.forEach(seat => {
    if (!rows[seat.row]) rows[seat.row] = [];
    rows[seat.row].push(seat);
  });
  return Object.entries(rows).sort((a, b) => a[0].localeCompare(b[0]));
};

export const HallLayout: React.FC<HallLayoutProps> = ({ seats, onSeatSelect }) => {
  const groupedSeats = groupSeatsByRow(seats);

  return (
    <div style={{ 
      display: 'flex', 
      flexDirection: 'column', 
      gap: '16px',
      maxWidth: '800px',
      margin: '0 auto'
    }}>
      {groupedSeats.map(([rowName, rowSeats]) => (
        <div key={rowName} style={{ textAlign: 'center' }}>
          {/* Подпись ряда */}
          <div style={{ 
            fontSize: '12px', 
            fontWeight: 'bold', 
            marginBottom: '8px',
            color: '#595959'
          }}>
            Ряд {rowName}
          </div>
          
          {/* Места в ряду */}
          <div style={{ 
            display: 'inline-flex', 
            gap: '4px',
            flexWrap: 'wrap',
            justifyContent: 'center'
          }}>
            {rowSeats.map(seat => (
              <Tooltip key={seat.id} title={`${rowName}${seat.number}`}>
                <Button
                  size="small"
                  style={{
                    width: '36px',
                    height: '36px',
                    borderRadius: '4px',
                    backgroundColor: seat.isSelected
                      ? '#1890ff'
                      : seat.isReserved
                        ? '#ff7875'
                        : '#f0f0f0',
                    color: seat.isSelected || seat.isReserved ? 'white' : 'black',
                    border: seat.isSelected ? '2px solid #40a9ff' : '1px solid #d9d9d9',
                    cursor: seat.isReserved ? 'not-allowed' : 'pointer',
                    fontSize: '12px',
                    fontWeight: 'normal'
                  }}
                  disabled={seat.isReserved}
                  onClick={() => onSeatSelect(seat.id)}
                >
                  {seat.number}
                </Button>
              </Tooltip>
            ))}
          </div>
        </div>
      ))}
      
      {/* Легенда */}
      <div style={{ 
        display: 'flex', 
        justifyContent: 'center', 
        gap: '16px', 
        marginTop: '24px',
        fontSize: '12px',
        color: '#8c8c8c'
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '4px' }}>
          <div style={{ 
            width: '12px', 
            height: '12px', 
            backgroundColor: '#f0f0f0',
            border: '1px solid #d9d9d9'
          }}></div>
          Свободно
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '4px' }}>
          <div style={{ 
            width: '12px', 
            height: '12px', 
            backgroundColor: '#ff7875'
          }}></div>
          Занято
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '4px' }}>
          <div style={{ 
            width: '12px', 
            height: '12px', 
            backgroundColor: '#1890ff'
          }}></div>
          Выбрано
        </div>
      </div>
    </div>
  );
};