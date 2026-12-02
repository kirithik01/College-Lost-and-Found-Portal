// COLLEGE LOST AND FOUND PORTAL - Shared Frontend Utilities

const PortalApp = (function () {
    const TOKEN_KEY = "lf_portal_token";
    const USER_KEY = "lf_portal_user";

    function escapeHtml(value) {
        if (value === null || value === undefined) {
            return "";
        }
        return String(value)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }

    function saveSession(sessionData) {
        localStorage.setItem(TOKEN_KEY, sessionData.token);
        localStorage.setItem(USER_KEY, JSON.stringify(sessionData));
    }

    function getToken() {
        return localStorage.getItem(TOKEN_KEY) || "";
    }

    function getUser() {
        try {
            const raw = localStorage.getItem(USER_KEY);
            return raw ? JSON.parse(raw) : null;
        } catch (e) {
            return null;
        }
    }

    function clearSession() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
    }

    function showAlert(message, type) {
        const banner = document.getElementById("alertBanner");
        const msgEl = document.getElementById("alertMessage");
        if (!banner || !msgEl) return;

        banner.className = "alert-banner show " + (type === "success" ? "success" : "error");
        msgEl.textContent = message;
        banner.scrollIntoView({ behavior: "smooth", block: "nearest" });
    }

    function hideAlert() {
        const banner = document.getElementById("alertBanner");
        if (banner) {
            banner.classList.remove("show");
        }
    }

    function bindAlertClose() {
        const closeBtn = document.getElementById("alertCloseBtn");
        if (closeBtn) {
            closeBtn.addEventListener("click", hideAlert);
        }
    }

    async function apiFetch(url, options) {
        const opts = options || {};
        const headers = Object.assign({ "Content-Type": "application/json" }, opts.headers || {});
        const token = getToken();
        if (token) {
            headers["X-Auth-Token"] = token;
        }

        const response = await fetch(url, Object.assign({}, opts, { headers: headers }));
        const data = await response.json().catch(() => ({}));

        if (!response.ok) {
            if (response.status === 401 && !url.startsWith("/api/auth/")) {
                clearSession();
                window.location.href = "/index.html";
            }
            throw new Error(data.error || "Request failed with status " + response.status);
        }
        return data;
    }

    function typeBadge(itemType) {
        const cls = itemType === "LOST" ? "badge-lost" : "badge-found";
        return '<span class="badge ' + cls + '">' + escapeHtml(itemType) + "</span>";
    }

    function statusBadge(status) {
        const lower = (status || "").toLowerCase();
        return '<span class="badge badge-' + escapeHtml(lower) + '">' + escapeHtml(status) + "</span>";
    }

    function renderItemDetailsGrid(item) {
        const rows = [
            ["Item ID", item.itemId],
            ["Type", item.itemType],
            ["Item Name", item.itemName],
            ["Category", item.category],
            ["Campus Location", item.location],
            ["Date", item.date],
            ["Status", item.status],
            ["Contact Number", item.contactNumber],
            ["Reported By", item.reportedBy]
        ];
        if (item.itemType === "FOUND" && item.handedOverAt) {
            rows.push(["Handed Over At", item.handedOverAt]);
        }
        rows.push(["Description", item.description]);

        return rows.map(function (pair) {
            return '<div class="detail-label">' + escapeHtml(pair[0]) + "</div>"
                + "<div>" + escapeHtml(pair[1]) + "</div>";
        }).join("");
    }

    async function requireAuth(expectedRole) {
        const token = getToken();
        if (!token) {
            window.location.href = "/index.html";
            return null;
        }
        try {
            const user = await apiFetch("/api/auth/me", { method: "GET" });
            if (expectedRole && user.role !== expectedRole) {
                window.location.href = user.role === "ADMIN" ? "/admin.html" : "/student.html";
                return null;
            }
            saveSession(Object.assign({}, user, { token: token }));
            return user;
        } catch (err) {
            clearSession();
            window.location.href = "/index.html";
            return null;
        }
    }

    async function performLogout() {
        try {
            await apiFetch("/api/auth/logout", { method: "POST" });
        } catch (ignored) {
        }
        clearSession();
        window.location.href = "/index.html";
    }

    return {
        escapeHtml: escapeHtml,
        saveSession: saveSession,
        getUser: getUser,
        getToken: getToken,
        clearSession: clearSession,
        showAlert: showAlert,
        hideAlert: hideAlert,
        bindAlertClose: bindAlertClose,
        apiFetch: apiFetch,
        typeBadge: typeBadge,
        statusBadge: statusBadge,
        renderItemDetailsGrid: renderItemDetailsGrid,
        requireAuth: requireAuth,
        performLogout: performLogout
    };
})();
