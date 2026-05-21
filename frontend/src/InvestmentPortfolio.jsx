import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import {
    ArrowLeftIcon,
    PlusCircleIcon,
    CurrencyDollarIcon,
    ChartBarIcon,
    PresentationChartLineIcon,
    TrashIcon,
    ArrowTrendingUpIcon
} from '@heroicons/react/24/outline';
import { Pie, Bar } from 'react-chartjs-2';
import {
    Chart as ChartJS,
    ArcElement,
    CategoryScale,
    LinearScale,
    BarElement,
    PointElement,
    LineElement,
    Tooltip,
    Legend
} from 'chart.js';
import { Line } from 'react-chartjs-2';

ChartJS.register(ArcElement, CategoryScale, LinearScale, BarElement, PointElement, LineElement, Tooltip, Legend);

const API_BASE = '/api/investments';

const InvestmentPortfolio = () => {
    const navigate = useNavigate();
    const [investments, setInvestments] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showAddForm, setShowAddForm] = useState(false);

    // Form State
    const [formData, setFormData] = useState({
        name: '',
        type: 'STOCK',
        quantity: '',
        purchasePrice: '',
        currentPrice: '',
        currency: 'USD',
        purchaseDate: new Date().toISOString().split('T')[0]
    });

    const [userId, setUserId] = useState(localStorage.getItem('userId') || 1);

    // History Modal State
    const [selectedHistory, setSelectedHistory] = useState(null);
    const [historyData, setHistoryData] = useState(null);
    const [historyLoading, setHistoryLoading] = useState(false);
    const [historyRange, setHistoryRange] = useState('1mo');

    useEffect(() => {
        const storedUserId = localStorage.getItem('userId');
        if (storedUserId) {
            setUserId(storedUserId);
        }
        fetchInvestments();
    }, [userId]);

    const fetchInvestments = async () => {
        try {
            setLoading(true);
            const res = await axios.get(`${API_BASE}/user/${userId}`);
            // Ensure we handle arrays and potential null values within the array elements
            setInvestments(Array.isArray(res.data) ? res.data : []);
        } catch (error) {
            console.error("Error fetching investments:", error);
            setInvestments([]);
        } finally {
            setLoading(false);
        }
    };

    const fetchHistory = async (symbol, range) => {
        try {
            setHistoryLoading(true);
            const res = await axios.get(`/api/stocks/${symbol}/history?range=${range}`);
            setHistoryData(res.data);
        } catch (error) {
            console.error("Error fetching history:", error);
            setHistoryData(null);
        } finally {
            setHistoryLoading(false);
        }
    };

    const openHistory = (inv) => {
        setSelectedHistory(inv);
        setHistoryRange('1mo');
        const symbol = inv.assetName || inv.name;
        if (symbol) {
            fetchHistory(symbol, '1mo');
        }
    };

    const getCurrencySymbol = (currencyCode) => {
        switch (currencyCode) {
            case 'USD': case 'CAD': case 'AUD': return '$';
            case 'EUR': return '€';
            case 'GBP': return '£';
            case 'INR': return '₹';
            default: return '$';
        }
    };

    const handleInputChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            const payload = {
                ...formData,
                userId: userId,
                quantity: parseFloat(formData.quantity || 0),
                purchasePrice: parseFloat(formData.purchasePrice || 0),
                currentPrice: parseFloat(formData.currentPrice || 0)
            };

            await axios.post(API_BASE, payload);
            setShowAddForm(false);
            setFormData({
                name: '',
                type: 'STOCK',
                quantity: '',
                purchasePrice: '',
                currentPrice: '',
                currency: 'USD',
                purchaseDate: new Date().toISOString().split('T')[0]
            });
            fetchInvestments();
        } catch (error) {
            console.error(error);
            alert("Failed to add investment");
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm("Are you sure you want to delete this investment?")) return;
        try {
            await axios.delete(`${API_BASE}/${id}`);
            fetchInvestments();
        } catch (error) {
            console.error(error);
        }
    };

    const totalInvested = investments.reduce((acc, curr) => {
        const p = Number(curr.purchasePrice || 0);
        const q = Number(curr.quantity || 0);
        const invested = curr.totalInvested || (p * q);
        return acc + Number(invested || 0);
    }, 0);

    const currentValue = investments.reduce((acc, curr) => {
        const p = Number(curr.purchasePrice || 0);
        const q = Number(curr.quantity || 0);
        const curPrice = Number(curr.currentPrice) || p;
        const val = curr.currentValue || (curPrice * q);
        return acc + Number(val || 0);
    }, 0);

    const totalReturn = currentValue - totalInvested;
    const returnPercentage = totalInvested > 0 ? (totalReturn / totalInvested) * 100 : 0;

    // Determine primary currency symbol for summary (using the first investment's currency, or USD)
    const baseCurrency = investments.length > 0 ? (investments[0].currency || 'USD') : 'USD';
    const baseSymbol = getCurrencySymbol(baseCurrency);

    // Chart Data Generation
    const chartData = {
        labels: investments.map(i => i.assetName || i.name || 'Unknown'),
        datasets: [{
            data: investments.map(i => {
                const p = Number(i.purchasePrice || 0);
                const q = Number(i.quantity || 0);
                const curPrice = Number(i.currentPrice) || p;
                const val = i.currentValue || (curPrice * q);
                return Number(val || 0);
            }),
            backgroundColor: [
                'rgba(99, 102, 241, 0.8)',   // indigo
                'rgba(168, 85, 247, 0.8)',   // fuchsia
                'rgba(16, 185, 129, 0.8)',   // emerald
                'rgba(245, 158, 11, 0.8)',   // amber
                'rgba(239, 68, 68, 0.8)',    // red
                'rgba(14, 165, 233, 0.8)',   // sky
            ],
            borderColor: 'rgba(255, 255, 255, 0.1)',
            borderWidth: 1
        }]
    };

    // Default config for chart aesthetics
    const chartOptions = {
        plugins: {
            legend: {
                position: 'right',
                labels: { color: 'rgba(255,255,255,0.7)', font: { size: 12 } }
            }
        },
        maintainAspectRatio: false,
    };

    const barChartData = {
        labels: investments.map(i => i.assetName || i.name),
        datasets: [
            {
                label: 'Total Invested',
                data: investments.map(i => i.totalInvested || (Number(i.purchasePrice || 0) * Number(i.quantity || 0))),
                backgroundColor: 'rgba(99, 102, 241, 0.8)',
            },
            {
                label: 'Current Value',
                data: investments.map(i => {
                    const p = Number(i.purchasePrice || 0);
                    const q = Number(i.quantity || 0);
                    const curPrice = Number(i.currentPrice) || p;
                    return i.currentValue || (curPrice * q);
                }),
                backgroundColor: 'rgba(16, 185, 129, 0.8)',
            }
        ]
    };

    const barChartOptions = {
        responsive: true,
        maintainAspectRatio: false,
        scales: {
            y: {
                ticks: { color: 'rgba(255,255,255,0.7)' },
                grid: { color: 'rgba(255,255,255,0.1)' }
            },
            x: {
                ticks: { color: 'rgba(255,255,255,0.7)' },
                grid: { display: false }
            }
        },
        plugins: {
            legend: {
                labels: { color: 'rgba(255,255,255,0.7)' }
            }
        }
    };

    return (
        <div className="min-h-screen font-sans bg-[#09090b] text-white flex flex-col relative overflow-hidden">
            {/* Dynamic Background Gradients */}
            <div className="absolute top-[-20%] left-[-10%] w-[50%] h-[50%] bg-emerald-600/10 blur-[140px] rounded-full pointer-events-none"></div>
            <div className="absolute bottom-[-20%] right-[-10%] w-[50%] h-[50%] bg-indigo-600/10 blur-[140px] rounded-full pointer-events-none"></div>

            {/* Navigation Header */}
            <div className="p-6 md:px-10 border-b border-white/5 bg-[#09090b]/60 backdrop-blur-xl relative z-20 flex justify-between items-center sticky top-0">
                <div className="flex items-center gap-4">
                    <button onClick={() => navigate('/dashboard')} className="p-2 bg-white/5 hover:bg-white/10 rounded-full transition text-gray-400 hover:text-white border border-white/10">
                        <ArrowLeftIcon className="w-5 h-5" />
                    </button>
                    <div className="flex items-center gap-3 text-2xl font-extrabold font-display text-transparent bg-clip-text bg-gradient-to-r from-emerald-400 to-cyan-400 tracking-wide">
                        <ChartBarIcon className="w-8 h-8 text-emerald-400" />
                        <span>Investment Portfolio</span>
                    </div>
                </div>
            </div>

            <div className="flex-1 p-6 md:p-10 overflow-y-auto z-10 w-full max-w-7xl mx-auto">
                {/* Header Section */}
                <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-10 gap-6">
                    <div>
                        <h1 className="text-3xl md:text-5xl font-black font-display tracking-tight text-white">
                            Wealth Tracker
                        </h1>
                        <p className="text-gray-400 text-sm md:text-base mt-2 font-medium">Monitor your assets, allocations, and market returns.</p>
                    </div>
                    <button
                        onClick={() => setShowAddForm(!showAddForm)}
                        className="flex w-full md:w-auto items-center justify-center gap-2 px-6 py-3 bg-gradient-to-r from-emerald-500 to-emerald-600 hover:from-emerald-400 hover:to-emerald-500 rounded-2xl shadow-[0_0_20px_rgba(16,185,129,0.3)] transition-all font-semibold border border-emerald-400/50 hover:scale-[1.02] active:scale-[0.98]"
                    >
                        <PlusCircleIcon className="w-6 h-6" />
                        {showAddForm ? 'Close Form' : 'Add Investment'}
                    </button>
                </div>

                {/* Add Form Container */}
                {showAddForm && (
                    <div className="bg-[#18181b]/80 backdrop-blur-xl rounded-3xl p-8 mb-10 border border-white/10 shadow-2xl animate-fade-in-down">
                        <h2 className="text-2xl font-bold mb-6 text-emerald-300">Add New Asset</h2>
                        <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <div>
                                <label className="block text-sm mb-1 text-gray-300">Asset Name (e.g. AAPL, BTC)</label>
                                <input required className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-emerald-400" name="name" value={formData.name} onChange={handleInputChange} />
                            </div>
                            <div>
                                <label className="block text-sm mb-1 text-gray-300">Investment Type</label>
                                <select className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-emerald-400" name="type" value={formData.type} onChange={handleInputChange}>
                                    <option value="STOCK">Stock</option>
                                    <option value="CRYPTO">Crypto</option>
                                    <option value="BOND">Bond</option>
                                    <option value="REAL_ESTATE">Real Estate</option>
                                    <option value="MUTUAL_FUND">Mutual Fund</option>
                                </select>
                            </div>
                            <div>
                                <label className="block text-sm mb-1 text-gray-300">Quantity / Units</label>
                                <input required type="number" step="0.000001" className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-emerald-400" name="quantity" value={formData.quantity} onChange={handleInputChange} />
                            </div>
                            <div>
                                <label className="block text-sm mb-1 text-gray-300">Purchase Price (Per Unit)</label>
                                <input required type="number" step="0.01" className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-emerald-400" name="purchasePrice" value={formData.purchasePrice} onChange={handleInputChange} />
                            </div>
                            <div>
                                <label className="block text-sm mb-1 text-gray-300">Current Price (Per Unit)</label>
                                <input required type="number" step="0.01" className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-emerald-400" name="currentPrice" value={formData.currentPrice} onChange={handleInputChange} />
                            </div>
                            <div>
                                <label className="block text-sm mb-1 text-gray-300">Currency</label>
                                <select className="w-full bg-[#18181b] border border-white/10 rounded-lg p-3 outline-none focus:border-emerald-400" name="currency" value={formData.currency} onChange={handleInputChange}>
                                    <option value="USD">$ (USD)</option>
                                    <option value="EUR">€ (EUR)</option>
                                    <option value="GBP">£ (GBP)</option>
                                    <option value="INR">₹ (INR)</option>
                                    <option value="CAD">$ (CAD)</option>
                                    <option value="AUD">$ (AUD)</option>
                                </select>
                            </div>
                            <div>
                                <label className="block text-sm mb-1 text-gray-300">Purchase Date</label>
                                <input type="date" required className="w-full bg-white/5 border border-white/10 rounded-lg p-3 outline-none focus:border-emerald-400" name="purchaseDate" value={formData.purchaseDate} onChange={handleInputChange} />
                            </div>
                            <div className="md:col-span-2 mt-4">
                                <button type="submit" className="px-8 py-3 bg-white text-emerald-900 hover:bg-gray-200 rounded-xl font-bold tracking-wide w-full md:w-auto shadow-lg transition">
                                    Save Investment
                                </button>
                            </div>
                        </form>
                    </div>
                )}

                {/* Portfolio Summary Overview */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-10">
                    <div className="bg-white/[0.03] backdrop-blur-md rounded-3xl p-6 border border-white/5 shadow-xl">
                        <div className="flex items-center gap-3 mb-2">
                            <CurrencyDollarIcon className="w-6 h-6 text-gray-400" />
                            <h3 className="text-gray-400 font-medium tracking-wide">Total Invested</h3>
                        </div>
                        <p className="text-4xl font-black font-display tracking-tight">{baseSymbol}{totalInvested.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</p>
                    </div>

                    <div className="bg-white/[0.03] backdrop-blur-md rounded-3xl p-6 border border-white/5 shadow-xl">
                        <div className="flex items-center gap-3 mb-2">
                            <PresentationChartLineIcon className="w-6 h-6 text-emerald-400" />
                            <h3 className="text-gray-400 font-medium tracking-wide">Current Value</h3>
                        </div>
                        <p className="text-4xl font-black font-display tracking-tight text-emerald-400">{baseSymbol}{currentValue.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</p>
                    </div>

                    <div className="bg-white/[0.03] backdrop-blur-md rounded-3xl p-6 border border-white/5 shadow-xl relative overflow-hidden">
                        <div className="flex items-center gap-3 mb-2">
                            <ArrowTrendingUpIcon className={`w-6 h-6 ${returnPercentage >= 0 ? 'text-green-400' : 'text-red-400'}`} />
                            <h3 className="text-gray-400 font-medium tracking-wide">Total Returns</h3>
                        </div>
                        <p className={`text-4xl font-black font-display tracking-tight ${returnPercentage >= 0 ? 'text-green-400' : 'text-red-400'}`}>
                            {totalReturn >= 0 ? '+' : '-'}{baseSymbol}{Math.abs(totalReturn).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                            <span className="text-lg ml-2 opacity-80">({returnPercentage >= 0 ? '+' : ''}{returnPercentage.toFixed(2)}%)</span>
                        </p>
                    </div>
                </div>

                {/* Main Content Area: Chart + Asset List */}
                {loading ? (
                    <div className="flex justify-center py-20">
                        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-emerald-400"></div>
                    </div>
                ) : investments.length === 0 ? (
                    <div className="flex flex-col items-center justify-center p-20 bg-white/5 rounded-3xl border border-white/10 border-dashed">
                        <PresentationChartLineIcon className="w-16 h-16 text-white/20 mb-4" />
                        <p className="text-xl text-white/50">Your portfolio is empty. Add assets to see them here.</p>
                    </div>
                ) : (
                    <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">

                        {/* Allocation and Comparison Charts */}
                        <div className="lg:col-span-1 flex flex-col gap-6">
                            <div className="bg-white/[0.02] rounded-3xl border border-white/5 p-6 shadow-xl flex flex-col">
                                <h3 className="text-xl font-bold mb-6 text-gray-200">Asset Allocation</h3>
                                <div className="relative flex-1 min-h-[250px]">
                                    <Pie data={chartData} options={chartOptions} />
                                </div>
                            </div>

                            <div className="bg-white/[0.02] rounded-3xl border border-white/5 p-6 shadow-xl flex flex-col">
                                <h3 className="text-xl font-bold mb-6 text-gray-200">Investment vs Value</h3>
                                <div className="relative flex-1 min-h-[250px]">
                                    <Bar data={barChartData} options={barChartOptions} />
                                </div>
                            </div>
                        </div>

                        {/* List of Investments */}
                        <div className="lg:col-span-2 space-y-4">
                            <h3 className="text-xl font-bold mb-4 text-gray-200">Holdings Details</h3>
                            {investments.map(inv => {
                                const quantity = Number(inv.quantity || 0);
                                const price = Number(inv.purchasePrice || 0);
                                const invested = inv.totalInvested || (price * quantity);
                                // if currentPrice is 0 or unassigned, use purchasePrice so value didn't magically go to $0.
                                const curPrice = Number(inv.currentPrice) || price;
                                const current = inv.currentValue || (curPrice * quantity);

                                const itemReturn = current - invested;
                                const itemReturnPct = invested > 0 ? (itemReturn / invested) * 100 : 0;
                                const isPositive = itemReturn >= 0;

                                return (
                                    <div key={inv.id} className="bg-white/[0.03] backdrop-blur-md border border-white/5 p-5 rounded-2xl hover:bg-white/[0.06] hover:border-white/10 transition-all duration-300 shadow-lg flex flex-col md:flex-row justify-between items-start md:items-center gap-4 group">
                                        <div className="flex items-center gap-4">
                                            <div className="w-12 h-12 rounded-xl bg-gradient-to-br from-indigo-500/20 to-emerald-500/20 flex items-center justify-center border border-white/10 shrink-0">
                                                <span className="font-bold text-white tracking-widest">{(inv.investmentType || 'IN').substring(0, 2)}</span>
                                            </div>
                                            <div>
                                                <h4 className="text-xl font-bold text-gray-100 group-hover:text-emerald-300 transition-colors uppercase">{inv.assetName || inv.name}</h4>
                                                <p className="text-xs text-gray-400 font-medium px-2 py-0.5 mt-1 bg-white/5 rounded-full inline-block border border-white/5">{inv.investmentType || 'Stock'}</p>
                                            </div>
                                        </div>

                                        <div className="grid grid-cols-2 md:grid-cols-4 w-full md:w-auto gap-4 md:gap-8 flex-1 md:justify-end text-sm md:text-base opacity-90">
                                            <div>
                                                <p className="text-gray-500 text-xs mb-1 uppercase tracking-wider">Quantity</p>
                                                <p className="font-bold">{Number(inv.quantity || 0).toLocaleString(undefined, { maximumFractionDigits: 6 })}</p>
                                            </div>
                                            <div>
                                                <p className="text-gray-500 text-xs mb-1 uppercase tracking-wider">Avg Price</p>
                                                <p className="font-bold">{getCurrencySymbol(inv.currency || 'USD')}{Number(inv.purchasePrice || 0).toLocaleString()}</p>
                                            </div>
                                            <div>
                                                <p className="text-gray-500 text-xs mb-1 uppercase tracking-wider">Value</p>
                                                <p className="font-bold text-white">{getCurrencySymbol(inv.currency || 'USD')}{current.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</p>
                                            </div>
                                            <div>
                                                <p className="text-gray-500 text-xs mb-1 uppercase tracking-wider">Return</p>
                                                <p className={`font-bold ${isPositive ? 'text-green-400' : 'text-red-400'}`}>
                                                    {isPositive ? '+' : ''}{itemReturnPct.toFixed(2)}%
                                                </p>
                                            </div>
                                        </div>

                                        <div className="flex flex-col gap-2 ml-auto shrink-0">
                                            <button
                                                onClick={() => openHistory(inv)}
                                                className="p-2 md:p-3 bg-blue-500/10 hover:bg-blue-500/30 text-blue-400 rounded-xl transition-colors border border-blue-500/20"
                                                title="View History"
                                            >
                                                <ChartBarIcon className="w-5 h-5" />
                                            </button>
                                            <button
                                                onClick={() => handleDelete(inv.id)}
                                                className="p-2 md:p-3 bg-red-500/10 hover:bg-red-500/30 text-red-400 rounded-xl transition-colors border border-red-500/20"
                                                title="Delete Investment"
                                            >
                                                <TrashIcon className="w-5 h-5" />
                                            </button>
                                        </div>
                                    </div>
                                );
                            })}
                        </div>
                    </div>
                )}
            </div>

            {/* History Modal */}
            {selectedHistory && (
                <div className="fixed inset-0 z-[100] flex items-center justify-center bg-black/80 backdrop-blur-md p-4 animate-fade-in">
                    <div className="bg-[#18181b] border border-white/10 p-6 rounded-3xl w-full max-w-4xl shadow-2xl relative flex flex-col max-h-[90vh]">
                        <button
                            onClick={() => setSelectedHistory(null)}
                            className="absolute top-4 right-4 text-gray-400 hover:text-white bg-white/5 p-2 rounded-full transition"
                        >
                            X
                        </button>
                        <h2 className="text-2xl font-bold mb-4 flex items-center gap-2 text-blue-400 font-display">
                            <PresentationChartLineIcon className="w-6 h-6 text-blue-400" />
                            {selectedHistory.assetName || selectedHistory.name} Historical Trend
                        </h2>

                        <div className="flex gap-2 mb-6 overflow-x-auto pb-2 scrollbar-hide">
                            {['1mo', '3mo', '6mo', '1y', '5y'].map(range => (
                                <button
                                    key={range}
                                    onClick={() => {
                                        setHistoryRange(range);
                                        fetchHistory(selectedHistory.assetName || selectedHistory.name, range);
                                    }}
                                    className={`px-5 py-2 rounded-full text-sm font-semibold transition whitespace-nowrap ${historyRange === range
                                            ? 'bg-blue-600 text-white shadow-[0_0_15px_rgba(37,99,235,0.5)]'
                                            : 'bg-white/5 text-gray-400 hover:bg-white/10 hover:text-white'
                                        }`}
                                >
                                    {range}
                                </button>
                            ))}
                        </div>

                        <div className="flex-1 min-h-[400px] flex items-center justify-center bg-black/40 rounded-2xl border border-white/5 p-4 mt-2">
                            {historyLoading ? (
                                <div className="flex flex-col items-center gap-4">
                                    <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-blue-500"></div>
                                    <p className="text-blue-400 animate-pulse font-medium">Fetching market data...</p>
                                </div>
                            ) : historyData && historyData.timestamps ? (
                                <Line
                                    data={{
                                        labels: historyData.timestamps.map(t => new Date(t * 1000).toLocaleDateString(undefined, { month: 'short', day: 'numeric', year: 'numeric' })),
                                        datasets: [{
                                            label: 'Close Price',
                                            data: historyData.closePrices,
                                            borderColor: 'rgba(59, 130, 246, 1)',
                                            backgroundColor: 'rgba(59, 130, 246, 0.1)',
                                            borderWidth: 2,
                                            fill: true,
                                            tension: 0.4,
                                            pointRadius: 0,
                                            pointHoverRadius: 6,
                                            pointHoverBackgroundColor: '#fff',
                                            pointHoverBorderColor: 'rgba(59, 130, 246, 1)'
                                        }]
                                    }}
                                    options={{
                                        responsive: true,
                                        maintainAspectRatio: false,
                                        interaction: {
                                            intersect: false,
                                            mode: 'index',
                                        },
                                        plugins: {
                                            legend: { display: false },
                                            tooltip: {
                                                backgroundColor: 'rgba(0,0,0,0.8)',
                                                titleColor: '#fff',
                                                bodyColor: '#60A5FA',
                                                borderColor: 'rgba(255,255,255,0.1)',
                                                borderWidth: 1,
                                                padding: 12,
                                                displayColors: false,
                                                callbacks: {
                                                    label: function (context) {
                                                        const p = context.parsed.y;
                                                        return `Price: ` + new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(p);
                                                    }
                                                }
                                            }
                                        },
                                        scales: {
                                            x: {
                                                ticks: { color: 'rgba(255,255,255,0.5)', maxTicksLimit: 6 },
                                                grid: { display: false }
                                            },
                                            y: {
                                                ticks: {
                                                    color: 'rgba(255,255,255,0.5)',
                                                    callback: function (value) {
                                                        return '$' + value;
                                                    }
                                                },
                                                grid: { color: 'rgba(255,255,255,0.05)' }
                                            }
                                        }
                                    }}
                                />
                            ) : (
                                <div className="text-center flex flex-col items-center gap-3">
                                    <PresentationChartLineIcon className="w-12 h-12 text-gray-600" />
                                    <p className="text-gray-400 font-medium">No historical data available for this asset.</p>
                                </div>
                            )}
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default InvestmentPortfolio;
