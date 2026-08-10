// Protege las vistas administrativas en el navegador; la API aplica la autorización definitiva.
function requireAdmin() {
  if (!getToken() || !isAdmin()) {
    window.location.href = "/login.html";
    return false;
  }
  return true;
}

async function loadDashboard() {
  const stats = await apiFetch("/api/admin/dashboard");
  const map = {
    "stat-products": stats.totalProductos,
    "stat-clients": stats.totalClientes,
    "stat-orders": stats.totalPedidos,
    "stat-pending": stats.pedidosPendientes,
    "stat-revenue": formatCOP(stats.ingresosTotales),
  };
  Object.entries(map).forEach(([id, val]) => {
    const el = document.getElementById(id);
    if (el) el.textContent = val;
  });
}

async function loadAdminProducts() {
  const tbody = document.querySelector("#admin-products tbody");
  if (!tbody) return;
  const products = await apiFetch("/api/productos");
  tbody.innerHTML = products.map((p) => `
    <tr>
      <td>${p.idProducto}</td>
      <td>${escapeHtml(p.nombre)}</td>
      <td>${escapeHtml(p.talla)}</td>
      <td>${p.stock}</td>
      <td>${formatCOP(p.precio)}</td>
      <td><button class="btn btn-sm btn-outline" data-del="${p.idProducto}">Eliminar</button></td>
    </tr>`).join("");
  tbody.querySelectorAll("[data-del]").forEach((btn) => {
    btn.addEventListener("click", async () => {
      if (!confirm("Eliminar producto?")) return;
      await apiFetch("/api/productos/" + btn.dataset.del, { method: "DELETE" });
      loadAdminProducts();
    });
  });
}

async function loadAdminOrders() {
  const tbody = document.querySelector("#admin-orders tbody");
  if (!tbody) return;
  const orders = await apiFetch("/api/admin/pedidos");
  tbody.innerHTML = orders.map((o) => `
    <tr>
      <td>#${o.idPedido}</td>
      <td>${formatCOP(o.total)}</td>
      <td>${escapeHtml(o.estadoPedido)}</td>
      <td>
        <select data-order="${o.idPedido}">
          <option>Pendiente</option><option>Enviado</option><option>Entregado</option><option>Cancelado</option>
        </select>
      </td>
    </tr>`).join("");
  // Fija el estado actual antes de activar los cambios para no sobrescribirlo al renderizar.
  tbody.querySelectorAll("select").forEach((sel) => {
    sel.value = orders.find((o) => String(o.idPedido) === sel.dataset.order)?.estadoPedido || "Pendiente";
    sel.addEventListener("change", async () => {
      await apiFetch("/api/admin/pedidos/" + sel.dataset.order + "/estado", {
        method: "PATCH",
        body: JSON.stringify({ estado: sel.value }),
      });
    });
  });
}

async function loadAdminClients() {
  const tbody = document.querySelector("#admin-clients tbody");
  if (!tbody) return;
  const clients = await apiFetch("/api/admin/clientes");
  tbody.innerHTML = clients.map((c) => `
    <tr>
      <td>${escapeHtml(c.nombre)} ${escapeHtml(c.apellido)}</td>
      <td>${escapeHtml(c.email)}</td>
      <td>${escapeHtml(c.telefono)}</td>
      <td>${escapeHtml(c.barrio)}</td>
    </tr>`).join("");
}

document.addEventListener("DOMContentLoaded", async () => {
  if (!requireAdmin()) return;
  const page = document.body.dataset.admin;
  try {
    if (page === "dashboard") await loadDashboard();
    if (page === "products") {
      await loadAdminProducts();
      document.getElementById("product-form")?.addEventListener("submit", async (e) => {
        e.preventDefault();
        const f = e.target;
        await apiFetch("/api/productos", {
          method: "POST",
          body: JSON.stringify({
            nombre: f.nombre.value,
            descripcion: f.descripcion.value,
            talla: f.talla.value,
            color: f.color.value,
            precio: Number(f.precio.value),
            stock: Number(f.stock.value),
            imagenUrl: f.imagenUrl.value || "https://placehold.co/400x400/fca311/1a1a1a?text=Multi",
          }),
        });
        f.reset();
        loadAdminProducts();
      });
    }
    if (page === "orders") await loadAdminOrders();
    if (page === "clients") await loadAdminClients();
  } catch (e) {
    console.error(e);
  }
});
