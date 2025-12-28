import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Button, Card, List, Typography, message, Divider } from 'antd';
import { getBookingById, getTicketsByBooking } from '../api/endpoints/booking';
import { sessionApi } from '../api/endpoints/session';
import type { BookingGet } from '../utils/models/booking';
import type { Ticket } from '../utils/models/ticket';
import type { Session } from '../utils/models/session';

const { Title, Text } = Typography;

// Расширяем тип билета для фронтенда
interface TicketWithSession extends Ticket {
  session?: Session;
}

export const BookingDetailsPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [booking, setBooking] = useState<BookingGet | null>(null);
  const [ticketsWithSession, setTicketsWithSession] = useState<TicketWithSession[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadBooking = async () => {
      if (!id) {
        navigate('/bookings');
        return;
      }

      const bid = Number(id);
      if (isNaN(bid) || bid <= 0) {
        message.error('Некорректный ID бронирования');
        navigate('/bookings');
        return;
      }

      try {
        const [bookingData, ticketsData] = await Promise.all([
          getBookingById(bid),
          getTicketsByBooking(bid)
        ]);

        if (!bookingData) {
          message.error('Бронирование не найдено');
          navigate('/bookings');
          return;
        }

        setBooking(bookingData);

        const sessionIds = [...new Set(
          ticketsData
            .map(t => t.sessionId)
            .filter(id => id != null) as number[]
        )];

        const sessionsMap = new Map<number, Session>();
        if (sessionIds.length > 0) {
          const sessionPromises = sessionIds.map(id => sessionApi.getById(id));
          const sessions = await Promise.all(sessionPromises);
          sessions.forEach(sess => {
            sessionsMap.set(sess.id, sess);
          });
        }

        const enrichedTickets = ticketsData.map(ticket => ({
          ...ticket,
          session: ticket.sessionId ? sessionsMap.get(ticket.sessionId) : undefined
        }));

        setTicketsWithSession(enrichedTickets);
      } catch (err: any) {
        console.error('Ошибка загрузки:', err);
        message.error('Не удалось загрузить детали бронирования');
        navigate('/bookings');
      } finally {
        setLoading(false);
      }
    };

    loadBooking();
  }, [id, navigate]);

  if (loading) return <div style={{ padding: '24px' }}>Загрузка...</div>;
  if (!booking) return null;

  const isPaid = booking.paymentStatus === 'Оплачено';

  return (
    <div style={{ padding: '24px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Title level={2}>Бронирование #{booking.id}</Title>
        <Button onClick={() => navigate('/bookings')}>Назад к списку</Button>
      </div>

      <Card style={{ marginBottom: '24px' }}>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
          <div>
            <Text strong>Дата создания:</Text>
            <p>{new Date(booking.bookingDate).toLocaleString('ru-RU')}</p>
            
            <Text strong>Статус оплаты:</Text>
            <p>
              <Text type={isPaid ? 'success' : 'warning'}>
                {booking.paymentStatus || '—'}
              </Text>
            </p>
          </div>
          <div>
            <Text strong>Метод оплаты:</Text>
            <p>{booking.paymentMethod || '—'}</p>
            
            <Text strong>Итого:</Text>
            <p style={{ fontSize: '18px', fontWeight: 'bold' }}>
              {(booking.totalAmount ?? 0).toFixed(2)} ₽
            </p>
          </div>
        </div>
      </Card>

      <Divider />

      <Title level={4}>Билеты ({ticketsWithSession.length})</Title>
      {ticketsWithSession.length === 0 ? (
        <Text type="secondary">Нет билетов</Text>
      ) : (
        <List
          dataSource={ticketsWithSession}
          renderItem={(ticket) => (
            <List.Item>
              <Card size="small" style={{ width: '100%' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <div>
                    <Text strong>
                      {ticket.session?.offering?.title || 'Сеанс'} —{" "}
                      {ticket.session?.startTime 
                        ? new Date(ticket.session.startTime).toLocaleString('ru-RU')
                        : '—'}
                    </Text>
                    <p>Место: {ticket.seatsRow}{ticket.seatsNumber}</p>
                  </div>
                  <div>
                    <Text style={{ fontSize: '16px', fontWeight: 'bold' }}>
                      {ticket.price} ₽
                    </Text>
                    <Text type={ticket.status === 'Подтверждён' ? 'success' : 'secondary'}>
                      {ticket.status}
                    </Text>
                  </div>
                </div>
              </Card>
            </List.Item>
          )}
        />
      )}
    </div>
  );
};