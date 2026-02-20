import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import toast from 'react-hot-toast';
import api from '../../services/api';

export default function BookingPage() {
  const { roomId } = useParams();
  const navigate = useNavigate();
  const [room, setRoom] = useState(null);
  const [loading, setLoading] = useState(false);
  const { register, handleSubmit, formState: { errors } } = useForm();

  useEffect(() => {
    const loadRoom = async () => {
      try {
        const res = await api.get(`/rooms/${roomId}`);
        setRoom(res.data);
      } catch (error) {
        toast.error('Failed to load room');
        navigate('/search');
      }
    };
    loadRoom();
  }, [roomId, navigate]);

  const onSubmit = async (data) => {
    try {
      setLoading(true);
      await api.post('/bookings', {
        roomId: roomId,
        checkInDate: data.checkInDate,
        checkOutDate: data.checkOutDate,
        specialRequests: data.specialRequests
      });
      toast.success('Booking created successfully!');
      navigate('/my-bookings');
    } catch (error) {
      toast.error(error.response?.data?.message || 'Booking failed');
    } finally {
      setLoading(false);
    }
  };

  if (!room) return <div>Loading...</div>;

  return (
    <div className="booking-page">
      <h1>Book {room.roomNumber}</h1>
      
      <form onSubmit={handleSubmit(onSubmit)}>
        <div>
          <label>Check-in Date</label>
          <input {...register('checkInDate', { required: true })} type="date" />
        </div>

        <div>
          <label>Check-out Date</label>
          <input {...register('checkOutDate', { required: true })} type="date" />
        </div>

        <div>
          <label>Special Requests</label>
          <textarea {...register('specialRequests')} />
        </div>

        <p>Price: ${room.pricePerNight}/night</p>
        <button type="submit" disabled={loading}>{loading ? 'Booking...' : 'Confirm Booking'}</button>
      </form>
    </div>
  );
}
