// API Configuration
const API_BASE_URL = 'http://localhost:8080/api/v1';
const DEFAULT_USER_ID = 1;

// Tab Navigation
document.querySelectorAll('.tab-button').forEach(button => {
    button.addEventListener('click', () => {
        const tabName = button.getAttribute('data-tab');
        switchTab(tabName);
    });
});

function switchTab(tabName) {
    // Hide all tabs
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.remove('active');
    });
    
    // Remove active from all buttons
    document.querySelectorAll('.tab-button').forEach(btn => {
        btn.classList.remove('active');
    });
    
    // Show selected tab
    document.getElementById(tabName).classList.add('active');
    
    // Add active to selected button
    event.target.classList.add('active');
}

// Transaction Functions
document.getElementById('createTransactionForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const userId = parseInt(document.getElementById('txnUserId').value);
    const description = document.getElementById('txnDescription').value;
    const amount = document.getElementById('txnAmount').value;
    const status = document.getElementById('txnStatus').value;
    
    const payload = {
        description: description,
        amount: amount,
        status: status
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}/transactions`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-User-ID': userId.toString()
            },
            body: JSON.stringify(payload)
        });
        
        const data = await response.json();
        displayResponse('createTxnResponse', data, response.ok);
        
        if (response.ok) {
            document.getElementById('createTransactionForm').reset();
        }
    } catch (error) {
        displayResponse('createTxnResponse', { error: error.message }, false);
    }
});

async function listTransactions() {
    const userId = parseInt(document.getElementById('listUserId').value);
    
    try {
        const response = await fetch(`${API_BASE_URL}/transactions`, {
            method: 'GET',
            headers: {
                'X-User-ID': userId.toString()
            }
        });
        
        const data = await response.json();
        displayResponse('listTxnResponse', data, response.ok);
    } catch (error) {
        displayResponse('listTxnResponse', { error: error.message }, false);
    }
}

async function getTransaction() {
    const transactionId = parseInt(document.getElementById('getTxnId').value);
    const userId = parseInt(document.getElementById('getTxnUserId').value);
    
    try {
        const response = await fetch(`${API_BASE_URL}/transactions/${transactionId}`, {
            method: 'GET',
            headers: {
                'X-User-ID': userId.toString()
            }
        });
        
        const data = await response.json();
        displayResponse('getTxnResponse', data, response.ok);
    } catch (error) {
        displayResponse('getTxnResponse', { error: error.message }, false);
    }
}

async function deleteAllTransactions() {
    const userId = parseInt(document.getElementById('delTxnUserId').value);
    
    if (!confirm('Are you sure you want to delete all transactions? This action cannot be undone.')) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/transactions`, {
            method: 'DELETE',
            headers: {
                'X-User-ID': userId.toString()
            }
        });
        
        const data = response.ok ? { message: 'All transactions deleted successfully' } : await response.json();
        displayResponse('delTxnResponse', data, response.ok);
    } catch (error) {
        displayResponse('delTxnResponse', { error: error.message }, false);
    }
}

// Expense Splitting Functions
function updateParticipantForm() {
    const splitType = document.getElementById('expSplitType').value;
    const customSplitFields = document.getElementById('customSplitFields');
    
    if (splitType === 'CUSTOM') {
        customSplitFields.style.display = 'block';
    } else {
        customSplitFields.style.display = 'none';
    }
}

document.getElementById('createExpenseForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const userId = parseInt(document.getElementById('expUserId').value);
    const description = document.getElementById('expDescription').value;
    const totalAmount = document.getElementById('expAmount').value;
    const splitType = document.getElementById('expSplitType').value;
    const participantsStr = document.getElementById('expParticipants').value;
    const amountsStr = document.getElementById('expAmounts').value;
    
    // Parse participants
    const participants = participantsStr.split(',').map(id => {
        return { userId: parseInt(id.trim()) };
    });
    
    // Add custom amounts if CUSTOM split
    if (splitType === 'CUSTOM' && amountsStr.trim()) {
        const amounts = amountsStr.split(',').map(a => parseFloat(a.trim()));
        participants.forEach((p, idx) => {
            p.shareAmount = amounts[idx];
        });
    }
    
    const payload = {
        description: description,
        totalAmount: totalAmount,
        splitType: splitType,
        participants: participants
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}/expenses`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-User-ID': userId.toString()
            },
            body: JSON.stringify(payload)
        });
        
        const data = await response.json();
        displayResponse('createExpResponse', data, response.ok);
        
        if (response.ok) {
            document.getElementById('createExpenseForm').reset();
            updateParticipantForm();
        }
    } catch (error) {
        displayResponse('createExpResponse', { error: error.message }, false);
    }
});

async function listExpenses() {
    const userId = parseInt(document.getElementById('listExpUserId').value);
    
    try {
        const response = await fetch(`${API_BASE_URL}/expenses`, {
            method: 'GET',
            headers: {
                'X-User-ID': userId.toString()
            }
        });
        
        const data = await response.json();
        displayResponse('listExpResponse', data, response.ok);
    } catch (error) {
        displayResponse('listExpResponse', { error: error.message }, false);
    }
}

async function getPendingBalances() {
    const userId = parseInt(document.getElementById('balanceUserId').value);
    
    try {
        const response = await fetch(`${API_BASE_URL}/expenses/balances`, {
            method: 'GET',
            headers: {
                'X-User-ID': userId.toString()
            }
        });
        
        const data = await response.json();
        displayResponse('balanceResponse', data, response.ok);
    } catch (error) {
        displayResponse('balanceResponse', { error: error.message }, false);
    }
}

// Utility Functions
function displayResponse(elementId, data, isSuccess) {
    const element = document.getElementById(elementId);
    
    // Format the response nicely
    let displayText = JSON.stringify(data, null, 2);
    
    element.textContent = displayText;
    element.classList.add('show');
    element.classList.remove('error', 'success');
    element.classList.add(isSuccess ? 'success' : 'error');
    
    // Scroll to response
    element.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

// Initialize
console.log('FinTrack API Testing Interface Loaded');
console.log('API Base URL:', API_BASE_URL);
console.log('Make sure the Spring Boot server is running on http://localhost:8080');
