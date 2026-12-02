// COLLEGE LOST AND FOUND PORTAL - Administrator Portal Logic

document.addEventListener("DOMContentLoaded", async function () {
    PortalApp.bindAlertClose();

    const currentUser = await PortalApp.requireAuth("ADMIN");
    if (!currentUser) return;

    document.getElementById("userInfo").textContent = currentUser.name + " (Admin)";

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

        if (sectionId === "adminDashboardSection") loadDashboard();
        if (sectionId === "verificationClaimsSection") loadVerificationAndClaims();
        if (sectionId === "allItemsSection") loadAllItems();
    }

    navButtons.forEach(function (btn) {
        btn.addEventListener("click", function () {
            switchSection(btn.getAttribute("data-section"));
        });
    });

    document.getElementById("logoutBtn").addEventListener("click", PortalApp.performLogout);

    function renderAdminItemsTable(tbodyId, items) {
        const tbody = document.getElementById(tbodyId);
        if (!items || items.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9" class="empty-cell">No records found.</td></tr>';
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
                + "<td>" + PortalApp.escapeHtml(item.reportedBy) + "</td>"
                + "<td>" + PortalApp.statusBadge(item.status) + "</td>"
                + '<td><button type="button" class="btn btn-primary btn-sm admin-view-btn" data-id="'
                + PortalApp.escapeHtml(item.itemId) + '">View</button></td>'
                + "</tr>";
        }).join("");

        tbody.querySelectorAll(".admin-view-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                openAdminItemModal(btn.getAttribute("data-id"));
            });
        });
    }

    async function loadDashboard() {
        try {
            const data = await PortalApp.apiFetch("/api/admin/dashboard", { method: "GET" });
            document.getElementById("statLostReports").textContent = data.lostReports;
            document.getElementById("statFoundReports").textContent = data.foundReports;
            document.getElementById("statAwaitingVerify").textContent = data.awaitingVerification;
            document.getElementById("statPendingClaims").textContent = data.pendingClaims;
            document.getElementById("statItemsReturned").textContent = data.itemsReturned;
            renderAdminItemsTable("adminLatestBody", data.latestReports);
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    }

    async function loadVerificationAndClaims() {
        try {
            const pendingItems = await PortalApp.apiFetch("/api/admin/pending-items", { method: "GET" });
            const pendingBody = document.getElementById("pendingItemsBody");

            if (!pendingItems || pendingItems.length === 0) {
                pendingBody.innerHTML = '<tr><td colspan="8" class="empty-cell">No found items awaiting verification.</td></tr>';
            } else {
                pendingBody.innerHTML = pendingItems.map(function (item) {
                    return "<tr>"
                        + "<td><strong>" + PortalApp.escapeHtml(item.itemId) + "</strong></td>"
                        + "<td>" + PortalApp.escapeHtml(item.itemName) + "</td>"
                        + "<td>" + PortalApp.escapeHtml(item.category) + "</td>"
                        + "<td>" + PortalApp.escapeHtml(item.location) + "</td>"
                        + "<td>" + PortalApp.escapeHtml(item.date) + "</td>"
                        + "<td>" + PortalApp.escapeHtml(item.handedOverAt) + "</td>"
                        + "<td>" + PortalApp.escapeHtml(item.reportedBy) + "</td>"
                        + '<td class="action-row">'
                        + '<button type="button" class="btn btn-success btn-sm verify-btn" data-id="'
                        + PortalApp.escapeHtml(item.itemId) + '" data-action="VERIFY">Verify</button>'
                        + '<button type="button" class="btn btn-danger btn-sm verify-btn" data-id="'
                        + PortalApp.escapeHtml(item.itemId) + '" data-action="REJECT">Reject</button>'
                        + "</td></tr>";
                }).join("");

                pendingBody.querySelectorAll(".verify-btn").forEach(function (btn) {
                    btn.addEventListener("click", function () {
                        handleVerifyItem(btn.getAttribute("data-id"), btn.getAttribute("data-action"));
                    });
                });
            }

            const claims = await PortalApp.apiFetch("/api/admin/claims", { method: "GET" });
            const claimsBody = document.getElementById("adminClaimsBody");

            if (!claims || claims.length === 0) {
                claimsBody.innerHTML = '<tr><td colspan="7" class="empty-cell">No claim requests submitted yet.</td></tr>';
            } else {
                claimsBody.innerHTML = claims.map(function (c) {
                    const actionHtml = c.status === "PENDING"
                        ? '<button type="button" class="btn btn-success btn-sm claim-decide-btn" data-id="'
                        + PortalApp.escapeHtml(c.claimId) + '" data-action="APPROVE">Approve</button>'
                        + '<button type="button" class="btn btn-danger btn-sm claim-decide-btn" data-id="'
                        + PortalApp.escapeHtml(c.claimId) + '" data-action="REJECT">Reject</button>'
                        : '<span class="muted">Processed</span>';

                    return "<tr>"
                        + "<td><strong>" + PortalApp.escapeHtml(c.claimId) + "</strong></td>"
                        + "<td>" + PortalApp.escapeHtml(c.itemId + " - " + c.itemName) + "</td>"
                        + "<td>" + PortalApp.escapeHtml(c.studentName + " (" + c.studentRollNumber + ")") + "</td>"
                        + "<td>" + PortalApp.escapeHtml(c.requestDate) + "</td>"
                        + "<td>" + PortalApp.escapeHtml(c.proofDescription) + "</td>"
                        + "<td>" + PortalApp.statusBadge(c.status) + "</td>"
                        + '<td class="action-row">' + actionHtml + "</td>"
                        + "</tr>";
                }).join("");

                claimsBody.querySelectorAll(".claim-decide-btn").forEach(function (btn) {
                    btn.addEventListener("click", function () {
                        handleDecideClaim(btn.getAttribute("data-id"), btn.getAttribute("data-action"));
                    });
                });
            }
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    }

    async function handleVerifyItem(itemId, action) {
        try {
            const updated = await PortalApp.apiFetch(
                "/api/admin/items/" + encodeURIComponent(itemId) + "/verify",
                {
                    method: "POST",
                    body: JSON.stringify({ action: action })
                }
            );
            PortalApp.showAlert("Item " + updated.itemId + " updated to " + updated.status + ".", "success");
            loadVerificationAndClaims();
            loadDashboard();
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    }

    async function handleDecideClaim(claimId, action) {
        try {
            const updated = await PortalApp.apiFetch(
                "/api/admin/claims/" + encodeURIComponent(claimId) + "/decide",
                {
                    method: "POST",
                    body: JSON.stringify({ action: action })
                }
            );
            PortalApp.showAlert("Claim " + updated.claimId + " marked as " + updated.status + ".", "success");
            loadVerificationAndClaims();
            loadDashboard();
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    }

    async function loadAllItems() {
        const params = new URLSearchParams();
        const keyword = document.getElementById("adminSearchKeyword").value.trim();
        const category = document.getElementById("adminFilterCategory").value;
        const location = document.getElementById("adminFilterLocation").value;
        const date = document.getElementById("adminFilterDate").value;
        const type = document.getElementById("adminFilterType").value;

        if (keyword) params.set("keyword", keyword);
        if (category && category !== "ALL") params.set("category", category);
        if (location && location !== "ALL") params.set("location", location);
        if (date) params.set("date", date);
        if (type && type !== "ALL") params.set("type", type);

        try {
            const query = params.toString() ? "?" + params.toString() : "";
            const items = await PortalApp.apiFetch("/api/admin/all-items" + query, { method: "GET" });
            renderAdminItemsTable("adminAllItemsBody", items);
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    }

    document.getElementById("adminSearchKeyword").addEventListener("input", loadAllItems);
    document.getElementById("adminFilterCategory").addEventListener("change", loadAllItems);
    document.getElementById("adminFilterLocation").addEventListener("change", loadAllItems);
    document.getElementById("adminFilterDate").addEventListener("change", loadAllItems);
    document.getElementById("adminFilterType").addEventListener("change", loadAllItems);

    document.getElementById("adminClearFiltersBtn").addEventListener("click", function () {
        document.getElementById("adminSearchKeyword").value = "";
        document.getElementById("adminFilterCategory").value = "ALL";
        document.getElementById("adminFilterLocation").value = "ALL";
        document.getElementById("adminFilterDate").value = "";
        document.getElementById("adminFilterType").value = "ALL";
        loadAllItems();
    });

    const modal = document.getElementById("adminItemModal");
    async function openAdminItemModal(itemId) {
        try {
            const item = await PortalApp.apiFetch("/api/items/" + encodeURIComponent(itemId), { method: "GET" });
            document.getElementById("adminModalTitle").textContent = item.itemId + " - " + item.itemName;
            document.getElementById("adminModalDetails").innerHTML = PortalApp.renderItemDetailsGrid(item);
            modal.classList.add("open");
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    }

    document.getElementById("adminCloseModalBtn").addEventListener("click", function () {
        modal.classList.remove("open");
    });
    modal.addEventListener("click", function (e) {
        if (e.target === modal) modal.classList.remove("open");
    });

    loadDashboard();
});
