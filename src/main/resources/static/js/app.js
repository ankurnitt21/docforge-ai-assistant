const API_BASE = 'http://localhost:8080/api';

// DOM Elements
const fileInput = document.getElementById('fileInput');
const uploadBtn = document.getElementById('uploadBtn');
const uploadArea = document.getElementById('uploadArea');
const uploadStatus = document.getElementById('uploadStatus');
const documentsList = document.getElementById('documentsList');
const chatMessages = document.getElementById('chatMessages');
const chatForm = document.getElementById('chatForm');
const questionInput = document.getElementById('questionInput');
const searchForm = document.getElementById('searchForm');
const searchInput = document.getElementById('searchInput');
const searchResults = document.getElementById('searchResults');
const docCountEl = document.getElementById('docCount');
const topKInput = document.getElementById('topK');

let documents = [];

// ========== INITIALIZATION ==========
document.addEventListener('DOMContentLoaded', () => {
    setupEventListeners();
    loadDocuments();
});

// ========== EVENT LISTENERS ==========
function setupEventListeners() {
    uploadBtn.addEventListener('click', () => fileInput.click());
    
    fileInput.addEventListener('change', handleFileSelect);
    
    uploadArea.addEventListener('dragover', (e) => {
        e.preventDefault();
        uploadArea.style.borderColor = '#764ba2';
        uploadArea.style.background = '#eef1ff';
    });
    
    uploadArea.addEventListener('dragleave', () => {
        uploadArea.style.borderColor = '#667eea';
        uploadArea.style.background = '#f5f7ff';
    });
    
    uploadArea.addEventListener('drop', (e) => {
        e.preventDefault();
        uploadArea.style.borderColor = '#667eea';
        uploadArea.style.background = '#f5f7ff';
        const files = e.dataTransfer.files;
        if (files.length > 0) {
            fileInput.files = files;
            handleFileSelect();
        }
    });
    
    uploadArea.addEventListener('click', () => fileInput.click());
    
    chatForm.addEventListener('submit', (e) => {
        e.preventDefault();
        const question = questionInput.value.trim();
        if (question) {
            askQuestion(question);
            questionInput.value = '';
        }
    });
    
    searchForm.addEventListener('submit', (e) => {
        e.preventDefault();
        const query = searchInput.value.trim();
        if (query) {
            performSearch(query);
        }
    });
}

// ========== FILE UPLOAD ==========
function handleFileSelect() {
    const file = fileInput.files[0];
    if (!file) return;
    
    if (!file.name.endsWith('.pdf')) {
        showUploadStatus('Please select a PDF file', 'error');
        return;
    }
    
    uploadDocument(file);
}

async function uploadDocument(file) {
    const formData = new FormData();
    formData.append('file', file);
    
    showUploadStatus('Uploading...', 'loading');
    
    try {
        const response = await fetch(`${API_BASE}/documents/upload`, {
            method: 'POST',
            body: formData
        });
        
        const responseText = await response.text();
        
        if (!response.ok) {
            console.error('Upload error:', response.status, responseText);
            let errorMsg = 'Upload failed';
            try {
                const errorJson = JSON.parse(responseText);
                errorMsg = errorJson.message || errorJson.detail || errorMsg;
            } catch (e) {
                errorMsg = responseText || errorMsg;
            }
            throw new Error(errorMsg);
        }
        
        const doc = JSON.parse(responseText);
        showUploadStatus(`✓ Uploaded: ${file.name}`, 'success');
        fileInput.value = '';
        await loadDocuments();
        
        setTimeout(() => {
            uploadStatus.textContent = '';
            uploadStatus.className = 'status-message';
        }, 3000);
    } catch (error) {
        console.error('Upload error:', error);
        showUploadStatus(`Upload failed: ${error.message}`, 'error');
    }
}

function showUploadStatus(message, type) {
    uploadStatus.textContent = message;
    uploadStatus.className = `status-message ${type}`;
}

// ========== DOCUMENTS ==========
async function loadDocuments() {
    try {
        const response = await fetch(`${API_BASE}/documents`);
        if (!response.ok) throw new Error('Failed to load documents');
        
        documents = await response.json();
        renderDocuments();
        updateDocCount();
    } catch (error) {
        console.error('Error loading documents:', error);
    }
}

function renderDocuments() {
    if (documents.length === 0) {
        documentsList.innerHTML = '<p class="empty-state">No documents yet</p>';
        return;
    }
    
    documentsList.innerHTML = documents.map(doc => `
        <div class="document-item">
            <div class="name">📄 ${escapeHtml(doc.fileName)}</div>
            <div class="meta">
                <div>${doc.chunkCount || 0} chunks</div>
                <div>${formatDate(doc.createdAt)}</div>
            </div>
        </div>
    `).join('');
}

function updateDocCount() {
    const totalChunks = documents.reduce((sum, doc) => sum + (doc.chunkCount || 0), 0);
    docCountEl.textContent = `${documents.length} document${documents.length !== 1 ? 's' : ''} • ${totalChunks} chunks`;
}

