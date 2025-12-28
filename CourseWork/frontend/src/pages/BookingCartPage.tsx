import React, { useEffect, useState, useMemo } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Button, Card, List, Typography, message, Select, Divider, Modal, Radio, Space } from 'antd';
import { generateHallLayout } from '../utils/hallLayout';
import type { Seat, Ticket } from '../utils/models/ticket';
import { getBookingById, getTicketsByBooking, updateBookingPayment } from '../api/endpoints/booking';
import { createTicket, deleteTicket, getReservedTickets } from '../api/endpoints/ticket';
import { HallLayout } from '../components/HallLayout';
import { sessionApi } from '../api/endpoints/session';
import type { Session } from '../utils/models/session';
import type { Booking, PaymentMethod } from '../utils/models/booking';

const { Title, Text } = Typography;
const { Option } = Select;
const RadioGroup = Radio.Group;

export const BookingCartPage: React.FC = () => {
  const { id: bookingId } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const [booking, setBooking] = useState<Booking | null>(null);
  const [allSessions, setAllSessions] = useState<Session[]>([]);
  const [selectedSessionId, setSelectedSessionId] = useState<number | null>(null);
  const [session, setSession] = useState<Session | null>(null);
  const [seats, setSeats] = useState<Seat[]>([]);
  const [selectedSeats, setSelectedSeats] = useState<Seat[]>([]);
  const [existingTickets, setExistingTickets] = useState<Ticket[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadingHall, setLoadingHall] = useState(false);

  // Состояние для модального окна оплаты
  const [isPaymentModalOpen, setIsPaymentModalOpen] = useState(false);
  const [selectedPaymentMethod, setSelectedPaymentMethod] = useState<PaymentMethod | null>(null);

  const bid = useMemo(() => {
    if (!bookingId || bookingId === 'undefined' || bookingId === 'null') return null;
    const num = Number(bookingId);
    return isNaN(num) || num <= 0 ? null : num;
  }, [bookingId]);

  useEffect(() => {
    const loadData = async () => {
      if (bid === null) {
        message.error('Некорректный ID бронирования');
        navigate('/bookings');
        return;
      }

      try {
        const bookingData = await getBookingById(bid);
        if (!bookingData) {
          message.error('Бронирование не найдено');
          navigate('/bookings');
          return;
        }
        setBooking(bookingData);

        const tickets = await getTicketsByBooking(bid);
        setExistingTickets(tickets);

        const sessions = await sessionApi.getAll();
        setAllSessions(sessions);
      } catch (err: any) {
        console.error(err);
        message.error('Ошибка загрузки бронирования');
        navigate('/bookings');
      } finally {
        setLoading(false);
      }
    };

    loadData();
  }, [bid, navigate]);

  // Загрузка схемы зала
  useEffect(() => {
    if (!selectedSessionId || bid === null) {
      setSeats([]);
      setSelectedSeats([]);
      setSession(null);
      return;
    }

    const loadHall = async () => {
      setLoadingHall(true);
      try {
        const sessionData = await sessionApi.getById(selectedSessionId);
        const layout = generateHallLayout(sessionData.offering.typeOffering);

        const reservedTickets = await getReservedTickets(selectedSessionId);
        const reservedIds = new Set(
          reservedTickets.map(t => `${t.seatsRow}${t.seatsNumber}`)
        );

        const userTicketsForSession = existingTickets.filter(t => t.sessionId === selectedSessionId);
        const userSeatIds = new Set(
          userTicketsForSession.map(t => `${t.seatsRow}${t.seatsNumber}`)
        );

        const updatedSeats = layout.map(seat => ({
          ...seat,
          isReserved: reservedIds.has(seat.id),
          isSelected: userSeatIds.has(seat.id),
        }));

        setSession(sessionData);
        setSeats(updatedSeats);
        setSelectedSeats(layout.filter(s => userSeatIds.has(s.id)));
      } catch (err) {
        console.error('Ошибка загрузки зала:', err);
        message.error('Не удалось загрузить схему зала');
        setSelectedSessionId(null);
      } finally {
        setLoadingHall(false);
      }
    };

    loadHall();
  }, [selectedSessionId, existingTickets, bid]);

  const handleSelectSeat = (seatId: string) => {
    const seat = seats.find(s => s.id === seatId);
    if (!seat || seat.isReserved) return;

    setSelectedSeats(prev => {
      const exists = prev.some(s => s.id === seatId);
      if (exists) {
        return prev.filter(s => s.id !== seatId);
      } else {
        return [...prev, seat];
      }
    });
  };

  const handleAddTickets = async () => {
    if (!selectedSessionId || selectedSeats.length === 0 || !session || bid === null) return;

    try {
      for (const seat of selectedSeats) {
        await createTicket({
          seatsRow: String(seat.row),
          seatsNumber: String(seat.number),
          price: session.basePrice,
          status: 'Забронирован',
          bookingId: bid,
          sessionId: selectedSessionId,
        });
      }

      message.success('Билеты добавлены!');
      const updatedTickets = await getTicketsByBooking(bid);
      setExistingTickets(updatedTickets);
      setSelectedSeats([]);
    } catch (err: any) {
      console.error('Ошибка при добавлении билетов:', err);
      message.error('Не удалось добавить билеты');
    }
  };

  const handleRemoveTicket = async (ticketId: number) => {
    try {
      await deleteTicket(ticketId);
      message.success('Билет удалён');
      const updatedTickets = await getTicketsByBooking(bid!);
      setExistingTickets(updatedTickets);
    } catch (err: any) {
      console.error('Ошибка удаления:', err);
      message.error('Не удалось удалить билет');
    }
  };

  // 💳 Открыть модальное окно оплаты
  const handleOpenPaymentModal = () => {
    if (existingTickets.length === 0) {
      message.warning('Нет билетов для оплаты');
      return;
    }
    setIsPaymentModalOpen(true);
    setSelectedPaymentMethod(null);
  };

  // 💳 Подтвердить оплату
  const handleConfirmPayment = async () => {
    if (!selectedPaymentMethod || !booking) return;

    try {
      // Обновляем бронирование (бэкенд обновит билеты на "Подтверждён")
      await updateBookingPayment(booking.id, selectedPaymentMethod);

      message.success('Оплата прошла успешно!');
      setIsPaymentModalOpen(false);

      // Обновляем данные
      const updatedTickets = await getTicketsByBooking(booking.id);
      setExistingTickets(updatedTickets);
      const updatedBooking = await getBookingById(booking.id);
      setBooking(updatedBooking);
    } catch (err: any) {
      console.error('Ошибка оплаты:', err);
      message.error('Не удалось завершить оплату. Попробуйте позже.');
    }
  };

  if (loading) return <div style={{ padding: '24px' }}>Загрузка...</div>;
  if (!booking) return null;

  const ticketsBySession = existingTickets.reduce((acc, ticket) => {
    if (!acc[ticket.sessionId]) acc[ticket.sessionId] = [];
    acc[ticket.sessionId].push(ticket);
    return acc;
  }, {} as Record<number, Ticket[]>);

  return (
    <div style={{ padding: '24px' }}>
      <Title level={2}>Корзина — Бронирование #{booking.id}</Title>

      <Card title="Добавленные билеты" style={{ marginBottom: '24px' }}>
        {Object.keys(ticketsBySession).length === 0 ? (
          <Text type="secondary">Пока нет билетов</Text>
        ) : (
          Object.entries(ticketsBySession).map(([sessionId, tickets]) => {
            const firstTicket = tickets[0];
            const sessionTitle = firstTicket.session
              ? `${firstTicket.session.offering.title} (${new Date(firstTicket.session.startTime).toLocaleString()})`
              : `Сеанс #${firstTicket.sessionId}`;

            return (
              <div key={sessionId} style={{ marginBottom: '16px' }}>
                <strong>{sessionTitle}</strong>
                <List
                  size="small"
                  dataSource={tickets}
                  renderItem={(t) => (
                    <List.Item>
                      {t.seatsRow}{t.seatsNumber} — {t.price} ₽ ({t.status})
                      <Button
                        type="link"
                        danger
                        size="small"
                        onClick={() => handleRemoveTicket(t.id)}
                      >
                        Удалить
                      </Button>
                    </List.Item>
                  )}
                />
              </div>
            );
          })
        )}
      </Card>

      <Divider />

      <Card title="Добавить билеты на сеанс">
        <div style={{ marginBottom: '16px' }}>
          <Text>Выберите сеанс:</Text>
          <Select
            value={selectedSessionId}
            onChange={(value) => setSelectedSessionId(value as number)}
            placeholder="Выберите сеанс"
            style={{ width: '100%' }}
            showSearch
            optionFilterProp="children"
          >
            {allSessions.map((s) => (
              <Option key={s.id} value={s.id}>
                {s.offering.title} — {new Date(s.startTime).toLocaleString()} ({s.offering.typeOffering})
              </Option>
            ))}
          </Select>
        </div>

        {selectedSessionId && session && (
          <>
            <h3>Выберите места — {session.offering.typeOffering}</h3>
            {loadingHall ? (
              <div>Загрузка зала...</div>
            ) : (
              <div style={{ display: 'flex', gap: '24px', flexWrap: 'wrap' }}>
                <div style={{ flex: 1, minWidth: 300 }}>
                  <HallLayout
                    seats={seats.map((seat) => ({
                      ...seat,
                      isSelected: selectedSeats.some((s) => s.id === seat.id),
                    }))}
                    onSeatSelect={handleSelectSeat}
                  />
                </div>
                <div style={{ width: '240px' }}>
                  <Card size="small" title={`Выбрано: ${selectedSeats.length} мест`}>
                    {selectedSeats.length === 0 ? (
                      <Text type="secondary">Нет мест</Text>
                    ) : (
                      <List
                        dataSource={selectedSeats}
                        renderItem={(s) => <List.Item>{s.row}{s.number}</List.Item>}
                      />
                    )}
                    <Button
                      type="primary"
                      block
                      style={{ marginTop: '12px' }}
                      onClick={handleAddTickets}
                      disabled={selectedSeats.length === 0}
                    >
                      Добавить в корзину
                    </Button>
                  </Card>
                </div>
              </div>
            )}
          </>
        )}
      </Card>

      {/* 💳 Кнопка оплаты */}
      <div style={{ marginTop: '24px', textAlign: 'right' }}>
        <Button
          type="primary"
          size="large"
          onClick={handleOpenPaymentModal}
          disabled={existingTickets.length === 0}
        >
          Совершить оплату
        </Button>
      </div>

      {/* 💳 Модальное окно оплаты */}
      <Modal
        title="Выберите способ оплаты"
        open={isPaymentModalOpen}
        onOk={handleConfirmPayment}
        onCancel={() => setIsPaymentModalOpen(false)}
        okText="Подтвердить оплату"
        cancelText="Отмена"
        okButtonProps={{ disabled: !selectedPaymentMethod }}
      >
        <RadioGroup
          onChange={(e) => setSelectedPaymentMethod(e.target.value)}
          value={selectedPaymentMethod}
        >
          <Space direction="vertical">
            <Radio value="Наличные">Наличные</Radio>
            <Radio value="Карта">Банковская карта</Radio>
            <Radio value="Трансфер">Банковский перевод</Radio>
          </Space>
        </RadioGroup>
      </Modal>
    </div>
  );
};