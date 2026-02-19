// src/store/index.js
import { configureStore } from '@reduxjs/toolkit';
import { createSlice } from '@reduxjs/toolkit';

// ── Auth Slice ────────────────────────────────────────────────────────────────
const authSlice = createSlice({
  name: 'auth',
  initialState: {
    user:         JSON.parse(localStorage.getItem('user') || 'null'),
    accessToken:  localStorage.getItem('accessToken') || null,
    refreshToken: localStorage.getItem('refreshToken') || null,
    isLoading:    false,
    error:        null,
  },
  reducers: {
    loginStart:   (state) => { state.isLoading = true; state.error = null; },
    loginSuccess: (state, { payload }) => {
      state.isLoading    = false;
      state.user         = payload.user;
      state.accessToken  = payload.accessToken;
      state.refreshToken = payload.refreshToken;
      localStorage.setItem('user',         JSON.stringify(payload.user));
      localStorage.setItem('accessToken',  payload.accessToken);
      localStorage.setItem('refreshToken', payload.refreshToken);
    },
    loginFailure: (state, { payload }) => { state.isLoading = false; state.error = payload; },
    logout: (state) => {
      state.user = state.accessToken = state.refreshToken = null;
      localStorage.clear();
    },
  },
});

// ── Booking Slice ─────────────────────────────────────────────────────────────
const bookingSlice = createSlice({
  name: 'booking',
  initialState: {
    searchParams:   { checkInDate: '', checkOutDate: '', guests: 1 },
    availableRooms: [],
    selectedRoom:   null,
    myBookings:     [],
    isLoading:      false,
    error:          null,
  },
  reducers: {
    setSearchParams:   (s, { payload }) => { s.searchParams   = payload; },
    setAvailableRooms: (s, { payload }) => { s.availableRooms = payload; s.isLoading = false; },
    setSelectedRoom:   (s, { payload }) => { s.selectedRoom   = payload; },
    setMyBookings:     (s, { payload }) => { s.myBookings     = payload; },
    setLoading:        (s, { payload }) => { s.isLoading      = payload; },
    setError:          (s, { payload }) => { s.error          = payload; s.isLoading = false; },
  },
});

export const { loginStart, loginSuccess, loginFailure, logout } = authSlice.actions;
export const {
  setSearchParams, setAvailableRooms, setSelectedRoom,
  setMyBookings, setLoading, setError
} = bookingSlice.actions;

const store = configureStore({
  reducer: {
    auth:    authSlice.reducer,
    booking: bookingSlice.reducer,
  },
});

export default store;
