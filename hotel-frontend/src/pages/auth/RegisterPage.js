import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import * as yup from 'yup';
import toast from 'react-hot-toast';
import api from '../../services/api';

const schema = yup.object({
  firstName: yup.string().required('First name is required'),
  lastName: yup.string().required('Last name is required'),
  email: yup.string().email('Invalid email').required('Email is required'),
  password: yup.string().min(6, 'Password must be at least 6 characters').required('Password is required'),
  confirmPassword: yup.string().oneOf([yup.ref('password')], 'Passwords must match')
});

export default function RegisterPage() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const { register, handleSubmit, formState: { errors } } = useForm({ resolver: yupResolver(schema) });

  const onSubmit = async (data) => {
    try {
      setLoading(true);
      await api.post('/auth/register', {
        firstName: data.firstName,
        lastName: data.lastName,
        email: data.email,
        password: data.password
      });
      toast.success('Registration successful! Please login.');
      navigate('/login');
    } catch (error) {
      toast.error(error.response?.data?.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <form onSubmit={handleSubmit(onSubmit)}>
        <h2>Register</h2>
        
        <input {...register('firstName')} placeholder="First Name" />
        {errors.firstName && <p className="error">{errors.firstName.message}</p>}

        <input {...register('lastName')} placeholder="Last Name" />
        {errors.lastName && <p className="error">{errors.lastName.message}</p>}

        <input {...register('email')} type="email" placeholder="Email" />
        {errors.email && <p className="error">{errors.email.message}</p>}

        <input {...register('password')} type="password" placeholder="Password" />
        {errors.password && <p className="error">{errors.password.message}</p>}

        <input {...register('confirmPassword')} type="password" placeholder="Confirm Password" />
        {errors.confirmPassword && <p className="error">{errors.confirmPassword.message}</p>}

        <button type="submit" disabled={loading}>{loading ? 'Registering...' : 'Register'}</button>
        
        <p>Already have an account? <Link to="/login">Login here</Link></p>
      </form>
    </div>
  );
}
