(() => {
    const root = document.documentElement;
    const storedTheme = localStorage.getItem("localfix-theme");
    const prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;

    if (storedTheme === "dark" || (!storedTheme && prefersDark)) {
        root.classList.add("dark");
    }

    window.toggleTheme = () => {
        root.classList.toggle("dark");
        localStorage.setItem("localfix-theme", root.classList.contains("dark") ? "dark" : "light");
    };

    window.toggleSidebar = () => {
        const sidebar = document.getElementById("app-sidebar");
        if (sidebar) {
            sidebar.classList.toggle("-translate-x-full");
        }
    };

    window.toggleTopNav = () => {
        const nav = document.getElementById("top-nav-mobile");
        if (nav) {
            nav.classList.toggle("hidden");
        }
    };

    window.openModal = (id) => {
        const modal = document.getElementById(id);
        if (modal) {
            modal.classList.remove("hidden");
            modal.classList.add("flex");
        }
    };

    window.closeModal = (id) => {
        const modal = document.getElementById(id);
        if (modal) {
            modal.classList.add("hidden");
            modal.classList.remove("flex");
        }
    };

    window.detectLocation = () => {
        const status = document.getElementById("location-status");
        if (!navigator.geolocation) {
            if (status) status.textContent = "Geolocation is not supported by this browser.";
            return;
        }
        if (status) status.textContent = "Requesting location permission...";
        navigator.geolocation.getCurrentPosition(
            (position) => {
                const latitude = document.getElementById("latitude");
                const longitude = document.getElementById("longitude");
                if (latitude) latitude.value = position.coords.latitude.toFixed(7);
                if (longitude) longitude.value = position.coords.longitude.toFixed(7);
                if (status) status.textContent = "Location detected. Save to update your profile.";
                window.renderLocalFixMap(position.coords.latitude, position.coords.longitude, "Detected location");
            },
            () => {
                if (status) status.textContent = "Location permission was denied or unavailable.";
            },
            {enableHighAccuracy: true, timeout: 12000}
        );
    };

    window.renderLocalFixMap = (lat, lng, label = "Location") => {
        const el = document.getElementById("location-map");
        if (!el || !window.L || lat === null || lng === null || lat === "" || lng === "") return;
        const latitude = Number(lat);
        const longitude = Number(lng);
        if (Number.isNaN(latitude) || Number.isNaN(longitude)) return;
        if (window.localFixMap) {
            window.localFixMap.remove();
        }
        window.localFixMap = L.map(el, {scrollWheelZoom: false}).setView([latitude, longitude], 13);
        L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
            maxZoom: 19,
            attribution: "&copy; OpenStreetMap"
        }).addTo(window.localFixMap);
        L.marker([latitude, longitude]).addTo(window.localFixMap).bindPopup(label).openPopup();
    };

    const container = document.getElementById("toast-container");
    if (container) {
        [...container.children].forEach((toast, index) => {
            const removeToast = () => toast.remove();
            setTimeout(removeToast, 4200 + index * 300);
            toast.addEventListener("click", removeToast);
        });
    }
})();
