import { api } from '../services';

export const register = (email: string, password: string, fullName: string, phoneNumber: string) =>
    api.post('/auth/register', { email, password, fullName, phoneNumber }).then(res => res.data);

export const login = (email: string, password: string) =>
    api.post('/auth/login', { email, password }).then(res => res.data);

export const getCurrentUser = () =>
    api.get('/auth/me').then(res => res.data);

export const logout = () =>
    api.post('/auth/logout').then(res => res.data);