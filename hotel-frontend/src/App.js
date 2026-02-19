// src/App.js
import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Provider, useSelector } from 'react-redux';
import { Toaster } from 'react-hot-toast';
import store from './store';

// Pages
import LoginPage        from './pages/auth/LoginPage';
import RegisterPage     from './pages/auth/RegisterPage';
import HomePage         from './pages/guest/HomePage';
import SearchPage       from './pages/guest/SearchPage';
import BookingPage      from './pages/guest/BookingPage';
import MyBookingsPage   from './pages/guest/MyBookingsPage';
import AdminDashboard   from './pages/admin/AdminDashboard';
import RoomManager      from './pages/admin/RoomManager';
import BookingManager   from './pages/admin/BookingManager';
import Navbar           from './components/layout/Navbar';

// Protected route wrapper
const ProtectedRoute = ({ children, roles }) => {
  const { user, accessToken } = useSelector(s => s.auth);
  if (!accessToken) return <Navigate to="/login" replace />;
  if (roles && !roles.includes(user?.role)) return <Navigate to="/" replace />;
  return children;
};

const AppRoutes = () => (
  <>
    <Navbar />
    <Routes>
      {/* Public */}
      <Route path="/"         element={<HomePage />} />
      <Route path="/search"   element={<SearchPage />} />
      <Route path="/login"    element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      {/* Guest */}
      <Route path="/book/:roomId" element={
        <ProtectedRoute><BookingPage /></ProtectedRoute>
      } />
      <Route path="/my-bookings" element={
        <ProtectedRoute><MyBookingsPage /></ProtectedRoute>
      } />

      {/* Admin / Staff */}
      <Route path="/admin" element={
        <ProtectedRoute roles={['ADMIN', 'RECEPTIONIST']}>
          <AdminDashboard />
        </ProtectedRoute>
      } />
      <Route path="/admin/rooms" element={
        <ProtectedRoute roles={['ADMIN']}>
          <RoomManager />
        </ProtectedRoute>
      } />
      <Route path="/admin/bookings" element={
        <ProtectedRoute roles={['ADMIN', 'RECEPTIONIST']}>
          <BookingManager />
        </ProtectedRoute>
      } />

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  </>
);

export default function App() {
  return (
    <Provider store={store}>
      <BrowserRouter>
        <Toaster position="top-right" />
        <AppRoutes />
      </BrowserRouter>
    </Provider>
  );
}