// ========== CHAT ==========
async function askQuestion(question) {
    addChatMessage(question, 'user');
    questionInput.disabled = true;
    
    const topK = parseInt(topKInput.value) || 5;
    
    const loadingId = showLoadingIndicator();
    
    try {
        console.log('Sending question:', question, 'topK:', topK);
        const response = await fetch(`${API_BASE}/questions/ask`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ question, topK })
        });
        
        const responseText = await response.text();
        console.log('Response status:', response.status);
        console.log('Response text:', responseText);
        
        if (!response.ok) {
            console.error('API Error:', response.status, responseText);
            let errorMsg = 'Question answering failed';
            try {
                const errorJson = JSON.parse(responseText);
                errorMsg = errorJson.message || errorJson.error || errorMsg;
            } catch (e) {
                errorMsg = responseText || errorMsg;
            }
            throw new Error(errorMsg);
        }
        
        const result = JSON.parse(responseText);
        removeLoadingIndicator(loadingId);
        
        let answer = result.answer || 'No answer generated';
        if (result.retrievedContext && result.retrievedContext.length > 0) {
            answer += '\n\n📚 **Sources:**\n';
            result.retrievedContext.forEach((chunk, idx) => {
                // Use chunkSummary from API if available, otherwise compute from text
                const summary = chunk.chunkSummary || getChunkSummary(chunk.chunkText);
                const relevanceScore = chunk.score ? ` (${(chunk.score * 100).toFixed(0)}% match)` : '';
                answer += `\n${idx + 1}. **${escapeHtml(chunk.documentName)}**  \n   "${summary}"${relevanceScore}\n`;
            });
        }
        
        addChatMessage(answer, 'bot');
    } catch (error) {
        console.error('Error asking question:', error);
        removeLoadingIndicator(loadingId);
        addChatMessage(`Sorry, I encountered an error: ${error.message}. Please try again.`, 'bot');
    } finally {
        questionInput.disabled = false;
        questionInput.focus();
    }
}

function addChatMessage(text, sender) {
    const messageEl = document.createElement('div');
    messageEl.className = `message ${sender}-message`;
    
    // Parse markdown formatting for better display
    let html = escapeHtml(text);
    // Convert **bold** to <strong>bold</strong>
    html = html.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>');
    // Convert newlines to <br>
    html = html.replace(/\n\n/g, '</p><p>');
    html = html.replace(/\n/g, '<br>');
    // Convert - bullet points
    html = html.replace(/^- /gm, '• ');
    
    const contentEl = document.createElement('div');
    contentEl.innerHTML = html;
    messageEl.appendChild(contentEl);
    
    chatMessages.appendChild(messageEl);
    chatMessages.scrollTop = chatMessages.scrollHeight;
}

function showLoadingIndicator() {
    const id = 'loading-' + Date.now();
    const messageEl = document.createElement('div');
    messageEl.id = id;
    messageEl.className = 'loading-indicator';
    messageEl.innerHTML = '<div class="loading-dot"></div><div class="loading-dot"></div><div class="loading-dot"></div>';
    chatMessages.appendChild(messageEl);
    chatMessages.scrollTop = chatMessages.scrollHeight;
    return id;
}

function removeLoadingIndicator(id) {
    const el = document.getElementById(id);
    if (el) el.remove();
}

// ========== SEARCH ==========
async function performSearch(query) {
    const topK = parseInt(topKInput.value) || 5;
    
    try {
        const response = await fetch(`${API_BASE}/search`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ query, topK })
        });
        
        const responseText = await response.text();
        if (!response.ok) {
            console.error('Search API Error:', response.status, responseText);
            throw new Error('Search failed');
        }
        
        const result = JSON.parse(responseText);
        renderSearchResults(result.results || []);
    } catch (error) {
        console.error('Search error:', error);
        searchResults.innerHTML = '<p class="empty-state">Search error. Try again.</p>';
    }
}

function renderSearchResults(chunks) {
    if (chunks.length === 0) {
        searchResults.innerHTML = '<p class="empty-state">No results found</p>';
        return;
    }
    
    searchResults.innerHTML = chunks.map(chunk => `
        <div class="search-result-item">
            <div class="doc-name">📄 ${escapeHtml(chunk.documentName)}</div>
            <div class="chunk-text">${escapeHtml(chunk.chunkText.substring(0, 200))}...</div>
            <div class="score">Chunk ${chunk.chunkIndex} • Score: ${chunk.score.toFixed(3)}</div>
        </div>
    `).join('');
}

// ========== UTILITIES ==========
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function formatDate(dateString) {
    try {
        const date = new Date(dateString);
        return date.toLocaleDateString('en-US', { 
            month: 'short', 
            day: 'numeric', 
            year: 'numeric' 
        });
    } catch {
        return 'Unknown date';
    }
}

function getChunkSummary(chunkText) {
    if (!chunkText) {
        return 'Document section';
    }
    // Clean up the text and get first 70 characters
    const cleaned = chunkText.replace(/\n+/g, ' ').trim();
    if (cleaned.length > 70) {
        // Find a good break point (word boundary)
        const truncated = cleaned.substring(0, 70);
        const lastSpace = truncated.lastIndexOf(' ');
        return truncated.substring(0, lastSpace > 0 ? lastSpace : 70).trim() + '...';
    }
    return cleaned;
}

// ========== ERROR HANDLING ==========
window.addEventListener('error', (event) => {
    console.error('Global error:', event.error);
});

// Request logging for debugging
async function fetchWithLogging(url, options) {
    console.log(`[${options.method || 'GET'}] ${url}`);
    const response = await fetch(url, options);
    console.log(`Response: ${response.status}`);
    return response;
}
