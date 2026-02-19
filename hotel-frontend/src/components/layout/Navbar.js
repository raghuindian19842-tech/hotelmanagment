// src/components/layout/Navbar.js
import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { logout } from '../../store';

export default function Navbar() {
  const dispatch  = useDispatch();
  const navigate  = useNavigate();
  const { user }  = useSelector(s => s.auth);

  const handleLogout = () => {
    dispatch(logout());
    navigate('/login');
  };

  const isAdmin = user?.role === 'ADMIN' || user?.role === 'RECEPTIONIST';

  return (
    <nav style={styles.nav}>
      <div style={styles.brand}>
        <Link to="/" style={styles.brandLink}>🏨 HotelMS</Link>
      </div>
      <div style={styles.links}>
        <Link to="/search" style={styles.link}>Search Rooms</Link>
        {user ? (
          <>
            <Link to="/my-bookings" style={styles.link}>My Bookings</Link>
            {isAdmin && <Link to="/admin" style={styles.link}>Admin</Link>}
            <span style={styles.username}>Hi, {user.firstName}</span>
            <button onClick={handleLogout} style={styles.btn}>Logout</button>
          </>
        ) : (
          <>
            <Link to="/login"    style={styles.link}>Login</Link>
            <Link to="/register" style={styles.linkBtn}>Register</Link>
          </>
        )}
      </div>
    </nav>
  );
}

const styles = {
  nav:       { display:'flex', justifyContent:'space-between', alignItems:'center', padding:'0.8rem 2rem', background:'#0D2B55', color:'#fff', boxShadow:'0 2px 8px rgba(0,0,0,0.3)', position:'sticky', top:0, zIndex:100 },
  brand:     { fontSize:'1.3rem', fontWeight:700 },
  brandLink: { color:'#fff', textDecoration:'none' },
  links:     { display:'flex', alignItems:'center', gap:'1.2rem' },
  link:      { color:'#cce5ff', textDecoration:'none', fontSize:'0.9rem' },
  linkBtn:   { color:'#fff', background:'#1565C0', padding:'0.4rem 1rem', borderRadius:'4px', textDecoration:'none', fontSize:'0.9rem' },
  username:  { color:'#90CAF9', fontSize:'0.9rem' },
  btn:       { background:'transparent', border:'1px solid #90CAF9', color:'#90CAF9', padding:'0.35rem 0.9rem', borderRadius:'4px', cursor:'pointer', fontSize:'0.9rem' },
};
