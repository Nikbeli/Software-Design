import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Button, List, Card, Typography, message } from 'antd';
import { useAuth } from '../context/AuthContext';
import { getBookingsByUser } from '../api/endpoints/booking';
import type { BookingGet } from '../utils/models/booking';

const { Title, Text } = Typography;

export const BookingPage: React.FC = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [bookings, setBookings] = useState<BookingGet[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!user) {
      setLoading(false);
      return;
    }

    const fetchBookings = async () => {
      try {
        const data: BookingGet[] = await getBookingsByUser(user.id);
        const validBookings = data.filter(
          (b): b is BookingGet => 
            b.id !== undefined && 
            b.id !== null && 
            typeof b.id === 'number' && 
            b.id > 0
        );
        setBookings(validBookings);
      } catch (err) {
        console.error('Ошибка загрузки бронирований:', err);
        message.error('Не удалось загрузить бронирования');
      } finally {
        setLoading(false);
      }
    };

    fetchBookings();
  }, [user]);

  const handleNewBooking = () => {
    navigate('/bookings/start');
  };

  if (loading) return <div style={{ padding: '24px' }}>Загрузка бронирований...</div>;

  return (
    <div style={{ padding: '24px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <Title level={2}>Мои бронирования</Title>
        <Button type="primary" onClick={handleNewBooking}>
          + Новое бронирование
        </Button>
      </div>

      {bookings.length === 0 ? (
        <Card>
          <Text type="secondary">У вас пока нет бронирований.</Text>
        </Card>
      ) : (
        <List
          dataSource={bookings}
          renderItem={(booking) => {
            const isPaid = booking.paymentStatus === 'Оплачено';
            return (
              <List.Item key={booking.id}>
                <Card style={{ width: '100%' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                    <div>
                      <Title level={5} style={{ margin: 0 }}>
                        Бронирование #{booking.id}
                      </Title>
                      <p>
                        Дата:{" "}
                        {booking.bookingDate
                          ? new Date(booking.bookingDate).toLocaleString('ru-RU', {
                              day: '2-digit',
                              month: '2-digit',
                              year: 'numeric',
                              hour: '2-digit',
                              minute: '2-digit',
                            })
                          : '—'}
                      </p>
                      <p>
                        Статус:{" "}
                        <strong>
                          <Text type={isPaid ? 'success' : 'warning'}>
                            {booking.paymentStatus || '—'}
                          </Text>
                        </strong>
                      </p>
                      <p>Сумма: {(booking.totalAmount ?? 0).toFixed(2)} ₽</p>
                    </div>
                    <div>
                      {isPaid ? (
                        <Link to={`/booking/${booking.id}`}>
                          <Button type="default">Просмотр</Button>
                        </Link>
                      ) : (
                        <Link to={`/booking/${booking.id}/cart`}>
                          <Button type="primary">Корзина</Button>
                        </Link>
                      )}
                    </div>
                  </div>
                </Card>
              </List.Item>
            );
          }}
        />
      )}
    </div>
  );
};