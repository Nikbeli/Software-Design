import React, { useEffect, useState } from 'react';
import { Select } from 'antd';
import { offeringApi } from '../api/endpoints/offering';
import type { Offering } from '../utils/models/offering';

const { Option } = Select;

interface OfferingSelectProps {
  value?: number;
  onChange: (id: number | null) => void;
  allowClear?: boolean;
}

const OfferingSelect: React.FC<OfferingSelectProps> = ({ value, onChange, allowClear = true }) => {
  const [offerings, setOfferings] = useState<Offering[]>([]);

  useEffect(() => {
    offeringApi.getAll().then(setOfferings).catch(console.error);
  }, []);

  return (
    <Select
      style={{ width: '100%' }}
      placeholder="Выберите предложение"
      value={value || undefined}
      onChange={(id) => onChange(id || null)}
      allowClear={allowClear}
    >
      {offerings.map((o) => (
        <Option key={o.id} value={o.id}>
          {o.title} ({o.typeOffering})
        </Option>
      ))}
    </Select>
  );
};

export default OfferingSelect;