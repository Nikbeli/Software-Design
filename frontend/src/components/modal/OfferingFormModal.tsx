import React from 'react';
import { Modal, Form, Input, Select, Button } from 'antd';
import type { TypeOffering } from './../../utils/models/offering'; // ← только тип
import { OFFERING_TYPE_LIST } from './../../utils/models/offering'; // ← значение

const { Option } = Select;

interface Props {
  open: boolean;
  onCancel: () => void;
  onSubmit: (values: { title: string; description: string; typeOffering: TypeOffering }) => void;
  initialValues?: Partial<{ title: string; description: string; typeOffering: TypeOffering }>;
  title: string;
}

const OfferingFormModal: React.FC<Props> = ({ open, onCancel, onSubmit, initialValues, title }) => {
  const [form] = Form.useForm();

  return (
    <Modal
      title={title}
      open={open}
      onCancel={onCancel}
      footer={null}
      destroyOnClose
    >
      <Form
        form={form}
        layout="vertical"
        onFinish={onSubmit}
        initialValues={initialValues}
        preserve={false}
      >
        <Form.Item
          name="title"
          label="Название"
          rules={[{ required: true, message: 'Введите название' }]}
        >
          <Input />
        </Form.Item>

        <Form.Item name="description" label="Описание">
          <Input.TextArea rows={3} />
        </Form.Item>

        <Form.Item
          name="typeOffering"
          label="Тип"
          rules={[{ required: true, message: 'Выберите тип' }]}
        >
          <Select placeholder="Выберите тип">
            {OFFERING_TYPE_LIST.map(type => (
              <Option key={type} value={type}>
                {type}
              </Option>
            ))}
          </Select>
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

export default OfferingFormModal;