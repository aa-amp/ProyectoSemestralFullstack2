const TOKEN_KEY = "access_token";

export function setAccessToken(token) {
  localStorage.setItem(TOKEN_KEY, token);
}

export function getAccessToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function removeAccessToken() {
  localStorage.removeItem(TOKEN_KEY);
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