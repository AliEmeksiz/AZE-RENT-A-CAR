const menuItems = document.querySelectorAll(".menu a");
const mainContent = document.querySelector(".main-content");
const dashboardTitle = mainContent.querySelector("h1");

const dashboardSections = [
    document.querySelector(".stats-grid"),
    document.querySelector(".middle-grid"),
    document.querySelector(".bottom-grid")
];

const pages = {
    reservations: document.querySelector(".reservations-page"),
    customers: document.querySelector(".customers-page"),
    reports: document.querySelector(".reports-page")
};

function hideDashboard() {
    dashboardTitle.style.display = "none";
    dashboardSections.forEach(section => {
        section.style.display = "none";
    });
}

function showDashboard() {
    dashboardTitle.style.display = "block";
    dashboardSections.forEach(section => {
        section.style.display = "";
    });
}

function hidePages() {
    Object.values(pages).forEach(page => {
        if (page) {
            page.classList.remove("active-page");
            page.style.display = "none";
        }
    });
}

function showAdminPage(targetPage, selectedItem) {
    if (!targetPage) {
        return;
    }

    menuItems.forEach(menu => menu.classList.remove("active"));

    if (selectedItem) {
        selectedItem.classList.add("active");
    }

    hidePages();

    if (targetPage === "panel") {
        showDashboard();
        return;
    }

    hideDashboard();

    const page = pages[targetPage];

    if (!page) {
        return;
    }

    page.classList.add("active-page");
    page.style.display = "block";

    if (targetPage === "reservations") {
        loadReservations();
    }

    if (targetPage === "customers") {
        loadCustomers();
    }
}

function activeAdminPage() {
    if (pages.reservations?.classList.contains("active-page")) {
        return "reservations";
    }
    if (pages.customers?.classList.contains("active-page")) {
        return "customers";
    }
    return "panel";
}

function createRentalModal() {
    const modal = document.createElement("div");
    modal.className = "modal-overlay";
    document.body.appendChild(modal);

    modal.addEventListener("click", event => {
        if (event.target === modal) {
            modal.classList.remove("active");
        }
    });

    return modal;
}

function showRentalDetails(row, modal) {
    const title = row.querySelector(".rental-details strong")?.textContent.trim() || "-";
    const contact = row.querySelector(".rental-details small")?.textContent.trim() || "-";
    const startDate = row.querySelector(":scope > small")?.textContent.trim() || "-";
    const [name, car] = title.split(" - ");
    const [email, phone] = contact.split(" · ");

    modal.innerHTML = `
        <div class="customer-card">
            <button class="close-modal">&#215;</button>

            <div class="customer-header">
                <div class="customer-avatar">👤</div>
                <div class="customer-info">
                    <h2>${name || "-"}</h2>
                    <p>${email || "-"}</p>
                </div>
            </div>

            <div class="customer-detail">
                <div class="detail-box">
                    <small>Telefon</small>
                    <strong>${phone || "-"}</strong>
                </div>

                <div class="detail-box">
                    <small>Araç</small>
                    <strong>${car || "-"}</strong>
                </div>

                <div class="detail-box">
                    <small>Başlangıç Tarihi</small>
                    <strong>${startDate}</strong>
                </div>

                <div class="detail-box">
                    <small>Durum</small>
                    <strong>Aktif</strong>
                </div>
            </div>
        </div>
    `;

    modal.classList.add("active");
    modal.querySelector(".close-modal").addEventListener("click", () => {
        modal.classList.remove("active");
    });
}

window.showAdminPage = showAdminPage;

menuItems.forEach(item => {
    item.addEventListener("click", event => {
        if (!item.dataset.page) {
            return;
        }

        event.preventDefault();
        showAdminPage(item.dataset.page, item);
    });
});

const rentalModal = createRentalModal();
document.querySelectorAll(".rental-row").forEach(row => {
    row.addEventListener("click", () => showRentalDetails(row, rentalModal));
});

const reservationTableBody = document.getElementById("reservationTableBody");
const reservationSearchInput = document.getElementById("reservationSearchInput");

