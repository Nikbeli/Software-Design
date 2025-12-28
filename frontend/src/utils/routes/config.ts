import type { ComponentType } from 'react';
import { MyTicketsPage } from '../../pages/MyTicketsPage';
import ProfilePage from '../../pages/Profile';
import SessionsPage from '../../pages/SessionsPage';
import OfferingsPage from '../../pages/OfferingsPage';
import MainPage from '../../MainPage';
import RegisterPage from '../../pages/RegisterPage';
import LoginPage from '../../pages/LoginPage';
import { StartBookingPage } from '../../pages/StartBookingPage';
import { BookingPage } from '../../pages/BookingPage';
import { BookingCartPage } from '../../pages/BookingCartPage';
import { BookingDetailsPage } from '../../pages/BookingDetailsPage';
import TicketStatisticsPage from '../../pages/TicketStatisticsPage';

export interface RouteConfig {
  path: string;
  title: string;
  component?: ComponentType;
  children?: RouteConfig[];
  public?: boolean;
  roles?: string[];
}

export const appRoutes: RouteConfig[] = [
  { path: "/login", title: "Войти", public: true, component: LoginPage },
  { path: "/register", title: "Регистрация", public: true, component: RegisterPage },
  
  { path: "/main", title: "Главная", component: MainPage },
  { path: "/offerings", title: "События", component: OfferingsPage },
  { path: "/sessions", title: "Сеансы", component: SessionsPage },
  { path: "/my-tickets", title: "Билеты", component: MyTicketsPage },
  { path: "/profile", title: "Профиль", component: ProfilePage },
  
  { path: "/bookings/start", title: "Бронирование", component: StartBookingPage },
  { path: "/bookings", title: "Списки броней", component: BookingPage },
  { path: "/booking/:id/cart", title: "Корзина", component: BookingCartPage },
  { path: "/booking/:id", title: "Детали брони", component: BookingDetailsPage },

  { path: "/reports/tickets", title: "Отчёты", component: TicketStatisticsPage, roles: ['ADMIN'] },
];