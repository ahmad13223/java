const socket = io();

// UI Elements
const chatHistory = document.getElementById('chat-history');
const gameForm = document.getElementById('game-form');
const userInput = document.getElementById('user-input');
const progressText = document.getElementById('progress-text');
const progressFill = document.getElementById('progress-fill');
const wordsLeftEl = document.getElementById('words-left');
const leaderboardList = document.getElementById('leaderboard-list');

// Game State detection regex
const REGEX_PROGRESS = /Progress: (\d+)\/(\d+)/;
const REGEX_WORDS = /Words left: (\d+)/;
const REGEX_LEADERBOARD_ENTRY = /\|\s+\d{1,2}(?:st|nd|rd|th):\s+(\w+)\s+(\d+)\s+pts\s+\|/;

let currentLeaderboardHtml = "";

// --- Socket Events ---

socket.on('java-output', (text) => {
    // 1. Update Dashboard Stats (check every chunk)
    updateStats(text);

    // 2. Buffer for leaderboard parsing (if present)
    if (text.includes("TOP 3 LEADERBOARD")) {
        parseLeaderboard(text);
    }

    const cleanText = text.trim();
    if (!cleanText) return;

    // 3. Format and Append to Chat
    // Use the full text chunk as ONE message to preserve menu formatting
    appendMessage(cleanText, 'ai');
    scrollToBottom();
});

// Helper for leaderboard
function parseLeaderboard(fullText) {
    const lines = fullText.split('\n');
    let html = "";
    lines.forEach(line => {
        const match = line.match(REGEX_LEADERBOARD_ENTRY);
        if (match) {
            html += `<li>${match[1]}: ${match[2]} pts</li>`;
        }
    });
    if (html) leaderboardList.innerHTML = html;
}

socket.on('java-exit', (code) => {
    appendMessage(`System: AI Disconnected (Code ${code}). Please refresh to restart.`, 'system');
    userInput.disabled = true;
});

// --- User Interaction ---

gameForm.addEventListener('submit', (e) => {
    e.preventDefault();
    const text = userInput.value.trim();
    if (text) {
        // Send to server
        socket.emit('user-input', text);

        // Show in UI
        appendMessage(text, 'user');

        userInput.value = '';
        scrollToBottom();
    }
});

// --- Handlers ---

function updateStats(line) {
    // Check Progress
    const progMatch = line.match(REGEX_PROGRESS);
    if (progMatch) {
        const current = parseInt(progMatch[1]);
        const total = parseInt(progMatch[2]);
        progressText.innerText = `${current} / ${total}`;
        progressFill.style.width = `${(current / total) * 100}%`;
    }

    // Check Word Budget
    const wordMatch = line.match(REGEX_WORDS);
    if (wordMatch) {
        wordsLeftEl.innerText = wordMatch[1];
    }
}

function shouldSkipLine(line) {
    // Basic filtering to remove "ASCII borders" and repeated headers
    if (line.startsWith("+===")) return true;
    if (line.startsWith("Progress:")) return true; // We show this in dashboard
    if (line.startsWith("----------------")) return true;
    if (line.includes("Words left:")) return true; // Shown in dashboard
    return false;
}

function appendMessage(text, type) {
    const div = document.createElement('div');
    div.classList.add('message');

    if (type === 'ai') div.classList.add('ai-message');
    else if (type === 'user') {
        div.classList.add('user-message');
        div.style.alignSelf = "flex-end"; // Explicit inline style to force it
    }
    else div.classList.add('system-message');

    div.innerText = text;

    // Special wrapper for flex column alignment to work
    const wrapper = document.createElement('div');
    wrapper.style.display = 'flex';
    wrapper.style.width = '100%';

    if (type === 'user') wrapper.style.justifyContent = 'flex-end';

    wrapper.appendChild(div);
    chatHistory.appendChild(wrapper);
}

function scrollToBottom() {
    // Scroll immediately
    chatHistory.scrollTop = chatHistory.scrollHeight;

    // And again after a tiny delay to catch any layout updates
    requestAnimationFrame(() => {
        chatHistory.scrollTop = chatHistory.scrollHeight;
    });
}
