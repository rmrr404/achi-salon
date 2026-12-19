const API_BASE = "/api";

const Auth = {
  getToken() {
    return localStorage.getItem("salon_token");
  },
  getUser() {
    const raw = localStorage.getItem("salon_user");
    return raw ? JSON.parse(raw) : null;
  },
  setSession(authResponse) {
    localStorage.setItem("salon_token", authResponse.token);
    localStorage.setItem(
      "salon_user",
      JSON.stringify({
        userId: authResponse.userId,
        name: authResponse.name,
        email: authResponse.email,
        role: authResponse.role,
      })
    );
  },
  clearSession() {
    localStorage.removeItem("salon_token");
    localStorage.removeItem("salon_user");
  },
  isLoggedIn() {
    return !!this.getToken();
  },
  isAdmin() {
    const user = this.getUser();
    return !!user && user.role === "ADMIN";
  },
  logout() {
    this.clearSession();
    window.location.href = "/index.html";
  },
};

async function apiFetch(path, options = {}) {
  const headers = options.headers ? { ...options.headers } : {};
  headers["Content-Type"] = "application/json";

  const token = Auth.getToken();
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE}${path}`, { ...options, headers });

  if (response.status === 204) {
    return null;
  }

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    const message = (data && data.message) || "Something went wrong. Please try again.";
    const error = new Error(message);
    error.fieldErrors = data ? data.fieldErrors : null;
    throw error;
  }

  return data;
}

function requireLogin() {
  if (!Auth.isLoggedIn()) {
    window.location.href = "/login.html";
  }
}

function requireAdmin() {
  if (!Auth.isLoggedIn() || !Auth.isAdmin()) {
    window.location.href = "/login.html";
  }
}

function formatCurrency(amount) {
  return "₱" + Number(amount).toLocaleString("en-PH", { minimumFractionDigits: 2 });
}

function formatDateTime(value) {
  if (!value) return "-";
  const date = new Date(value);
  return date.toLocaleString("en-PH", {
    dateStyle: "medium",
    timeStyle: "short",
  });
}

function renderNav() {
  const el = document.getElementById("nav-links");
  if (!el) return;

  const user = Auth.getUser();

  if (!user) {
    el.innerHTML = `
      <a href="/index.html">Services</a>
      <a href="/login.html">Login</a>
      <a href="/register.html" class="btn btn-primary btn-small">Sign Up</a>
    `;
    return;
  }

  if (user.role === "ADMIN") {
    el.innerHTML = `
      <a href="/index.html">Services</a>
      <a href="/admin.html">Admin Dashboard</a>
      <span>Hi, ${user.name}</span>
      <button class="btn btn-outline btn-small" id="logout-btn">Logout</button>
    `;
  } else {
    el.innerHTML = `
      <a href="/index.html">Services</a>
      <a href="/booking.html">Book Now</a>
      <a href="/my-bookings.html">My Bookings</a>
      <span>Hi, ${user.name}</span>
      <button class="btn btn-outline btn-small" id="logout-btn">Logout</button>
    `;
  }

  const logoutBtn = document.getElementById("logout-btn");
  if (logoutBtn) {
    logoutBtn.addEventListener("click", () => Auth.logout());
  }
}

document.addEventListener("DOMContentLoaded", renderNav);
