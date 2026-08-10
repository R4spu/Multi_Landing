// Precarga carrito y perfil para que el checkout se complete con información ya registrada.
document.addEventListener("DOMContentLoaded", async () => {
  if (!requireAuth()) return;

  const form = document.getElementById("checkout-form");
  const summary = document.getElementById("checkout-summary");
  if (!form) return;

  try {
    const cart = await apiFetch("/api/carrito");
    const profile = await apiFetch("/api/clientes/perfil");
    if (summary) {
      summary.innerHTML = (cart.items || []).map((i) =>
        `<p>${escapeHtml(i.nombre)} x${i.cantidad} — ${formatCOP(i.lineTotal)}</p>`
      ).join("") + `<strong>Total: ${formatCOP(cart.total)}</strong>`;
    }
    if (profile.direccion && profile.direccion !== "Por definir") {
      form.direccionEntrega.value = profile.direccion + ", " + profile.barrio + ", " + profile.ciudad;
    }
  } catch (e) {
    if (summary) summary.innerHTML = `<p class="alert alert-error">${escapeHtml(e.message)}</p>`;
  }

  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const err = document.getElementById("checkout-error");
    const ok = document.getElementById("checkout-success");
    try {
      // El backend recalcula total y stock: el front solo envía los datos de entrega y pago.
      await apiFetch("/api/pedidos/checkout", {
        method: "POST",
        body: JSON.stringify({
          direccionEntrega: form.direccionEntrega.value.trim(),
          indicacionesEnvio: form.indicacionesEnvio.value.trim(),
          metodoPago: form.metodoPago.value,
        }),
      });
      if (ok) { ok.hidden = false; ok.textContent = "Pedido realizado con exito."; }
      form.reset();
      setTimeout(() => { window.location.href = "/pedidos.html"; }, 1500);
    } catch (ex) {
      if (err) { err.hidden = false; err.textContent = ex.message; }
    }
  });
});
