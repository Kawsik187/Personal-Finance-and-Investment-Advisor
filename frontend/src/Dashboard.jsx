import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import {
  BuildingLibraryIcon,
  TagIcon,
  UsersIcon,
  HomeModernIcon,
  CalendarDaysIcon,
  PlusCircleIcon,
  CurrencyDollarIcon,
  BanknotesIcon,
  Squares2X2Icon,
  SparklesIcon,
  PencilSquareIcon,
  TrashIcon,
  ArrowRightOnRectangleIcon,
  ChartBarIcon
} from '@heroicons/react/24/outline';


const API_BASE = '/api/mmex';

function Dashboard() {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('accounts');
  const [data, setData] = useState({
    accounts: [],
    categories: [],
    payees: [],
    assets: [],
    scheduled: [],
    transactions: []
  });

  const [loading, setLoading] = useState(false);

  // Forms state
  const [showAddForm, setShowAddForm] = useState(false);
  const [formData, setFormData] = useState({});
  const [editId, setEditId] = useState(null);

  // AI Chat State
  const [aiPrompt, setAiPrompt] = useState('');
  const [aiResponse, setAiResponse] = useState('');
  const [aiLoading, setAiLoading] = useState(false);

  const [userId, setUserId] = useState(localStorage.getItem('userId') || 1);

  useEffect(() => {
    const storedUserId = localStorage.getItem('userId');
    if (!storedUserId) {
      navigate('/login');
    } else {
      setUserId(storedUserId);
    }
  }, []);

  const getCurrencySymbol = (currencyCode) => {
    switch (currencyCode) {
      case 'USD': case 'CAD': case 'AUD': return '$';
      case 'EUR': return '€';
      case 'GBP': return '£';
      case 'INR': return '₹';
      default: return '$';
    }
  };

  const fetchData = async (tab) => {
    setLoading(true);
    try {
      let endpoint = tab;
      if (tab === 'scheduled') endpoint = 'scheduled-transactions';
      if (tab === 'networth') endpoint = 'predict-net-worth';
      const res = await axios.get(`${API_BASE}/${endpoint}?userId=${userId}`);
      setData(prev => ({ ...prev, [tab]: res.data }));
    } catch (err) {
      console.error("Error fetching data:", err);
    } finally {
      setLoading(false);
    }
  };

  const fetchAllRelations = async () => {
    try {
      const [acc, cat, pay] = await Promise.all([
        axios.get(`${API_BASE}/accounts?userId=${userId}`),
        axios.get(`${API_BASE}/categories?userId=${userId}`),
        axios.get(`${API_BASE}/payees?userId=${userId}`)
      ]);
      setData(prev => ({
        ...prev,
        accounts: acc.data,
        categories: cat.data,
        payees: pay.data
      }));
    } catch (err) {
      console.error("Error fetching relations", err);
    }
  };

  useEffect(() => {
    if (activeTab === 'transactions' || activeTab === 'scheduled') {
      fetchAllRelations();
    }
    if (activeTab !== 'networth') {
        fetchData(activeTab);
    }
    setShowAddForm(false);
    setFormData({});
    setEditId(null);
  }, [activeTab]);

  const handleInputChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    let endpoint = activeTab;
    if (activeTab === 'scheduled') endpoint = 'scheduled-transactions';

    const payload = { ...formData, userId };

    // Type conversions
    if (activeTab === 'accounts' || activeTab === 'assets' || activeTab === 'transactions') {
      if (payload.balance) payload.balance = parseFloat(payload.balance);
      if (payload.value) payload.value = parseFloat(payload.value);
      if (payload.amount) payload.amount = parseFloat(payload.amount);
      if (payload.accountId) payload.accountId = parseInt(payload.accountId);
      if (payload.categoryId) payload.categoryId = parseInt(payload.categoryId);
      if (payload.payeeId) payload.payeeId = parseInt(payload.payeeId);
    }

    try {
      if (editId) {
        await axios.put(`${API_BASE}/${endpoint}/${editId}`, payload);
        alert('Updated successfully!');
      } else {
        await axios.post(`${API_BASE}/${endpoint}`, payload);
        alert('Added successfully!');
      }
      setShowAddForm(false);
      setFormData({});
      setEditId(null);
      fetchData(activeTab);
    } catch (err) {
      console.error(err);
      alert('Error saving entry');
    }
  };

  const handleEdit = (item) => {
    let id = null;
    switch (activeTab) {
      case 'accounts': id = item.accountId; break;
      case 'categories': id = item.categoryId; break;
      case 'payees': id = item.payeeId; break;
      case 'assets': id = item.assetId; break;
      case 'scheduled': id = item.scheduleId; break;
      case 'transactions': id = item.transactionId; break;
    }
    setEditId(id);
    setFormData(item);
    setShowAddForm(true);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleDelete = async (item) => {
    let id = null;
    switch (activeTab) {
      case 'accounts': id = item.accountId; break;
      case 'categories': id = item.categoryId; break;
      case 'payees': id = item.payeeId; break;
      case 'assets': id = item.assetId; break;
      case 'scheduled': id = item.scheduleId; break;
      case 'transactions': id = item.transactionId; break;
    }

    if (!window.confirm("Are you sure you want to delete this record?")) return;

    let endpoint = activeTab;
    if (activeTab === 'scheduled') endpoint = 'scheduled-transactions';

    try {
      await axios.delete(`${API_BASE}/${endpoint}/${id}`);
      fetchData(activeTab);
    } catch (error) {
      console.error(error);
      alert('Failed to delete record');
    }
  };

  const tabs = [
    { id: 'accounts', name: 'Accounts', icon: BuildingLibraryIcon },
    { id: 'categories', name: 'Categories', icon: TagIcon },
    { id: 'payees', name: 'Payees', icon: UsersIcon },
    { id: 'assets', name: 'Assets', icon: HomeModernIcon },
    { id: 'scheduled', name: 'Scheduled', icon: CalendarDaysIcon },
    { id: 'transactions', name: 'Transactions', icon: BanknotesIcon },
    { id: 'investments', name: 'Investments', icon: ChartBarIcon, custom: true },
    { id: 'networth', name: 'Net Worth AI', icon: ChartBarIcon }
  ];

  return (
    <div className="min-h-screen font-sans bg-[#09090b] text-white flex flex-col md:flex-row relative overflow-hidden pb-20 md:pb-0">
      {/* Dynamic Background Gradients */}
      <div className="absolute top-[-10%] left-[-10%] w-[40%] h-[40%] bg-indigo-600/20 blur-[120px] rounded-full pointer-events-none"></div>
      <div className="absolute bottom-[-10%] right-[-10%] w-[40%] h-[40%] bg-fuchsia-600/20 blur-[120px] rounded-full pointer-events-none"></div>

      {/* Desktop Sidebar */}
      <div className="hidden md:flex w-72 bg-white/[0.02] backdrop-blur-2xl border-r border-white/5 p-6 flex-col relative z-20">
        <div className="flex items-center gap-3 mb-10 text-2xl font-extrabold font-display text-transparent bg-clip-text bg-gradient-to-r from-indigo-400 to-cyan-400 tracking-wide">
          <CurrencyDollarIcon className="w-8 h-8 text-indigo-400" />
          <span>MoneyX Pro</span>
        </div>
        <nav className="flex-1 space-y-2">
          {tabs.map(tab => {
            const IconComponent = tab.icon;
            const active = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                onClick={() => {
                  if (tab.custom) {
                    window.location.href = `/${tab.id}`;
                  } else {
                    setActiveTab(tab.id);
                  }
                }}
                className={`w-full flex items-center gap-3 px-4 py-3 rounded-xl transition-all duration-300 ${active
                  ? 'bg-gradient-to-r from-emerald-500/20 to-emerald-600/20 text-white shadow-[0_0_15px_rgba(255,255,255,0.05)] font-semibold border border-white/10'
                  : 'hover:bg-white/5 text-gray-400 hover:text-white border border-transparent'
                  }`}
              >
                <IconComponent className={`w-6 h-6 ${active ? 'text-emerald-400' : ''}`} />
                <span className="text-sm tracking-wide">{tab.name}</span>
              </button>
            );
          })}
        </nav>
        
        <div className="mt-8 border-t border-white/10 pt-6">
          <button
            onClick={() => window.location.href = '/login'}
            className="w-full flex items-center justify-center gap-3 px-4 py-3 rounded-xl hover:bg-red-500/10 text-red-400 border border-transparent hover:border-red-500/30 transition-all duration-300 font-semibold"
          >
            <ArrowRightOnRectangleIcon className="w-6 h-6" />
            <span className="text-sm tracking-wide">Sign Out</span>
          </button>
        </div>
      </div>

      {/* Mobile Header */}
      <div className="md:hidden flex items-center justify-between p-6 bg-[#09090b]/60 backdrop-blur-2xl border-b border-white/5 relative z-20 sticky top-0 shadow-lg">
        <div className="flex items-center gap-2 text-xl font-extrabold font-display text-transparent bg-clip-text bg-gradient-to-r from-indigo-400 to-cyan-400">
          <CurrencyDollarIcon className="w-6 h-6 text-indigo-400" />
          <span>MoneyX Pro</span>
        </div>
        <div className="flex gap-3">
          <div className="w-8 h-8 rounded-full bg-gradient-to-tr from-indigo-500 to-fuchsia-500 shadow-[0_0_15px_rgba(99,102,241,0.5)] border border-white/20 animate-pulse"></div>
        </div>
      </div>

      {/* Mobile Bottom Navigation */}
      <div className="md:hidden fixed bottom-0 left-0 right-0 h-20 bg-[#09090b]/90 backdrop-blur-xl border-t border-white/10 z-50 flex items-center justify-around px-2 pb-2 shadow-[0_-10px_40px_rgba(0,0,0,0.8)] rounded-t-3xl">
        {tabs.slice(0, 5).map(tab => {
          const IconComponent = tab.icon;
          const active = activeTab === tab.id;
          return (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`flex flex-col items-center gap-1 p-2 rounded-xl transition-all duration-300 relative ${active ? 'text-emerald-400 scale-110' : 'text-gray-500 hover:text-gray-300'
                }`}
            >
              {active && <span className="absolute -top-3 w-1 h-1 bg-emerald-400 rounded-full shadow-[0_0_10px_rgba(16,185,129,1)]"></span>}
              <IconComponent className={`w-6 h-6 ${active ? 'drop-shadow-[0_0_8px_rgba(16,185,129,0.5)]' : ''}`} />
              <span className="text-[10px] font-medium tracking-tight truncate w-14 text-center">{tab.name}</span>
            </button>
          );
        })}
      </div>

      {/* Main Content */}
      <div className="flex-1 p-6 md:p-10 overflow-y-auto scroll-smooth custom-scrollbar relative z-10 w-full">
        
        {/* Quick Actions / First Layout Buttons */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-10">
            <button 
                onClick={() => { setActiveTab('transactions'); setShowAddForm(true); }}
                className="flex items-center justify-between p-4 bg-white/5 border border-white/10 rounded-2xl hover:bg-white/10 transition-all group"
            >
                <div className="flex items-center gap-3">
                    <div className="p-2 bg-emerald-500/20 rounded-lg text-emerald-400 group-hover:bg-emerald-500/40 transition-colors">
                        <BanknotesIcon className="w-6 h-6" />
                    </div>
                    <span className="font-bold text-gray-200">Add Transaction</span>
                </div>
                <PlusCircleIcon className="w-5 h-5 text-gray-500" />
            </button>
            <button 
                onClick={() => { navigate('/investments'); }}
                className="flex items-center justify-between p-4 bg-white/5 border border-white/10 rounded-2xl hover:bg-white/10 transition-all group"
            >
                <div className="flex items-center gap-3">
                    <div className="p-2 bg-emerald-500/20 rounded-lg text-emerald-400 group-hover:bg-emerald-500/40 transition-colors">
                        <ChartBarIcon className="w-6 h-6" />
                    </div>
                    <span className="font-bold text-gray-200">Add Investment</span>
                </div>
                <PlusCircleIcon className="w-5 h-5 text-gray-500" />
            </button>
        </div>

        <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-10 relative z-10 gap-4">
          <div>
            <h1 className="text-3xl md:text-5xl font-black font-display capitalize tracking-tight text-transparent bg-clip-text bg-gradient-to-r from-white via-gray-200 to-gray-500">
              {activeTab} Workspace
            </h1>
            <p className="text-gray-400 text-sm md:text-base mt-2 font-medium">Manage and review your {activeTab} data efficiently.</p>
          </div>
          {activeTab !== 'advisor' && (
            <button
              onClick={() => {
                setShowAddForm(!showAddForm);
                if (showAddForm) {
                  setFormData({});
                  setEditId(null);
                }
              }}
              className="flex w-full md:w-auto items-center justify-center gap-2 px-6 py-3 md:py-3.5 bg-gradient-to-r from-emerald-500 to-emerald-600 hover:from-emerald-400 hover:to-emerald-500 rounded-2xl shadow-[0_0_20px_rgba(16,185,129,0.3)] transition-all font-semibold border border-emerald-400/50 hover:scale-[1.02] active:scale-[0.98]"
            >
              <PlusCircleIcon className="w-6 h-6" />
              {showAddForm ? 'Cancel Editor' : `Add ${activeTab.slice(0, activeTab === 'categories' ? undefined : -1)}`}
            </button>
          )}
        </div>

        {/* Dynamic Add Form */}
        {showAddForm && (
          <div className="bg-[#18181b]/80 backdrop-blur-xl rounded-3xl p-8 mb-8 border border-white/10 shadow-2xl animate-fade-in-down relative z-10">
            <h2 className="text-2xl font-display font-bold mb-6 text-indigo-300">
              {editId ? `Edit ${activeTab.slice(0, -1)}` : `Create New ${activeTab.slice(0, activeTab === 'categories' ? undefined : -1)}`}
            </h2>
            <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-2 gap-6">

              {activeTab === 'accounts' && (
                <>
                  <div><label className="block text-sm mb-1 text-gray-300">Account Name</label><input required className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="accountName" value={formData.accountName || ''} onChange={handleInputChange} /></div>
                  <div><label className="block text-sm mb-1 text-gray-300">Account Type</label><input required className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="accountType" value={formData.accountType || ''} placeholder="Checking, Savings..." onChange={handleInputChange} /></div>
                  <div><label className="block text-sm mb-1 text-gray-300">Initial Balance</label><input required type="number" step="0.01" className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="balance" value={formData.balance || ''} onChange={handleInputChange} /></div>
                  <div><label className="block text-sm mb-1 text-gray-300">Currency</label>
                    <select required className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="currency" value={formData.currency || ''} onChange={handleInputChange}>
                      <option value="">Select Currency...</option>
                      <option value="USD">$ (USD)</option>
                      <option value="EUR">€ (EUR)</option>
                      <option value="GBP">£ (GBP)</option>
                      <option value="INR">₹ (INR)</option>
                      <option value="CAD">$ (CAD)</option>
                      <option value="AUD">$ (AUD)</option>
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Bank Name</label><input className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="bankName" value={formData.bankName || ''} placeholder="Chase, Wells Fargo" onChange={handleInputChange} /></div>
                </>
              )}

              {activeTab === 'categories' && (
                <>
                  <div><label className="block text-sm mb-1 text-gray-300">Category Name</label><input required className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="name" value={formData.name || ''} onChange={handleInputChange} /></div>
                  <div><label className="block text-sm mb-1 text-gray-300">Type</label>
                    <select required className="w-full bg-indigo-900 border border-white/10 rounded-lg p-3 outline-none" name="type" value={formData.type || ''} onChange={handleInputChange}>
                      <option value="">Select...</option>
                      <option value="Income">Income</option>
                      <option value="Expense">Expense</option>
                    </select>
                  </div>
                </>
              )}

              {activeTab === 'payees' && (
                <>
                  <div><label className="block text-sm mb-1 text-gray-300">Payee Name</label><input required className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="name" value={formData.name || ''} onChange={handleInputChange} /></div>
                  <div><label className="block text-sm mb-1 text-gray-300">Notes</label><input className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="notes" value={formData.notes || ''} onChange={handleInputChange} /></div>
                </>
              )}

              {activeTab === 'assets' && (
                <>
                  <div><label className="block text-sm mb-1 text-gray-300">Asset Name</label><input required className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="assetName" value={formData.assetName || ''} onChange={handleInputChange} /></div>
                  <div><label className="block text-sm mb-1 text-gray-300">Asset Type</label><input required className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="assetType" value={formData.assetType || ''} placeholder="Property, Vehicle" onChange={handleInputChange} /></div>
                  <div><label className="block text-sm mb-1 text-gray-300">Value</label><input required type="number" step="0.01" className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="value" value={formData.value || ''} onChange={handleInputChange} /></div>
                  <div><label className="block text-sm mb-1 text-gray-300">Currency</label>
                    <select className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="currency" value={formData.currency || ''} onChange={handleInputChange}>
                      <option value="">Select Currency...</option>
                      <option value="USD">$ (USD)</option>
                      <option value="EUR">€ (EUR)</option>
                      <option value="GBP">£ (GBP)</option>
                      <option value="INR">₹ (INR)</option>
                      <option value="CAD">$ (CAD)</option>
                      <option value="AUD">$ (AUD)</option>
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Purchase Date (YYYY-MM-DD)</label><input type="date" className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="purchaseDate" value={formData.purchaseDate || ''} onChange={handleInputChange} /></div>
                </>
              )}

              {activeTab === 'transactions' && (
                <>
                  <div><label className="block text-sm mb-1 text-gray-300">Account</label>
                    <select required className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="accountId" value={formData.accountId || ''} onChange={handleInputChange}>
                      <option value="">Select Account...</option>
                      {data.accounts.map(a => <option key={a.accountId} value={a.accountId}>{a.accountName}</option>)}
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Category</label>
                    <select required className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="categoryId" value={formData.categoryId || ''} onChange={handleInputChange}>
                      <option value="">Select Category...</option>
                      {data.categories.map(c => <option key={c.categoryId} value={c.categoryId}>{c.name}</option>)}
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Payee</label>
                    <select required className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="payeeId" value={formData.payeeId || ''} onChange={handleInputChange}>
                      <option value="">Select Payee...</option>
                      {data.payees.map(p => <option key={p.payeeId} value={p.payeeId}>{p.name}</option>)}
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Amount</label><input required type="number" step="0.01" className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="amount" value={formData.amount || ''} onChange={handleInputChange} /></div>
                  <div><label className="block text-sm mb-1 text-gray-300">Type</label>
                    <select required className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none" name="type" value={formData.type || ''} onChange={handleInputChange}>
                      <option value="">Select...</option>
                      <option value="Income">Income</option>
                      <option value="Expense">Expense</option>
                      <option value="Transfer">Transfer</option>
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Currency</label>
                    <select className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="currency" value={formData.currency || ''} onChange={handleInputChange}>
                      <option value="">Select Currency...</option>
                      <option value="USD">$ (USD)</option>
                      <option value="EUR">€ (EUR)</option>
                      <option value="GBP">£ (GBP)</option>
                      <option value="INR">₹ (INR)</option>
                      <option value="CAD">$ (CAD)</option>
                      <option value="AUD">$ (AUD)</option>
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Date (YYYY-MM-DD)</label><input type="date" className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="date" value={formData.date || ''} onChange={handleInputChange} /></div>
                </>
              )}

              {activeTab === 'scheduled' && (
                <>
                  <div><label className="block text-sm mb-1 text-gray-300">Account</label>
                    <select required className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="accountId" value={formData.accountId || ''} onChange={handleInputChange}>
                      <option value="">Select Account...</option>
                      {data.accounts.map(a => <option key={a.accountId} value={a.accountId}>{a.accountName}</option>)}
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Category</label>
                    <select required className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="categoryId" value={formData.categoryId || ''} onChange={handleInputChange}>
                      <option value="">Select Category...</option>
                      {data.categories.map(c => <option key={c.categoryId} value={c.categoryId}>{c.name}</option>)}
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Payee</label>
                    <select required className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="payeeId" value={formData.payeeId || ''} onChange={handleInputChange}>
                      <option value="">Select Payee...</option>
                      {data.payees.map(p => <option key={p.payeeId} value={p.payeeId}>{p.name}</option>)}
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Amount</label><input required type="number" step="0.01" className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="amount" value={formData.amount || ''} onChange={handleInputChange} /></div>
                  <div><label className="block text-sm mb-1 text-gray-300">Type</label>
                    <select required className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none" name="type" value={formData.type || ''} onChange={handleInputChange}>
                      <option value="">Select...</option>
                      <option value="Income">Income</option>
                      <option value="Expense">Expense</option>
                      <option value="Transfer">Transfer</option>
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Frequency</label>
                    <select required className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="frequency" value={formData.frequency || ''} onChange={handleInputChange}>
                      <option value="">Select Frequency...</option>
                      <option value="Daily">Daily</option>
                      <option value="Weekly">Weekly</option>
                      <option value="Monthly">Monthly</option>
                      <option value="Yearly">Yearly</option>
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Currency</label>
                    <select className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="currency" value={formData.currency || ''} onChange={handleInputChange}>
                      <option value="">Select Currency...</option>
                      <option value="USD">$ (USD)</option>
                      <option value="EUR">€ (EUR)</option>
                      <option value="GBP">£ (GBP)</option>
                      <option value="INR">₹ (INR)</option>
                      <option value="CAD">$ (CAD)</option>
                      <option value="AUD">$ (AUD)</option>
                    </select>
                  </div>
                  <div><label className="block text-sm mb-1 text-gray-300">Next Due Date (YYYY-MM-DD)</label><input type="date" className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-indigo-400" name="nextDueDate" value={formData.nextDueDate || ''} onChange={handleInputChange} /></div>
                </>
              )}

              <div className="md:col-span-2 mt-4">
                <button type="submit" className="px-8 py-3 bg-white text-black hover:bg-gray-200 rounded-xl shadow-[0_0_20px_rgba(255,255,255,0.2)] transition-all font-bold tracking-wide w-full md:w-auto">
                  Save Record
                </button>
              </div>
            </form>
          </div>
        )}

          {/* Data List grid */}
          {loading ? (
          <div className="flex justify-center items-center h-64">
            <div className="animate-spin rounded-full h-16 w-16 border-t-2 border-b-2 border-indigo-400"></div>
          </div>
        ) : activeTab !== 'networth' && data[activeTab] && data[activeTab].length === 0 ? (
          <div className="flex flex-col items-center justify-center p-20 bg-white/5 rounded-3xl border border-white/10 border-dashed relative z-10">
            <Squares2X2Icon className="w-16 h-16 text-white/20 mb-4" />
            <p className="text-xl text-white/50">No {activeTab} found. Start by adding one!</p>
          </div>
        ) : activeTab !== 'networth' && data[activeTab] && data[activeTab].length > 0 ? (
          <div className="grid grid-cols-1 lg:grid-cols-2 xl:grid-cols-3 gap-6 relative z-10">
            {data[activeTab].map((item, idx) => (
              <div key={idx} className="bg-white/[0.03] backdrop-blur-md border border-white/5 p-6 rounded-3xl hover:bg-white/[0.06] hover:border-white/10 transition-all duration-300 shadow-xl hover:-translate-y-1 group relative">

                {activeTab === 'accounts' && (
                  <>
                    <div className="flex justify-between items-start mb-4">
                      <h3 className="text-xl font-display font-bold text-gray-100 group-hover:text-indigo-300 transition-colors">{item.accountName}</h3>
                      <div className="flex flex-col items-end gap-1">
                        <span className="px-3 py-1 bg-white/5 rounded-full text-xs font-medium border border-white/10">{item.accountType}</span>
                        {item.bankName && <span className="text-xs text-gray-400">{item.bankName}</span>}
                      </div>
                    </div>
                    <p className="text-4xl font-display font-black tracking-tight text-emerald-400">{getCurrencySymbol(item.currency)}{item.balance.toLocaleString()}</p>
                  </>
                )}

                {activeTab === 'categories' && (
                  <>
                    <h3 className="text-xl font-display font-bold mb-2 text-gray-100 group-hover:text-indigo-300 transition-colors">{item.name}</h3>
                    <p className={`inline-flex px-3 py-1 rounded-full text-sm font-semibold ${item.type === 'Income' ? 'bg-green-500/20 text-green-300' : 'bg-red-500/20 text-red-300'}`}>
                      {item.type}
                    </p>
                  </>
                )}

                {activeTab === 'payees' && (
                  <>
                    <h3 className="text-xl font-bold mb-2">{item.name}</h3>
                    <p className="text-gray-400 text-sm mt-3">{item.notes}</p>
                  </>
                )}

                {activeTab === 'assets' && (
                  <>
                    <div className="flex justify-between items-start mb-4">
                      <h3 className="text-xl font-display font-bold text-gray-100 group-hover:text-indigo-300 transition-colors">{item.assetName}</h3>
                      <span className="px-3 py-1 bg-cyan-500/10 border border-cyan-500/20 rounded-full text-xs font-medium text-cyan-300">{item.assetType}</span>
                    </div>
                    <p className="text-4xl font-display font-black tracking-tight text-white">{getCurrencySymbol(item.currency)}{item.value.toLocaleString()}</p>
                    {item.purchaseDate && <p className="text-xs text-gray-500 mt-4 font-medium uppercase tracking-wider">Purchased: {item.purchaseDate}</p>}
                  </>
                )}

                {activeTab === 'scheduled' && (
                  <>
                    <div className="flex justify-between items-start mb-4">
                      <h3 className="text-xl font-display font-bold text-gray-100 group-hover:text-indigo-300 transition-colors">{item.type}</h3>
                      <span className="px-3 py-1 bg-purple-500/10 border border-purple-500/20 rounded-full text-xs font-medium text-purple-300">{item.frequency}</span>
                    </div>
                    <p className="text-4xl font-display font-black tracking-tight text-white">{getCurrencySymbol(item.currency)}{item.amount.toLocaleString()}</p>
                  </>
                )}

                {activeTab === 'transactions' && (
                  <>
                    <div className="flex justify-between items-start mb-4">
                      <h3 className="text-xl font-display font-bold text-gray-100 group-hover:text-indigo-300 transition-colors uppercase">{item.type}</h3>
                      <span className="px-3 py-1 bg-fuchsia-500/10 border border-fuchsia-500/20 rounded-full text-xs font-medium text-fuchsia-300">{item.date}</span>
                    </div>
                    <p className="text-4xl font-display font-black tracking-tight text-white">{getCurrencySymbol(item.currency)}{item.amount.toLocaleString()}</p>
                  </>
                )}

                {/* Edit and Delete Overlays */}
                <div className="absolute top-4 right-4 flex opacity-0 group-hover:opacity-100 transition-opacity gap-2">
                  <button onClick={() => handleEdit(item)} className="p-2 bg-emerald-500/20 hover:bg-emerald-500/40 text-emerald-300 rounded-full transition-colors border border-emerald-500/30">
                    <PencilSquareIcon className="w-4 h-4" />
                  </button>
                  <button onClick={() => handleDelete(item)} className="p-2 bg-red-500/20 hover:bg-red-500/40 text-red-300 rounded-full transition-colors border border-red-500/30">
                    <TrashIcon className="w-4 h-4" />
                  </button>
                </div>
              </div>
            ))}
          </div>
        ) : activeTab === 'networth' && (
            <div className="bg-white/5 p-10 rounded-3xl border border-white/10 text-center">
                <h2 className="text-3xl font-black mb-4">AI Net Worth Prediction</h2>
                <p className="text-gray-400">Projection engine restricted in preview. Please upgrade to Pro.</p>
            </div>
        )}
      </div>
    </div>
  );
}

export default Dashboard;
