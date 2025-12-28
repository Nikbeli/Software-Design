import React, { useState } from 'react';
import { Button, Form, Input, Typography, Card, Row, Col, message } from 'antd';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { MailOutlined, LockOutlined } from '@ant-design/icons';
import type { LoginRequest } from '../utils/models/user';

const { Title } = Typography;

const LoginPage: React.FC = () => {
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const onFinish = async (values: LoginRequest) => {
    setLoading(true);
    try {
      await login(values.email, values.password);
      message.success('Вход выполнен успешно');
      navigate('/main', { replace: true });
    } catch (err: any) {
      message.error(err.message || 'Ошибка входа');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Row justify="center">
      <Col xs={24} sm={20} md={12} lg={8}>
        <Card variant="borderless" style={{ borderRadius: 16, boxShadow: '0 4px 20px rgba(0,0,0,0.08)' }}>
          <div className="text-center mb-4">
            <div className="inline-block p-3 rounded-full bg-indigo-50 mb-3">
              <LockOutlined style={{ fontSize: 28, color: '#4F46E5' }} />
            </div>
            <Title level={3} style={{ marginBottom: 0, color: '#1F2937' }}>
              Вход в систему
            </Title>
            <p className="text-gray-500 mt-2">Введите свои учётные данные</p>
          </div>

          <Form<LoginRequest>
            name="login"
            onFinish={onFinish}
            layout="vertical"
            requiredMark={false}
          >
            <Form.Item
              name="email"
              label="Email"
              rules={[
                { required: true, message: 'Пожалуйста, введите email' },
                { type: 'email', message: 'Некорректный email' },
              ]}
            >
              <Input
                size="large"
                prefix={<MailOutlined className="text-gray-400" />}
                placeholder="user@example.com"
                style={{ borderRadius: 8 }}
              />
            </Form.Item>

            <Form.Item
              name="password"
              label="Пароль"
              rules={[{ required: true, message: 'Пожалуйста, введите пароль' }]}
            >
              <Input.Password
                size="large"
                prefix={<LockOutlined className="text-gray-400" />}
                placeholder="••••••••"
                style={{ borderRadius: 8 }}
              />
            </Form.Item>

            <Form.Item>
              <Button
                type="primary"
                htmlType="submit"
                loading={loading}
                size="large"
                block
                style={{
                  height: 48,
                  borderRadius: 8,
                  background: '#4F46E5',
                  borderColor: '#4F46E5',
                }}
              >
                Войти
              </Button>
            </Form.Item>

            <div className="text-center mt-2">
              <a
                href="/register"
                onClick={(e) => {
                  e.preventDefault();
                  navigate('/register');
                }}
                className="text-indigo-600 hover:text-indigo-800"
              >
                Нет аккаунта? Зарегистрироваться
              </a>
            </div>
          </Form>
        </Card>
      </Col>
    </Row>
  );
};

export default LoginPage;