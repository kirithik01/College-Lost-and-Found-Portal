// COLLEGE LOST AND FOUND PORTAL - Student Portal Logic

document.addEventListener("DOMContentLoaded", async function () {
    PortalApp.bindAlertClose();

    const currentUser = await PortalApp.requireAuth("STUDENT");
    if (!currentUser) return;

    document.getElementById("userInfo").textContent =
        currentUser.name + " (" + currentUser.id + " - " + currentUser.department + ")";

    let activeModalItemId = null;

    // Navigation
    const navButtons = document.querySelectorAll(".nav-btn[data-section]");
    const panels = document.querySelectorAll(".section-panel");

    function switchSection(sectionId) {
        PortalApp.hideAlert();
        navButtons.forEach(function (b) {
            b.classList.toggle("active", b.getAttribute("data-section") === sectionId);
        });
        panels.forEach(function (p) {
            p.classList.toggle("active", p.id === sectionId);
        });

        if (sectionId === "dashboardSection") loadDashboard();
        if (sectionId === "searchSection") loadSearchResults();
        if (sectionId === "myClaimsSection") loadMyClaims();
    }

    navButtons.forEach(function (btn) {
        btn.addEventListener("click", function () {
            switchSection(btn.getAttribute("data-section"));
        });
    });

    document.getElementById("logoutBtn").addEventListener("click", PortalApp.performLogout);

    // Render item rows
    function renderItemsTable(tbodyId, items) {
        const tbody = document.getElementById(tbodyId);
        if (!items || items.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" class="empty-cell">No matching items found.</td></tr>';
            return;
        }
        tbody.innerHTML = items.map(function (item) {
            return "<tr>"
                + "<td><strong>" + PortalApp.escapeHtml(item.itemId) + "</strong></td>"
                + "<td>" + PortalApp.typeBadge(item.itemType) + "</td>"
                + "<td>" + PortalApp.escapeHtml(item.itemName) + "</td>"
                + "<td>" + PortalApp.escapeHtml(item.category) + "</td>"
                + "<td>" + PortalApp.escapeHtml(item.location) + "</td>"
                + "<td>" + PortalApp.escapeHtml(item.date) + "</td>"
                + "<td>" + PortalApp.statusBadge(item.status) + "</td>"
                + '<td><button type="button" class="btn btn-primary btn-sm view-item-btn" data-id="'
                + PortalApp.escapeHtml(item.itemId) + '">View Details</button></td>'
                + "</tr>";
        }).join("");

        tbody.querySelectorAll(".view-item-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                openItemModal(btn.getAttribute("data-id"));
            });
        });
    }

    // Dashboard
    async function loadDashboard() {
        try {
            const data = await PortalApp.apiFetch("/api/items/dashboard", { method: "GET" });
            document.getElementById("statMyLost").textContent = data.myLostCount;
            document.getElementById("statMyFound").textContent = data.myFoundCount;
            document.getElementById("statCampusLost").textContent = data.campusLostCount;
            document.getElementById("statReadyClaim").textContent = data.readyToClaimCount;
            renderItemsTable("recentItemsBody", data.recentItems);
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    }

    // Report Lost Item
    document.getElementById("reportLostForm").addEventListener("submit", async function (e) {
        e.preventDefault();
        PortalApp.hideAlert();
        try {
            const created = await PortalApp.apiFetch("/api/items/lost", {
                method: "POST",
                body: JSON.stringify({
                    itemName: document.getElementById("lostName").value,
                    category: document.getElementById("lostCategory").value,
                    location: document.getElementById("lostLocation").value,
                    date: document.getElementById("lostDate").value,
                    contactNumber: document.getElementById("lostPhone").value,
                    description: document.getElementById("lostDescription").value
                })
            });
            e.target.reset();
            PortalApp.showAlert("Lost item reported successfully with ID " + created.itemId + ".", "success");
            loadDashboard();
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    });

    // Report Found Item
    document.getElementById("reportFoundForm").addEventListener("submit", async function (e) {
        e.preventDefault();
        PortalApp.hideAlert();
        try {
            const created = await PortalApp.apiFetch("/api/items/found", {
                method: "POST",
                body: JSON.stringify({
                    itemName: document.getElementById("foundName").value,
                    category: document.getElementById("foundCategory").value,
                    location: document.getElementById("foundLocation").value,
                    date: document.getElementById("foundDate").value,
                    contactNumber: document.getElementById("foundPhone").value,
                    handedOverAt: document.getElementById("foundHandedOver").value,
                    description: document.getElementById("foundDescription").value
                })
            });
            e.target.reset();
            PortalApp.showAlert(
                "Found item submitted with ID " + created.itemId + " (Status: PENDING Administrator verification).",
                "success"
            );
            loadDashboard();
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    });

    // Search & Filter
    async function loadSearchResults() {
        const params = new URLSearchParams();
        const keyword = document.getElementById("searchKeyword").value.trim();
        const category = document.getElementById("filterCategory").value;
        const location = document.getElementById("filterLocation").value;
        const date = document.getElementById("filterDate").value;
        const type = document.getElementById("filterType").value;

        if (keyword) params.set("keyword", keyword);
        if (category && category !== "ALL") params.set("category", category);
        if (location && location !== "ALL") params.set("location", location);
        if (date) params.set("date", date);
        if (type && type !== "ALL") params.set("type", type);

        try {
            const query = params.toString() ? "?" + params.toString() : "";
            const items = await PortalApp.apiFetch("/api/items" + query, { method: "GET" });
            renderItemsTable("searchResultsBody", items);
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    }

    document.getElementById("searchKeyword").addEventListener("input", loadSearchResults);
    document.getElementById("filterCategory").addEventListener("change", loadSearchResults);
    document.getElementById("filterLocation").addEventListener("change", loadSearchResults);
    document.getElementById("filterDate").addEventListener("change", loadSearchResults);
    document.getElementById("filterType").addEventListener("change", loadSearchResults);

    document.getElementById("clearFiltersBtn").addEventListener("click", function () {
        document.getElementById("searchKeyword").value = "";
        document.getElementById("filterCategory").value = "ALL";
        document.getElementById("filterLocation").value = "ALL";
        document.getElementById("filterDate").value = "";
        document.getElementById("filterType").value = "ALL";
        loadSearchResults();
    });

    // My Claims
    async function loadMyClaims() {
        try {
            const claims = await PortalApp.apiFetch("/api/claims/my", { method: "GET" });
            const tbody = document.getElementById("myClaimsBody");
            if (!claims || claims.length === 0) {
                tbody.innerHTML = '<tr><td colspan="6" class="empty-cell">You have not submitted any claim requests yet.</td></tr>';
                return;
            }
            tbody.innerHTML = claims.map(function (c) {
                return "<tr>"
                    + "<td><strong>" + PortalApp.escapeHtml(c.claimId) + "</strong></td>"
                    + "<td>" + PortalApp.escapeHtml(c.itemId + " - " + c.itemName) + "</td>"
                    + "<td>" + PortalApp.escapeHtml(c.requestDate) + "</td>"
                    + "<td>" + PortalApp.escapeHtml(c.proofDescription) + "</td>"
                    + "<td>" + PortalApp.statusBadge(c.status) + "</td>"
                    + "<td>" + PortalApp.escapeHtml(c.nextStep) + "</td>"
                    + "</tr>";
            }).join("");
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    }

    // Item Details Modal & Claim Request
    const modal = document.getElementById("itemModal");
    const claimForm = document.getElementById("claimRequestForm");
    const showClaimBtn = document.getElementById("showClaimFormBtn");
    const claimNote = document.getElementById("claimStatusNote");

    async function openItemModal(itemId) {
        try {
            const item = await PortalApp.apiFetch("/api/items/" + encodeURIComponent(itemId), { method: "GET" });
            activeModalItemId = item.itemId;
            document.getElementById("modalTitle").textContent = item.itemId + " - " + item.itemName;
            document.getElementById("modalDetails").innerHTML = PortalApp.renderItemDetailsGrid(item);

            claimForm.style.display = "none";
            document.getElementById("claimProofInput").value = "";

            if (item.canClaim) {
                showClaimBtn.style.display = "inline-block";
                claimNote.style.display = "none";
            } else {
                showClaimBtn.style.display = "none";
                let noteText = "";
                if (item.itemType === "LOST") {
                    noteText = "This is a lost item report. Contact the student directly if you found it.";
                } else if (item.isOwnReport) {
                    noteText = "You reported this found item and cannot claim it yourself.";
                } else if (item.alreadyClaimed) {
                    noteText = "You have already submitted a claim request for this item.";
                } else if (item.status === "CLAIMED") {
                    noteText = "This item has already been claimed and returned.";
                } else {
                    noteText = "This item is not available for claiming.";
                }
                claimNote.textContent = noteText;
                claimNote.style.display = "block";
            }

            modal.classList.add("open");
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    }

    function closeItemModal() {
        modal.classList.remove("open");
        activeModalItemId = null;
    }

    document.getElementById("closeModalBtn").addEventListener("click", closeItemModal);
    document.getElementById("cancelClaimBtn").addEventListener("click", function () {
        claimForm.style.display = "none";
    });
    modal.addEventListener("click", function (e) {
        if (e.target === modal) closeItemModal();
    });

    showClaimBtn.addEventListener("click", function () {
        showClaimBtn.style.display = "none";
        claimForm.style.display = "block";
        document.getElementById("claimProofInput").focus();
    });

    claimForm.addEventListener("submit", async function (e) {
        e.preventDefault();
        if (!activeModalItemId) return;
        try {
            const created = await PortalApp.apiFetch("/api/claims", {
                method: "POST",
                body: JSON.stringify({
                    itemId: activeModalItemId,
                    proofDescription: document.getElementById("claimProofInput").value
                })
            });
            closeItemModal();
            PortalApp.showAlert("Claim request " + created.claimId + " submitted successfully!", "success");
            loadDashboard();
            loadSearchResults();
        } catch (err) {
            closeItemModal();
            PortalApp.showAlert(err.message, "error");
        }
    });

    loadDashboard();
});
