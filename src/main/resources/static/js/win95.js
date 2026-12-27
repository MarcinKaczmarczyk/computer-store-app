document.addEventListener("DOMContentLoaded", () => {
    // --- OKNA MODALNE (np. ReadMe.txt) ---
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
        }
    });

    // --- MENU START ---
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

    // --- LIVE PODGLĄD SUMY NA STRONIE KASY (ZMIANA DOSTAWY) ---
    const checkoutSummary = document.getElementById("checkout-totals");
    if (checkoutSummary) {
        const productsTotal = Number(checkoutSummary.dataset.productsTotal || "0");
        const deliveryEl = document.getElementById("checkout-delivery-amount");
        const grandTotalEl = document.getElementById("checkout-grand-total");
        const deliveryRadios = document.querySelectorAll('input[name="deliveryMethodId"]');

        const formatPln = (val) =>
            val.toFixed(2).replace(".", ",").replace(/\B(?=(\d{3})+(?!\d))/g, " ") + " PLN";

        const recalculateTotals = () => {
            const checked = document.querySelector('input[name="deliveryMethodId"]:checked');
            const deliveryPrice = checked ? Number(checked.dataset.price || "0") : 0;
            if (deliveryEl) deliveryEl.textContent = formatPln(deliveryPrice);
            if (grandTotalEl) grandTotalEl.textContent = formatPln(productsTotal + deliveryPrice);
        };

        deliveryRadios.forEach((radio) => radio.addEventListener("change", recalculateTotals));
        recalculateTotals();
    }

    // --- ZEGAR SYSTEMOWY ---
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
});
