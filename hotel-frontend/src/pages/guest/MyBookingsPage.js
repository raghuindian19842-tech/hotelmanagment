import React, { useState, useEffect } from 'react';
import toast from 'react-hot-toast';
import api from '../../services/api';

export default function MyBookingsPage() {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadBookings = async () => {
      try {
        const res = await api.get('/bookings/my-bookings');
        setBookings(res.data || []);
      } catch (error) {
        toast.error('Failed to load bookings');
      } finally {
        setLoading(false);
      }
    };
    loadBookings();
  }, []);

  const handleCancel = async (bookingId) => {
    try {
      await api.delete(`/bookings/${bookingId}`);
      toast.success('Booking cancelled');
      setBookings(bookings.filter(b => b.id !== bookingId));
    } catch (error) {
      toast.error('Failed to cancel booking');
    }
  };

  if (loading) return <div>Loading...</div>;

  return (
    <div className="my-bookings-page">
      <h1>My Bookings</h1>
      
      {bookings.length === 0 ? (
        <p>No bookings found</p>
      ) : (
        <div className="bookings-list">
          {bookings.map(booking => (
            <div key={booking.id} className="booking-card">
              <h3>Room {booking.roomNumber}</h3>
              <p>Check-in: {booking.checkInDate}</p>
              <p>Check-out: {booking.checkOutDate}</p>
              <p>Total: ${booking.totalPrice}</p>
              <p>Status: {booking.status}</p>
              <button onClick={() => handleCancel(booking.id)}>Cancel Booking</button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
