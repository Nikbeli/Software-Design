import axios from 'axios';

// Создаём отдельный axios-инстанс для каждого микросервиса
export const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  withCredentials: true,
});