// Reúne la edición de perfil y el historial para evitar peticiones duplicadas entre las vistas de cuenta.
document.addEventListener("DOMContentLoaded", async () => {
  if (!requireAuth()) return;
  const form = document.getElementById("profile-form");
  const list = document.getElementById("orders-list");

  try {
    const p = await apiFetch("/api/clientes/perfil");
    if (form) {
      form.nombre.value = p.nombre;
      form.apellido.value = p.apellido;
      form.telefono.value = p.telefono;
      form.direccion.value = p.direccion === "Por definir" ? "" : p.direccion;
      form.barrio.value = p.barrio === "Por definir" ? "" : p.barrio;
      form.ciudad.value = p.ciudad || "Medellín";
    }
  } catch (e) {
    console.error(e);
  }

  if (form) {
    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      const msg = document.getElementById("profile-msg");
      try {
        await apiFetch("/api/clientes/perfil", {
          method: "PUT",
          body: JSON.stringify({
            nombre: form.nombre.value.trim(),
            apellido: form.apellido.value.trim(),
            telefono: form.telefono.value.trim(),
            direccion: form.direccion.value.trim(),
            barrio: form.barrio.value.trim(),
            ciudad: form.ciudad.value.trim(),
          }),
        });
        if (msg) { msg.hidden = false; msg.className = "alert alert-success"; msg.textContent = "Perfil actualizado."; }
      } catch (ex) {
        if (msg) { msg.hidden = false; msg.className = "alert alert-error"; msg.textContent = ex.message; }
      }
    });
  }

  if (list) {
    try {
      const orders = await apiFetch("/api/pedidos/mis-pedidos");
      list.innerHTML = orders.length ? orders.map((o) => `
        <div style="background:#fff;border:1px solid var(--light-cool);border-radius:12px;padding:1rem;margin-bottom:1rem">
          <strong>Pedido #${o.idPedido}</strong> — ${o.estadoPedido}<br>
          <small>${o.fechaPedido || ""}</small><br>
          Total: ${formatCOP(o.total)} · ${escapeHtml(o.metodoPago)}
        </div>`).join("") : "<p>Aun no tienes pedidos.</p>";
    } catch (e) {
      list.innerHTML = `<p class="alert alert-error">${escapeHtml(e.message)}</p>`;
    }
  }
});
