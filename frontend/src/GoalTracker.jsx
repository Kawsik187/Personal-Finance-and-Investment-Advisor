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
    Divider,
    Paper
} from '@mui/material';
import {
    AddCircleOutline,
    Edit,
    Delete,
    Flag,
    TrendingUp,
    CheckCircle,
    Schedule,
    SavingsOutlined,
    Home,
    DirectionsCar,
    School,
    Flight,
    Refresh
} from '@mui/icons-material';

const GoalTracker = () => {
    const [goals, setGoals] = useState([]);
    const [loading, setLoading] = useState(true);
    const [openAddDialog, setOpenAddDialog] = useState(false);
    const [openEditDialog, setOpenEditDialog] = useState(false);
    const [selectedGoal, setSelectedGoal] = useState(null);
    const [newGoal, setNewGoal] = useState({
        name: '',
        type: 'RETIREMENT',
        targetAmount: '',
        currentAmount: '',
        targetDate: new Date(new Date().setFullYear(new Date().getFullYear() + 1)).toISOString().split('T')[0],
        priority: 'MEDIUM',
        isActive: true
    });

    const userId = 1; // Replace with actual user ID from auth context

    const goalTypes = [
        'RETIREMENT',
        'EMERGENCY_FUND',
        'HOME_PURCHASE',
        'EDUCATION',
        'VACATION',
        'CAR_PURCHASE',
        'WEDDING',
        'DEBT_PAYOFF',
        'INVESTMENT',
        'OTHER'
    ];

    const priorities = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];

    useEffect(() => {
        fetchGoalsData();
    }, []);

    const fetchGoalsData = async () => {
        setLoading(true);
        try {
            const response = await fetch(`/api/goals/user/${userId}`);
            const data = await response.json();
            setGoals(data);
        } catch (error) {
            console.error('Error fetching goals:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleAddGoal = async () => {
        try {
            const response = await fetch('/api/goals', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    ...newGoal,
                    userId: userId,
                    targetAmount: parseFloat(newGoal.targetAmount),
                    currentAmount: parseFloat(newGoal.currentAmount || 0),
                    createdAt: new Date().toISOString()
                })
            });

            if (response.ok) {
                setOpenAddDialog(false);
                resetNewGoal();
                fetchGoalsData();
            }
        } catch (error) {
            console.error('Error adding goal:', error);
        }
    };

    const handleEditGoal = async () => {
        try {
            const response = await fetch(`/api/goals/${selectedGoal.id}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(selectedGoal)
            });

            if (response.ok) {
                setOpenEditDialog(false);
                setSelectedGoal(null);
                fetchGoalsData();
            }
        } catch (error) {
            console.error('Error updating goal:', error);
        }
    };

    const handleDeleteGoal = async (goalId) => {
        if (window.confirm('Are you sure you want to delete this goal?')) {
            try {
                const response = await fetch(`/api/goals/${goalId}`, {
                    method: 'DELETE'
                });

                if (response.ok) {
                    fetchGoalsData();
                }
            } catch (error) {
                console.error('Error deleting goal:', error);
            }
        }
    };

    const handleUpdateProgress = async (goalId, additionalAmount) => {
        try {
            const response = await fetch(`/api/goals/${goalId}/update-progress?amount=${additionalAmount}`, {
                method: 'PUT'
            });

            if (response.ok) {
                fetchGoalsData();
            }
        } catch (error) {
            console.error('Error updating progress:', error);
        }
    };

    const resetNewGoal = () => {
        setNewGoal({
            name: '',
            type: 'RETIREMENT',
            targetAmount: '',
            currentAmount: '',
            targetDate: new Date(new Date().setFullYear(new Date().getFullYear() + 1)).toISOString().split('T')[0],
            priority: 'MEDIUM',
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

    const getGoalIcon = (type) => {
        const iconMap = {
            'RETIREMENT': <SavingsOutlined />,
            'EMERGENCY_FUND': <SavingsOutlined />,
            'HOME_PURCHASE': <Home />,
            'EDUCATION': <School />,
            'VACATION': <Flight />,
            'CAR_PURCHASE': <DirectionsCar />,
            'WEDDING': <Flag />,
            'DEBT_PAYOFF': <TrendingUp />,
            'INVESTMENT': <TrendingUp />,
            'OTHER': <Flag />
        };
        return iconMap[type] || <Flag />;
    };

    const getPriorityColor = (priority) => {
        switch (priority) {
            case 'CRITICAL': return '#F44336';
            case 'HIGH': return '#FF9800';
            case 'MEDIUM': return '#2196F3';
            case 'LOW': return '#4CAF50';
            default: return '#9E9E9E';
        }
    };

    const getProgressColor = (percentage) => {
        if (percentage >= 100) return '#4CAF50';
        if (percentage >= 75) return '#8BC34A';
        if (percentage >= 50) return '#FFC107';
        if (percentage >= 25) return '#FF9800';
        return '#F44336';
    };

    const calculateDaysRemaining = (targetDate) => {
        const today = new Date();
        const target = new Date(targetDate);
        const diffTime = target - today;
        const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
        return diffDays;
    };

    const calculateRequiredMonthlySavings = (goal) => {
        const remaining = goal.targetAmount - goal.currentAmount;
        const daysRemaining = calculateDaysRemaining(goal.targetDate);
        const monthsRemaining = daysRemaining / 30;
        if (monthsRemaining <= 0) return 0;
        return remaining / monthsRemaining;
    };

    // Calculate summary statistics
    const totalGoals = goals.length;
    const activeGoals = goals.filter(g => g.isActive).length;
    const completedGoals = goals.filter(g => (g.currentAmount / g.targetAmount) >= 1).length;
    const totalTargetAmount = goals.reduce((sum, g) => sum + g.targetAmount, 0);
    const totalSavedAmount = goals.reduce((sum, g) => sum + g.currentAmount, 0);
    const overallProgress = totalTargetAmount > 0 ? (totalSavedAmount / totalTargetAmount) * 100 : 0;

    if (loading) {
        return (
            <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
                <Box sx={{ width: '100%' }}>
                    <LinearProgress />
                    <Typography align="center" sx={{ mt: 2 }}>Loading your goals...</Typography>
                </Box>
            </Container>
        );
    }

    return (
        <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
            {/* Header */}
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
                <Typography variant="h4" component="h1" gutterBottom>
                    Goal Tracker
                </Typography>
                <Box>
                    <Button
                        variant="outlined"
                        startIcon={<Refresh />}
                        onClick={fetchGoalsData}
                        sx={{ mr: 1 }}
                    >
                        Refresh
                    </Button>
                    <Button
                        variant="contained"
                        startIcon={<AddCircleOutline />}
                        onClick={() => setOpenAddDialog(true)}
                    >
                        Add Goal
                    </Button>
                </Box>
            </Box>

            {/* Summary Cards */}
            <Grid container spacing={3} sx={{ mb: 3 }}>
                <Grid item xs={12} sm={6} md={3}>
                    <Card>
                        <CardContent>
                            <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                <Flag sx={{ mr: 1, color: '#2196F3' }} />
                                <Typography variant="subtitle2" color="text.secondary">
                                    Total Goals
                                </Typography>
                            </Box>
                            <Typography variant="h5" component="div">
                                {totalGoals}
                            </Typography>
                            <Typography variant="caption" color="text.secondary">
                                {activeGoals} active
                            </Typography>
                        </CardContent>
                    </Card>
                </Grid>

                <Grid item xs={12} sm={6} md={3}>
                    <Card>
                        <CardContent>
                            <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                <CheckCircle sx={{ mr: 1, color: '#4CAF50' }} />
                                <Typography variant="subtitle2" color="text.secondary">
                                    Completed
                                </Typography>
                            </Box>
                            <Typography variant="h5" component="div">
                                {completedGoals}
                            </Typography>
                            <Typography variant="caption" color="text.secondary">
                                {totalGoals > 0 ? ((completedGoals / totalGoals) * 100).toFixed(0) : 0}% success rate
                            </Typography>
                        </CardContent>
                    </Card>
                </Grid>

                <Grid item xs={12} sm={6} md={3}>
                    <Card>
                        <CardContent>
                            <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                <TrendingUp sx={{ mr: 1, color: '#FF9800' }} />
                                <Typography variant="subtitle2" color="text.secondary">
                                    Total Target
                                </Typography>
                            </Box>
                            <Typography variant="h5" component="div">
                                {formatCurrency(totalTargetAmount)}
                            </Typography>
                            <Typography variant="caption" color="text.secondary">
                                Saved: {formatCurrency(totalSavedAmount)}
                            </Typography>
                        </CardContent>
                    </Card>
                </Grid>

                <Grid item xs={12} sm={6} md={3}>
                    <Card>
                        <CardContent>
                            <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                <Schedule sx={{ mr: 1, color: '#9C27B0' }} />
                                <Typography variant="subtitle2" color="text.secondary">
                                    Overall Progress
                                </Typography>
                            </Box>
                            <Typography variant="h5" component="div">
                                {overallProgress.toFixed(0)}%
                            </Typography>
                            <LinearProgress
                                variant="determinate"
                                value={Math.min(overallProgress, 100)}
                                sx={{
                                    height: 6,
                                    borderRadius: 1,
                                    mt: 1,
                                    bgcolor: '#E0E0E0',
                                    '& .MuiLinearProgress-bar': {
                                        bgcolor: getProgressColor(overallProgress)
                                    }
                                }}
                            />
                        </CardContent>
                    </Card>
                </Grid>
            </Grid>

            {/* Goals List */}
            {goals.length === 0 ? (
                <Card>
                    <CardContent>
                        <Box sx={{ textAlign: 'center', py: 4 }}>
                            <Flag sx={{ fontSize: 60, color: '#BDBDBD', mb: 2 }} />
                            <Typography variant="h6" color="text.secondary" gutterBottom>
                                No goals yet
                            </Typography>
                            <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
                                Start tracking your financial goals and watch your dreams come true!
                            </Typography>
                            <Button
                                variant="contained"
                                startIcon={<AddCircleOutline />}
                                onClick={() => setOpenAddDialog(true)}
                            >
                                Create Your First Goal
                            </Button>
                        </Box>
                    </CardContent>
                </Card>
            ) : (
                <Grid container spacing={3}>
                    {goals.map((goal) => {
                        const progress = (goal.currentAmount / goal.targetAmount) * 100;
                        const daysRemaining = calculateDaysRemaining(goal.targetDate);
                        const monthlySavingsRequired = calculateRequiredMonthlySavings(goal);
                        const isCompleted = progress >= 100;
                        const isOverdue = daysRemaining < 0 && !isCompleted;

                        return (
                            <Grid item xs={12} md={6} key={goal.id}>
                                <Card variant="outlined">
                                    <CardContent>
                                        {/* Header */}
                                        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2 }}>
                                            <Box sx={{ display: 'flex', alignItems: 'center' }}>
                                                <Box sx={{ mr: 1, color: getPriorityColor(goal.priority) }}>
                                                    {getGoalIcon(goal.type)}
                                                </Box>
                                                <Box>
                                                    <Typography variant="h6">
                                                        {goal.name}
                                                    </Typography>
                                                    <Box sx={{ display: 'flex', gap: 1, mt: 0.5 }}>
                                                        <Chip
                                                            label={goal.type.replace(/_/g, ' ')}
                                                            size="small"
                                                            variant="outlined"
                                                        />
                                                        <Chip
                                                            label={goal.priority}
                                                            size="small"
                                                            sx={{
                                                                bgcolor: getPriorityColor(goal.priority),
                                                                color: 'white',
                                                                fontWeight: 'bold'
                                                            }}
                                                        />
                                                    </Box>
                                                </Box>
                                            </Box>
                                            <Box>
                                                <IconButton
                                                    size="small"
                                                    onClick={() => {
                                                        setSelectedGoal(goal);
                                                        setOpenEditDialog(true);
                                                    }}
                                                >
                                                    <Edit fontSize="small" />
                                                </IconButton>
                                                <IconButton
                                                    size="small"
                                                    onClick={() => handleDeleteGoal(goal.id)}
                                                    color="error"
                                                >
                                                    <Delete fontSize="small" />
                                                </IconButton>
                                            </Box>
                                        </Box>

                                        {/* Progress Section */}
                                        <Box sx={{ mb: 2 }}>
                                            <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                                                <Typography variant="body2" color="text.secondary">
                                                    Progress
                                                </Typography>
                                                <Typography variant="body2" fontWeight="bold">
                                                    {progress.toFixed(1)}%
                                                </Typography>
                                            </Box>
                                            <LinearProgress
                                                variant="determinate"
                                                value={Math.min(progress, 100)}
                                                sx={{
                                                    height: 10,
                                                    borderRadius: 1,
                                                    bgcolor: '#E0E0E0',
                                                    '& .MuiLinearProgress-bar': {
                                                        bgcolor: getProgressColor(progress)
                                                    }
                                                }}
                                            />
                                            <Box sx={{ display: 'flex', justifyContent: 'space-between', mt: 1 }}>
                                                <Typography variant="caption" color="text.secondary">
                                                    {formatCurrency(goal.currentAmount)}
                                                </Typography>
                                                <Typography variant="caption" fontWeight="bold">
                                                    {formatCurrency(goal.targetAmount)}
                                                </Typography>
                                            </Box>
                                        </Box>

                                        {/* Status Alerts */}
                                        {isCompleted && (
                                            <Alert severity="success" sx={{ mb: 2 }}>
                                                🎉 Congratulations! You've achieved this goal!
                                            </Alert>
                                        )}

                                        {isOverdue && (
                                            <Alert severity="error" sx={{ mb: 2 }}>
                                                ⚠️ This goal is overdue by {Math.abs(daysRemaining)} days
                                            </Alert>
                                        )}

                                        {/* Details */}
                                        <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1 }}>
                                            <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                                                <Typography variant="body2" color="text.secondary">
                                                    Remaining Amount:
                                                </Typography>
                                                <Typography variant="body2" fontWeight="bold">
                                                    {formatCurrency(goal.targetAmount - goal.currentAmount)}
                                                </Typography>
                                            </Box>

                                            <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                                                <Typography variant="body2" color="text.secondary">
                                                    Target Date:
                                                </Typography>
                                                <Typography variant="body2" fontWeight="bold">
                                                    {new Date(goal.targetDate).toLocaleDateString()}
                                                </Typography>
                                            </Box>

                                            <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
                                                <Typography variant="body2" color="text.secondary">
                                                    Days Remaining:
                                                </Typography>
                                                <Typography
                                                    variant="body2"
                                                    fontWeight="bold"
                                                    sx={{ color: daysRemaining < 30 ? '#F44336' : 'inherit' }}
                                                >
                                                    {daysRemaining > 0 ? `${daysRemaining} days` : 'Overdue'}
                                                </Typography>
                                            </Box>

                                            {!isCompleted && daysRemaining > 0 && (
                                                <Box sx={{ mt: 1, p: 1.5, bgcolor: '#FFF3E0', borderRadius: 1 }}>
                                                    <Typography variant="caption" color="text.secondary">
                                                        Required Monthly Savings:
                                                    </Typography>
                                                    <Typography variant="body1" fontWeight="bold" color="#E65100">
                                                        {formatCurrency(monthlySavingsRequired)}
                                                    </Typography>
                                                </Box>
                                            )}
                                        </Box>

                                        {/* Quick Actions */}
                                        {!isCompleted && (
                                            <Box sx={{ display: 'flex', gap: 1, mt: 2 }}>
                                                <Button
                                                    size="small"
                                                    variant="outlined"
                                                    onClick={() => {
                                                        const amount = prompt('Enter amount to add:');
                                                        if (amount && !isNaN(amount)) {
                                                            handleUpdateProgress(goal.id, parseFloat(amount));
                                                        }
                                                    }}
                                                >
                                                    Add Progress
                                                </Button>
                                            </Box>
                                        )}
                                    </CardContent>
                                </Card>
                            </Grid>
                        );
                    })}
                </Grid>
            )}

            {/* Add Goal Dialog */}
            <Dialog open={openAddDialog} onClose={() => setOpenAddDialog(false)} maxWidth="sm" fullWidth>
                <DialogTitle>Create New Goal</DialogTitle>
                <DialogContent>
                    <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2, mt: 2 }}>
                        <TextField
                            label="Goal Name"
                            fullWidth
                            value={newGoal.name}
                            onChange={(e) => setNewGoal({ ...newGoal, name: e.target.value })}
                            placeholder="e.g., Buy a House, Retirement Fund"
                        />

                        <TextField
                            select
                            label="Goal Type"
                            fullWidth
                            value={newGoal.type}
                            onChange={(e) => setNewGoal({ ...newGoal, type: e.target.value })}
                        >
                            {goalTypes.map((type) => (
                                <MenuItem key={type} value={type}>
                                    {type.replace(/_/g, ' ')}
                                </MenuItem>
                            ))}
                        </TextField>

                        <TextField
                            label="Target Amount"
                            type="number"
                            fullWidth
                            value={newGoal.targetAmount}
                            onChange={(e) => setNewGoal({ ...newGoal, targetAmount: e.target.value })}
                            InputProps={{
                                startAdornment: <Typography sx={{ mr: 1 }}>₹</Typography>
                            }}
                        />

                        <TextField
                            label="Current Amount (Optional)"
                            type="number"
                            fullWidth
                            value={newGoal.currentAmount}
                            onChange={(e) => setNewGoal({ ...newGoal, currentAmount: e.target.value })}
                            InputProps={{
                                startAdornment: <Typography sx={{ mr: 1 }}>₹</Typography>
                            }}
                        />

                        <TextField
                            label="Target Date"
                            type="date"
                            fullWidth
                            value={newGoal.targetDate}
                            onChange={(e) => setNewGoal({ ...newGoal, targetDate: e.target.value })}
                            InputLabelProps={{ shrink: true }}
                        />

                        <TextField
                            select
                            label="Priority"
                            fullWidth
                            value={newGoal.priority}
                            onChange={(e) => setNewGoal({ ...newGoal, priority: e.target.value })}
                        >
                            {priorities.map((priority) => (
                                <MenuItem key={priority} value={priority}>
                                    {priority}
                                </MenuItem>
                            ))}
                        </TextField>
                    </Box>
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => {
                        setOpenAddDialog(false);
                        resetNewGoal();
                    }}>
                        Cancel
                    </Button>
                    <Button onClick={handleAddGoal} variant="contained">
                        Create Goal
                    </Button>
                </DialogActions>
            </Dialog>

            {/* Edit Goal Dialog */}
            {selectedGoal && (
                <Dialog open={openEditDialog} onClose={() => setOpenEditDialog(false)} maxWidth="sm" fullWidth>
                    <DialogTitle>Edit Goal</DialogTitle>
                    <DialogContent>
                        <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2, mt: 2 }}>
                            <TextField
                                label="Goal Name"
                                fullWidth
                                value={selectedGoal.name}
                                onChange={(e) => setSelectedGoal({ ...selectedGoal, name: e.target.value })}
                            />

                            <TextField
                                label="Target Amount"
                                type="number"
                                fullWidth
                                value={selectedGoal.targetAmount}
                                onChange={(e) => setSelectedGoal({ ...selectedGoal, targetAmount: parseFloat(e.target.value) })}
                                InputProps={{
                                    startAdornment: <Typography sx={{ mr: 1 }}>₹</Typography>
                                }}
                            />

                            <TextField
                                label="Current Amount"
                                type="number"
                                fullWidth
                                value={selectedGoal.currentAmount}
                                onChange={(e) => setSelectedGoal({ ...selectedGoal, currentAmount: parseFloat(e.target.value) })}
                                InputProps={{
                                    startAdornment: <Typography sx={{ mr: 1 }}>₹</Typography>
                                }}
                            />

                            <TextField
                                label="Target Date"
                                type="date"
                                fullWidth
                                value={selectedGoal.targetDate ? selectedGoal.targetDate.split('T')[0] : ''}
                                onChange={(e) => setSelectedGoal({ ...selectedGoal, targetDate: e.target.value })}
                                InputLabelProps={{ shrink: true }}
                            />

                            <TextField
                                select
                                label="Priority"
                                fullWidth
                                value={selectedGoal.priority}
                                onChange={(e) => setSelectedGoal({ ...selectedGoal, priority: e.target.value })}
                            >
                                {priorities.map((priority) => (
                                    <MenuItem key={priority} value={priority}>
                                        {priority}
                                    </MenuItem>
                                ))}
                            </TextField>
                        </Box>
                    </DialogContent>
                    <DialogActions>
                        <Button onClick={() => {
                            setOpenEditDialog(false);
                            setSelectedGoal(null);
                        }}>
                            Cancel
                        </Button>
                        <Button onClick={handleEditGoal} variant="contained">
                            Update Goal
                        </Button>
                    </DialogActions>
                </Dialog>
            )}
        </Container>
    );
};

export default GoalTracker;
