import React from 'react';
import { Result, Button } from 'antd';
import { useNavigate } from 'react-router-dom';

const UnauthorizedPage: React.FC = () => {
  const navigate = useNavigate();

  return (
    <div style={{ padding: '64px 24px' }}>
      <Result
        status="403"
        title="Доступ запрещён"
        subTitle="У вас недостаточно прав для просмотра этой страницы."
        extra={
          <Button type="primary" onClick={() => navigate('/login')}>
            Перейти на страницу входа
          </Button>
        }
      />
    </div>
  );
};

export default UnauthorizedPage;