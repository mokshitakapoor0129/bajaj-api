/**
 * BFHL API Frontend — Application Logic
 */
(function () {
    'use strict';

    // ==================== DOM Elements ====================
    const dataInput = document.getElementById('dataInput');
    const submitBtn = document.getElementById('submitBtn');
    const clearBtn = document.getElementById('clearBtn');
    const errorMessage = document.getElementById('errorMessage');
    const responseSection = document.getElementById('responseSection');
    const statusBadge = document.getElementById('statusBadge');

    // Response elements
    const statusBar = document.getElementById('statusBar');
    const statusIcon = document.getElementById('statusIcon');
    const statusText = document.getElementById('statusText');
    const responseTime = document.getElementById('responseTime');
    const userId = document.getElementById('userId');
    const emailValue = document.getElementById('emailValue');
    const rollValue = document.getElementById('rollValue');
    const sumValue = document.getElementById('sumValue');
    const evenNumbers = document.getElementById('evenNumbers');
    const oddNumbers = document.getElementById('oddNumbers');
    const alphabets = document.getElementById('alphabets');
    const specialChars = document.getElementById('specialChars');
    const evenCount = document.getElementById('evenCount');
    const oddCount = document.getElementById('oddCount');
    const alphaCount = document.getElementById('alphaCount');
    const specialCount = document.getElementById('specialCount');
    const altCapsDisplay = document.getElementById('altCapsDisplay');
    const jsonToggle = document.getElementById('jsonToggle');
    const jsonOutput = document.getElementById('jsonOutput');

    // ==================== Event Listeners ====================
    submitBtn.addEventListener('click', handleSubmit);
    clearBtn.addEventListener('click', handleClear);
    jsonToggle.addEventListener('click', toggleJson);

    // Submit on Ctrl+Enter
    dataInput.addEventListener('keydown', function (e) {
        if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
            handleSubmit();
        }
    });

    // ==================== API Health Check ====================
    checkApiHealth();

    async function checkApiHealth() {
        try {
            const res = await fetch('/bfhl', { method: 'GET' });
            if (res.ok) {
                statusBadge.innerHTML = '<span class="status-dot"></span><span>API Online</span>';
                statusBadge.style.borderColor = 'rgba(16, 185, 129, 0.2)';
                statusBadge.style.background = 'rgba(16, 185, 129, 0.1)';
                statusBadge.style.color = '#10b981';
            }
        } catch {
            statusBadge.innerHTML = '<span class="status-dot" style="background:#ef4444;"></span><span>API Offline</span>';
            statusBadge.style.borderColor = 'rgba(239, 68, 68, 0.2)';
            statusBadge.style.background = 'rgba(239, 68, 68, 0.1)';
            statusBadge.style.color = '#ef4444';
        }
    }

    // ==================== Submit Handler ====================
    async function handleSubmit() {
        hideError();

        // Validate JSON
        let parsed;
        try {
            parsed = JSON.parse(dataInput.value.trim());
        } catch {
            showError('Invalid JSON format. Please enter valid JSON, e.g.: { "data": ["1", "a", "@"] }');
            return;
        }

        if (!parsed.data || !Array.isArray(parsed.data)) {
            showError('JSON must contain a "data" array, e.g.: { "data": ["1", "a", "@"] }');
            return;
        }

        // Set loading state
        submitBtn.classList.add('loading');
        submitBtn.disabled = true;

        const startTime = performance.now();

        try {
            const response = await fetch('/bfhl', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(parsed),
            });

            const elapsed = Math.round(performance.now() - startTime);
            const data = await response.json();

            renderResponse(data, elapsed, response.ok);
        } catch (err) {
            showError('Failed to connect to the API. Make sure the server is running.');
        } finally {
            submitBtn.classList.remove('loading');
            submitBtn.disabled = false;
        }
    }

    // ==================== Render Response ====================
    function renderResponse(data, elapsed, isOk) {
        responseSection.style.display = 'block';

        // Scroll into view
        setTimeout(() => {
            responseSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }, 100);

        // Status bar
        const success = data.is_success && isOk;
        statusBar.className = 'status-bar ' + (success ? 'success' : 'error');
        statusIcon.textContent = success ? '✓' : '✕';
        statusText.textContent = success ? 'Success' : 'Failed';
        responseTime.textContent = elapsed + 'ms';

        // User info
        userId.textContent = data.user_id || '—';
        emailValue.textContent = data.email || '—';
        rollValue.textContent = data.roll_number || '—';

        // Sum
        animateNumber(sumValue, data.sum_of_numbers || 0);

        // Data tags
        renderTags(evenNumbers, data.even_numbers, 'No even numbers');
        renderTags(oddNumbers, data.odd_numbers, 'No odd numbers');
        renderTags(alphabets, data.alphabets, 'No alphabets');
        renderTags(specialChars, data.special_characters, 'No special characters');

        // Counts
        evenCount.textContent = (data.even_numbers || []).length;
        oddCount.textContent = (data.odd_numbers || []).length;
        alphaCount.textContent = (data.alphabets || []).length;
        specialCount.textContent = (data.special_characters || []).length;

        // Alt caps
        const altCaps = data.alphabets_concatenated_reverse_alternating_caps;
        altCapsDisplay.textContent = altCaps || '—';

        // Raw JSON
        jsonOutput.textContent = JSON.stringify(data, null, 2);
    }

    // ==================== Render Tags ====================
    function renderTags(container, items, emptyText) {
        container.innerHTML = '';

        if (!items || items.length === 0) {
            const empty = document.createElement('span');
            empty.className = 'empty-state';
            empty.textContent = emptyText;
            container.appendChild(empty);
            return;
        }

        items.forEach((item, i) => {
            const tag = document.createElement('span');
            tag.className = 'data-tag';
            tag.textContent = item;
            tag.style.animationDelay = (i * 50) + 'ms';
            container.appendChild(tag);
        });
    }

    // ==================== Animate Number ====================
    function animateNumber(el, target) {
        const duration = 600;
        const start = parseInt(el.textContent) || 0;
        const startTime = performance.now();

        function update(currentTime) {
            const progress = Math.min((currentTime - startTime) / duration, 1);
            const eased = 1 - Math.pow(1 - progress, 3); // ease-out cubic
            const current = Math.round(start + (target - start) * eased);
            el.textContent = current;

            if (progress < 1) {
                requestAnimationFrame(update);
            }
        }

        requestAnimationFrame(update);
    }

    // ==================== JSON Toggle ====================
    function toggleJson() {
        const isOpen = jsonOutput.style.display !== 'none';
        jsonOutput.style.display = isOpen ? 'none' : 'block';
        jsonToggle.classList.toggle('open', !isOpen);
    }

    // ==================== Error Handling ====================
    function showError(msg) {
        errorMessage.textContent = msg;
        errorMessage.classList.add('show');
    }

    function hideError() {
        errorMessage.classList.remove('show');
    }

    // ==================== Clear ====================
    function handleClear() {
        dataInput.value = '';
        hideError();
        responseSection.style.display = 'none';
        dataInput.focus();
    }
})();
