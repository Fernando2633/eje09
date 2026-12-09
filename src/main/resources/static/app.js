(() => {
    let authToken = null;

    const statusPill = document.getElementById('status-pill');
    const statusText = document.getElementById('status-text');
    const apiVersion = document.getElementById('api-version');
    const apiTimestamp = document.getElementById('api-timestamp');

    const tokenBadge = document.getElementById('token-badge');
    const clearTokenBtn = document.getElementById('clear-token-btn');

    const tabButtons = document.querySelectorAll('.tab-btn');
    const tabPanels = document.querySelectorAll('.tab-panel');

    const signupForm = document.getElementById('signup-form');
    const loginForm = document.getElementById('login-form');
    const protectedButtons = document.querySelectorAll('.protected-btn');

    const responseStatus = document.getElementById('response-status');
    const responseOutput = document.getElementById('response-output');

    function updateTokenUI() {
        if (authToken) {
            tokenBadge.textContent = 'Sesión JWT activa';
            tokenBadge.className = 'token-badge token-active';
            clearTokenBtn.hidden = false;
        } else {
            tokenBadge.textContent = 'Sin sesión activa';
            tokenBadge.className = 'token-badge token-empty';
            clearTokenBtn.hidden = true;
        }
    }

    function renderResponse(statusCode, payload) {
        responseStatus.textContent = statusCode ? `HTTP ${statusCode}` : 'Error de red';
        responseStatus.className = 'http-status ' + (statusCode >= 200 && statusCode < 300 ? 'http-ok' : 'http-err');
        responseOutput.textContent = typeof payload === 'string'
            ? payload
            : JSON.stringify(payload, null, 2);
    }

    async function callApi(url, options = {}) {
        try {
            const headers = {
                'Accept': 'application/json',
                ...(options.headers || {})
            };

            if (authToken && !headers['Authorization']) {
                headers['Authorization'] = `Bearer ${authToken}`;
            }

            const response = await fetch(url, {
                ...options,
                headers
            });

            const text = await response.text();
            let parsed = text;
            try {
                parsed = text ? JSON.parse(text) : {};
            } catch (_) {
                // Mantiene texto plano si el cuerpo no es JSON
            }

            renderResponse(response.status, parsed);
            return { ok: response.ok, status: response.status, data: parsed };
        } catch (error) {
            renderResponse(0, { error: 'No se pudo conectar con el servidor', detail: error.message });
            return { ok: false, status: 0, data: null };
        }
    }

    async function loadApiStatus() {
        try {
            const response = await fetch('/api/status', { headers: { 'Accept': 'application/json' } });
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}`);
            }
            const data = await response.json();
            statusPill.className = 'status-pill status-online';
            statusText.textContent = `${data.status || 'ONLINE'}`;
            if (data.version) {
                apiVersion.textContent = data.version;
            }
            if (data.timestamp) {
                const date = new Date(data.timestamp);
                apiTimestamp.textContent = Number.isNaN(date.getTime())
                    ? data.timestamp
                    : date.toLocaleString('es-MX');
            }
        } catch (_) {
            statusPill.className = 'status-pill status-offline';
            statusText.textContent = 'SIN CONEXIÓN';
        }
    }

    tabButtons.forEach((btn) => {
        btn.addEventListener('click', () => {
            const target = btn.dataset.tab;
            tabButtons.forEach((b) => {
                const active = b === btn;
                b.classList.toggle('active', active);
                b.setAttribute('aria-selected', String(active));
            });
            tabPanels.forEach((panel) => {
                panel.classList.toggle('active', panel.dataset.panel === target);
            });
        });
    });

    clearTokenBtn.addEventListener('click', () => {
        authToken = null;
        updateTokenUI();
        renderResponse(200, { message: 'Token eliminado de la sesión del navegador.' });
    });

    signupForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        const body = {
            fullName: document.getElementById('signup-name').value,
            email: document.getElementById('signup-email').value,
            password: document.getElementById('signup-password').value
        };

        await callApi('/auth/signup', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
    });

    loginForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        const body = {
            email: document.getElementById('login-email').value,
            password: document.getElementById('login-password').value
        };

        const result = await callApi('/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });

        if (result.ok && result.data && result.data.token) {
            authToken = result.data.token;
            updateTokenUI();
        }
    });

    protectedButtons.forEach((button) => {
        button.addEventListener('click', async () => {
            const endpoint = button.dataset.endpoint;
            await callApi(endpoint, { method: 'GET' });
        });
    });

    updateTokenUI();
    loadApiStatus();
})();
