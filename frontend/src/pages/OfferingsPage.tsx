import React, { useState, useEffect, useCallback } from 'react';
import { Button, Input, Select, Space, Tag, Table, message, Popconfirm, Typography } from 'antd';
import { SearchOutlined, PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { OFFERING_TYPE_LIST, type Offering, type TypeOffering } from '../utils/models/offering';
import { offeringApi } from './../api/endpoints/offering';
import OfferingFormModal from '../components/modal/OfferingFormModal';

const { Option } = Select;
const { Text } = Typography;

const typeColors: Record<TypeOffering, string> = {
  Киносеанс: 'orange',
  Концерт: 'blue',
  Мероприятие: 'green',
};

const OfferingsPage: React.FC = () => {
  const [offerings, setOfferings] = useState<Offering[]>([]);
  const [loading, setLoading] = useState(false);
  const [search, setSearch] = useState('');
  const [filterType, setFilterType] = useState<TypeOffering | 'ALL'>('ALL');
  const [modal, setModal] = useState<{
    open: boolean;
    type: 'create' | 'edit';
    record?: Offering;
    id?: number;
  }>({
    open: false,
    type: 'create',
  });

  const loadOfferings = async () => {
    setLoading(true);
    try {
      let data: Offering[];
      if (search.trim()) {
        const response = await offeringApi.searchByName(search.trim());
        data = response.content || [];
      } else if (filterType !== 'ALL') {
          console.log('Calling getByType with:', filterType);
        data = await offeringApi.getByType(filterType);
      } else {
        data = await offeringApi.getAll();
      }
      setOfferings(data);
    } catch (err: any) {
      message.error('Ошибка загрузки предложений');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadOfferings();
  }, [search, filterType]);

  const handleCreate = async (values: any) => {
    try {
      await offeringApi.create(values);
      message.success('Предложение создано');
      setModal({ open: false, type: 'create' });
      loadOfferings();
    } catch (err: any) {
      message.error(err.response?.data?.message || 'Ошибка создания');
    }
  };

  const handleUpdate = useCallback(async (values: any) => {
    const record = modal.record;

  if (!record?.id || typeof record.id !== 'number') {
    message.error('Некорректный ID для обновления');
    return;
  }
  console.log(record);
    try {
      await offeringApi.update(record.id, values);
      message.success('Предложение обновлено');
      setModal({ open: false, type: 'edit' });
      loadOfferings();
    } catch (err: any) {
      message.error(err.response?.data?.message || 'Ошибка обновления');
    }
  }, [modal.record]);

  const handleDelete = async (id: number) => {
    try {
      await offeringApi.delete(id);
      message.success('Предложение удалено');
      loadOfferings();
    } catch (err: any) {
      message.error('Ошибка удаления');
    }
  };

  const columns: ColumnsType<Offering> = [
    {
      title: 'Название',
      dataIndex: 'title',
      key: 'title',
      width: 200,
    },
    {
      title: 'Тип',
      dataIndex: 'typeOffering',
      key: 'type',
      width: 120,
      render: (type: TypeOffering) => <Tag color={typeColors[type]}>{type}</Tag>,
    },
    {
      title: 'Описание',
      dataIndex: 'description',
      key: 'description',
      ellipsis: true,
      width: 300,
      render: (desc) => <Text ellipsis title={desc}>{desc}</Text>,
    },
    {
      title: 'Действия',
      key: 'actions',
      width: 140,
      align: 'center',
      render: (_: any, record: Offering) => (
        <Space size="middle">
          <Button
            size="small"
            icon={<EditOutlined />}
            onClick={() => setModal({ open: true, type: 'edit', record })}
          />
          <Popconfirm
            title="Удалить предложение?"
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
            placeholder="Поиск по названию"
            prefix={<SearchOutlined />}
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            allowClear
            style={{ width: 250 }}
          />
          <Select
            value={filterType}
            onChange={setFilterType}
            style={{ width: 150 }}
            placeholder="Тип"
          >
            <Option value="ALL">Все</Option>
            {OFFERING_TYPE_LIST.map((type) => (
              <Option key={type} value={type}>
                {type}
              </Option>
            ))}
          </Select>
        </Space>
        <Button
          type="primary"
          icon={<PlusOutlined />}
          onClick={() => setModal({ open: true, type: 'create' })}
        >
          Добавить
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={offerings}
        rowKey="id"
        loading={loading}
        pagination={false}
        scroll={{ x: 800 }}
        bordered
      />

      <OfferingFormModal
        open={modal.open}
        title={modal.type === 'create' ? 'Создать предложение' : 'Редактировать предложение'}
        onCancel={() => setModal({ open: false, type: 'create' })}
        onSubmit={modal.type === 'create' ? handleCreate : handleUpdate}
        initialValues={modal.record}
      />
    </div>
  );
};

export default OfferingsPage;