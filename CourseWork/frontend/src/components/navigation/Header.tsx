import React, { useState, useRef, useEffect } from "react";
import { NavLink, useNavigate, useLocation } from "react-router-dom";
import { appRoutes } from "./../../utils/routes/config.ts";
import { useAuth } from "./../../context/AuthContext.tsx";
import { Avatar } from "antd";
import { LogoutOutlined, UserOutlined, ProfileOutlined } from "@ant-design/icons";
import { Button, Badge } from "react-bootstrap";

const BookingLogoSVG = () => (
  <svg
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    xmlns="http://www.w3.org/2000/svg"
    style={{ marginRight: '8px', verticalAlign: 'middle' }}
  >
    <path d="M19 4H5C3.89543 4 3 4.89543 3 6V20C3 21.1046 3.89543 22 5 22H19C20.1046 22 21 21.1046 21 20V6C21 4.89543 20.1046 4 19 4Z" stroke="#4F46E5" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
    <path d="M16 2V6" stroke="#4F46E5" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
    <path d="M8 2V6" stroke="#4F46E5" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
    <path d="M3 10H21" stroke="#4F46E5" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
  </svg>
);

const Header: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, logout } = useAuth();
  const [userMenuOpen, setUserMenuOpen] = useState(false);
  const userMenuRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (userMenuRef.current && !userMenuRef.current.contains(event.target as Node)) {
        setUserMenuOpen(false);
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  useEffect(() => {
    setUserMenuOpen(false);
  }, [location]);

  const handleLogoClick = () => {
    navigate("/main");
  };

  const getRoleLabel = (role: string) => {
    if (role === "ADMIN") return "Админ";
    if (role === "USER") return "Пользователь";
    return "Гость";
  };

  const getRoleVariant = (role: string) => {
    if (role === "ADMIN") return "primary";
    if (role === "USER") return "secondary";
    return "light";
  };

  // СКРЫТЬ ПУБЛИЧНЫЕ ПУТИ ДЛЯ АВТОРИЗОВАННЫХ!
  const visibleRoutes = appRoutes.filter((route) => {
    if (!user) {
      // Неавторизованный — показываем ТОЛЬКО публичные
      return route.public === true;
    }
    // Авторизованный — НЕ показываем публичные
    if (route.public) return false;

    // Фильтр по ролям
    if (route.roles && route.roles.length > 0) {
      return route.roles.includes(user.role);
    }
    return true;
  }).filter(route => !['/unauthorized', '/profile', '/booking/:id/cart', '/booking/:id'].includes(route.path));

  const renderProfileMenu = () => {
    if (!user) return null;

    return (
      <div
        style={{
          position: 'absolute',
          top: '100%',
          right: 0,
          backgroundColor: '#fff',
          border: '1px solid #dee2e6',
          borderRadius: '8px',
          boxShadow: '0 4px 12px rgba(0,0,0,0.1)',
          padding: '0.75rem 1rem',
          zIndex: 10,
          minWidth: '200px',
          textAlign: 'left'
        }}
      >
        <div style={{ fontSize: '0.9rem', fontWeight: '600', marginBottom: '0.25rem' }}>
          {user.fullName}
        </div>
        <div style={{ fontSize: '0.85rem', color: '#6c757d', marginBottom: '0.75rem' }}>
          <Badge bg={getRoleVariant(user.role)} style={{ fontSize: '0.75rem' }}>
            {getRoleLabel(user.role)}
          </Badge>
        </div>
        <div style={{ borderTop: '1px solid #dee2e6', margin: '0.5rem 0' }} />
        {/* 🔻 ДОБАВЛЕН ПУНКТ "Профиль" */}
        <div
          style={{
            fontSize: '0.9rem',
            fontWeight: '500',
            color: '#1890ff',
            cursor: 'pointer',
            padding: '0.5rem 0',
            display: 'flex',
            alignItems: 'center',
            gap: '0.5rem'
          }}
          onClick={(e) => {
            e.stopPropagation();
            navigate('/profile');
            setUserMenuOpen(false);
          }}
        >
          <ProfileOutlined style={{ fontSize: '16px' }} />
          Профиль
        </div>
        <div
          style={{
            fontSize: '0.9rem',
            fontWeight: '500',
            color: '#dc3545',
            cursor: 'pointer',
            padding: '0.5rem 0',
            display: 'flex',
            alignItems: 'center',
            gap: '0.5rem'
          }}
          onClick={logout}
        >
          <LogoutOutlined style={{ fontSize: '16px' }} />
          Выйти из системы
        </div>
      </div>
    );
  };

  return (
    <header
      style={{
        backgroundColor: '#fff',
        borderBottom: '1px solid #e9ecef',
        boxShadow: '0 2px 6px rgba(0,0,0,0.05)',
        position: 'sticky',
        top: 0,
        zIndex: 1030,
        padding: '0.75rem 1rem',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        width: '100%',
        maxWidth: '100vw',
        boxSizing: 'border-box'
      }}
    >
      <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem', overflowX: 'auto', padding: '0 4px' }}>
        <div
          onClick={handleLogoClick}
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '8px',
            cursor: 'pointer',
            color: '#4F46E5',
            fontWeight: '600',
            fontSize: '1.1rem',
            textDecoration: 'none',
            flexShrink: 0
          }}
        >
          <BookingLogoSVG />
          Reservio
        </div>

        <nav style={{ display: 'flex', gap: '1.25rem', flexWrap: 'nowrap', alignItems: 'center' }}>
          {visibleRoutes.map((route) => (
            <NavLink
              key={route.path}
              to={route.path}
              style={({ isActive }) => ({
                color: isActive ? '#4F46E5' : '#6c757d',
                textDecoration: 'none',
                fontWeight: isActive ? '600' : '400',
                fontSize: '0.95rem',
                padding: '0.4rem 0.8rem',
                borderRadius: '6px',
                transition: 'all 0.2s ease',
                whiteSpace: 'nowrap',
                flexShrink: 0
              })}
            >
              {route.title}
            </NavLink>
          ))}
        </nav>
      </div>

      {user ? (
        <div
          ref={userMenuRef}
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.6rem',
            cursor: 'pointer',
            position: 'relative',
            flexShrink: 0
          }}
          onClick={() => setUserMenuOpen(!userMenuOpen)}
        >
          <Avatar
            size="small"
            icon={<UserOutlined />}
            style={{ backgroundColor: '#e6f7ff', color: '#1890ff' }}
          />
          <span style={{ fontSize: '0.95rem', fontWeight: '500', color: '#212529' }}>
            {user.fullName}
          </span>
          {userMenuOpen && renderProfileMenu()}
        </div>
      ) : (
        <Button
          variant="outline-primary"
          size="sm"
          onClick={() => navigate('/login')}
          style={{ fontSize: '0.9rem', padding: '0.35rem 0.9rem', flexShrink: 0 }}
        >
          Войти
        </Button>
      )}
    </header>
  );
};

export default Header;