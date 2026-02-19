// src/pages/auth/LoginPage.js
import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useDispatch } from 'react-redux';
import { useForm } from 'react-hook-form';
import toast from 'react-hot-toast';
import { loginSuccess } from '../../store';
import { authService } from '../../services/api';

export default function LoginPage() {
  const { register, handleSubmit, formState: { errors } } = useForm();
  const [loading, setLoading] = useState(false);
  const dispatch  = useDispatch();
  const navigate  = useNavigate();

  const onSubmit = async (data) => {
    setLoading(true);
    try {
      const res = await authService.login(data);
      dispatch(loginSuccess(res.data.data));
      toast.success(`Welcome back, ${res.data.data.user.firstName}!`);
      const role = res.data.data.user.role;
      navigate(role === 'ADMIN' || role === 'RECEPTIONIST' ? '/admin' : '/');
    } catch (err) {
      toast.error(err.response?.data?.error?.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={s.page}>
      <div style={s.card}>
        <h2 style={s.title}>🔐 Sign In</h2>
        <form onSubmit={handleSubmit(onSubmit)}>
          <div style={s.field}>
            <label style={s.label}>Email</label>
            <input style={s.input}
              {...register('email', { required: 'Email is required', pattern: { value: /\S+@\S+\.\S+/, message: 'Invalid email' } })}
              type="email" placeholder="you@hotel.com" />
            {errors.email && <span style={s.err}>{errors.email.message}</span>}
          </div>
          <div style={s.field}>
            <label style={s.label}>Password</label>
            <input style={s.input}
              {...register('password', { required: 'Password required', minLength: { value: 6, message: 'Min 6 characters' } })}
              type="password" placeholder="••••••••" />
            {errors.password && <span style={s.err}>{errors.password.message}</span>}
          </div>
          <button style={s.btn} type="submit" disabled={loading}>
            {loading ? 'Signing in…' : 'Sign In'}
          </button>
        </form>
        <p style={s.foot}>Don't have an account? <Link to="/register" style={s.link}>Register</Link></p>
        <p style={s.hint}>Demo: admin@hotel.com / Admin@123</p>
      </div>
    </div>
  );
}

const s = {
  page:  { minHeight:'100vh', display:'flex', alignItems:'center', justifyContent:'center', background:'#F0F4F8' },
  card:  { background:'#fff', padding:'2.5rem', borderRadius:'12px', boxShadow:'0 4px 24px rgba(0,0,0,0.1)', width:'100%', maxWidth:'420px' },
  title: { textAlign:'center', color:'#0D2B55', marginBottom:'1.5rem' },
  field: { marginBottom:'1rem' },
  label: { display:'block', fontSize:'0.85rem', color:'#555', marginBottom:'0.3rem', fontWeight:600 },
  input: { width:'100%', padding:'0.65rem 0.9rem', border:'1px solid #CBD5E0', borderRadius:'6px', fontSize:'0.95rem', boxSizing:'border-box' },
  btn:   { width:'100%', padding:'0.75rem', background:'#1565C0', color:'#fff', border:'none', borderRadius:'6px', fontSize:'1rem', cursor:'pointer', marginTop:'0.5rem' },
  err:   { color:'#E53E3E', fontSize:'0.78rem', marginTop:'0.2rem', display:'block' },
  foot:  { textAlign:'center', marginTop:'1.2rem', fontSize:'0.88rem', color:'#666' },
  link:  { color:'#1565C0', textDecoration:'none', fontWeight:600 },
  hint:  { textAlign:'center', fontSize:'0.78rem', color:'#999', marginTop:'0.5rem' },
};
