/**
 * Login: autentica contra POST /api/auth/login y redirige según el rol.
 * ROLE_ADMIN -> /admin/dashboard.html | ROLE_USER -> /user/dashboard.html (o ?next=)
 */
document.addEventListener("DOMContentLoaded", () => {
  const form = document.getElementById("login-form");
  if (!form) return;
  const params = new URLSearchParams(window.location.search);
  const next = params.get("next") || "/user/dashboard.html";

  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const err = document.getElementById("login-error");
    if (err) { err.hidden = true; err.textContent = ""; }
    try {
      const data = await apiFetch("/api/auth/login", {
        method: "POST",
        body: JSON.stringify({
          email: form.email.value.trim(),
          password: form.password.value,
        }),
      });
      setAuth(data);
      window.location.href = data.rol === "ROLE_ADMIN" ? "/admin/dashboard.html" : next;
    } catch (ex) {
      if (err) { err.hidden = false; err.textContent = ex.message; }
    }
  });
});
