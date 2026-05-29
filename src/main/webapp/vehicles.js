document.addEventListener("DOMContentLoaded", function () {
    const locationFilter = document.getElementById("locationFilter");
    const typeFilter = document.getElementById("typeFilter");
    const statusFilter = document.getElementById("statusFilter");
    const vehicleSearch = document.getElementById("vehicleSearch");
    let noResults = document.getElementById("vehicleNoResults");
    let cards = Array.from(document.querySelectorAll(".admin-car-card"));

    function normalize(value) {
        return (value || "")
            .toLocaleLowerCase("tr-TR")
            .replace(/\s+/g, " ")
            .trim();
    }

    function matchesFilter(cardValue, selectedValue) {
        return !selectedValue || normalize(cardValue) === normalize(selectedValue);
    }

    function applyVehicleFilters() {
        const selectedLocation = locationFilter.value;
        const selectedType = typeFilter.value;
        const selectedStatus = statusFilter.value;
        const searchText = normalize(vehicleSearch.value);
        let visibleCount = 0;

        cards.forEach(function (card) {
            const cardText = normalize(card.textContent);
            const isVisible =
                matchesFilter(card.dataset.location, selectedLocation) &&
                matchesFilter(card.dataset.type, selectedType) &&
                matchesFilter(card.dataset.status, selectedStatus) &&
                (!searchText || cardText.includes(searchText));

            card.style.display = isVisible ? "" : "none";
            if (isVisible) {
                visibleCount += 1;
            }
        });

        if (noResults) {
            noResults.style.display = visibleCount === 0 ? "block" : "none";
        }
    }

    [locationFilter, typeFilter, statusFilter].forEach(function (filter) {
        filter.addEventListener("change", applyVehicleFilters);
    });

    vehicleSearch.addEventListener("input", applyVehicleFilters);

    cards.forEach(function (card) {
        card.style.display = "";
    });
    if (noResults) {
        noResults.style.display = "none";
    }

    fetch("adminRentals")
        .then(function (response) {
            return response.ok ? response.json() : [];
        })
        .then(function (rentals) {
            const rentedPlates = new Set(rentals.map(function (rental) {
                return rental.plate;
            }).filter(Boolean));

            cards.forEach(function (card) {
                const plate = Array.from(rentedPlates).find(function (value) {
                    return card.textContent.includes(value);
                });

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
        })
        .catch(function () {
        });

});
