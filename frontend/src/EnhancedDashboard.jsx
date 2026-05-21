import React, { useState, useEffect } from 'react';
import {
    Card,
    CardContent,
    Typography,
    Grid,
    Box,
    LinearProgress,
    Chip,
    IconButton,
    List,
    ListItem,
    ListItemText,
    Avatar
} from '@mui/material';
import {
    TrendingUp,
    TrendingDown,
    AccountBalanceWallet,
    ShowChart,
    Lightbulb,
    Warning
} from '@mui/icons-material';

/**
 * Enhanced AI-Powered Finance Dashboard
 * Main dashboard with financial overview, AI insights, and analytics
 */
const EnhancedDashboard = () => {
    const [financialData, setFinancialData] = useState({
        totalBalance: 0,
        monthlyIncome: 0,
        monthlyExpenses: 0,
        investments: 0,
        netWorth: 0
    });

    const [budgets, setBudgets] = useState([]);
    const [aiInsights, setAIInsights] = useState([]);
    const [transactions, setTransactions] = useState([]);
    const [loading, setLoading] = useState(true);

    const userId = 1; // Replace with actual user ID from auth

    useEffect(() => {
        fetchDashboardData();
    }, []);

    const fetchDashboardData = async () => {
        try {
            setLoading(true);

            // Fetch financial summary
            const balanceRes = await fetch(`/api/accounts/user/${userId}/total-balance`);
            const balance = await balanceRes.json();

            const investmentsRes = await fetch(`/api/investments/user/${userId}/total-value`);
            const investments = await investmentsRes.json();

            // Fetch current month transactions
            const transactionsRes = await fetch(`/api/transactions/user/${userId}/current-month`);
            const transactionsData = await transactionsRes.json();

            // Calculate income and expenses
            const income = transactionsData
                .filter(t => t.transactionType === 'INCOME')
                .reduce((sum, t) => sum + t.amount, 0);

            const expenses = transactionsData
                .filter(t => t.transactionType === 'EXPENSE')
                .reduce((sum, t) => sum + t.amount, 0);

            // Fetch budgets
            const budgetsRes = await fetch(`/api/budgets/user/${userId}/active`);
            const budgetsData = await budgetsRes.json();

            // Fetch AI insights
            const insightsRes = await fetch(`/api/insights/user/${userId}/active`);
            const insightsData = await insightsRes.json();

            setFinancialData({
                totalBalance: balance,
                monthlyIncome: income,
                monthlyExpenses: expenses,
                investments: investments,
                netWorth: balance + investments
            });

            setBudgets(budgetsData);
            setAIInsights(insightsData);
            setTransactions(transactionsData.slice(0, 5)); // Latest 5 transactions

        } catch (error) {
            console.error('Error fetching dashboard data:', error);
        } finally {
            setLoading(false);
        }
    };

    const formatCurrency = (amount) => {
        return new Intl.NumberFormat('en-IN', {
            style: 'currency',
            currency: 'INR',
            minimumFractionDigits: 0
        }).format(amount);
    };

    const getCashFlow = () => {
        return financialData.monthlyIncome - financialData.monthlyExpenses;
    };

    const getCashFlowColor = () => {
        const flow = getCashFlow();
        return flow >= 0 ? '#4caf50' : '#f44336';
    };

    if (loading) {
        return (
            <Box sx={{ width: '100%', p: 3 }}>
                <LinearProgress />
            </Box>
        );
    }

    return (
        <Box sx={{ p: 3, backgroundColor: '#f5f5f5', minHeight: '100vh' }}>
            {/* Header */}
            <Typography variant="h4" sx={{ mb: 3, fontWeight: 'bold' }}>
                Financial Dashboard
            </Typography>

            {/* Summary Cards */}
            <Grid container spacing={3} sx={{ mb: 3 }}>
                {/* Net Worth */}
                <Grid item xs={12} sm={6} md={3}>
                    <Card elevation={3}>
                        <CardContent>
                            <Box display="flex" justifyContent="space-between" alignItems="center">
                                <Box>
                                    <Typography color="textSecondary" gutterBottom>
                                        Net Worth
                                    </Typography>
                                    <Typography variant="h5" fontWeight="bold">
                                        {formatCurrency(financialData.netWorth)}
                                    </Typography>
                                </Box>
                                <Avatar sx={{ bgcolor: '#2196f3', width: 56, height: 56 }}>
                                    <AccountBalanceWallet />
                                </Avatar>
                            </Box>
                        </CardContent>
                    </Card>
                </Grid>

                {/* Total Balance */}
                <Grid item xs={12} sm={6} md={3}>
                    <Card elevation={3}>
                        <CardContent>
                            <Box display="flex" justifyContent="space-between" alignItems="center">
                                <Box>
                                    <Typography color="textSecondary" gutterBottom>
                                        Bank Balance
                                    </Typography>
                                    <Typography variant="h5" fontWeight="bold">
                                        {formatCurrency(financialData.totalBalance)}
                                    </Typography>
                                </Box>
                                <Avatar sx={{ bgcolor: '#4caf50', width: 56, height: 56 }}>
                                    <TrendingUp />
                                </Avatar>
                            </Box>
                        </CardContent>
                    </Card>
                </Grid>

                {/* Investments */}
                <Grid item xs={12} sm={6} md={3}>
                    <Card elevation={3}>
                        <CardContent>
                            <Box display="flex" justifyContent="space-between" alignItems="center">
                                <Box>
                                    <Typography color="textSecondary" gutterBottom>
                                        Investments
                                    </Typography>
                                    <Typography variant="h5" fontWeight="bold">
                                        {formatCurrency(financialData.investments)}
                                    </Typography>
                                </Box>
                                <Avatar sx={{ bgcolor: '#ff9800', width: 56, height: 56 }}>
                                    <ShowChart />
                                </Avatar>
                            </Box>
                        </CardContent>
                    </Card>
                </Grid>

                {/* Cash Flow */}
                <Grid item xs={12} sm={6} md={3}>
                    <Card elevation={3}>
                        <CardContent>
                            <Box display="flex" justifyContent="space-between" alignItems="center">
                                <Box>
                                    <Typography color="textSecondary" gutterBottom>
                                        Cash Flow
                                    </Typography>
                                    <Typography
                                        variant="h5"
                                        fontWeight="bold"
                                        color={getCashFlowColor()}
                                    >
                                        {formatCurrency(getCashFlow())}
                                    </Typography>
                                </Box>
                                <Avatar sx={{
                                    bgcolor: getCashFlowColor(),
                                    width: 56,
                                    height: 56
                                }}>
                                    {getCashFlow() >= 0 ? <TrendingUp /> : <TrendingDown />}
                                </Avatar>
                            </Box>
                        </CardContent>
                    </Card>
                </Grid>
            </Grid>

            <Grid container spacing={3}>
                {/* Budget Overview */}
                <Grid item xs={12} md={6}>
                    <Card elevation={3}>
                        <CardContent>
                            <Typography variant="h6" sx={{ mb: 2, fontWeight: 'bold' }}>
                                Budget Overview
                            </Typography>

                            {budgets.length === 0 ? (
                                <Typography color="textSecondary">No active budgets</Typography>
                            ) : (
                                budgets.map((budget) => {
                                    const percentage = (budget.spentAmount / budget.amount) * 100;
                                    const isOverBudget = percentage > 100;
                                    const isWarning = percentage > budget.alertThresholdPercentage;

                                    return (
                                        <Box key={budget.id} sx={{ mb: 2 }}>
                                            <Box display="flex" justifyContent="space-between" alignItems="center">
                                                <Typography variant="body2" fontWeight="bold">
                                                    {budget.budgetName} ({budget.category})
                                                </Typography>
                                                <Typography
                                                    variant="body2"
                                                    color={isOverBudget ? 'error' : 'textSecondary'}
                                                >
                                                    {formatCurrency(budget.spentAmount)} / {formatCurrency(budget.amount)}
                                                </Typography>
                                            </Box>
                                            <LinearProgress
                                                variant="determinate"
                                                value={Math.min(percentage, 100)}
                                                sx={{
                                                    mt: 1,
                                                    height: 8,
                                                    borderRadius: 4,
                                                    backgroundColor: '#e0e0e0',
                                                    '& .MuiLinearProgress-bar': {
                                                        backgroundColor: isOverBudget ? '#f44336' :
                                                            isWarning ? '#ff9800' : '#4caf50'
                                                    }
                                                }}
                                            />
                                            <Typography variant="caption" color="textSecondary">
                                                {percentage.toFixed(1)}% used
                                            </Typography>
                                        </Box>
                                    );
                                })
                            )}
                        </CardContent>
                    </Card>
                </Grid>

                {/* AI Insights */}
                <Grid item xs={12} md={6}>
                    <Card elevation={3}>
                        <CardContent>
                            <Typography variant="h6" sx={{ mb: 2, fontWeight: 'bold' }}>
                                <Lightbulb sx={{ mr: 1, verticalAlign: 'middle', color: '#ffc107' }} />
                                AI Financial Insights
                            </Typography>

                            {aiInsights.length === 0 ? (
                                <Typography color="textSecondary">
                                    No new insights available
                                </Typography>
                            ) : (
                                <List>
                                    {aiInsights.slice(0, 4).map((insight) => (
                                        <ListItem
                                            key={insight.id}
                                            sx={{
                                                border: '1px solid #e0e0e0',
                                                borderRadius: 1,
                                                mb: 1,
                                                backgroundColor: insight.priority === 'HIGH' ? '#ffebee' : 'white'
                                            }}
                                        >
                                            <ListItemText
                                                primary={
                                                    <Box display="flex" alignItems="center" gap={1}>
                                                        {insight.priority === 'HIGH' && (
                                                            <Warning color="error" fontSize="small" />
                                                        )}
                                                        <Typography variant="body2" fontWeight="bold">
                                                            {insight.title}
                                                        </Typography>
                                                    </Box>
                                                }
                                                secondary={
                                                    <>
                                                        <Typography variant="caption" color="textSecondary">
                                                            {insight.description}
                                                        </Typography>
                                                        {insight.impactAmount && (
                                                            <Chip
                                                                label={`Impact: ${formatCurrency(insight.impactAmount)}`}
                                                                size="small"
                                                                color="primary"
                                                                sx={{ mt: 0.5 }}
                                                            />
                                                        )}
                                                    </>
                                                }
                                            />
                                        </ListItem>
                                    ))}
                                </List>
                            )}
                        </CardContent>
                    </Card>
                </Grid>

                {/* Recent Transactions */}
                <Grid item xs={12}>
                    <Card elevation={3}>
                        <CardContent>
                            <Typography variant="h6" sx={{ mb: 2, fontWeight: 'bold' }}>
                                Recent Transactions
                            </Typography>

                            {transactions.length === 0 ? (
                                <Typography color="textSecondary">No recent transactions</Typography>
                            ) : (
                                <List>
                                    {transactions.map((transaction) => (
                                        <ListItem
                                            key={transaction.id}
                                            sx={{
                                                borderBottom: '1px solid #e0e0e0',
                                                '&:last-child': { borderBottom: 'none' }
                                            }}
                                        >
                                            <ListItemText
                                                primary={
                                                    <Box display="flex" justifyContent="space-between" alignItems="center">
                                                        <Typography variant="body1" fontWeight="bold">
                                                            {transaction.description || transaction.merchant}
                                                        </Typography>
                                                        <Typography
                                                            variant="body1"
                                                            fontWeight="bold"
                                                            color={transaction.transactionType === 'INCOME' ? '#4caf50' : '#f44336'}
                                                        >
                                                            {transaction.transactionType === 'INCOME' ? '+' : '-'}
                                                            {formatCurrency(transaction.amount)}
                                                        </Typography>
                                                    </Box>
                                                }
                                                secondary={
                                                    <Box display="flex" gap={1} mt={0.5}>
                                                        <Chip
                                                            label={transaction.category}
                                                            size="small"
                                                            variant="outlined"
                                                        />
                                                        <Typography variant="caption" color="textSecondary">
                                                            {new Date(transaction.transactionDate).toLocaleDateString()}
                                                        </Typography>
                                                        {transaction.aiCategorized && (
                                                            <Chip
                                                                label="AI"
                                                                size="small"
                                                                color="primary"
                                                                sx={{ fontSize: '0.7rem' }}
                                                            />
                                                        )}
                                                    </Box>
                                                }
                                            />
                                        </ListItem>
                                    ))}
                                </List>
                            )}
                        </CardContent>
                    </Card>
                </Grid>
            </Grid>
        </Box>
    );
};

export default EnhancedDashboard;
