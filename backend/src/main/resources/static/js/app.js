// Reutilizado por inicio y catálogo; limita resultados solo cuando la página lo solicita.
async function renderProducts(containerId, limit) {
  const grid = document.getElementById(containerId);
  if (!grid) return;
  try {
    const products = await apiFetch("/api/productos");
    const list = limit ? products.slice(0, limit) : products;
    if (!list.length) {
      grid.innerHTML = "<p>No hay productos disponibles.</p>";
      return;
    }
    grid.innerHTML = list.map((p) => `
      <article class="product-card">
        <img class="product-card-img" src="${escapeHtml(p.imagenUrl || "https://placehold.co/400x400/d9e2ec/1a1a1a?text=Multi")}" alt="${escapeHtml(p.nombre)}" loading="lazy">
        <div class="product-card-body">
          <h3 class="product-card-title">${escapeHtml(p.nombre)}</h3>
          <p class="product-meta">${escapeHtml(p.talla)} · ${escapeHtml(p.color)} · Stock: ${p.stock}</p>
          <p class="product-price">${formatCOP(p.precio)}</p>
          <button type="button" class="btn btn-primary" style="width:100%" data-id="${p.idProducto}">Agregar al carrito</button>
        </div>
      </article>`).join("");

    grid.querySelectorAll("button[data-id]").forEach((btn) => {
      btn.addEventListener("click", () => addToCart(Number(btn.dataset.id)));
    });
  } catch (e) {
    grid.innerHTML = `<p class="alert alert-error">${escapeHtml(e.message)}</p>`;
  }
}

function initContactForm() {
  const form = document.getElementById("contact-form");
  if (!form) return;
  // El formulario es informativo por ahora: no existe un endpoint de contacto asociado.
  form.addEventListener("submit", (e) => {
    e.preventDefault();
    const ok = document.getElementById("contact-success");
    if (ok) { ok.hidden = false; ok.textContent = "Mensaje enviado. Te contactaremos pronto."; }
    form.reset();
  });
}

document.addEventListener("DOMContentLoaded", () => {
  if (document.body.dataset.page === "home") renderProducts("product-grid", 4);
  if (document.body.dataset.page === "catalog") renderProducts("product-grid");
  initContactForm();
});
