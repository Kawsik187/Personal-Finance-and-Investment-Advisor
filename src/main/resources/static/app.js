document.addEventListener("DOMContentLoaded", () => {
    
    // Auth Logic
    let isRegistering = false;
    const authForm = document.getElementById('auth-form');
    const toggleAuthBtn = document.getElementById('toggle-auth-btn');
    const registerFields = document.getElementById('register-fields');
    const authTitle = document.getElementById('auth-title');
    const authSubtitle = document.getElementById('auth-subtitle');
    const submitText = document.getElementById('submit-text');
    const errorMsg = document.getElementById('auth-error-msg');
    const appContainer = document.getElementById('app-container');
    const pageLoader = document.getElementById('page-loader');
    
    const regName = document.getElementById('reg-name');
    const regMobile = document.getElementById('reg-mobile');
    const regDob = document.getElementById('reg-dob');
    const authEmail = document.getElementById('auth-email');
    const authPassword = document.getElementById('auth-password');
    
    toggleAuthBtn.addEventListener('click', () => {
        isRegistering = !isRegistering;
        if (isRegistering) {
            registerFields.classList.remove('hidden');
            authTitle.innerText = "Create Account";
            authSubtitle.innerText = "Join the Finance AI platform";
            submitText.innerText = "Register via Email";
            toggleAuthBtn.innerText = "Already have an account? Log in";
        } else {
            registerFields.classList.add('hidden');
            authTitle.innerText = "Welcome Back";
            authSubtitle.innerText = "Access your AI-powered finance assistant";
            submitText.innerText = "Login via Email";
            toggleAuthBtn.innerText = "Don't have an account? Sign up";
        }
    });
    
    authForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        errorMsg.innerText = "";
        
        let url = isRegistering ? '/api/auth/register' : '/api/auth/login';
        let payload = {
            email: authEmail.value,
            password: authPassword.value
        };
        
        if (isRegistering) {
            payload.name = regName.value;
            payload.mobile = regMobile.value;
            payload.dob = regDob.value;
        }
        
        try {
            document.getElementById('submit-btn').innerHTML = '<div class="spinner"></div>';
            const response = await fetch(url, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            const data = await response.json();
            document.getElementById('submit-btn').innerHTML = `<span id="submit-text">${isRegistering ? "Register via Email" : "Login via Email"}</span>`;
            
            if (data.success) {
                if (isRegistering) {
                    toggleAuthBtn.click(); // Switch back to login
                    errorMsg.innerText = "Registration successful! Please login.";
                    errorMsg.style.color = "var(--success)";
                } else {
                    localStorage.setItem('userId', data.userId);
                    transitionToDashboard(data.name);
                }
            } else {
                errorMsg.innerText = data.message || "An error occurred";
                errorMsg.style.color = "var(--danger)";
            }
        } catch (err) {
            document.getElementById('submit-btn').innerHTML = `<span id="submit-text">${isRegistering ? "Register via Email" : "Login via Email"}</span>`;
            errorMsg.innerText = "Network Error: Could not connect to API.";
            errorMsg.style.color = "var(--danger)";
        }
    });
    
    function transitionToDashboard(userName) {
        pageLoader.classList.add('active');
        setTimeout(() => {
            document.getElementById('auth-view').classList.remove('active');
            document.getElementById('dashboard-view').classList.add('active');
            document.getElementById('user-greeting').innerText = `Hi, ${userName}`;
            document.getElementById('nav-avatar').innerText = userName.charAt(0).toUpperCase();
            window.initializeDashboard();
            pageLoader.classList.remove('active');
        }, 500);
    }

    document.getElementById('desktop-google-btn').addEventListener('click', async () => {
        errorMsg.innerText = "";
        try {
            document.getElementById('desktop-google-btn').innerHTML = '<div class="spinner" style="border-top-color: var(--primary);"></div>';
            const res = await fetch('/api/auth/google/desktop');
            const data = await res.json();
            
            document.getElementById('desktop-google-btn').innerHTML = `
                <img src="https://upload.wikimedia.org/wikipedia/commons/thumb/c/c1/Google_%22G%22_logo.svg/512px-Google_%22G%22_logo.svg.png" alt="Google" class="google-logo">
                <span style="font-size: 15px; font-weight: 600;">Sign in with Google</span>
            `;
            
            if (data.success) {
                localStorage.setItem('userId', data.userId);
                transitionToDashboard(data.name);
            } else {
                errorMsg.innerText = data.message || "Google Auth Failed. Did you complete the local browser popup?";
                errorMsg.style.color = "var(--danger)";
            }
        } catch (e) {
            document.getElementById('desktop-google-btn').innerHTML = `
                <img src="https://upload.wikimedia.org/wikipedia/commons/thumb/c/c1/Google_%22G%22_logo.svg/512px-Google_%22G%22_logo.svg.png" alt="Google" class="google-logo">
                <span style="font-size: 15px; font-weight: 600;">Sign in with Google</span>
            `;
            errorMsg.innerText = "Network Error Triggering Local Google Auth.";
            errorMsg.style.color = "var(--danger)";
        }
    });
    
    // Logout Logic
    document.getElementById('logout-btn').addEventListener('click', () => {
        pageLoader.classList.add('active');
        setTimeout(() => {
            document.getElementById('dashboard-view').classList.remove('active');
            document.getElementById('auth-view').classList.add('active');
            authEmail.value = "";
            authPassword.value = "";
            pageLoader.classList.remove('active');
        }, 500);
    });

    // --- New Features Logic ---

    // 1. Sidebar Navigation
    const navLinks = document.querySelectorAll('.nav-links li');
    const contentPanels = document.querySelectorAll('.content-panel');

    navLinks.forEach(link => {
        link.addEventListener('click', () => {
            // Update active link
            navLinks.forEach(l => l.classList.remove('active'));
            link.classList.add('active');

            // Switch panel
            const targetId = link.getAttribute('data-target');
            contentPanels.forEach(panel => {
                panel.classList.remove('active');
                panel.classList.add('hidden');
                if (panel.id === targetId) {
                    panel.classList.remove('hidden');
                    panel.classList.add('active');
                }
            });
        });
    });

    // 2. Fetch Data & Initialization
    async function initializeDashboard() {
        const userId = localStorage.getItem('userId');
        if (!userId) return;

        try {
            // Fetch Dashboard Data
            const dashRes = await fetch(`/api/finance/dashboard?userId=${userId}`);
            const dashData = await dashRes.json();

            document.getElementById('total-inc').innerText = `$${dashData.totalIncome.toFixed(2)}`;
            document.getElementById('total-exp').innerText = `$${dashData.totalExpense.toFixed(2)}`;
            document.getElementById('net-bal').innerText = `$${dashData.netBalance.toFixed(2)}`;

            // Initialize Charts (Requires Chart.js loaded via CDN in HTML)
            if (window.Chart) {
                // Destroy old charts if they exist
                if (window.myFinanceChart) window.myFinanceChart.destroy();
                if (window.myExpenseChart) window.myExpenseChart.destroy();
                if (window.myPortfolioChart) window.myPortfolioChart.destroy();

                const chartData = dashData.chartData || {};
                
                // Bar Chart (Income vs Expense)
                const ctx1 = document.getElementById('financeChart').getContext('2d');
                window.myFinanceChart = new Chart(ctx1, {
                    type: 'bar',
                    data: {
                        labels: chartData.months || ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'],
                        datasets: [
                            { label: 'Income', data: chartData.incomeHistory || [0,0,0,0,0,0], backgroundColor: '#27ae60' },
                            { label: 'Expense', data: chartData.expenseHistory || [0,0,0,0,0,0], backgroundColor: '#c0392b' }
                        ]
                    },
                    options: {
                        responsive: true,
                        scales: {
                            y: { beginAtZero: true, grid: { color: '#323232' }, ticks: { color: '#c8c8c8' } },
                            x: { grid: { color: '#323232' }, ticks: { color: '#c8c8c8' } }
                        },
                        plugins: { legend: { labels: { color: '#fff' } } }
                    }
                });

                // Pie Chart (Expense Breakdown)
                const ctx2 = document.getElementById('expensePieChart').getContext('2d');
                const catLabels = chartData.expenseCategories && chartData.expenseCategories.length > 0 ? chartData.expenseCategories : ['No Data'];
                const catValues = chartData.expenseValues && chartData.expenseValues.length > 0 ? chartData.expenseValues : [1];
                window.myExpenseChart = new Chart(ctx2, {
                    type: 'doughnut',
                    data: {
                        labels: catLabels,
                        datasets: [{
                            data: catValues,
                            backgroundColor: ['#e74c3c', '#e67e22', '#f1c40f', '#9b59b6', '#34495e', '#1abc9c'],
                            borderWidth: 0
                        }]
                    },
                    options: { plugins: { legend: { position: 'bottom', labels: { color: '#fff' } } } }
                });

                // Line Chart (Portfolio)
                const ctx3 = document.getElementById('portfolioChart').getContext('2d');
                window.myPortfolioChart = new Chart(ctx3, {
                    type: 'line',
                    data: {
                        labels: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'],
                        datasets: [{
                            label: 'Portfolio Value ($)',
                            data: [10000, 10500, 10200, 11000, 11500, 12200], // Mock for now
                            borderColor: '#2980b9',
                            backgroundColor: 'rgba(41, 128, 185, 0.2)',
                            fill: true,
                            tension: 0.4
                        }]
                    },
                    options: {
                        responsive: true,
                        scales: {
                            y: { grid: { color: '#323232' }, ticks: { color: '#c8c8c8' } },
                            x: { grid: { color: '#323232' }, ticks: { color: '#c8c8c8' } }
                        },
                        plugins: { legend: { labels: { color: '#fff' } } }
                    }
                });
            }

            // 3. Populate Transactions
            const txRes = await fetch(`/api/finance/transactions?userId=${userId}`);
            const transactions = await txRes.json();
            const txList = document.getElementById('transaction-list');
            if (transactions.length === 0) {
               txList.innerHTML = `<div class="list-item" style="justify-content:center; color:#888;">No recent transactions.</div>`;
            } else {
               txList.innerHTML = transactions.map(t => `
                <div class="list-item">
                    <div class="left">
                        <span>${t.title}</span>
                        <span class="text-xs">${t.date}</span>
                    </div>
                    <div class="right ${t.type === 'inc' ? 'text-green' : 'text-red'}">${t.amount}</div>
                </div>
               `).join('');
            }

            // 4. Populate Budgets
            const budRes = await fetch(`/api/finance/budgets?userId=${userId}`);
            const budgets = await budRes.json();
            const budgetList = document.getElementById('budget-list');
            if (budgets.length === 0) {
               budgetList.innerHTML = `<div class="list-item" style="justify-content:center; color:#888;">No budgets found for this month.</div>`;
            } else {
                budgetList.innerHTML = budgets.map(b => {
                let pct = b.total > 0 ? (b.spent / b.total) * 100 : 0;
                let over = pct > 100;
                let color = over ? '#e74c3c' : '#27ae60';
                return `
                <div class="list-item" style="flex-direction: column; align-items: stretch; gap: 10px;">
                    <div style="display:flex; justify-content:space-between;">
                        <span>${b.title}</span>
                        <span class="${over ? 'text-red' : ''}">$${b.spent} / $${b.total}</span>
                    </div>
                    <div class="progress-container">
                        <div class="progress-bar" style="width: ${Math.min(pct, 100)}%; background-color: ${color}"></div>
                    </div>
                </div>
                `}).join('');
            }

            // 5. Populate Investments
            const invRes = await fetch(`/api/finance/investments?userId=${userId}`);
            const assets = await invRes.json();
            const investList = document.getElementById('investment-list');
            
            if (assets.length === 0) {
                investList.innerHTML = `<div class="list-item" style="justify-content:center; color:#888;">No investments found.</div>`;
            } else {
                investList.innerHTML = assets.map(a => `<div class="list-item">
                <div class="left">
                    <span>${a.ticker} <span class="text-xs">(${a.shares} shares)</span></span>
                </div>
                <div class="right" style="text-align:right;">
                    <div>${a.val}</div>
                    <div class="text-xs ${a.chg && a.chg.startsWith('+') ? 'text-green' : 'text-red'}">${a.chg || ''}</div>
                </div>
            </div>`).join('');
            }
        } catch (e) {
            console.error("Failed to fetch dashboard data:", e);
        }
    }

    // Call initializeDashboard when login succeeds (overwriting old greeting logic)
    const oldLoginSuccess = authForm.onsubmit; // just to show conceptually, actual override is below:

    // Real AI Logic
    document.getElementById('send-ai-btn').addEventListener('click', async () => {
        const queryInput = document.getElementById('ai-query');
        const query = queryInput.value;
        const userId = localStorage.getItem('userId');
        
        if (!query || !userId) return;

        const log = document.getElementById('ai-messages');
        log.innerHTML += `<div class="msg user-msg">${query}</div>`;
        queryInput.value = "";
        
        // Add loading indicator
        const loadingId = 'loading-' + Date.now();
        log.innerHTML += `<div id="${loadingId}" class="msg bot-msg" style="opacity: 0.7;">Let me think...</div>`;
        log.scrollTop = log.scrollHeight;

        try {
            const res = await fetch('/api/finance/ai', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ userId, query })
            });
            const data = await res.json();
            
            document.getElementById(loadingId).remove();
            
            if (data.response) {
                log.innerHTML += `<div class="msg bot-msg">${data.response}</div>`;
            } else {
                log.innerHTML += `<div class="msg bot-msg" style="background-color:#e74c3c">Sorry, an error occurred.</div>`;
            }
        } catch (e) {
            document.getElementById(loadingId).remove();
            log.innerHTML += `<div class="msg bot-msg" style="background-color:#e74c3c">Network Error.</div>`;
        }
        
        log.scrollTop = log.scrollHeight;
    });

    // Make initialize callable globally for the auth success block above
    window.initializeDashboard = initializeDashboard;
});
