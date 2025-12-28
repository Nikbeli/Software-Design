import React, { useState, useEffect } from 'react';
import { Button, Input, Space, Table, message, Popconfirm, Tag } from 'antd';
import { SearchOutlined, PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import 'dayjs/locale/ru';
import type { ColumnsType } from 'antd/es/table';
import type { SessionGet } from '../utils/models/session';
import { sessionApi } from '../api/endpoints/session';
import OfferingSelect from '../components/OfferingsSelect';
import SessionFormModal from '../components/modal/SessionFormModal';

dayjs.locale('ru');

const SessionsPage: React.FC = () => {
  const [sessions, setSessions] = useState<SessionGet[]>([]);
  const [loading, setLoading] = useState(false);
  const [searchLocation, setSearchLocation] = useState('');
  const [filterOfferingId, setFilterOfferingId] = useState<number | undefined>(undefined);
  const [modal, setModal] = useState<{
    open: boolean;
    type: 'create' | 'edit';
    record?: SessionGet;
  }>({ open: false, type: 'create' });

  const loadSessions = async () => {
    setLoading(true);
    try {
      let data: SessionGet[];
      if (searchLocation.trim()) {
        const res = await sessionApi.searchByLocation(searchLocation.trim());
        data = res.content || [];
      } else if (filterOfferingId) {
        data = await sessionApi.getByOfferingId(filterOfferingId);
      } else {
        data = await sessionApi.getAll();
      }
      setSessions(data);
    } catch (err: any) {
      message.error('Ошибка загрузки сессий');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadSessions();
  }, [searchLocation, filterOfferingId]);

  const handleCreate = async (values: any) => {
    try {
      await sessionApi.create(values);
      message.success('Сессия создана');
      setModal({ open: false, type: 'create' });
      loadSessions();
    } catch (err: any) {
      message.error(err.response?.data?.message || 'Ошибка создания');
    }
  };

  const handleUpdate = async (values: any) => {
    if (!modal.record) return;
    try {
      await sessionApi.update(modal.record.id, values);
      message.success('Сессия обновлена');
      setModal({ open: false, type: 'create' });
      loadSessions();
    } catch (err: any) {
      message.error(err.response?.data?.message || 'Ошибка обновления');
    }
  };

  const handleDelete = async (id: number) => {
    try {
      await sessionApi.delete(id);
      message.success('Сессия удалена');
      loadSessions();
    } catch (err: any) {
      message.error('Ошибка удаления');
    }
  };

  const columns: ColumnsType<SessionGet> = [
    {
      title: 'Место',
      dataIndex: 'location',
      key: 'location',
      width: 180,
    },
    {
      title: 'Предложение',
      key: 'offering',
      width: 200,
      render: (_, record) => (
        <Tag color="blue">
          {record.offering.title} ({record.offering.typeOffering})
        </Tag>
      ),
    },
    {
      title: 'Начало',
      key: 'startTime',
      width: 160,
      render: (_, record) => dayjs(record.startTime).format('DD.MM.YYYY HH:mm'),
    },
    {
      title: 'Окончание',
      key: 'endTime',
      width: 160,
      render: (_, record) =>
        record.endTime ? dayjs(record.endTime).format('DD.MM.YYYY HH:mm') : '—',
    },
    {
      title: 'Цена',
      key: 'basePrice',
      width: 100,
      render: (_, record) => `${record.basePrice} ₽`,
    },
    {
      title: 'Действия',
      key: 'actions',
      width: 120,
      align: 'center',
      render: (_, record) => (
        <Space size="middle">
          <Button
            size="small"
            icon={<EditOutlined />}
            onClick={() => setModal({ open: true, type: 'edit', record })}
          />
          <Popconfirm
            title="Удалить сессию?"
            onConfirm={() => handleDelete(record.id)}
            okText="Да"
            cancelText="Нет"
          >
            <Button size="small" icon={<DeleteOutlined />} danger />
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div style={{ padding: '24px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
        <Space>
          <Input
            placeholder="Поиск по местоположению"
            prefix={<SearchOutlined />}
            value={searchLocation}
            onChange={(e) => setSearchLocation(e.target.value)}
            allowClear
            style={{ width: 220 }}
          />
          <OfferingSelect
            value={filterOfferingId}
            onChange={(id) => setFilterOfferingId(id ?? undefined)}
            allowClear
          />
        </Space>
        <Button
          type="primary"
          icon={<PlusOutlined />}
          onClick={() => setModal({ open: true, type: 'create' })}
        >
          Добавить сессию
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={sessions}
        rowKey="id"
        loading={loading}
        pagination={false}
        scroll={{ x: 900 }}
        bordered
      />

      <SessionFormModal
        open={modal.open}
        title={modal.type === 'create' ? 'Создать сессию' : 'Редактировать сессию'}
        onCancel={() => setModal({ open: false, type: 'create' })}
        onSubmit={modal.type === 'create' ? handleCreate : handleUpdate}
        initialValues={modal.record}
      />
    </div>
  );
};

export default SessionsPage;