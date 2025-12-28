import React, { useState, useEffect, useMemo } from 'react';
import { Button, Card, Form, Input, message, Space, Typography, Modal } from 'antd';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { logout as apiLogout } from '../api/endpoints/auth';
import { api } from '../api/services';

const { Title, Text } = Typography;

const ProfilePage: React.FC = () => {
  const { user, logout: contextLogout } = useAuth();
  const [editMode, setEditMode] = useState(false);
  const [form] = Form.useForm();
  const navigate = useNavigate();

  // Редирект, если нет пользователя
  useEffect(() => {
    if (!user) {
      const timer = setTimeout(() => {
        message.error('Требуется авторизация');
        navigate('/login', { replace: true });
      }, 0);
      return () => clearTimeout(timer);
    }
  }, [user, navigate]);

  // Проверка ID
  useEffect(() => {
    if (user && (user.id === null || user.id === undefined)) {
        message.error('Ошибка: ID пользователя недействителен');
        navigate('/login', { replace: true });
      }
  }, [user, navigate]);

  // Если нет user — ничего не рендерим
  if (!user || user.id === null || user.id === undefined) {
    return <div>Проверка авторизации...</div>;
  }

  const initialValues = useMemo(() => ({
    email: user.email,
    fullName: user.fullName,
    phoneNumber: user.phoneNumber,
  }), [user]);

  const handleUpdate = async (values: any) => {
    try {
      await api.put(`/user/${user.id}`, values);
      message.success('Профиль успешно обновлён');
      setEditMode(false);
    } catch (err: any) {
      console.error('Ошибка обновления:', err);
      message.error(err.response?.data?.message || 'Ошибка при обновлении профиля');
    }
  };

  const handleDelete = () => {
    Modal.confirm({
      title: 'Вы уверены?',
      content: 'Это действие удалит ваш аккаунт без возможности восстановления.',
      okText: 'Да, удалить',
      okType: 'danger',
      cancelText: 'Отмена',
      onOk: async () => {
        try {
          await api.delete(`/user/${user.id}`);
          await apiLogout();
          contextLogout();
          message.success('Аккаунт удалён');
          navigate('/login', { replace: true });
        } catch (err: any) {
          console.error('Ошибка удаления:', err);
          message.error(err.response?.data?.message || 'Ошибка при удалении аккаунта');
        }
      },
    });
  };

  const handleLogout = async () => {
    try {
      await apiLogout();
      contextLogout();
      navigate('/login', { replace: true });
    } catch (err) {
      message.error('Ошибка при выходе');
    }
  };

  return (
    <div style={{ maxWidth: 600, margin: '0 auto', padding: '24px 0' }}>
      <Card>
        <Title level={3} style={{ textAlign: 'center', marginBottom: 24 }}>
          {editMode ? 'Редактирование профиля' : 'Мой профиль'}
        </Title>

        {editMode ? (
          <Form
            form={form}
            layout="vertical"
            onFinish={handleUpdate}
            initialValues={initialValues} // ← КЛЮЧЕВОЕ ИЗМЕНЕНИЕ
          >
            <Form.Item
              name="email"
              label="Email"
              rules={[{ required: true, type: 'email' }]}
            >
              <Input />
            </Form.Item>
            <Form.Item
              name="fullName"
              label="ФИО"
              rules={[{ required: true }]}
            >
              <Input />
            </Form.Item>
            <Form.Item
              name="phoneNumber"
              label="Телефон"
            >
              <Input />
            </Form.Item>

            <Space direction="vertical" style={{ width: '100%' }}>
              <Button type="primary" htmlType="submit" block>
                Сохранить
              </Button>
              <Button block onClick={() => setEditMode(false)}>
                Отмена
              </Button>
            </Space>
          </Form>
        ) : (
          <>
            <div style={{ marginBottom: 24 }}>
              <Text strong>Email:</Text> <Text>{user.email}</Text>
            </div>
            <div style={{ marginBottom: 24 }}>
              <Text strong>ФИО:</Text> <Text>{user.fullName}</Text>
            </div>
            <div style={{ marginBottom: 24 }}>
              <Text strong>Телефон:</Text> <Text>{user.phoneNumber || '-'}</Text>
            </div>

            <Space direction="vertical" style={{ width: '100%' }}>
              <Button type="primary" block onClick={() => setEditMode(true)}>
                Редактировать профиль
              </Button>
              <Button danger block onClick={handleDelete}>
                Удалить аккаунт
              </Button>
              <Button block onClick={handleLogout}>
                Выйти из системы
              </Button>
            </Space>
          </>
        )}
      </Card>
    </div>
  );
};

export default ProfilePage;