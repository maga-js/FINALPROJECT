const API_URL = "http://localhost:8080";
const APP_ROOT = new URL(".", document.currentScript.src).href;

const PLACEHOLDER_IMG =
  "data:image/svg+xml;utf8," +
  encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" width="300" height="300"><rect width="100%" height="100%" fill="#eee"/><text x="50%" y="50%" fill="#999" font-family="Arial" font-size="18" text-anchor="middle">No image</text></svg>'
  );

function getCurrentUser() {
  try {
    return JSON.parse(localStorage.getItem("currentUser"));
  } catch (e) {
    return null;
  }
}

function getToken() {
  return getCurrentUser() ? localStorage.getItem("token") : null;
}

function saveSession(authResponse) {
  localStorage.setItem("token", authResponse.token);
  localStorage.setItem("currentUser", JSON.stringify(authResponse.user));
}

function clearSession() {
  localStorage.removeItem("token");
  localStorage.removeItem("currentUser");
}

function goToLogin() {
  window.location.href = APP_ROOT + "login/login.html";
}

function requireLogin() {
  if (!getCurrentUser() || !getToken()) {
    clearSession();
    alert("Сначала войдите в аккаунт");
    goToLogin();
    return false;
  }
  return true;
}

function escapeHtml(value) {
  return String(value == null ? "" : value)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function ratingToStars(rating) {
  const value = Number(rating) || 0;
  if (value >= 80) return 5;
  if (value >= 70) return 4;
  if (value >= 50) return 3;
  if (value >= 30) return 2;
  return 1;
}

function starsText(stars) {
  return "★".repeat(stars) + "☆".repeat(5 - stars);
}

function formatPrice(value) {
  return (Number(value) || 0).toFixed(2);
}

async function apiRequest(path, options = {}) {
  const headers = Object.assign({}, options.headers);
  const token = getToken();
  if (token) headers["Authorization"] = "Bearer " + token;

  let body = options.body;
  if (body !== undefined && !(body instanceof FormData)) {
    headers["Content-Type"] = "application/json";
    body = JSON.stringify(body);
  }

  let response;
  try {
    response = await fetch(API_URL + path, {
      method: options.method || "GET",
      headers,
      body,
    });
  } catch (e) {
    throw new Error("Сервер недоступен. Проверьте, что бэкенд запущен: " + API_URL);
  }

  const text = await response.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch (e) {
    data = null;
  }

  if (!response.ok) {
    if (response.status === 401 && token) clearSession();
    let message = (data && data.message) || "Ошибка " + response.status;
    if (data && data.validationErrors) {
      message += "\n" + Object.values(data.validationErrors).join("\n");
    }
    const error = new Error(message);
    error.status = response.status;
    throw error;
  }
  return data;
}

function setupHeader() {
  const currentUser = getCurrentUser();
  const usernameDisplay = document.getElementById("usernameDisplay");
  const loginBtn = document.getElementById("loginBtn");
  const logoutBtn = document.getElementById("logoutBtn");

  if (currentUser && usernameDisplay && loginBtn && logoutBtn) {
    usernameDisplay.textContent = currentUser.username;
    loginBtn.style.display = "none";
    logoutBtn.style.display = "inline-block";
  }

  if (logoutBtn) {
    logoutBtn.addEventListener("click", () => {
      clearSession();
      window.location.reload();
    });
  }
}

async function addToCart(productId, quantity = 1) {
  if (!requireLogin()) return false;
  try {
    await apiRequest("/api/cart/items", {
      method: "POST",
      body: { productId: Number(productId), quantity },
    });
    alert("Product added to cart!");
    return true;
  } catch (e) {
    alert(e.message);
    return false;
  }
}
