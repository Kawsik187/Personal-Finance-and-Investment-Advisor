import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { UserPlusIcon, ArrowLeftIcon } from '@heroicons/react/24/outline';

export default function Register() {
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    password: '',
    mobile: '',
    dob: ''
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const response = await fetch('/api/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(formData)
      });

      const data = await response.json();

      if (data.success) {
        alert('Registration successful! Please sign in.');
        navigate('/login');
      } else {
        setError(data.message || 'Registration failed');
      }
    } catch (err) {
      setError('Connection error. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen font-sans bg-[#09090b] text-white flex items-center justify-center relative overflow-hidden py-12 px-4">
      {/* Background Gradients */}
      <div className="absolute top-[-20%] left-[-10%] w-[50%] h-[50%] bg-indigo-600/20 blur-[120px] rounded-full pointer-events-none"></div>
      <div className="absolute bottom-[-20%] right-[-10%] w-[50%] h-[50%] bg-fuchsia-600/20 blur-[120px] rounded-full pointer-events-none"></div>

      <div className="z-10 bg-white/[0.03] backdrop-blur-2xl border border-white/5 p-8 md:p-12 rounded-3xl shadow-2xl w-full max-w-lg animate-fade-in-up">
        <div className="flex flex-col items-center mb-8">
          <div className="w-16 h-16 rounded-2xl bg-gradient-to-tr from-indigo-500 to-fuchsia-500 flex items-center justify-center shadow-[0_0_30px_rgba(99,102,241,0.5)] mb-6">
            <UserPlusIcon className="w-10 h-10 text-white" />
          </div>
          <h1 className="text-3xl font-display font-black tracking-tight text-transparent bg-clip-text bg-gradient-to-r from-white to-gray-400">Create Account</h1>
          <p className="text-gray-400 mt-2 font-medium">Join MoneyX Pro today</p>
        </div>

        {error && (
          <div className="mb-6 p-4 bg-red-500/10 border border-red-500/20 rounded-xl text-red-400 text-sm font-medium text-center">
            {error}
          </div>
        )}

        <form onSubmit={handleRegister} className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div className="md:col-span-2">
            <label className="block text-sm font-semibold mb-2 text-gray-300">Full Name</label>
            <input 
              name="name"
              type="text" 
              required 
              value={formData.name}
              onChange={handleChange}
              className="w-full bg-[#09090b]/50 border border-white/10 rounded-xl p-3 outline-none focus:border-indigo-400 focus:ring-1 focus:ring-indigo-400 transition-all placeholder:text-gray-600"
              placeholder="John Doe"
            />
          </div>
          
          <div className="md:col-span-2">
            <label className="block text-sm font-semibold mb-2 text-gray-300">Email Address</label>
            <input 
              name="email"
              type="email" 
              required 
              value={formData.email}
              onChange={handleChange}
              className="w-full bg-[#09090b]/50 border border-white/10 rounded-xl p-3 outline-none focus:border-indigo-400 focus:ring-1 focus:ring-indigo-400 transition-all placeholder:text-gray-600"
              placeholder="you@email.com"
            />
          </div>

          <div>
            <label className="block text-sm font-semibold mb-2 text-gray-300">Password</label>
            <input 
              name="password"
              type="password" 
              required 
              value={formData.password}
              onChange={handleChange}
              className="w-full bg-[#09090b]/50 border border-white/10 rounded-xl p-3 outline-none focus:border-indigo-400 focus:ring-1 focus:ring-indigo-400 transition-all placeholder:text-gray-600"
              placeholder="••••••••"
            />
          </div>

          <div>
            <label className="block text-sm font-semibold mb-2 text-gray-300">Mobile Number</label>
            <input 
              name="mobile"
              type="tel" 
              required 
              value={formData.mobile}
              onChange={handleChange}
              className="w-full bg-[#09090b]/50 border border-white/10 rounded-xl p-3 outline-none focus:border-indigo-400 focus:ring-1 focus:ring-indigo-400 transition-all placeholder:text-gray-600"
              placeholder="1234567890"
            />
          </div>

          <div className="md:col-span-2">
            <label className="block text-sm font-semibold mb-2 text-gray-300">Date of Birth</label>
            <input 
              name="dob"
              type="date" 
              required 
              value={formData.dob}
              onChange={handleChange}
              className="w-full bg-[#09090b]/50 border border-white/10 rounded-xl p-3 outline-none focus:border-indigo-400 focus:ring-1 focus:ring-indigo-400 transition-all placeholder:text-gray-600"
            />
            <p className="text-xs text-gray-500 mt-1">You must be at least 18 years old.</p>
          </div>

          <button 
            type="submit" 
            disabled={loading}
            className="md:col-span-2 w-full py-4 mt-6 bg-gradient-to-r from-indigo-500 to-fuchsia-600 hover:from-indigo-400 hover:to-fuchsia-500 rounded-xl shadow-[0_0_20px_rgba(99,102,241,0.4)] transition-all font-bold tracking-wide text-lg text-white hover:-translate-y-1 active:scale-[0.98] disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {loading ? 'Creating Account...' : 'Sign Up'}
          </button>
        </form>

        <div className="mt-8 text-center text-gray-400">
          <p className="font-medium">
            Already have an account?{' '}
            <Link to="/login" className="text-indigo-400 hover:text-indigo-300 font-bold transition-colors">
              Sign In
            </Link>
          </p>
        </div>

        <Link to="/login" className="mt-6 flex items-center justify-center gap-2 text-sm text-gray-500 hover:text-white transition-colors group">
          <ArrowLeftIcon className="w-4 h-4 group-hover:-translate-x-1 transition-transform" />
          Back to login
        </Link>
      </div>
    </div>
  );
}
