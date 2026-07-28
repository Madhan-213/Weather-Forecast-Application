/* ==========================================================================
   WEATHER FORECAST APPLICATION - MAIN INTERACTIVE LOGIC
   ========================================================================== */

document.addEventListener('DOMContentLoaded', () => {
    initTheme();
    initUnitToggle();
    initSearchAutocomplete();
    initKeyboardShortcuts();
    initAutoRefresh();
});

/**
 * Initialize Light / Dark Mode Preference from localStorage
 */
function initTheme() {
    const themeBtn = document.getElementById('theme-toggle-btn');
    const savedTheme = localStorage.getItem('weather_app_theme') || 'dark';

    if (savedTheme === 'light') {
        document.documentElement.setAttribute('data-theme', 'light');
        if (themeBtn) themeBtn.innerHTML = '<i class="fa-solid fa-moon"></i>';
    } else {
        document.documentElement.setAttribute('data-theme', 'dark');
        if (themeBtn) themeBtn.innerHTML = '<i class="fa-solid fa-sun"></i>';
    }

    if (themeBtn) {
        themeBtn.addEventListener('click', () => {
            const currentTheme = document.documentElement.getAttribute('data-theme');
            const newTheme = currentTheme === 'light' ? 'dark' : 'light';

            document.documentElement.setAttribute('data-theme', newTheme);
            localStorage.setItem('weather_app_theme', newTheme);

            themeBtn.innerHTML = newTheme === 'light' 
                ? '<i class="fa-solid fa-moon"></i>' 
                : '<i class="fa-solid fa-sun"></i>';
        });
    }
}

/**
 * Handle Celsius / Fahrenheit Unit Switcher
 */
function initUnitToggle() {
    const btnC = document.getElementById('btn-unit-c');
    const btnF = document.getElementById('btn-unit-f');

    if (!btnC || !btnF) return;

    btnC.addEventListener('click', () => switchUnit('C'));
    btnF.addEventListener('click', () => switchUnit('F'));
}

function switchUnit(unit) {
    const currentUrl = new URL(window.location.href);
    currentUrl.searchParams.set('unit', unit);
    showLoadingSpinner();
    window.location.href = currentUrl.toString();
}

/**
 * Live Search Autocomplete Suggestions with Debouncing
 */
function initSearchAutocomplete() {
    const searchInput = document.getElementById('city-search-input');
    const dropdown = document.getElementById('suggestions-dropdown');

    if (!searchInput || !dropdown) return;

    let debounceTimer;

    searchInput.addEventListener('input', (e) => {
        const query = e.target.value.trim();
        clearTimeout(debounceTimer);

        if (query.length < 2) {
            dropdown.classList.remove('show');
            dropdown.innerHTML = '';
            return;
        }

        debounceTimer = setTimeout(() => {
            fetch(`/api/weather/suggestions?query=${encodeURIComponent(query)}`)
                .then(res => res.json())
                .then(suggestions => {
                    dropdown.innerHTML = '';
                    if (!suggestions || suggestions.length === 0) {
                        dropdown.classList.remove('show');
                        return;
                    }

                    suggestions.forEach(item => {
                        const div = document.createElement('div');
                        div.className = 'suggestion-item';
                        div.innerHTML = `<i class="fa-solid fa-location-dot text-accent"></i> ${item.displayName}`;
                        div.addEventListener('click', () => {
                            searchInput.value = item.name;
                            dropdown.classList.remove('show');
                            submitSearch(item.name);
                        });
                        dropdown.appendChild(div);
                    });

                    dropdown.classList.add('show');
                })
                .catch(err => console.error('Error fetching suggestions:', err));
        }, 300);
    });

    // Close dropdown on outside click
    document.addEventListener('click', (e) => {
        if (!searchInput.contains(e.target) && !dropdown.contains(e.target)) {
            dropdown.classList.remove('show');
        }
    });
}

function submitSearch(cityName) {
    if (!cityName) return;
    const currentUrl = new URL(window.location.href);
    currentUrl.pathname = '/weather';
    currentUrl.searchParams.set('city', cityName);
    showLoadingSpinner();
    window.location.href = currentUrl.toString();
}

/**
 * Keyboard Shortcuts:
 * Press '/' anywhere to focus search box.
 * Press 'Enter' to submit search.
 */
function initKeyboardShortcuts() {
    const searchInput = document.getElementById('city-search-input');
    if (!searchInput) return;

    document.addEventListener('keydown', (e) => {
        if (e.key === '/' && document.activeElement !== searchInput) {
            e.preventDefault();
            searchInput.focus();
            searchInput.select();
        }
    });
}

/**
 * Auto Refresh Weather Button
 */
function initAutoRefresh() {
    const refreshBtn = document.getElementById('refresh-weather-btn');
    if (!refreshBtn) return;

    refreshBtn.addEventListener('click', () => {
        refreshBtn.classList.add('fa-spin');
        showLoadingSpinner();
        window.location.reload();
    });
}

/**
 * Show / Hide Global Loading Spinner
 */
function showLoadingSpinner() {
    const spinner = document.getElementById('global-loading-spinner');
    if (spinner) spinner.classList.add('active');
}

function hideLoadingSpinner() {
    const spinner = document.getElementById('global-loading-spinner');
    if (spinner) spinner.classList.remove('active');
}
