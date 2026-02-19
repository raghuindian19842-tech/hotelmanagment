// src/pages/guest/SearchPage.js
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useDispatch } from 'react-redux';
import toast from 'react-hot-toast';
import { roomService } from '../../services/api';
import { setSearchParams, setAvailableRooms, setSelectedRoom } from '../../store';

export default function SearchPage() {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const [rooms,   setRooms]   = useState([]);
  const [loading, setLoading] = useState(false);
  const [form, setForm] = useState({
    checkInDate:  '',
    checkOutDate: '',
    guests:       1,
  });

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!form.checkInDate || !form.checkOutDate) return toast.error('Please select dates');
    setLoading(true);
    try {
      const res = await roomService.searchAvailable(form);
      const data = res.data.data;
      setRooms(data);
      dispatch(setSearchParams(form));
      dispatch(setAvailableRooms(data));
      if (data.length === 0) toast('No rooms available for selected dates', { icon: '🔍' });
    } catch (err) {
      toast.error('Search failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleBook = (room) => {
    dispatch(setSelectedRoom(room));
    navigate(`/book/${room.roomId}`);
  };

  return (
    <div style={s.page}>
      <div style={s.container}>
        <h2 style={s.title}>Find Your Perfect Room</h2>

        {/* Search Form */}
        <form onSubmit={handleSearch} style={s.form}>
          <div style={s.formRow}>
            <div style={s.field}>
              <label style={s.label}>Check-In</label>
              <input type="date" style={s.input} value={form.checkInDate}
                min={new Date().toISOString().split('T')[0]}
                onChange={e => setForm({ ...form, checkInDate: e.target.value })} required />
            </div>
            <div style={s.field}>
              <label style={s.label}>Check-Out</label>
              <input type="date" style={s.input} value={form.checkOutDate}
                min={form.checkInDate || new Date().toISOString().split('T')[0]}
                onChange={e => setForm({ ...form, checkOutDate: e.target.value })} required />
            </div>
            <div style={s.field}>
              <label style={s.label}>Guests</label>
              <input type="number" style={s.input} value={form.guests} min={1} max={10}
                onChange={e => setForm({ ...form, guests: parseInt(e.target.value) })} />
            </div>
            <button type="submit" style={s.searchBtn} disabled={loading}>
              {loading ? '⏳ Searching…' : '🔍 Search'}
            </button>
          </div>
        </form>

        {/* Results */}
        {rooms.length > 0 && (
          <div>
            <h3 style={{ color: '#0D2B55', marginBottom: '1rem' }}>
              {rooms.length} Room{rooms.length !== 1 ? 's' : ''} Available
            </h3>
            <div style={s.grid}>
              {rooms.map(room => (
                <div key={room.roomId} style={s.card}>
                  <div style={s.cardImg}>🛏️</div>
                  <div style={s.cardBody}>
                    <div style={s.roomType}>{room.typeName}</div>
                    <div style={s.roomNum}>Room {room.roomNumber} · Floor {room.floor}</div>
                    <div style={s.amenities}>
                      {room.amenities?.slice(0, 4).map(a => (
                        <span key={a} style={s.tag}>{a}</span>
                      ))}
                    </div>
                    <div style={s.priceRow}>
                      <div>
                        <span style={s.price}>₹{room.pricePerNight?.toLocaleString()}</span>
                        <span style={s.perNight}>/night</span>
                      </div>
                      <div style={s.totalEst}>
                        Total: ₹{room.estimatedTotal?.toLocaleString()}
                        <span style={s.nights}> ({room.totalNights}n)</span>
                      </div>
                    </div>
                    <div style={s.capacity}>👥 Up to {room.capacity} guest{room.capacity !== 1 ? 's' : ''}</div>
                    <button onClick={() => handleBook(room)} style={s.bookBtn}>
                      Book Now →
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

const s = {
  page:      { background:'#F0F4F8', minHeight:'100vh', padding:'2rem 1rem' },
  container: { maxWidth:'1100px', margin:'0 auto' },
  title:     { color:'#0D2B55', fontSize:'1.8rem', marginBottom:'1.5rem', textAlign:'center' },
  form:      { background:'#fff', padding:'1.5rem', borderRadius:'10px', boxShadow:'0 2px 12px rgba(0,0,0,0.08)', marginBottom:'2rem' },
  formRow:   { display:'flex', gap:'1rem', alignItems:'flex-end', flexWrap:'wrap' },
  field:     { flex:1, minWidth:'140px' },
  label:     { display:'block', fontSize:'0.82rem', color:'#555', marginBottom:'0.3rem', fontWeight:600 },
  input:     { width:'100%', padding:'0.6rem 0.8rem', border:'1px solid #CBD5E0', borderRadius:'6px', fontSize:'0.95rem', boxSizing:'border-box' },
  searchBtn: { padding:'0.65rem 1.5rem', background:'#1565C0', color:'#fff', border:'none', borderRadius:'6px', cursor:'pointer', fontWeight:600, whiteSpace:'nowrap' },
  grid:      { display:'grid', gridTemplateColumns:'repeat(auto-fill, minmax(300px, 1fr))', gap:'1.5rem' },
  card:      { background:'#fff', borderRadius:'10px', overflow:'hidden', boxShadow:'0 2px 12px rgba(0,0,0,0.08)' },
  cardImg:   { height:'120px', background:'linear-gradient(135deg, #1565C0, #0D2B55)', display:'flex', alignItems:'center', justifyContent:'center', fontSize:'3rem' },
  cardBody:  { padding:'1.2rem' },
  roomType:  { fontSize:'1.1rem', fontWeight:700, color:'#0D2B55', marginBottom:'0.2rem' },
  roomNum:   { fontSize:'0.82rem', color:'#718096', marginBottom:'0.6rem' },
  amenities: { display:'flex', flexWrap:'wrap', gap:'0.3rem', marginBottom:'0.8rem' },
  tag:       { background:'#EBF8FF', color:'#2B6CB0', fontSize:'0.72rem', padding:'0.2rem 0.5rem', borderRadius:'4px' },
  priceRow:  { display:'flex', justifyContent:'space-between', alignItems:'baseline', marginBottom:'0.3rem' },
  price:     { fontSize:'1.3rem', fontWeight:700, color:'#1565C0' },
  perNight:  { fontSize:'0.8rem', color:'#718096' },
  totalEst:  { fontSize:'0.82rem', color:'#2D3748', fontWeight:600 },
  nights:    { color:'#718096', fontWeight:400 },
  capacity:  { fontSize:'0.82rem', color:'#718096', marginBottom:'1rem' },
  bookBtn:   { width:'100%', padding:'0.6rem', background:'#0D2B55', color:'#fff', border:'none', borderRadius:'6px', cursor:'pointer', fontWeight:600 },
};
