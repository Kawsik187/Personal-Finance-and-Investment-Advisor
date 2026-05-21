import React, { useState, useEffect } from 'react';
import {
    Container,
    Grid,
    Card,
    CardContent,
    Typography,
    Box,
    Button,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    TextField,
    MenuItem,
    LinearProgress,
    Chip,
    IconButton,
    Alert,
    AlertTitle,
    Divider,
    List,
    ListItem,
    ListItemText,
    ListItemSecondaryAction,
    Paper,
    Switch,
    FormControlLabel
} from '@mui/material';
import {
    AddCircleOutline,
    Edit,
    Delete,
    Warning,
    CheckCircle,
    TrendingUp,
    AccountBalance,
    Money,
    Refresh,
    AutoAwesome
} from '@mui/icons-material';

const BudgetManager = () => {
    const [budgets, setBudgets] = useState([]);
    const [aiSuggestions, setAiSuggestions] = useState([]);
    const [budgetSummary, setBudgetSummary] = useState(null);
    const [loading, setLoading] = useState(true);
    const [openAddDialog, setOpenAddDialog] = useState(false);
    const [openEditDialog, setOpenEditDialog] = useState(false);
    const [selectedBudget, setSelectedBudget] = useState(null);
    const [newBudget, setNewBudget] = useState({
        category: 'FOOD_DINING',
        amount: '',
        startDate: new Date().toISOString().split('T')[0],
        endDate: new Date(new Date().setMonth(new Date().getMonth() + 1)).toISOString().split('T')[0],
        alertThreshold: 80,
        isActive: true
    });

    const userId = 1; // Replace with actual user ID from auth context

    const categories = [
        'FOOD_DINING',
        'GROCERIES',
        'TRANSPORTATION',
        'SHOPPING',
        'ENTERTAINMENT',
        'BILLS_UTILITIES',
        'HEALTHCARE',
        'EDUCATION',
        'INVESTMENT',
        'INSURANCE',
        'SUBSCRIPTIONS',
        'TRAVEL',
        'PERSONAL_CARE',
        'OTHER'
    ];

    useEffect(() => {
        fetchBudgetData();
    }, []);

    const fetchBudgetData = async () => {
        setLoading(true);
        try {
            // Fetch active budgets
            const budgetsResponse = await fetch(`/api/budgets/user/${userId}/active`);
            const budgetsData = await budgetsResponse.json();
            setBudgets(budgetsData);

            // Fetch AI suggestions
            const suggestionsResponse = await fetch(`/api/budgets/user/${userId}/ai-suggestions`);
            const suggestionsData = await suggestionsResponse.json();
            setAiSuggestions(suggestionsData);

            // Fetch budget summary
            const summaryResponse = await fetch(`/api/budgets/user/${userId}/summary`);
            const summaryData = await summaryResponse.json();
            setBudgetSummary(summaryData);

        } catch (error) {
            console.error('Error fetching budget data:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleAddBudget = async () => {
        try {
            const response = await fetch('/api/budgets', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    ...newBudget,
                    userId: userId,
                    amount: parseFloat(newBudget.amount),
                    spentAmount: 0
                })
            });

            if (response.ok) {
                setOpenAddDialog(false);
                resetNewBudget();
                fetchBudgetData();
            }
        } catch (error) {
            console.error('Error adding budget:', error);
        }
    };

    const handleEditBudget = async () => {
        try {
            const response = await fetch(`/api/budgets/${selectedBudget.id}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(selectedBudget)
            });

            if (response.ok) {
                setOpenEditDialog(false);
                setSelectedBudget(null);
                fetchBudgetData();
            }
        } catch (error) {
            console.error('Error updating budget:', error);
        }
    };

    const handleDeleteBudget = async (budgetId) => {
        if (window.confirm('Are you sure you want to delete this budget?')) {
            try {
                const response = await fetch(`/api/budgets/${budgetId}`, {
                    method: 'DELETE'
                });

                if (response.ok) {
                    fetchBudgetData();
                }
            } catch (error) {
                console.error('Error deleting budget:', error);
            }
        }
    };

    const handleApplyAISuggestion = async (suggestion) => {
        setNewBudget({
            category: suggestion.category,
            amount: suggestion.suggestedAmount.toString(),
            startDate: new Date().toISOString().split('T')[0],
            endDate: new Date(new Date().setMonth(new Date().getMonth() + 1)).toISOString().split('T')[0],
            alertThreshold: 80,
            isActive: true
        });
        setOpenAddDialog(true);
    };

    const resetNewBudget = () => {
        setNewBudget({
            category: 'FOOD_DINING',
            amount: '',
            startDate: new Date().toISOString().split('T')[0],
            endDate: new Date(new Date().setMonth(new Date().getMonth() + 1)).toISOString().split('T')[0],
            alertThreshold: 80,
            isActive: true
        });
    };

    const formatCurrency = (amount) => {
        return new Intl.NumberFormat('en-IN', {
            style: 'currency',
            currency: 'INR',
            minimumFractionDigits: 0,
            maximumFractionDigits: 0
        }).format(amount || 0);
    };

    const getBudgetStatus = (budget) => {
        const percentage = (budget.spentAmount / budget.amount) * 100;
        if (percentage >= 100) return { status: 'Over Budget', color: '#F44336', severity: 'error' };
        if (percentage >= budget.alertThreshold) return { status: 'Warning', color: '#FF9800', severity: 'warning' };
        return { status: 'On Track', color: '#4CAF50', severity: 'success' };
    };

    const getCategoryIcon = (category) => {
        // Return appropriate icon based on category
        return <Money />;
    };

    if (loading) {
        return (
            <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
                <Box sx={{ width: '100%' }}>
                    <LinearProgress />
                    <Typography align="center" sx={{ mt: 2 }}>Loading your budgets...</Typography>
                </Box>
            </Container>
        );
    }

    return (
        <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
            {/* Header */}
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
                <Typography variant="h4" component="h1" gutterBottom>
                    Budget Manager
                </Typography>
                <Box>
                    <Button
                        variant="outlined"
                        startIcon={<Refresh />}
                        onClick={fetchBudgetData}
                        sx={{ mr: 1 }}
                    >
                        Refresh
                    </Button>
                    <Button
                        variant="contained"
                        startIcon={<AddCircleOutline />}
                        onClick={() => setOpenAddDialog(true)}
                    >
                        Create Budget
                    </Button>
                </Box>
            </Box>

            {/* Budget Summary Cards */}
            {budgetSummary && (
                <Grid container spacing={3} sx={{ mb: 3 }}>
                    <Grid item xs={12} sm={6} md={3}>
                        <Card>
                            <CardContent>
                                <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                    <AccountBalance sx={{ mr: 1, color: '#2196F3' }} />
                                    <Typography variant="subtitle2" color="text.secondary">
                                        Total Budgeted
                                    </Typography>
                                </Box>
                                <Typography variant="h5" component="div">
                                    {formatCurrency(budgetSummary.totalBudgeted)}
                                </Typography>
                            </CardContent>
                        </Card>
                    </Grid>

                    <Grid item xs={12} sm={6} md={3}>
                        <Card>
                            <CardContent>
                                <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                    <TrendingUp sx={{ mr: 1, color: '#F44336' }} />
                                    <Typography variant="subtitle2" color="text.secondary">
                                        Total Spent
                                    </Typography>
                                </Box>
                                <Typography variant="h5" component="div">
                                    {formatCurrency(budgetSummary.totalSpent)}
                                </Typography>
                            </CardContent>
                        </Card>
                    </Grid>

                    <Grid item xs={12} sm={6} md={3}>
                        <Card>
                            <CardContent>
                                <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                    <Money sx={{ mr: 1, color: '#4CAF50' }} />
                                    <Typography variant="subtitle2" color="text.secondary">
                                        Remaining
                                    </Typography>
                                </Box>
                                <Typography variant="h5" component="div" sx={{ color: '#4CAF50' }}>
                                    {formatCurrency(budgetSummary.totalRemaining)}
                                </Typography>
                            </CardContent>
                        </Card>
                    </Grid>

                    <Grid item xs={12} sm={6} md={3}>
                        <Card>
                            <CardContent>
                                <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                    <Warning sx={{ mr: 1, color: '#FF9800' }} />
                                    <Typography variant="subtitle2" color="text.secondary">
                                        Over Budget
                                    </Typography>
                                </Box>
                                <Typography variant="h5" component="div" sx={{ color: '#F44336' }}>
                                    {budgetSummary.overBudgetCount}
                                </Typography>
                                <Typography variant="caption" color="text.secondary">
                                    out of {budgets.length} budgets
                                </Typography>
                            </CardContent>
                        </Card>
                    </Grid>
                </Grid>
            )}

            {/* AI Suggestions Section */}
            {aiSuggestions.length > 0 && (
                <Card sx={{ mb: 3 }}>
                    <CardContent>
                        <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center' }}>
                            <AutoAwesome sx={{ mr: 1, color: '#9C27B0' }} />
                            AI Budget Suggestions
                        </Typography>
                        <Divider sx={{ mb: 2 }} />
                        <Grid container spacing={2}>
                            {aiSuggestions.map((suggestion, index) => (
                                <Grid item xs={12} md={6} key={index}>
                                    <Alert
                                        severity="info"
                                        action={
                                            <Button
                                                color="inherit"
                                                size="small"
                                                onClick={() => handleApplyAISuggestion(suggestion)}
                                            >
                                                Apply
                                            </Button>
                                        }
                                    >
                                        <AlertTitle>{suggestion.category}</AlertTitle>
                                        <Typography variant="body2">
                                            Suggested Budget: <strong>{formatCurrency(suggestion.suggestedAmount)}</strong>
                                        </Typography>
                                        <Typography variant="caption">
                                            Based on your last 3 months average spending
                                        </Typography>
                                    </Alert>
                                </Grid>
                            ))}
                        </Grid>
                    </CardContent>
                </Card>
            )}

            {/* Active Budgets */}
            <Card>
                <CardContent>
                    <Typography variant="h6" gutterBottom>
                        Active Budgets
                    </Typography>
                    <Divider sx={{ mb: 2 }} />

                    {budgets.length === 0 ? (
                        <Box sx={{ textAlign: 'center', py: 4 }}>
                            <Typography variant="body1" color="text.secondary" gutterBottom>
                                No active budgets found
                            </Typography>
                            <Button
                                variant="contained"
                                startIcon={<AddCircleOutline />}
                                onClick={() => setOpenAddDialog(true)}
                                sx={{ mt: 2 }}
                            >
                                Create Your First Budget
                            </Button>
                        </Box>
                    ) : (
                        <Grid container spacing={3}>
                            {budgets.map((budget) => {
                                const percentage = (budget.spentAmount / budget.amount) * 100;
                                const status = getBudgetStatus(budget);
                                const remaining = budget.amount - budget.spentAmount;

                                return (
                                    <Grid item xs={12} md={6} key={budget.id}>
                                        <Card variant="outlined">
                                            <CardContent>
                                                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2 }}>
                                                    <Box>
                                                        <Typography variant="h6" gutterBottom>
                                                            {budget.category.replace(/_/g, ' ')}
                                                        </Typography>
                                                        <Chip
                                                            label={status.status}
                                                            size="small"
                                                            sx={{
                                                                bgcolor: status.color,
                                                                color: 'white',
                                                                fontWeight: 'bold'
                                                            }}
                                                        />
                                                    </Box>
                                                    <Box>
                                                        <IconButton
                                                            size="small"
                                                            onClick={() => {
                                                                setSelectedBudget(budget);
                                                                setOpenEditDialog(true);
                                                            }}
                                                        >
                                                            <Edit fontSize="small" />
                                                        </IconButton>
                                                        <IconButton
                                                            size="small"
                                                            onClick={() => handleDeleteBudget(budget.id)}
                                                            color="error"
                                                        >
                                                            <Delete fontSize="small" />
                                                        </IconButton>
                                                    </Box>
                                                </Box>

                                                <Box sx={{ mb: 2 }}>
                                                    <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                                                        <Typography variant="body2" color="text.secondary">
                                                            {formatCurrency(budget.spentAmount)} of {formatCurrency(budget.amount)}
                                                        </Typography>
                                                        <Typography variant="body2" fontWeight="bold">
                                                            {percentage.toFixed(1)}%
                                                        </Typography>
                                                    </Box>
                                                    <LinearProgress
                                                        variant="determinate"
                                                        value={Math.min(percentage, 100)}
                                                        sx={{
                                                            height: 10,
                                                            borderRadius: 1,
                                                            bgcolor: '#E0E0E0',
                                                            '& .MuiLinearProgress-bar': {
                                                                bgcolor: status.color
                                                            }
                                                        }}
                                                    />
                                                </Box>

                                                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                                                    <Typography variant="body2" color="text.secondary">
                                                        Remaining:
                                                    </Typography>
                                                    <Typography
                                                        variant="body2"
                                                        fontWeight="bold"
                                                        sx={{ color: remaining >= 0 ? '#4CAF50' : '#F44336' }}
                                                    >
                                                        {formatCurrency(remaining)}
                                                    </Typography>
                                                </Box>

                                                <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                                                    <Typography variant="caption" color="text.secondary">
                                                        Alert at: {budget.alertThreshold}%
                                                    </Typography>
                                                    <Typography variant="caption" color="text.secondary">
                                                        {new Date(budget.startDate).toLocaleDateString()} - {new Date(budget.endDate).toLocaleDateString()}
                                                    </Typography>
                                                </Box>

                                                {percentage >= budget.alertThreshold && percentage < 100 && (
                                                    <Alert severity="warning" sx={{ mt: 2 }}>
                                                        You've reached {budget.alertThreshold}% of your budget!
                                                    </Alert>
                                                )}

                                                {percentage >= 100 && (
                                                    <Alert severity="error" sx={{ mt: 2 }}>
                                                        You've exceeded your budget by {formatCurrency(Math.abs(remaining))}
                                                    </Alert>
                                                )}
                                            </CardContent>
                                        </Card>
                                    </Grid>
                                );
                            })}
                        </Grid>
                    )}
                </CardContent>
            </Card>

            {/* Add Budget Dialog */}
            <Dialog open={openAddDialog} onClose={() => setOpenAddDialog(false)} maxWidth="sm" fullWidth>
                <DialogTitle>Create New Budget</DialogTitle>
                <DialogContent>
                    <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2, mt: 2 }}>
                        <TextField
                            select
                            label="Category"
                            fullWidth
                            value={newBudget.category}
                            onChange={(e) => setNewBudget({ ...newBudget, category: e.target.value })}
                        >
                            {categories.map((category) => (
                                <MenuItem key={category} value={category}>
                                    {category.replace(/_/g, ' ')}
                                </MenuItem>
                            ))}
                        </TextField>

                        <TextField
                            label="Budget Amount"
                            type="number"
                            fullWidth
                            value={newBudget.amount}
                            onChange={(e) => setNewBudget({ ...newBudget, amount: e.target.value })}
                            InputProps={{
                                startAdornment: <Typography sx={{ mr: 1 }}>₹</Typography>
                            }}
                        />

                        <TextField
                            label="Start Date"
                            type="date"
                            fullWidth
                            value={newBudget.startDate}
                            onChange={(e) => setNewBudget({ ...newBudget, startDate: e.target.value })}
                            InputLabelProps={{ shrink: true }}
                        />

                        <TextField
                            label="End Date"
                            type="date"
                            fullWidth
                            value={newBudget.endDate}
                            onChange={(e) => setNewBudget({ ...newBudget, endDate: e.target.value })}
                            InputLabelProps={{ shrink: true }}
                        />

                        <TextField
                            label="Alert Threshold (%)"
                            type="number"
                            fullWidth
                            value={newBudget.alertThreshold}
                            onChange={(e) => setNewBudget({ ...newBudget, alertThreshold: parseInt(e.target.value) })}
                            helperText="You'll be alerted when spending reaches this percentage"
                        />

                        <FormControlLabel
                            control={
                                <Switch
                                    checked={newBudget.isActive}
                                    onChange={(e) => setNewBudget({ ...newBudget, isActive: e.target.checked })}
                                />
                            }
                            label="Active"
                        />
                    </Box>
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => {
                        setOpenAddDialog(false);
                        resetNewBudget();
                    }}>
                        Cancel
                    </Button>
                    <Button onClick={handleAddBudget} variant="contained">
                        Create Budget
                    </Button>
                </DialogActions>
            </Dialog>

            {/* Edit Budget Dialog */}
            {selectedBudget && (
                <Dialog open={openEditDialog} onClose={() => setOpenEditDialog(false)} maxWidth="sm" fullWidth>
                    <DialogTitle>Edit Budget</DialogTitle>
                    <DialogContent>
                        <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2, mt: 2 }}>
                            <TextField
                                select
                                label="Category"
                                fullWidth
                                value={selectedBudget.category}
                                onChange={(e) => setSelectedBudget({ ...selectedBudget, category: e.target.value })}
                            >
                                {categories.map((category) => (
                                    <MenuItem key={category} value={category}>
                                        {category.replace(/_/g, ' ')}
                                    </MenuItem>
                                ))}
                            </TextField>

                            <TextField
                                label="Budget Amount"
                                type="number"
                                fullWidth
                                value={selectedBudget.amount}
                                onChange={(e) => setSelectedBudget({ ...selectedBudget, amount: parseFloat(e.target.value) })}
                                InputProps={{
                                    startAdornment: <Typography sx={{ mr: 1 }}>₹</Typography>
                                }}
                            />

                            <TextField
                                label="Alert Threshold (%)"
                                type="number"
                                fullWidth
                                value={selectedBudget.alertThreshold}
                                onChange={(e) => setSelectedBudget({ ...selectedBudget, alertThreshold: parseInt(e.target.value) })}
                            />

                            <FormControlLabel
                                control={
                                    <Switch
                                        checked={selectedBudget.isActive}
                                        onChange={(e) => setSelectedBudget({ ...selectedBudget, isActive: e.target.checked })}
                                    />
                                }
                                label="Active"
                            />
                        </Box>
                    </DialogContent>
                    <DialogActions>
                        <Button onClick={() => {
                            setOpenEditDialog(false);
                            setSelectedBudget(null);
                        }}>
                            Cancel
                        </Button>
                        <Button onClick={handleEditBudget} variant="contained">
                            Update Budget
                        </Button>
                    </DialogActions>
                </Dialog>
            )}
        </Container>
    );
};

export default BudgetManager;