function rentalInitials(name) {
    const parts = String(name || "").trim().split(/\s+/).filter(Boolean);
    if (parts.length === 0) {
        return "--";
    }

    const first = parts[0].charAt(0);
    const second = parts.length > 1 ? parts[parts.length - 1].charAt(0) : "";
    return (first + second).toLocaleUpperCase("tr-TR");
}

function rentalStatusLabel(status) {
    return status === "AKTIF" ? "Onaylandı" : "Bekliyor";
}

function rentalStatusClass(status) {
    return status === "AKTIF" ? "confirmed" : "pending";
}

function renderReservationRows(rentals) {
    if (!reservationTableBody || !Array.isArray(rentals) || rentals.length === 0) {
        return;
    }

    reservationTableBody.innerHTML = rentals.map(rental => {
        const customerName = escapeHtml(rental.customerName || "-");
        const email = escapeHtml(rental.email || "-");
        const carName = escapeHtml(rental.carName || "-");
        const plate = escapeHtml(rental.plate || "-");
        const startDate = escapeHtml(rental.startDate || "-");
        const endDate = escapeHtml(rental.endDate || "-");
        const total = escapeHtml(rental.total || "0.00");
        const statusLabel = escapeHtml(rentalStatusLabel(rental.status));
        const statusClass = escapeHtml(rentalStatusClass(rental.status));
        const initials = escapeHtml(rentalInitials(rental.customerName));

        return `
            <tr data-plate="${plate}">
                <td>
                    <div class="customer-cell">
                        <span class="table-avatar">${initials}</span>
                        <div>
                            <strong>${customerName}</strong>
                            <small>${email}</small>
                        </div>
                    </div>
                </td>
                <td>${carName}<br/><small>${plate}</small></td>
                <td>${startDate}</td>
                <td>${endDate}</td>
                <td>$${total}</td>
                <td><span class="status ${statusClass}">${statusLabel}</span></td>
            </tr>
        `;
    }).join("");
}

function filterReservations() {
    const searchText = (reservationSearchInput?.value || "").toLocaleLowerCase("tr-TR").trim();
    document.querySelectorAll("#reservationTableBody tr").forEach(row => {
        const rowText = row.textContent.toLocaleLowerCase("tr-TR");
        row.style.display = !searchText || rowText.includes(searchText) ? "" : "none";
    });
}

function updateRentedVehicleCards(rentals) {
    if (!Array.isArray(rentals)) {
        return;
    }

    const rentedPlates = new Set(rentals.map(rental => rental.plate).filter(Boolean));

    document.querySelectorAll(".admin-car-card").forEach(card => {
        const cardText = card.textContent;
        const plate = Array.from(rentedPlates).find(value => cardText.includes(value));

        if (!plate) {
            return;
        }

        card.dataset.status = "Kirada";
        const status = card.querySelector(".vehicle-status");
        if (status) {
            status.textContent = "Kirada";
            status.classList.remove("available", "maintenance");
            status.classList.add("rented");
        }
    });
}

function loadReservations() {
    return fetch("adminRentals?t=" + Date.now())
        .then(response => response.ok ? response.json() : [])
        .then(rentals => {
        if (rentals.length > 0) {
            renderReservationRows(rentals);
            updateRentedVehicleCards(rentals);
            filterReservations();
        }
    })
    .catch(() => {
    });
}

if (reservationSearchInput) {
    reservationSearchInput.addEventListener("input", filterReservations);
}

loadReservations();

const customerSearchInput = document.getElementById("customerSearchInput");
const customerList = document.getElementById("customerList");
let customerNoResults = document.getElementById("customerNoResults");
const customerDetailAvatar = document.getElementById("customerDetailAvatar");
const customerDetailName = document.getElementById("customerDetailName");
const customerDetailRole = document.getElementById("customerDetailRole");
const customerDetailPhone = document.getElementById("customerDetailPhone");
const customerDetailEmail = document.getElementById("customerDetailEmail");
const customerDetailRentals = document.getElementById("customerDetailRentals");
const customerDetailAccident = document.getElementById("customerDetailAccident");

