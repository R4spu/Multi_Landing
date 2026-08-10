/**
 * Registro: crea cuenta vía POST /api/auth/register y abre el panel de usuario.
 */
document.addEventListener("DOMContentLoaded", () => {
  const form = document.getElementById("register-form");
  if (!form) return;

  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const err = document.getElementById("register-error");
    if (err) { err.hidden = true; }

    if (form.password.value !== form.confirmPassword.value) {
      if (err) { err.hidden = false; err.textContent = "Las contrasenas no coinciden"; }
      return;
    }

    try {
      const data = await apiFetch("/api/auth/register", {
        method: "POST",
        body: JSON.stringify({
          nombre: form.nombre.value.trim(),
          apellido: form.apellido.value.trim(),
          email: form.email.value.trim(),
          telefono: form.telefono.value.trim(),
          password: form.password.value,
          confirmPassword: form.confirmPassword.value,
        }),
      });
      setAuth(data);
      window.location.href = "/user/dashboard.html";
    } catch (ex) {
      if (err) { err.hidden = false; err.textContent = ex.message; }
    }
  });
});
