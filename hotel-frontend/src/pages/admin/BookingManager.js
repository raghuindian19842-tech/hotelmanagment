import React, { useState, useEffect } from 'react';
import toast from 'react-hot-toast';
import api from '../../services/api';

export default function BookingManager() {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadBookings();
  }, []);

  const loadBookings = async () => {
    try {
      const res = await api.get('/bookings');
      setBookings(res.data.content || []);
    } catch (error) {
      toast.error('Failed to load bookings');
    } finally {
      setLoading(false);
    }
  };

  const handleApprove = async (bookingId) => {
    try {
      await api.put(`/bookings/${bookingId}`, { status: 'CONFIRMED' });
      toast.success('Booking confirmed');
      loadBookings();
    } catch (error) {
      toast.error('Failed to confirm booking');
    }
  };

  const handleReject = async (bookingId) => {
    try {
      await api.put(`/bookings/${bookingId}`, { status: 'CANCELLED' });
      toast.success('Booking cancelled');
      loadBookings();
    } catch (error) {
      toast.error('Failed to cancel booking');
    }
  };

  if (loading) return <div>Loading...</div>;

  return (
    <div className="booking-manager">
      <h1>Booking Manager</h1>

      <div className="bookings-table">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Guest</th>
              <th>Room</th>
              <th>Check-in</th>
              <th>Check-out</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {bookings.map(booking => (
              <tr key={booking.id}>
                <td>{booking.id}</td>
                <td>{booking.guestName}</td>
                <td>{booking.roomNumber}</td>
                <td>{booking.checkInDate}</td>
                <td>{booking.checkOutDate}</td>
                <td>{booking.status}</td>
                <td>
                  <button onClick={() => handleApprove(booking.id)}>Approve</button>
                  <button onClick={() => handleReject(booking.id)}>Reject</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