function escapeHtml(value) {
    return String(value || "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}

function customerInitials(name) {
    const parts = String(name || "").trim().split(/\s+/).filter(Boolean);
    if (parts.length === 0) {
        return "--";
    }

    const first = parts[0].charAt(0);
    const second = parts.length > 1 ? parts[parts.length - 1].charAt(0) : "";
    return (first + second).toLocaleUpperCase("tr-TR");
}

function renderCustomers(users) {
    if (!customerList || !Array.isArray(users)) {
        return;
    }

    const rows = users.map(user => {
        const name = escapeHtml(user.adSoyad || "İsimsiz Müşteri");
        const email = escapeHtml(user.email || "-");
        const phone = escapeHtml(user.telefon || "-");
        const role = escapeHtml(user.rol || "MUSTERI");
        const initials = escapeHtml(customerInitials(user.adSoyad));

        return `
            <div class="customer-row">
                <div class="customer-avatar-box">${initials}</div>
                <div class="customer-main-info">
                    <strong>${name}</strong>
                    <small>${email}</small>
                    <small>${phone}</small>
                </div>
                <span class="customer-badge good">${role}</span>
            </div>
        `;
    }).join("");

    customerList.innerHTML = rows + '<div id="customerNoResults" class="customer-no-results">Müşteri bulunamadı.</div>';
    customerNoResults = document.getElementById("customerNoResults");
    bindCustomerRows();
}

function customerDataFromRow(row) {
    const name = row.querySelector(".customer-main-info strong")?.textContent.trim() || "-";
    const details = row.querySelectorAll(".customer-main-info small");
    const email = details[0]?.textContent.trim() || "-";
    const phone = details[1]?.textContent.trim() || "-";
    const role = row.querySelector(".customer-badge")?.textContent.trim() || "-";
    const initials = row.querySelector(".customer-avatar-box")?.textContent.trim() || "--";

    return { name, email, phone, role, initials };
}

function showCustomerDetails(row) {
    const customer = customerDataFromRow(row);

    document.querySelectorAll("#customerList .customer-row").forEach(customerRow => {
        customerRow.classList.remove("active-customer");
    });
    row.classList.add("active-customer");

    if (customerDetailAvatar) customerDetailAvatar.textContent = customer.initials;
    if (customerDetailName) customerDetailName.textContent = customer.name;
    if (customerDetailRole) customerDetailRole.textContent = customer.role;
    if (customerDetailPhone) customerDetailPhone.textContent = customer.phone;
    if (customerDetailEmail) customerDetailEmail.textContent = customer.email;
    if (customerDetailRentals) customerDetailRentals.textContent = "-";
    if (customerDetailAccident) customerDetailAccident.textContent = "Kayıt yok";
}

function bindCustomerRows() {
    document.querySelectorAll("#customerList .customer-row").forEach(row => {
        row.addEventListener("click", () => showCustomerDetails(row));
    });
}

function filterCustomers() {
    const searchText = (customerSearchInput?.value || "").toLocaleLowerCase("tr-TR").trim();
    const customerRows = Array.from(document.querySelectorAll("#customerList .customer-row"));
    let visibleCount = 0;

    customerRows.forEach(row => {
        const rowText = row.textContent.toLocaleLowerCase("tr-TR");
        const isVisible = !searchText || rowText.includes(searchText);
        row.style.display = isVisible ? "" : "none";

        if (isVisible) {
            visibleCount += 1;
        }
    });

    if (customerNoResults) {
        customerNoResults.style.display = visibleCount === 0 ? "block" : "none";
    }
}

if (customerSearchInput) {
    customerSearchInput.addEventListener("input", filterCustomers);
    bindCustomerRows();
    filterCustomers();
}

function loadCustomers() {
    return fetch("adminUsers?t=" + Date.now())
        .then(response => response.ok ? response.json() : [])
        .then(users => {
        if (users.length > 0) {
            renderCustomers(users);
            filterCustomers();
        }
    })
    .catch(() => {
    });
}

loadCustomers();

setInterval(() => {
    if (document.hidden) {
        return;
    }

    const activePage = activeAdminPage();

    if (activePage === "reservations") {
        loadReservations();
    }

    if (activePage === "customers") {
        loadCustomers();
    }
}, 10000);
