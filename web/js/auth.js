// COLLEGE LOST AND FOUND PORTAL - Login & Registration Page Logic

document.addEventListener("DOMContentLoaded", function () {
    PortalApp.bindAlertClose();

    // Redirect if already signed in
    const existing = PortalApp.getUser();
    if (existing && PortalApp.getToken()) {
        PortalApp.apiFetch("/api/auth/me", { method: "GET" })
            .then(function (user) {
                window.location.href = user.role === "ADMIN" ? "/admin.html" : "/student.html";
            })
            .catch(function () {
                PortalApp.clearSession();
            });
    }

    // Tab switching
    const tabButtons = document.querySelectorAll(".tab-btn");
    const tabPanels = document.querySelectorAll(".section-panel");
    tabButtons.forEach(function (btn) {
        btn.addEventListener("click", function () {
            PortalApp.hideAlert();
            const targetId = btn.getAttribute("data-tab");
            tabButtons.forEach(function (b) { b.classList.remove("active"); });
            tabPanels.forEach(function (p) { p.classList.remove("active"); });
            btn.classList.add("active");
            document.getElementById(targetId).classList.add("active");
        });
    });

    // Student Login
    document.getElementById("studentLoginTab").addEventListener("submit", async function (e) {
        e.preventDefault();
        PortalApp.hideAlert();
        try {
            const data = await PortalApp.apiFetch("/api/auth/login", {
                method: "POST",
                body: JSON.stringify({
                    rollNumber: document.getElementById("loginRoll").value,
                    password: document.getElementById("loginPassword").value
                })
            });
            PortalApp.saveSession(data);
            window.location.href = "/student.html";
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    });

    // Student Registration
    document.getElementById("registerTab").addEventListener("submit", async function (e) {
        e.preventDefault();
        PortalApp.hideAlert();
        try {
            const data = await PortalApp.apiFetch("/api/auth/register", {
                method: "POST",
                body: JSON.stringify({
                    rollNumber: document.getElementById("regRoll").value,
                    name: document.getElementById("regName").value,
                    department: document.getElementById("regDept").value,
                    password: document.getElementById("regPassword").value
                })
            });
            PortalApp.saveSession(data);
            window.location.href = "/student.html";
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    });

    // Admin Login
    document.getElementById("adminLoginTab").addEventListener("submit", async function (e) {
        e.preventDefault();
        PortalApp.hideAlert();
        try {
            const data = await PortalApp.apiFetch("/api/auth/admin-login", {
                method: "POST",
                body: JSON.stringify({
                    password: document.getElementById("adminPassword").value
                })
            });
            PortalApp.saveSession(data);
            window.location.href = "/admin.html";
        } catch (err) {
            PortalApp.showAlert(err.message, "error");
        }
    });
});
