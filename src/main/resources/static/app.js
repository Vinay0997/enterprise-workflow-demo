const statuses = ['RECEIVED', 'PROCESSING', 'APPROVED', 'NEEDS_REVIEW', 'REJECTED'];

const documentForm = document.querySelector('#documentForm');
const telemetryForm = document.querySelector('#telemetryForm');
const refreshButton = document.querySelector('#refreshButton');
const loadTelemetryButton = document.querySelector('#loadTelemetryButton');
const deviceFilter = document.querySelector('#deviceFilter');
const message = document.querySelector('#message');

function showMessage(text, type = 'success') {
    message.textContent = text;
    message.className = `message show ${type}`;
    window.clearTimeout(showMessage.timeout);
    showMessage.timeout = window.setTimeout(() => {
        message.className = 'message';
    }, 4500);
}

async function request(url, options = {}) {
    const response = await fetch(url, options);
    if (!response.ok) {
        let detail = `Request failed with status ${response.status}`;
        try {
            const error = await response.json();
            detail = error.detail || detail;
        } catch (_) {
            // Keep the default error message when the response is not JSON.
        }
        throw new Error(detail);
    }
    return response.json();
}

function jsonOptions(method, body) {
    return {
        method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    };
}

function formatDate(value) {
    return value ? new Date(value).toLocaleString() : '-';
}

function setText(selector, value) {
    document.querySelector(selector).textContent = value;
}

async function loadSummary() {
    const summary = await request('/api/reports/summary');
    setText('#totalDocuments', summary.totalDocuments);
    setText('#processingDocuments', summary.documentsByStatus.PROCESSING || 0);
    setText('#totalTelemetry', summary.totalTelemetryReadings);
    setText('#activeDevices', Object.keys(summary.readingsByDevice || {}).length);
    setText('#reportTelemetryTotal', summary.totalTelemetryReadings);

    const summaryContainer = document.querySelector('#statusSummary');
    summaryContainer.innerHTML = '';
    statuses.forEach(status => {
        const row = document.createElement('div');
        row.className = 'summary-row';
        row.innerHTML = `<span>${status.replace('_', ' ')}</span><strong>${summary.documentsByStatus[status] || 0}</strong>`;
        summaryContainer.appendChild(row);
    });
}

function createStatusSelect(documentRecord) {
    const select = document.createElement('select');
    select.className = 'status-select';
    statuses.forEach(status => {
        const option = document.createElement('option');
        option.value = status;
        option.textContent = status.replace('_', ' ');
        option.selected = status === documentRecord.status;
        select.appendChild(option);
    });
    select.addEventListener('change', async () => {
        try {
            await request(`/api/documents/${documentRecord.id}/status`, jsonOptions('PATCH', { status: select.value }));
            showMessage(`Document status updated to ${select.value}.`);
            await refreshData();
        } catch (error) {
            showMessage(error.message, 'error');
            select.value = documentRecord.status;
        }
    });
    return select;
}

async function loadDocuments() {
    const page = await request('/api/documents?page=0&size=50&sort=submittedAt,desc');
    const table = document.querySelector('#documentsTable');
    const empty = document.querySelector('#emptyDocuments');
    table.innerHTML = '';
    setText('#documentCount', `${page.totalElements} record${page.totalElements === 1 ? '' : 's'}`);
    empty.style.display = page.content.length ? 'none' : 'block';

    page.content.forEach(documentRecord => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td><strong>${documentRecord.fileName}</strong></td>
            <td>${documentRecord.documentType}</td>
            <td>${documentRecord.submittedBy}</td>
            <td></td>
            <td>${formatDate(documentRecord.submittedAt)}</td>
        `;
        row.children[3].appendChild(createStatusSelect(documentRecord));
        table.appendChild(row);
    });
}

async function loadTelemetry() {
    const deviceId = deviceFilter.value.trim();
    if (!deviceId) return;
    const page = await request(`/api/telemetry?deviceId=${encodeURIComponent(deviceId)}&page=0&size=50&sort=recordedAt,desc`);
    const table = document.querySelector('#telemetryTable');
    const empty = document.querySelector('#emptyTelemetry');
    table.innerHTML = '';
    empty.style.display = page.content.length ? 'none' : 'block';
    page.content.forEach(reading => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td><strong>${reading.deviceId}</strong></td>
            <td>${reading.readingType}</td>
            <td>${reading.value} ${reading.unit}</td>
            <td>${formatDate(reading.recordedAt)}</td>
        `;
        table.appendChild(row);
    });
}

async function refreshData() {
    try {
        await Promise.all([loadSummary(), loadDocuments(), loadTelemetry()]);
    } catch (error) {
        showMessage(error.message, 'error');
    }
}

documentForm.addEventListener('submit', async event => {
    event.preventDefault();
    const formData = new FormData(documentForm);
    try {
        await request('/api/documents', jsonOptions('POST', Object.fromEntries(formData.entries())));
        documentForm.reset();
        showMessage('Document created successfully.');
        await refreshData();
    } catch (error) {
        showMessage(error.message, 'error');
    }
});

telemetryForm.addEventListener('submit', async event => {
    event.preventDefault();
    const formData = new FormData(telemetryForm);
    const data = Object.fromEntries(formData.entries());
    data.value = Number(data.value);
    try {
        await request('/api/telemetry', jsonOptions('POST', data));
        deviceFilter.value = data.deviceId;
        telemetryForm.reset();
        showMessage('Telemetry reading submitted successfully.');
        await refreshData();
    } catch (error) {
        showMessage(error.message, 'error');
    }
});

refreshButton.addEventListener('click', refreshData);
loadTelemetryButton.addEventListener('click', loadTelemetry);
refreshData();
