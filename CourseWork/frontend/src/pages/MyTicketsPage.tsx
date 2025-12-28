import React, { useEffect, useState } from 'react';
import {
  Card,
  Typography,
  DatePicker,
  Button,
  Space,
  message,
  Row,
  Col,
  Statistic,
  List as AntdList
} from 'antd';
import dayjs, { Dayjs } from 'dayjs';
import { getMyTickets } from '../api/endpoints/ticket';
import { sessionApi } from '../api/endpoints/session';
import type { Ticket } from '../utils/models/ticket';
import type { Session } from '../utils/models/session';
import { downloadTicketPdf } from '../api/endpoints/report';

const { Title, Text } = Typography;
const { RangePicker } = DatePicker;

// Тип для билета с присоединённой сессией
type TicketWithSession = Ticket & { session?: Session };

const printTicket = async (ticket: TicketWithSession) => {
  try {
    // ✅ Вызов через API-модуль (идёт на :8080)
    const blob = await downloadTicketPdf(ticket.id);

    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `ticket_${ticket.id}.pdf`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    window.URL.revokeObjectURL(url);

    message.success('Билет скачан!');
  } catch (err: any) {
    console.error('Ошибка при скачивании билета:', err);
    message.error('Не удалось скачать билет: ' + (err.message || 'проверьте подключение'));
  }
};

export const MyTicketsPage: React.FC = () => {
  const [tickets, setTickets] = useState<TicketWithSession[]>([]);
  const [loading, setLoading] = useState(true);
  const [dateRange, setDateRange] = useState<[Dayjs | null, Dayjs | null] | null>(null);
  const [totalAmount, setTotalAmount] = useState(0);

  const loadTickets = async () => {
    setLoading(true);
    try {
      const params: Record<string, string> = {};
      if (dateRange?.[0]) {
        params.startDate = dateRange[0].startOf('day').toISOString();
      }
      if (dateRange?.[1]) {
        params.endDate = dateRange[1].endOf('day').toISOString();
      }

      const response = await getMyTickets(params);
      const ticketsData: Ticket[] = Array.isArray(response)
        ? response
        : (response as any).content || [];

      const sessionIds = [...new Set(ticketsData.map(t => t.sessionId))];
      const sessionPromises = sessionIds.map(id => sessionApi.getById(id));
      const sessions = await Promise.all(sessionPromises);
      const sessionMap = new Map<number, Session>();
      sessions.forEach(sess => {
        sessionMap.set(sess.id, sess);
      });

      const enrichedTickets: TicketWithSession[] = ticketsData.map(ticket => ({
        ...ticket,
        session: sessionMap.get(ticket.sessionId)
      }));

      const total = enrichedTickets.reduce((sum: number, t: TicketWithSession) => sum + (t.price || 0), 0);
      setTotalAmount(total);
      setTickets(enrichedTickets);
    } catch (err: any) {
      console.error('Ошибка загрузки билетов:', err);
      message.error('Не удалось загрузить билеты');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadTickets();
  }, []);

  const handleDateChange = (dates: [Dayjs | null, Dayjs | null] | null) => {
    setDateRange(dates);
  };

  const handleSearch = () => {
    loadTickets();
  };

  const handleReset = () => {
    setDateRange(null);
    loadTickets();
  };

  if (loading) return <div style={{ padding: '24px' }}>Загрузка ваших билетов...</div>;

  return (
    <div style={{ padding: '24px' }}>
      <Row justify="space-between" align="middle" style={{ marginBottom: '24px' }}>
        <Col>
          <Title level={2}>Мои билеты</Title>
        </Col>
        <Col>
          <Statistic 
            title="Общая сумма" 
            value={totalAmount} 
            suffix="₽"
            styles={{ content: { fontSize: '20px', fontWeight: 'bold' } }}
          />
        </Col>
      </Row>

      <Card style={{ marginBottom: '24px' }}>
        <Space size="large">
          <Space>
            <span>Дата события:</span>
            <RangePicker
              value={dateRange}
              onChange={handleDateChange}
              placeholder={['От', 'До']}
              style={{ width: '260px' }}
            />
          </Space>
          <Button type="primary" onClick={handleSearch}>Применить</Button>
          <Button onClick={handleReset}>Сбросить</Button>
        </Space>
      </Card>

      {tickets.length === 0 ? (
        <Card>
          <Text type="secondary" style={{ fontSize: '16px' }}>
            У вас пока нет подтверждённых билетов.
          </Text>
        </Card>
      ) : (
        <AntdList
          dataSource={tickets}
          renderItem={(ticket: TicketWithSession) => (
            <AntdList.Item>
              <Card style={{ width: '100%', borderLeft: '4px solid #52c41a' }}>
                <Row gutter={[16, 16]}>
                  <Col xs={24} sm={24} md={16}>
                    <Title level={4} style={{ margin: 0, color: '#1890ff' }}>
                      {ticket.session?.offering?.title || 'Событие'}
                    </Title>
                    <div style={{ marginTop: '8px', display: 'flex', gap: '16px', flexWrap: 'wrap' }}>
                      <div>
                        <Text strong>Дата и время:</Text>
                        <br />
                        {ticket.session?.startTime 
                          ? dayjs(ticket.session.startTime).format('DD MMMM YYYY, HH:mm')
                          : '—'}
                      </div>
                      <div>
                        <Text strong>Место:</Text>
                        <br />
                        {ticket.seatsRow}{ticket.seatsNumber}
                      </div>
                      <div>
                        <Text strong>Тип события:</Text>
                        <br />
                        {ticket.session?.offering?.typeOffering || '—'}
                      </div>
                    </div>
                  </Col>
                  <Col xs={24} sm={24} md={8} style={{ textAlign: 'right' }}>
                    <div style={{ fontSize: '24px', fontWeight: 'bold', color: '#52c41a', marginBottom: '8px' }}>
                      {ticket.price} ₽
                    </div>
                    <div>
                      <Text strong>Статус:</Text>
                      <br />
                      <Text type="success" strong>{ticket.status}</Text>
                    </div>
                    <Button 
                      type="primary" 
                      size="small" 
                      onClick={() => printTicket(ticket)}
                      style={{ marginTop: '12px' }}
                    >
                      Печать билета
                    </Button>
                  </Col>
                </Row>
              </Card>
            </AntdList.Item>
          )}
        />
      )}
    </div>
  );
};