import React from 'react';
import { Button, List, Typography, Card } from 'antd';
import type { Seat } from '../utils/models/ticket';

interface TicketCartProps {
  selectedSeats: Seat[];
  onRemove: (seatId: string) => void;
  onConfirm: () => void;
}

export const TicketCart: React.FC<TicketCartProps> = ({ selectedSeats, onRemove, onConfirm }) => {
  const total = selectedSeats.length * 1200;

  return (
    <Card title="Ваша корзина" style={{ height: 'fit-content' }}>
      {selectedSeats.length === 0 ? (
        <Typography.Text type="secondary">Нет выбранных мест</Typography.Text>
      ) : (
        <>
          <List
            dataSource={selectedSeats}
            renderItem={seat => (
              <List.Item
                actions={[
                  <Button
                    type="link"
                    danger
                    onClick={() => onRemove(seat.id)}
                    style={{ padding: 0 }}
                  >
                    Удалить
                  </Button>,
                ]}
              >
                Ряд {seat.row}, место {seat.number}
              </List.Item>
            )}
          />
          <div style={{ marginTop: '16px', fontWeight: 'bold' }}>
            Итого: {total} ₽ за {selectedSeats.length} билет(ов)
          </div>
          <Button
            type="primary"
            block
            size="large"
            onClick={onConfirm}
            style={{ marginTop: '16px' }}
          >
            Забронировать
          </Button>
        </>
      )}
    </Card>
  );
};