const API_URL = "http://localhost:8080/api";
let currentUser = null;

const topicMapping = {
    "Computer Science": ["Data Structures", "Operating Systems", "Algorithms"],
    "Physics": ["Quantum Mechanics", "Thermodynamics"],
    "Mathematics": ["Calculus", "Linear Algebra"]
};

// Handle Login
async function handleLogin(event) {
    event.preventDefault();
    const collegeId = document.getElementById('loginCollegeId').value;
    const password = document.getElementById('loginPassword').value;

    try {
        const response = await fetch(`${API_URL}/auth/login?collegeId=${encodeURIComponent(collegeId)}&password=${encodeURIComponent(password)}`, { 
            method: 'POST' 
        });

        if (response.ok) {
            currentUser = await response.json();
            document.getElementById('loginSection').classList.add('hidden');
            document.getElementById('userInfo').classList.remove('hidden');
            document.getElementById('userBadge').innerText = `${currentUser.name} (${currentUser.role})`;
            switchTab('catalog');
        } else {
            alert("Invalid College ID or Password!");
        }
    } catch (err) {
        alert("Unable to connect to backend server. Make sure Spring Boot is running in VS Code.");
    }
}

// Fetch Books from Backend
async function fetchBooks() {
    try {
        const response = await fetch(`${API_URL}/books`);
        const books = await response.json();
        renderBooks(books);
    } catch (err) {
        console.error("Error fetching books:", err);
    }
}

// Render Catalog Cards
function renderBooks(books) {
    const grid = document.getElementById('bookGrid');
    grid.innerHTML = '';

    if (books.length === 0) {
        grid.innerHTML = '<p style="color: var(--text-muted); grid-column: 1/-1;">No books match your search filters.</p>';
        return;
    }

    books.forEach(b => {
        grid.innerHTML += `
            <div class="book-card">
                <div>
                    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
                        <span style="font-size: 0.75rem; color: var(--gold-accent); font-weight: bold;">${b.subject}</span>
                        <span class="status-tag ${b.isAvailable ? 'available' : 'issued'}">
                            ${b.isAvailable ? 'ON THE SHELF' : 'ISSUED OUT'}
                        </span>
                    </div>
                    <h3 style="font-family:'Georgia',serif; font-size: 1.25rem;">${b.title}</h3>
                    <p style="color: var(--text-muted); font-size:0.85rem; margin-top:4px;">By ${b.author}</p>
                    <div class="location-box">
                        <i class="fa-solid fa-location-dot"></i> <strong>Shelf Location:</strong><br>${b.exactLocation}
                    </div>
                </div>
                <div>
                    ${b.isAvailable ? `<button class="btn-pink full-width" style="margin-top:10px;" onclick="issueBook(${b.id})">ALLOCATE BOOK</button>` : ''}
                </div>
            </div>
        `;
    });
}

// Filter Books by Genre Badges from Home Page
function filterByGenre(subjectName) {
    switchTab('catalog');
    const select = document.getElementById('subjectSelect');
    select.value = subjectName;
    onSubjectChange();
}

// Populate Topic Dropdown
function onSubjectChange() {
    const subject = document.getElementById('subjectSelect').value;
    const topicSelect = document.getElementById('topicSelect');
    
    topicSelect.innerHTML = '<option value="">ALL TOPICS</option>';
    
    if (subject && topicMapping[subject]) {
        topicMapping[subject].forEach(topic => {
            const opt = document.createElement('option');
            opt.value = topic;
            opt.innerText = topic.toUpperCase();
            topicSelect.appendChild(opt);
        });
    }
    
    filterBySubjectAndTopic();
}

// Filter by Subject & Topic
async function filterBySubjectAndTopic() {
    const subject = document.getElementById('subjectSelect').value;
    const topic = document.getElementById('topicSelect').value;
    
    let url = `${API_URL}/books`;
    const params = new URLSearchParams();
    if (subject) params.append('subject', subject);
    if (topic) params.append('topic', topic);
    
    if (params.toString()) {
        url += `?${params.toString()}`;
    }
    
    const response = await fetch(url);
    const books = await response.json();
    renderBooks(books);
}

// Live Search
async function searchBooks() {
    const query = document.getElementById('searchInput').value;
    const response = await fetch(`${API_URL}/books?search=${encodeURIComponent(query)}`);
    const books = await response.json();
    renderBooks(books);
}

// Issue / Allocate Book
async function issueBook(bookId) {
    if (!currentUser) {
        alert("Please log in first to allocate books!");
        switchTab('login');
        return;
    }

    const res = await fetch(`${API_URL}/transactions/issue?userId=${currentUser.id}&bookId=${bookId}`, { method: 'POST' });
    if (res.ok) {
        alert("Book successfully allocated to your account!");
        fetchBooks();
    } else {
        alert("Failed to allocate book.");
    }
}

// Load Transaction History
async function loadHistory() {
    if (!currentUser) return;

    const res = await fetch(`${API_URL}/transactions/user/${currentUser.id}`);
    const txs = await res.json();
    const tbody = document.getElementById('historyBody');
    tbody.innerHTML = '';

    if (txs.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" style="color: var(--text-muted);">No book transaction history found.</td></tr>';
        return;
    }

    txs.forEach(t => {
        tbody.innerHTML += `
            <tr>
                <td><strong>${t.book.title}</strong></td>
                <td>${t.issueDate}</td>
                <td>${t.dueDate}</td>
                <td><span class="status-tag ${t.status === 'ISSUED' ? 'issued' : 'available'}">${t.status}</span></td>
                <td>
                    ${t.status === 'ISSUED' ? `<button class="btn-logout" style="background:#3b82f6;" onclick="returnBook(${t.id})">RETURN</button>` : 'COMPLETED'}
                </td>
            </tr>
        `;
    });
}

// Return Book
async function returnBook(txId) {
    const res = await fetch(`${API_URL}/transactions/return?transactionId=${txId}`, { method: 'POST' });
    if (res.ok) {
        alert("Book returned successfully!");
        loadHistory();
        fetchBooks();
    }
}

// Tab Switcher
function switchTab(tab) {
    document.querySelectorAll('.nav-links a').forEach(a => a.classList.remove('active'));
    
    document.getElementById('homeTab').classList.add('hidden');
    document.getElementById('catalogTab').classList.add('hidden');
    document.getElementById('historyTab').classList.add('hidden');
    document.getElementById('faqsTab').classList.add('hidden');
    document.getElementById('loginSection').classList.add('hidden');

    if (tab === 'home') {
        document.getElementById('homeTab').classList.remove('hidden');
    } else if (tab === 'catalog') {
        document.getElementById('catalogTab').classList.remove('hidden');
        fetchBooks();
    } else if (tab === 'history') {
        if (!currentUser) {
            alert("Please log in to view your issued history.");
            document.getElementById('loginSection').classList.remove('hidden');
            return;
        }
        document.getElementById('historyTab').classList.remove('hidden');
        loadHistory();
    } else if (tab === 'faqs') {
        document.getElementById('faqsTab').classList.remove('hidden');
    } else if (tab === 'login') {
        document.getElementById('loginSection').classList.remove('hidden');
    }
}

function logout() {
    location.reload();
}