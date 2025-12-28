// pages/MainPage.tsx
import React from 'react';
import { Button, Card, Row, Col, Typography } from 'antd';
import { useNavigate } from 'react-router-dom';
import {
  DesktopOutlined,
  CalendarOutlined,
  BankOutlined,
  CheckCircleOutlined,
} from '@ant-design/icons';

const { Title, Text } = Typography;

const MainPage: React.FC = () => {
  const navigate = useNavigate();

  const cards = [
    {
      title: 'События',
      description: 'Управление событиями и предложениями',
      icon: <DesktopOutlined style={{ fontSize: 24, color: '#1890ff' }} />,
      path: '/offerings',
    },
    {
      title: 'Сеансы',
      description: 'Просмотр и управление сеансами',
      icon: <CalendarOutlined style={{ fontSize: 24, color: '#52c41a' }} />,
      path: '/sessions',
    },
    {
      title: 'Бронирование',
      description: 'Список бронирований пользователей',
      icon: <CheckCircleOutlined style={{ fontSize: 24, color: '#fa8c16' }} />,
      path: '/bookings',
    },
    {
      title: 'Билеты',
      description: 'Выпуск и контроль билетов',
      icon: <BankOutlined style={{ fontSize: 24, color: '#eb2f96' }} />,
      path: '/my-tickets',
    },
  ];

  return (
    <div style={{ padding: '32px 16px', minHeight: 'calc(100vh - 64px)', background: '#f5f5f5' }}>
      <Title level={2} style={{ textAlign: 'center', marginBottom: 32 }}>
        Панель управления
      </Title>
      <Row gutter={[24, 24]} justify="center">
        {cards.map((card, index) => (
          <Col key={index} xs={24} sm={12} md={8} lg={6}>
            <Card
              hoverable
              style={{
                borderRadius: 12,
                height: '100%',
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'space-between',
                padding: '24px 16px',
                cursor: 'pointer',
              }}
              onClick={() => navigate(card.path)}
            >
              <div className="text-center">
                {card.icon}
                <Title level={4} style={{ marginTop: 16, marginBottom: 8 }}>
                  {card.title}
                </Title>
                <Text type="secondary" style={{ fontSize: 14 }}>
                  {card.description}
                </Text>
              </div>
              <Button
                type="primary"
                block
                style={{ marginTop: 16 }}
                onClick={(e) => {
                  e.stopPropagation();
                  navigate(card.path);
                }}
              >
                Перейти
              </Button>
            </Card>
          </Col>
        ))}
      </Row>
    </div>
  );
};

export default MainPage;