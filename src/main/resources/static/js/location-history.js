/* ==========================================================================
   WEATHER FORECAST APPLICATION - GEOLOCATION, HISTORY & FAVORITES MANAGEMENT
   ========================================================================== */

document.addEventListener('DOMContentLoaded', () => {
    initGeolocation();
    initRecentSearches();
    initFavorites();
});

/**
 * HTML5 Geolocation Auto-Detection
 */
function initGeolocation() {
    const locBtn = document.getElementById('btn-detect-location');
    if (!locBtn) return;

    locBtn.addEventListener('click', () => {
        if (!navigator.geolocation) {
            alert('Geolocation is not supported by your browser.');
            return;
        }

        locBtn.classList.add('disabled');
        locBtn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Locating...';

        navigator.geolocation.getCurrentPosition(
            (position) => {
                const lat = position.coords.latitude;
                const lon = position.coords.longitude;

                const currentUrl = new URL(window.location.href);
                currentUrl.pathname = '/weather';
                currentUrl.searchParams.set('city', 'Bangalore'); // Fallback city reference
                
                // Fetch location weather via API
                fetch(`/api/weather/location?lat=${lat}&lon=${lon}`)
                    .then(res => res.json())
                    .then(data => {
                        if (data && data.cityName) {
                            submitSearch(data.cityName);
                        }
                    })
                    .catch(err => {
                        console.error('Error fetching location weather:', err);
                        locBtn.innerHTML = '<i class="fa-solid fa-location-crosshairs"></i> Auto-Detect';
                        locBtn.classList.remove('disabled');
                    });
            },
            (error) => {
                console.warn('Geolocation error:', error.message);
                alert('Could not detect location. Please check your browser location permissions.');
                locBtn.innerHTML = '<i class="fa-solid fa-location-crosshairs"></i> Auto-Detect';
                locBtn.classList.remove('disabled');
            }
        );
    });
}

/**
 * Manage Recent Searches (Stored in localStorage)
 */
function initRecentSearches() {
    const activeCity = document.body.dataset.activeCity;
    const historyContainer = document.getElementById('recent-searches-container');

    if (!historyContainer) return;

    let history = JSON.parse(localStorage.getItem('weather_app_history') || '[]');

    if (activeCity && !history.includes(activeCity)) {
        history.unshift(activeCity);
        if (history.length > 5) history.pop();
        localStorage.setItem('weather_app_history', JSON.stringify(history));
    }

    renderHistoryPills(history, historyContainer);
}

function renderHistoryPills(history, container) {
    container.innerHTML = '';

    if (history.length === 0) {
        container.style.display = 'none';
        return;
    }

    container.style.display = 'flex';
    history.forEach(city => {
        const pill = document.createElement('span');
        pill.className = 'history-pill';
        pill.innerHTML = `<i class="fa-solid fa-clock-rotate-left"></i> ${city}`;
        pill.addEventListener('click', () => submitSearch(city));
        container.appendChild(pill);
    });
}

/**
 * Manage Favorite Cities (Stored in localStorage)
 */
function initFavorites() {
    const favBtn = document.getElementById('btn-favorite-toggle');
    const activeCity = document.body.dataset.activeCity;
    const favoritesContainer = document.getElementById('favorite-cities-container');

    let favorites = JSON.parse(localStorage.getItem('weather_app_favorites') || '[]');

    if (favBtn && activeCity) {
        const isFav = favorites.includes(activeCity);
        updateFavButtonState(favBtn, isFav);

        favBtn.addEventListener('click', () => {
            let favs = JSON.parse(localStorage.getItem('weather_app_favorites') || '[]');
            if (favs.includes(activeCity)) {
                favs = favs.filter(c => c !== activeCity);
                updateFavButtonState(favBtn, false);
            } else {
                favs.push(activeCity);
                updateFavButtonState(favBtn, true);
            }
            localStorage.setItem('weather_app_favorites', JSON.stringify(favs));
            if (favoritesContainer) renderFavoritePills(favs, favoritesContainer);
        });
    }

    if (favoritesContainer) {
        renderFavoritePills(favorites, favoritesContainer);
    }
}

function updateFavButtonState(btn, isFav) {
    if (isFav) {
        btn.classList.add('active');
        btn.innerHTML = '<i class="fa-solid fa-star text-warning"></i> Saved';
    } else {
        btn.classList.remove('active');
        btn.innerHTML = '<i class="fa-regular fa-star"></i> Favorite';
    }
}

function renderFavoritePills(favorites, container) {
    container.innerHTML = '';
    if (favorites.length === 0) {
        container.style.display = 'none';
        return;
    }

    container.style.display = 'flex';
    favorites.forEach(city => {
        const pill = document.createElement('span');
        pill.className = 'history-pill border-warning';
        pill.innerHTML = `<i class="fa-solid fa-star text-warning"></i> ${city}`;
        pill.addEventListener('click', () => submitSearch(city));
        container.appendChild(pill);
    });
}
