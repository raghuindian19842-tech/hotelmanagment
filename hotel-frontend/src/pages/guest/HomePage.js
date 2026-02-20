import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../services/api';

export default function HomePage() {
  const [featured, setFeatured] = useState([]);

  useEffect(() => {
    const loadFeatured = async () => {
      try {
        const res = await api.get('/rooms?pageSize=6');
        setFeatured(res.data.content || []);
      } catch (error) {
        console.error('Failed to load featured rooms', error);
      }
    };
    loadFeatured();
  }, []);

  return (
    <div className="home-page">
      <div className="hero-section">
        <h1>Welcome to Hotel Management System</h1>
        <p>Experience luxury and comfort</p>
        <Link to="/search" className="cta-button">Search Rooms</Link>
      </div>

      <div className="featured-rooms">
        <h2>Featured Rooms</h2>
        <div className="rooms-grid">
          {featured.map(room => (
            <div key={room.id} className="room-card">
              <h3>{room.roomType}</h3>
              <p>${room.pricePerNight}/night</p>
              <Link to="/search">View Details</Link>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
