const API_BASE_URL = "http://localhost:8080/api";

function getToken() {
    return localStorage.getItem("token");
}

function getRole() {
    return localStorage.getItem("role");
}

function getEmail() {
    return localStorage.getItem("email");
}

function isLoggedIn() {
    return getToken() !== null;
}

function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("role");
    localStorage.removeItem("email");
    window.location.href = "/frontend/index.html";
}

async function apiRequest(endpoint, method = "GET", body = null, isFormData = false) {
    const headers = {};
    const token = getToken();

    if (token) {
        headers["Authorization"] = "Bearer " + token;
    }

    const options = { method, headers };

    if (body && !isFormData) {
        headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(body);
    } else if (body && isFormData) {
        options.body = body;
    }

    const response = await fetch(API_BASE_URL + endpoint, options);

    if (response.status === 204) {
        return null;
    }

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        const errorMessage = data?.message || data?.error || "Something went wrong";
        throw new Error(errorMessage);
    }

    return data;
}

function requireAuth(allowedRoles) {
    if (!isLoggedIn()) {
        window.location.href = "/frontend/login.html";
        return;
    }
    const role = getRole();
    if (allowedRoles && !allowedRoles.includes(role)) {
        alert("You do not have access to this page");
        window.location.href = "/frontend/index.html";
    }
}