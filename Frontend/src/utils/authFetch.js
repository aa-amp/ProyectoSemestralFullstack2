import { getAccessToken, renewAccessToken, removeAccessToken } from "./authStorage";

export async function authFetch(url, options = {}) {
  const doFetchWithToken = async (token) => {
    const headers = { ...(options.headers || {}) };
    if (token) headers.Authorization = `Bearer ${token}`;

    try {
      const res = await fetch(url, {
        ...options,
        headers,
        credentials: "include",
      });
      return res;
    } catch (err) {
      throw new Error(`Error de red al llamar ${url}: ${err.message || err}`);
    }
  };

  let token = getAccessToken();
  if (!token) {
    throw new Error("No hay accessToken disponible");
  }

  let res = await doFetchWithToken(token);

  if (res.status === 401) {
    try {
      const newToken = await renewAccessToken();
      if (!newToken) {
        removeAccessToken();
        throw new Error("No autorizado: no se pudo renovar el token");
      }

      try {
        localStorage.setItem("accessToken", newToken);
      } catch (e) {
        console.warn("No se pudo guardar accessToken en localStorage:", e);
      }

      res = await doFetchWithToken(newToken);

      if (res.status === 401) {
        removeAccessToken();
        throw new Error("No autorizado: token inválido tras renovación");
      }
    } catch (err) {
      throw err;
    }
  }

  if (res.status === 403) {
    throw new Error("Prohibido: no tienes permisos para realizar esta acción");
  }

  return res;
}