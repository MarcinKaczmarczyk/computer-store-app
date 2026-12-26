document.addEventListener("DOMContentLoaded", () => {
    const PRODUCTS = [
        {
            id: 1,
            name: "Intel Pentium MMX 233 MHz",
            category: "CPU",
            categoryLabel: "Procesor",
            price: 349.00,
            shortSpec: "Socket 7 • 233 MHz • Technologia MMX",
            details: "Kultowy procesor z instrukcjami multimedialnymi MMX, 32 KB pamięci podręcznej L1 oraz magistralą 66 MHz.",
            icon: `<svg width="48" height="48" viewBox="0 0 40 40"><rect x="6" y="6" width="28" height="28" fill="#222" stroke="#ffd700" stroke-width="2"/><rect x="12" y="12" width="16" height="16" fill="#444"/><text x="20" y="23" font-size="7" fill="#ffd700" text-anchor="middle">MMX</text></svg>`
        },
        {
            id: 2,
            name: "AMD Ryzen 7 9800X3D",
            category: "CPU",
            categoryLabel: "Procesor",
            price: 2199.00,
            shortSpec: "AM5 • 8 rdzeni • 96 MB 3D V-Cache",
            details: "Nowoczesny procesor do gier i stacji roboczych z pamięcią 3D V-Cache drugiej generacji.",
            icon: `<svg width="48" height="48" viewBox="0 0 40 40"><rect x="6" y="6" width="28" height="28" fill="#1e3a2f" stroke="#c0c0c0" stroke-width="2"/><rect x="11" y="11" width="18" height="18" fill="#c0c0c0"/><text x="20" y="23" font-size="6.5" fill="#000" text-anchor="middle">X3D</text></svg>`
        },
        {
            id: 3,
            name: "3dfx Voodoo2 12 MB PCI",
            category: "GPU",
            categoryLabel: "Karta Graficzna",
            price: 690.00,
            shortSpec: "PCI • 12 MB EDO DRAM • Obsługa SLI",
            details: "Legendarny akcelerator 3D obsługujący API Glide. Możliwość spięcia dwóch kart kablem SLI.",
            icon: `<svg width="48" height="48" viewBox="0 0 40 40"><rect x="4" y="10" width="32" height="18" fill="#006400" stroke="#000" stroke-width="2"/><rect x="10" y="14" width="8" height="8" fill="#111"/><rect x="22" y="14" width="8" height="8" fill="#111"/></svg>`
        },
        {
            id: 4,
            name: "Radeon RX 9070 XT 16 GB",
            category: "GPU",
            categoryLabel: "Karta Graficzna",
            price: 2999.00,
            shortSpec: "PCIe 5.0 • 16 GB GDDR6 • RDNA 4",
            details: "Wydajna karta graficzna do rozdzielczości 1440p oraz 4K ze sprzętowym śledzeniem promieni.",
            icon: `<svg width="48" height="48" viewBox="0 0 40 40"><rect x="3" y="10" width="34" height="18" fill="#333" stroke="#000" stroke-width="2"/><circle cx="14" cy="19" r="5" fill="#808080"/><circle cx="26" cy="19" r="5" fill="#808080"/></svg>`
        },
        {
            id: 5,
            name: "SDRAM PC100 128 MB",
            category: "RAM",
            categoryLabel: "Pamięć RAM",
            price: 89.00,
            shortSpec: "DIMM 168-pin • 100 MHz • CL2",
            details: "Moduł pamięci operacyjnej SDRAM kompatybilny z chipsetami Intel 440BX.",
            icon: `<svg width="48" height="48" viewBox="0 0 40 40"><rect x="4" y="13" width="32" height="14" fill="#006400" stroke="#000"/><rect x="8" y="16" width="5" height="8" fill="#111"/><rect x="17" y="16" width="5" height="8" fill="#111"/><rect x="26" y="16" width="5" height="8" fill="#111"/></svg>`
        },
        {
            id: 6,
            name: "DDR5 32 GB (2x16) 6000 MHz",
            category: "RAM",
            categoryLabel: "Pamięć RAM",
            price: 489.00,
            shortSpec: "DDR5 • 6000 MT/s • CL30 EXPO",
            details: "Zestaw dwukanałowy z aluminiowymi radiatorami i niskimi opóźnieniami CL30.",
            icon: `<svg width="48" height="48" viewBox="0 0 40 40"><rect x="4" y="12" width="32" height="15" fill="#111" stroke="#c0c0c0" stroke-width="1.5"/><line x1="8" y1="15" x2="32" y2="15" stroke="#00ffff"/></svg>`
        },
        {
            id: 7,
            name: "Stacja Dyskietek 3.5\" 1.44 MB",
            category: "STORAGE",
            categoryLabel: "Nośnik",
            price: 65.00,
            shortSpec: "FDD 34-pin • Beżowy panel przedni",
            details: "Niezawodny napęd dyskietek 3.5 cala z diodą aktywności i przyciskiem wysuwania.",
            icon: `<svg width="48" height="48" viewBox="0 0 40 40"><rect x="8" y="6" width="24" height="28" fill="#000080" stroke="#000" stroke-width="2"/><rect x="13" y="6" width="14" height="9" fill="#c0c0c0"/><rect x="12" y="21" width="16" height="11" fill="#fff"/></svg>`
        },
        {
            id: 8,
            name: "Dysk NVMe SSD 2 TB PCIe 4.0",
            category: "STORAGE",
            categoryLabel: "Dysk SSD",
            price: 549.00,
            shortSpec: "M.2 2280 • Odczyt 7300 MB/s",
            details: "Szybki dysk półprzewodnikowy z pamięcią podręczną DRAM i radiatorami grafenowymi.",
            icon: `<svg width="48" height="48" viewBox="0 0 40 40"><rect x="6" y="14" width="28" height="12" fill="#222" stroke="#ffd700"/><rect x="10" y="17" width="8" height="6" fill="#555"/><rect x="21" y="17" width="9" height="6" fill="#555"/></svg>`
        }
    ];

    let selectedCategory = "ALL";
    let searchQuery = "";
    let cart = JSON.parse(localStorage.getItem("kakuteshop_cart") || "[]");

    const productGrid = document.getElementById("product-grid");
    const statusText = document.getElementById("browser-status-text");

    function formatPrice(value) {
        return value.toFixed(2).replace(".", ",") + " PLN";
    }

    // --- KATALOG PRODUKTÓW (tylko na stronie głównej) ---
    function renderProducts() {
        if (!productGrid) return;

        const filtered = PRODUCTS.filter(product => {
            const matchesCategory = selectedCategory === "ALL" || product.category === selectedCategory;
            const matchesQuery = product.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
                product.shortSpec.toLowerCase().includes(searchQuery.toLowerCase());
            return matchesCategory && matchesQuery;
        });

        productGrid.innerHTML = filtered.map(product => `
            <article class="product-card">
                <div>
                    <div class="product-thumb">${product.icon}</div>
                    <div style="margin-top:6px;">
                        <span class="product-badge">${product.categoryLabel}</span>
                    </div>
                    <h4 class="product-title">${product.name}</h4>
                    <p class="product-spec">${product.shortSpec}</p>
                </div>
                <div>
                    <div class="product-price">${formatPrice(product.price)}</div>
                    <div class="product-actions">
                        <button type="button" class="win95-btn" data-details-id="${product.id}">Opis</button>
                        <button type="button" class="win95-btn primary-btn" data-add-id="${product.id}">+ Koszyk</button>
                    </div>
                </div>
            </article>
        `).join("");

        if (statusText) {
            statusText.textContent = `Wyświetlono obiektów: ${filtered.length}`;
        }
    }

    // --- KOSZYK ---
    function saveCart() {
        localStorage.setItem("kakuteshop_cart", JSON.stringify(cart));
        updateCartUI();
    }

    function addToCart(productId) {
        const existing = cart.find(item => item.id === productId);
        if (existing) {
            existing.qty += 1;
        } else {
            const product = PRODUCTS.find(p => p.id === productId);
            if (product) {
                cart.push({ id: product.id, name: product.name, price: product.price, qty: 1 });
            }
        }
        saveCart();
    }

    function updateCartUI() {
        const totalItems = cart.reduce((sum, item) => sum + item.qty, 0);
        const totalPrice = cart.reduce((sum, item) => sum + item.price * item.qty, 0);

        const desktopCount = document.getElementById("desktop-cart-count");
        const toolbarCount = document.getElementById("toolbar-cart-count");
        const cartTotal = document.getElementById("cart-total");

        if (desktopCount) desktopCount.textContent = totalItems;
        if (toolbarCount) toolbarCount.textContent = totalItems;
        if (cartTotal) cartTotal.textContent = formatPrice(totalPrice);

        const cartContainer = document.getElementById("cart-items");
        if (!cartContainer) return;

        if (cart.length === 0) {
            cartContainer.innerHTML = "<p>Twój koszyk jest pusty. Wybierz podzespoły z katalogu.</p>";
            return;
        }

        cartContainer.innerHTML = cart.map(item => `
            <div class="cart-item">
                <div>
                    <strong>${item.name}</strong><br>
                    <span>${formatPrice(item.price)} × ${item.qty}</span>
                </div>
                <div class="cart-item-controls">
                    <button type="button" class="win95-btn" data-cart-dec="${item.id}">-</button>
                    <span>${item.qty}</span>
                    <button type="button" class="win95-btn" data-cart-inc="${item.id}">+</button>
                    <button type="button" class="win95-btn" data-cart-del="${item.id}">Usuń</button>
                </div>
            </div>
        `).join("");
    }

    // --- OBSŁUGA ZDARZEŃ ---
    document.addEventListener("click", (e) => {
        const openModalBtn = e.target.closest("[data-open-modal]");
        if (openModalBtn) {
            document.getElementById(openModalBtn.dataset.openModal)?.classList.remove("hidden");
            document.getElementById("start-menu")?.classList.add("hidden");
            document.getElementById("start-btn")?.classList.remove("active");
            return;
        }

        const closeModalBtn = e.target.closest("[data-close-modal]");
        if (closeModalBtn) {
            document.getElementById(closeModalBtn.dataset.closeModal)?.classList.add("hidden");
            return;
        }

        if (e.target.classList.contains("modal-backdrop")) {
            e.target.classList.add("hidden");
            return;
        }

        const addBtn = e.target.closest("[data-add-id]");
        if (addBtn) {
            addToCart(Number(addBtn.dataset.addId));
            return;
        }

        const detailsBtn = e.target.closest("[data-details-id]");
        if (detailsBtn) {
            const product = PRODUCTS.find(p => p.id === Number(detailsBtn.dataset.detailsId));
            if (product) {
                document.getElementById("details-title").textContent = product.name;
                document.getElementById("details-content").innerHTML = `
                    <div style="display:flex; gap:12px; align-items:center; margin-bottom:10px;">
                        <div class="product-thumb" style="width:76px; flex-shrink:0;">${product.icon}</div>
                        <div>
                            <strong>${product.name}</strong><br>
                            <span>Kategoria: ${product.categoryLabel}</span><br>
                            <span class="product-price">${formatPrice(product.price)}</span>
                        </div>
                    </div>
                    <div class="sunken-panel readme-box">${product.details}</div>
                    <div class="form-actions">
                        <button type="button" class="win95-btn primary-btn" data-add-id="${product.id}">Dodaj do koszyka</button>
                        <button type="button" class="win95-btn" data-close-modal="modal-details">Zamknij</button>
                    </div>
                `;
                document.getElementById("modal-details")?.classList.remove("hidden");
            }
            return;
        }

        if (e.target.dataset.cartInc) {
            const item = cart.find(i => i.id === Number(e.target.dataset.cartInc));
            if (item) { item.qty += 1; saveCart(); }
            return;
        }

        if (e.target.dataset.cartDec) {
            const id = Number(e.target.dataset.cartDec);
            const item = cart.find(i => i.id === id);
            if (item) {
                item.qty -= 1;
                if (item.qty <= 0) cart = cart.filter(i => i.id !== id);
                saveCart();
            }
            return;
        }

        if (e.target.dataset.cartDel) {
            cart = cart.filter(i => i.id !== Number(e.target.dataset.cartDel));
            saveCart();
        }
    });

    const categoryFilters = document.getElementById("category-filters");
    if (categoryFilters) {
        categoryFilters.addEventListener("click", (e) => {
            const btn = e.target.closest("[data-category]");
            if (!btn) return;
            categoryFilters.querySelectorAll(".win95-btn").forEach(b => b.classList.remove("active"));
            btn.classList.add("active");
            selectedCategory = btn.dataset.category;
            renderProducts();
        });
    }

    const searchInput = document.getElementById("search-input");
    if (searchInput) {
        searchInput.addEventListener("input", (e) => {
            searchQuery = e.target.value;
            renderProducts();
        });
    }

    document.getElementById("clear-cart-btn")?.addEventListener("click", () => {
        cart = [];
        saveCart();
    });

    document.getElementById("checkout-btn")?.addEventListener("click", () => {
        if (cart.length === 0) {
            alert("Koszyk jest pusty!");
            return;
        }
        alert("Zamówienie zostało przyjęte do realizacji!");
        cart = [];
        saveCart();
        document.getElementById("modal-cart")?.classList.add("hidden");
    });

    // Menu Start
    const startBtn = document.getElementById("start-btn");
    const startMenu = document.getElementById("start-menu");

    if (startBtn && startMenu) {
        startBtn.addEventListener("click", (e) => {
            e.stopPropagation();
            startMenu.classList.toggle("hidden");
            startBtn.classList.toggle("active");
        });

        document.addEventListener("click", (e) => {
            if (!startMenu.contains(e.target) && e.target !== startBtn) {
                startMenu.classList.add("hidden");
                startBtn.classList.remove("active");
            }
        });
    }

    // Zegar systemowy
    function updateClock() {
        const clockEl = document.getElementById("clock");
        if (!clockEl) return;
        const now = new Date();
        clockEl.textContent = now.toLocaleTimeString("pl-PL", {
            hour: "2-digit",
            minute: "2-digit"
        });
    }

    updateClock();
    setInterval(updateClock, 15000);
    renderProducts();
    updateCartUI();
});