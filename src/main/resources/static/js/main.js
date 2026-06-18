// Menu Toggle + Active nav highlight
document.addEventListener('DOMContentLoaded', function() {
    const toggleBtn = document.getElementById('menu-toggle');
    const wrapper = document.getElementById('wrapper');

    if (toggleBtn) {
        toggleBtn.addEventListener('click', function() {
            wrapper.classList.toggle('sidebar-open');
        });
    }

    // Tema claro/escuro
    const themeToggle = document.getElementById('theme-toggle');
    const applyThemeIcon = function () {
        if (!themeToggle) return;
        const dark = document.documentElement.getAttribute('data-theme') === 'dark';
        themeToggle.innerHTML = dark ? '<i class="fas fa-sun"></i>' : '<i class="fas fa-moon"></i>';
        themeToggle.title = dark ? 'Mudar para tema claro' : 'Mudar para tema escuro';
    };
    applyThemeIcon();
    if (themeToggle) {
        themeToggle.addEventListener('click', function () {
            const next = document.documentElement.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
            document.documentElement.setAttribute('data-theme', next);
            try { localStorage.setItem('erp-theme', next); } catch (e) {}
            applyThemeIcon();
        });
    }

    // Destaca o item de menu correspondente à rota atual
    const path = window.location.pathname;
    let best = null, bestLen = -1;
    document.querySelectorAll('.sidebar-nav .nav-item').forEach(function(link) {
        const href = link.getAttribute('href');
        if (!href || href === '#' || link.target === '_blank') return;
        if (path === href || (href !== '/' && path.startsWith(href))) {
            if (href.length > bestLen) { best = link; bestLen = href.length; }
        }
    });
    if (best) best.classList.add('active');

    // Inicializar tooltips do Bootstrap
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });

    // Inicializar popovers do Bootstrap
    const popoverTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="popover"]'));
    popoverTriggerList.map(function (popoverTriggerEl) {
        return new bootstrap.Popover(popoverTriggerEl);
    });
});

// Função para mostrar loading
function showLoading(element) {
    const spinner = document.createElement('div');
    spinner.className = 'spinner-border';
    spinner.role = 'status';
    element.appendChild(spinner);
}

// Função para remover loading
function hideLoading(element) {
    const spinner = element.querySelector('.spinner-border');
    if (spinner) {
        spinner.remove();
    }
}

// Função para mostrar alerta
function showAlert(message, type = 'info') {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show`;
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;

    const container = document.querySelector('main');
    if (container) {
        container.insertBefore(alertDiv, container.firstChild);

        // Auto-remove após 5 segundos
        setTimeout(() => {
            alertDiv.remove();
        }, 5000);
    }
}

// Função para confirmar ação
function confirmAction(message = 'Tem certeza que deseja continuar?') {
    return confirm(message);
}

// Função para formatar moeda
function formatCurrency(value) {
    return new Intl.NumberFormat('pt-BR', {
        style: 'currency',
        currency: 'BRL'
    }).format(value);
}

// Função para formatar data
function formatDate(dateString) {
    const date = new Date(dateString);
    return new Intl.DateTimeFormat('pt-BR', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    }).format(date);
}

// Função para deletar com confirmação
function deleteWithConfirmation(id, entityName = 'item') {
    if (confirmAction(`Tem certeza que deseja deletar este ${entityName}?`)) {
        // Implementar lógica de delete via AJAX
        console.log(`Deletando ${entityName} com ID: ${id}`);
    }
}

// Validação de formulário
document.addEventListener('submit', function(event) {
    const form = event.target;
    if (!form.classList.contains('needs-validation')) {
        return;
    }

    if (!form.checkValidity()) {
        event.preventDefault();
        event.stopPropagation();
    }

    form.classList.add('was-validated');
}, true);

// AJAX Helper
const ApiClient = {
    async request(method, url, data = null) {
        const options = {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-Token': document.querySelector('meta[name="csrf-token"]')?.content || ''
            }
        };

        if (data) {
            options.body = JSON.stringify(data);
        }

        try {
            const response = await fetch(url, options);

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('Erro na requisição:', error);
            showAlert('Erro ao processar requisição', 'danger');
            throw error;
        }
    },

    get(url) {
        return this.request('GET', url);
    },

    post(url, data) {
        return this.request('POST', url, data);
    },

    put(url, data) {
        return this.request('PUT', url, data);
    },

    delete(url) {
        return this.request('DELETE', url);
    }
};

// Chart.js Configuration
const ChartConfig = {
    defaultOptions: {
        responsive: true,
        maintainAspectRatio: true,
        plugins: {
            legend: {
                position: 'top',
            },
            title: {
                display: true,
                font: {
                    size: 16,
                    weight: 'bold'
                }
            }
        },
        scales: {
            y: {
                beginAtZero: true
            }
        }
    },

    colors: {
        primary: '#667eea',
        secondary: '#764ba2',
        success: '#48bb78',
        danger: '#f56565',
        warning: '#ed8936',
        info: '#4299e1'
    }
};

// Datatable Helper
const DataTableHelper = {
    init(tableId, options = {}) {
        const table = document.getElementById(tableId);
        if (!table) return;

        // Implementar lógica de datatable se necessário
        console.log(`Datatable ${tableId} inicializado`);
    }
};

// Export to CSV
function exportToCSV(tableId, filename = 'export.csv') {
    const table = document.getElementById(tableId);
    if (!table) return;

    let csv = [];
    const rows = table.querySelectorAll('tr');

    rows.forEach(row => {
        const cols = row.querySelectorAll('td, th');
        const csvRow = [];

        cols.forEach(col => {
            csvRow.push('"' + col.innerText.replace(/"/g, '""') + '"');
        });

        csv.push(csvRow.join(','));
    });

    downloadCSV(csv.join('\n'), filename);
}

function downloadCSV(csv, filename) {
    const csvFile = new Blob([csv], { type: 'text/csv' });
    const downloadLink = document.createElement('a');
    downloadLink.href = URL.createObjectURL(csvFile);
    downloadLink.download = filename;
    document.body.appendChild(downloadLink);
    downloadLink.click();
    document.body.removeChild(downloadLink);
}

console.log('Main.js loaded successfully');
