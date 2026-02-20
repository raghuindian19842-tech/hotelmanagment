import React, { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';
import toast from 'react-hot-toast';
import api from '../../services/api';

export default function RoomManager() {
  const [rooms, setRooms] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const { register, handleSubmit, reset } = useForm();

  useEffect(() => {
    loadRooms();
  }, []);

  const loadRooms = async () => {
    try {
      const res = await api.get('/rooms');
      setRooms(res.data.content || []);
    } catch (error) {
      toast.error('Failed to load rooms');
    } finally {
      setLoading(false);
    }
  };

  const onSubmit = async (data) => {
    try {
      await api.post('/rooms', data);
      toast.success('Room created');
      reset();
      setShowForm(false);
      loadRooms();
    } catch (error) {
      toast.error('Failed to create room');
    }
  };

  const handleDelete = async (roomId) => {
    try {
      await api.delete(`/rooms/${roomId}`);
      toast.success('Room deleted');
      loadRooms();
    } catch (error) {
      toast.error('Failed to delete room');
    }
  };

  if (loading) return <div>Loading...</div>;

  return (
    <div className="room-manager">
      <h1>Room Manager</h1>
      
      <button onClick={() => setShowForm(!showForm)}>
        {showForm ? 'Cancel' : 'Add Room'}
      </button>

      {showForm && (
        <form onSubmit={handleSubmit(onSubmit)}>
          <input {...register('roomNumber', { required: true })} placeholder="Room Number" />
          <input {...register('roomType', { required: true })} placeholder="Room Type" />
          <input {...register('pricePerNight', { required: true })} type="number" placeholder="Price per Night" />
          <textarea {...register('description')} placeholder="Description" />
          <button type="submit">Create Room</button>
        </form>
      )}

      <div className="rooms-table">
        <table>
          <thead>
            <tr>
              <th>Room</th>
              <th>Type</th>
              <th>Price</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {rooms.map(room => (
              <tr key={room.id}>
                <td>{room.roomNumber}</td>
                <td>{room.roomType}</td>
                <td>${room.pricePerNight}</td>
                <td>
                  <button onClick={() => handleDelete(room.id)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
