const TOKEN_KEY = "access_token";
const USER_EMAIL_KEY = "usuarioEmail";
const ROLE_KEY = "role";

export function setAccessToken(token) {
  localStorage.setItem(TOKEN_KEY, token);
}

export function getAccessToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function removeAccessToken() {
  localStorage.removeItem(TOKEN_KEY);
}

export function setUserEmail(email) {
  if (email == null) return;
  localStorage.setItem(USER_EMAIL_KEY, email);
}

export function getUserEmail() {
  return localStorage.getItem(USER_EMAIL_KEY);
}

export function removeUserEmail() {
  localStorage.removeItem(USER_EMAIL_KEY);
}

export function setRole(role) {
  if (role == null) return;
  localStorage.setItem(ROLE_KEY, role);
}

export function getRole() {
  return localStorage.getItem(ROLE_KEY);
}

export function removeRole() {
  localStorage.removeItem(ROLE_KEY);
}

export function clearSession() {
  try { removeAccessToken(); } catch (_) {}
  try { removeUserEmail(); } catch (_) {}
  try { removeRole(); } catch (_) {}
}

export async function renewAccessToken() {
  try {
    const res = await fetch("http://localhost:8080/api/auth/refresh", {
      method: "POST",
      credentials: "include"
    });

    if (!res.ok) throw new Error("No se pudo renovar el token");

    const data = await res.json();
    setAccessToken(data.accessToken);
    return data.accessToken;
  } catch (err) {
    console.error("Error al renovar token:", err);
    removeAccessToken();
    return null;
  }
}