// src/pages/admin/AdminDashboard.js
import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { dashboardService } from '../../services/api';
import toast from 'react-hot-toast';

export default function AdminDashboard() {
  const [stats,   setStats]   = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    dashboardService.get()
      .then(r => setStats(r.data.data))
      .catch(() => toast.error('Failed to load dashboard'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div style={s.loading}>Loading dashboard…</div>;

  const cards = [
    { label: 'Total Rooms',        value: stats?.totalRooms,                icon: '🏨', color: '#1565C0' },
    { label: 'Occupied',           value: stats?.occupiedRooms,             icon: '🔴', color: '#C62828' },
    { label: 'Available',          value: stats?.availableRooms,            icon: '🟢', color: '#2E7D32' },
    { label: "Today's Check-Ins",  value: stats?.todayCheckIns,             icon: '📥', color: '#E65100' },
    { label: "Today's Check-Outs", value: stats?.todayCheckOuts,            icon: '📤', color: '#4527A0' },
    { label: 'Pending Housekeeping', value: stats?.pendingHousekeepingTasks, icon: '🧹', color: '#00695C' },
  ];

  const quickLinks = [
    { to: '/admin/rooms',    label: '🏠 Manage Rooms',    desc: 'Add, edit, view all rooms' },
    { to: '/admin/bookings', label: '📋 Manage Bookings', desc: 'Check-in, check-out, cancel' },
    { to: '/search',         label: '🔍 Search Rooms',    desc: 'Room availability lookup' },
  ];

  return (
    <div style={s.page}>
      <div style={s.container}>
        <div style={s.header}>
          <h1 style={s.title}>Admin Dashboard</h1>
          <p style={s.sub}>Welcome back! Here's today's overview.</p>
        </div>

        {/* Stats Grid */}
        <div style={s.grid}>
          {cards.map(c => (
            <div key={c.label} style={{ ...s.card, borderTop: `4px solid ${c.color}` }}>
              <div style={s.icon}>{c.icon}</div>
              <div style={{ ...s.val, color: c.color }}>{c.value ?? '–'}</div>
              <div style={s.lbl}>{c.label}</div>
            </div>
          ))}
        </div>

        {/* Quick Links */}
        <h2 style={s.sectionTitle}>Quick Actions</h2>
        <div style={s.linkGrid}>
          {quickLinks.map(l => (
            <Link key={l.to} to={l.to} style={s.linkCard}>
              <div style={s.linkLabel}>{l.label}</div>
              <div style={s.linkDesc}>{l.desc}</div>
            </Link>
          ))}
        </div>
      </div>
    </div>
  );
}

const s = {
  page:        { background:'#F0F4F8', minHeight:'100vh', padding:'2rem 1rem' },
  container:   { maxWidth:'1100px', margin:'0 auto' },
  loading:     { textAlign:'center', padding:'4rem', color:'#718096' },
  header:      { marginBottom:'2rem' },
  title:       { color:'#0D2B55', fontSize:'1.8rem', margin:0 },
  sub:         { color:'#718096', marginTop:'0.4rem' },
  grid:        { display:'grid', gridTemplateColumns:'repeat(auto-fill, minmax(180px, 1fr))', gap:'1.2rem', marginBottom:'2.5rem' },
  card:        { background:'#fff', borderRadius:'10px', padding:'1.5rem 1.2rem', boxShadow:'0 2px 8px rgba(0,0,0,0.08)', textAlign:'center' },
  icon:        { fontSize:'2rem', marginBottom:'0.5rem' },
  val:         { fontSize:'2rem', fontWeight:800, marginBottom:'0.3rem' },
  lbl:         { fontSize:'0.82rem', color:'#718096', fontWeight:600 },
  sectionTitle:{ color:'#0D2B55', marginBottom:'1rem', fontSize:'1.1rem' },
  linkGrid:    { display:'grid', gridTemplateColumns:'repeat(auto-fill, minmax(220px, 1fr))', gap:'1rem' },
  linkCard:    { background:'#fff', padding:'1.3rem 1.5rem', borderRadius:'10px', boxShadow:'0 2px 8px rgba(0,0,0,0.08)', textDecoration:'none', borderLeft:'4px solid #1565C0', display:'block' },
  linkLabel:   { color:'#0D2B55', fontWeight:700, marginBottom:'0.3rem' },
  linkDesc:    { color:'#718096', fontSize:'0.82rem' },
};
