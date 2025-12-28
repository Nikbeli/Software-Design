import React from 'react';
import { Modal, Form, Input, InputNumber, DatePicker, Button } from 'antd';
import dayjs, { Dayjs } from 'dayjs';
import OfferingSelect from './../OfferingsSelect';
import type { SessionCreate, SessionGet } from '../../utils/models/session';

interface Props {
  open: boolean;
  onCancel: () => void;
  onSubmit: (values: SessionCreate) => void;
  initialValues?: SessionGet; // ← Тип точный
  title: string;
}

const SessionFormModal: React.FC<Props> = ({ open, onCancel, onSubmit, initialValues, title }) => {
  const [form] = Form.useForm();

  // Сброс и инициализация при открытии
  const handleOpenChange = (open: boolean) => {
    if (open && initialValues) {
      form.setFieldsValue({
        location: initialValues.location,
        basePrice: initialValues.basePrice,
        startTime: dayjs(initialValues.startTime),
        endTime: initialValues.endTime ? dayjs(initialValues.endTime) : null,
        offering: initialValues.offering.id, // ← только ID
      });
    } else {
      form.resetFields();
    }
  };

  React.useEffect(() => {
    handleOpenChange(open);
  }, [open, initialValues]);

  const handleFinish = (values: any) => {
    const { startTime, endTime, offering, ...rest } = values;

    const payload: SessionCreate = {
      ...rest,
      startTime: (startTime as Dayjs).toISOString(),
      endTime: endTime ? (endTime as Dayjs).toISOString() : undefined,
      offering: { id: offering }, // ← достаточно только ID для бэка
    };

    onSubmit(payload);
  };

  return (
    <Modal
      title={title}
      open={open}
      onCancel={onCancel}
      footer={null}
      afterOpenChange={handleOpenChange} // ← или использовать useEffect как выше
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
        onFinish={handleFinish}
        preserve={false}
      >
        <Form.Item
          name="location"
          label="Местоположение"
          rules={[{ required: true, message: 'Укажите место' }]}
        >
          <Input />
        </Form.Item>

        <Form.Item
          name="startTime"
          label="Начало"
          rules={[{ required: true, message: 'Укажите дату и время начала' }]}
        >
          <DatePicker showTime format="DD.MM.YYYY HH:mm" style={{ width: '100%' }} />
        </Form.Item>

        <Form.Item name="endTime" label="Окончание">
          <DatePicker showTime format="DD.MM.YYYY HH:mm" style={{ width: '100%' }} />
        </Form.Item>

        <Form.Item
          name="basePrice"
          label="Базовая цена"
          rules={[{ required: true, message: 'Укажите цену' }]}
        >
          <InputNumber min={0} step={100} style={{ width: '100%' }} />
        </Form.Item>

        <Form.Item
          name="offering"
          label="Предложение"
          rules={[{ required: true, message: 'Выберите предложение' }]}
        >
          <OfferingSelect
  onChange={(id) => {
    form.setFieldsValue({ offering: id });
  }}
/>
        </Form.Item>

        <Form.Item>
          <Button type="primary" htmlType="submit" block>
            Сохранить
          </Button>
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default SessionFormModal;