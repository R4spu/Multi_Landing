/**
 * Carrito del cliente autenticado (API /api/carrito).
 * Requiere JWT; si no hay sesión, redirige al login.
 */
let cartCache = null;

/** Carga el carrito del servidor y actualiza el badge del navbar. */
async function loadCart() {
  if (!getToken()) return null;
  try {
    cartCache = await apiFetch("/api/carrito");
    updateCartBadge();
    return cartCache;
  } catch {
    return null;
  }
}

function updateCartBadge() {
  const el = document.getElementById("cart-count");
  if (!el || !cartCache) return;
  const count = (cartCache.items || []).reduce((s, i) => s + i.cantidad, 0);
  el.textContent = count;
  el.hidden = count === 0;
}

function openCart() {
  document.getElementById("cart-sidebar")?.classList.add("open");
  document.getElementById("cart-overlay")?.classList.add("open");
  renderCartSidebar();
}

function closeCart() {
  document.getElementById("cart-sidebar")?.classList.remove("open");
  document.getElementById("cart-overlay")?.classList.remove("open");
}

async function renderCartSidebar() {
  const list = document.getElementById("cart-list");
  const empty = document.getElementById("cart-empty");
  const totalEl = document.getElementById("cart-total");
  if (!list) return;

  const cart = await loadCart();
  if (!cart || !cart.items || cart.items.length === 0) {
    list.innerHTML = "";
    if (empty) empty.hidden = false;
    if (totalEl) totalEl.textContent = formatCOP(0);
    return;
  }
  if (empty) empty.hidden = true;
  list.innerHTML = cart.items.map((item) => `
    <div class="cart-item" data-id="${item.idItem}">
      <img src="${escapeHtml(item.imagenUrl || "https://placehold.co/72x72/d9e2ec/1a1a1a?text=M")}" alt="" width="64" height="64" style="border-radius:8px">
      <div style="flex:1">
        <strong>${escapeHtml(item.nombre)}</strong>
        <p style="margin:0.25rem 0;font-size:0.85rem;color:var(--gray)">${formatCOP(item.precio)} x ${item.cantidad}</p>
        <div style="display:flex;gap:0.35rem;margin-top:0.35rem">
          <button type="button" class="btn btn-sm btn-outline" data-action="dec">-</button>
          <span>${item.cantidad}</span>
          <button type="button" class="btn btn-sm btn-outline" data-action="inc">+</button>
          <button type="button" class="btn btn-sm" data-action="del" style="margin-left:auto;color:#c62828;background:none;border:none;cursor:pointer">Quitar</button>
        </div>
      </div>
    </div>`).join("");

  if (totalEl) totalEl.textContent = formatCOP(cart.total);

  // Los controles modifican el servidor y vuelven a renderizar para conservar una única fuente de verdad.
  list.querySelectorAll(".cart-item").forEach((row) => {
    const id = row.dataset.id;
    row.querySelectorAll("button").forEach((btn) => {
      btn.addEventListener("click", async () => {
        const action = btn.dataset.action;
        const item = cart.items.find((i) => String(i.idItem) === id);
        if (!item) return;
        if (action === "del") await apiFetch("/api/carrito/items/" + id, { method: "DELETE" });
        else {
          const qty = action === "inc" ? item.cantidad + 1 : item.cantidad - 1;
          await apiFetch("/api/carrito/items/" + id + "?cantidad=" + qty, { method: "PUT" });
        }
        await renderCartSidebar();
      });
    });
  });
}

async function addToCart(idProducto, cantidad = 1) {
  if (!getToken()) {
    window.location.href = "/login.html";
    return;
  }
  await apiFetch("/api/carrito/items", {
    method: "POST",
    body: JSON.stringify({ idProducto, cantidad }),
  });
  await loadCart();
  openCart();
}

/** Enlaza botones del sidebar del carrito y checkout. */
function initCartUi() {
  document.getElementById("cart-trigger")?.addEventListener("click", () => {
    if (!getToken()) { window.location.href = "/login.html"; return; }
    openCart();
  });
  document.getElementById("cart-close")?.addEventListener("click", closeCart);
  document.getElementById("cart-overlay")?.addEventListener("click", closeCart);
  document.getElementById("checkout-link")?.addEventListener("click", () => {
    window.location.href = "/checkout.html";
  });
  if (getToken()) loadCart();
}

document.addEventListener("DOMContentLoaded", initCartUi);
