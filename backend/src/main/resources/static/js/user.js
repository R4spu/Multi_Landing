// El panel de cliente no es accesible desde una sesión administrativa.
function requireUser() {
  if (!getToken() || isAdmin()) {
    window.location.href = isAdmin() ? "/admin/dashboard.html" : "/login.html";
    return false;
  }
  return true;
}

async function loadUserDashboard() {
  const auth = getAuth();
  const nameEl = document.getElementById("user-welcome-name");
  const emailEl = document.getElementById("user-stat-email");
  const ordersEl = document.getElementById("user-stat-orders");
  const spentEl = document.getElementById("user-stat-spent");
  const recentEl = document.getElementById("user-recent-orders");

  if (auth) {
    if (nameEl) nameEl.textContent = auth.nombre || "Usuario";
    if (emailEl) emailEl.textContent = auth.email || "—";
  }

  try {
    const orders = await apiFetch("/api/pedidos/mis-pedidos");
    const totalOrders = orders.length;
    // La cifra se deriva de los pedidos persistidos, no de un valor almacenado en el navegador.
    const totalSpent = orders.reduce((sum, order) => sum + (Number(order.total) || 0), 0);

    if (ordersEl) ordersEl.textContent = String(totalOrders);
    if (spentEl) spentEl.textContent = formatCOP(totalSpent);

    if (recentEl) {
      const recent = orders.slice(0, 3);
      recentEl.innerHTML = recent.length
        ? recent.map((order) => `
          <div class="order-card">
            <strong>Pedido #${order.idPedido}</strong> — ${escapeHtml(order.estadoPedido)}<br>
            <small>${order.fechaPedido || ""}</small><br>
            Total: ${formatCOP(order.total)}
          </div>`).join("")
        : "<p>Aun no tienes pedidos. <a href=\"/catalogo.html\">Explora el catalogo</a>.</p>";
    }
  } catch (error) {
    if (recentEl) {
      recentEl.innerHTML = `<p class="alert alert-error">${escapeHtml(error.message)}</p>`;
    }
  }
}

document.addEventListener("DOMContentLoaded", async () => {
  if (!requireUser()) return;

  const logout = document.getElementById("user-logout");
  if (logout) {
    logout.addEventListener("click", (event) => {
      event.preventDefault();
      clearAuth();
      window.location.href = "/login.html";
    });
  }

  if (document.body.dataset.user === "dashboard") {
    await loadUserDashboard();
  }
});
