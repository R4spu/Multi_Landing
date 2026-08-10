/**
 * Cliente HTTP del front hacia el back-end.
 * API_BASE vacío = mismo origen (http://localhost:8080), front y API integrados.
 */
const API_BASE = "";

/** Obtiene el JWT guardado tras el login. */
function getToken() {
  return localStorage.getItem("multi_token");
}

/** Devuelve el objeto de sesión (email, rol, nombre, etc.). */
function getAuth() {
  const raw = localStorage.getItem("multi_auth");
  return raw ? JSON.parse(raw) : null;
}

/** Persiste token y datos de usuario después de login/registro. */
function setAuth(data) {
  localStorage.setItem("multi_token", data.token);
  localStorage.setItem("multi_auth", JSON.stringify(data));
}

/** Cierra sesión limpiando el almacenamiento local. */
function clearAuth() {
  localStorage.removeItem("multi_token");
  localStorage.removeItem("multi_auth");
}

/** Indica si el usuario autenticado tiene rol administrador. */
function isAdmin() {
  const auth = getAuth();
  return auth && auth.rol === "ROLE_ADMIN";
}

/**
 * Realiza peticiones a la API REST del back-end.
 * Adjunta Authorization Bearer cuando hay token.
 */
async function apiFetch(path, options = {}) {
  const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
  const token = getToken();
  if (token) headers.Authorization = "Bearer " + token;

  const res = await fetch(API_BASE + path, { ...options, headers });
  let body = null;
  const ct = res.headers.get("content-type");
  if (ct && ct.includes("application/json")) {
    body = await res.json();
  } else if (!res.ok) {
    body = { message: await res.text() };
  }

  if (!res.ok) {
    const msg = body?.message || (body?.details ? body.details.join(", ") : "Error en la solicitud");
    throw new Error(msg);
  }
  return body;
}

/** Formatea montos en pesos colombianos. */
function formatCOP(value) {
  const n = Number(value) || 0;
  return new Intl.NumberFormat("es-CO", { style: "currency", currency: "COP", maximumFractionDigits: 0 }).format(n);
}

/** Escapa texto para evitar XSS al insertar HTML. */
function escapeHtml(text) {
  const d = document.createElement("div");
  d.textContent = text == null ? "" : String(text);
  return d.innerHTML;
}

/** Redirige al login si no hay sesión activa. */
function requireAuth(redirectTo) {
  if (!getToken()) {
    window.location.href = redirectTo || "/login.html?next=" + encodeURIComponent(window.location.pathname);
    return false;
  }
  return true;
}

/**
 * Actualiza la barra de navegación según el estado de autenticación.
 * Usuario -> panel /user/dashboard.html | Admin -> /admin/dashboard.html
 */
function initNav() {
  const toggle = document.getElementById("nav-toggle");
  const menu = document.getElementById("nav-menu");
  if (toggle && menu) {
    toggle.addEventListener("click", () => menu.classList.toggle("open"));
  }
  const auth = getAuth();
  const loginLink = document.getElementById("nav-login");
  const userLabel = document.getElementById("nav-user");
  const adminLink = document.getElementById("nav-admin");
  const userPanel = document.getElementById("nav-user-panel");

  if (auth) {
    if (loginLink) {
      loginLink.textContent = "Salir";
      loginLink.href = "#";
      loginLink.onclick = (e) => {
        e.preventDefault();
        clearAuth();
        window.location.href = "/";
      };
    }
    if (userLabel) {
      userLabel.textContent = auth.nombre;
      userLabel.hidden = false;
    }
    if (adminLink && isAdmin()) {
      adminLink.hidden = false;
    }
    if (userPanel && !isAdmin()) {
      userPanel.hidden = false;
    }
  }
}

document.addEventListener("DOMContentLoaded", initNav);
