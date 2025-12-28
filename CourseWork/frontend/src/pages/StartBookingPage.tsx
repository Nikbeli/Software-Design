import React from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { createBooking } from '../api/endpoints/booking';
import { Button, Card, Typography } from 'antd';

const { Title } = Typography;

export const StartBookingPage: React.FC = () => {
  const navigate = useNavigate();
  const { user } = useAuth();

  const handleStartBooking = async () => {
    if (!user) {
      alert('Авторизуйтесь для бронирования');
      return;
    }

    // Формируем полного пользователя, как ожидает бэк
    const fullUser = {
      id: user.id,
      email: user.email,
      fullName: user.fullName,
      phoneNumber: user.phoneNumber,
      role: user.role,
    };

    // Генерируем текущую дату в формате ISO (бэк ожидает LocalDateTime)
    const now = new Date().toISOString();

    const bookingData = {
      bookingDate: now,
      totalAmount: 0,
      paymentStatus: 'Обработка',
      paymentMethod: null,
      user: fullUser,
    };

    try {
      const booking = await createBooking(bookingData);
      navigate(`/booking/${booking.id}/cart`);
    } catch (err) {
      console.error('Ошибка создания бронирования:', err);
      alert('Не удалось создать бронирование. Проверьте подключение.');
    }
  };

  return (
    <div style={{ padding: '24px', maxWidth: '500px', margin: '0 auto' }}>
      <Title level={2}>Новое бронирование</Title>
      <Card>
        <p>Бронирование будет создано для:</p>
        <p><strong>{user?.fullName}</strong></p>
        <p>{user?.email}</p>
        <Button
          type="primary"
          onClick={handleStartBooking}
          block
          size="large"
          style={{ marginTop: '16px' }}
        >
          Начать бронирование
        </Button>
      </Card>
    </div>
  );
};