import { getAccessToken, renewAccessToken, removeAccessToken } from "./authStorage";

export async function authFetch(url, options = {}) {
  let token = getAccessToken();

  if (!token) {
    throw new Error("No hay accessToken disponible");
  }

  let res = await fetch(url, {
    ...options,
    headers: {
      ...options.headers,
      Authorization: `Bearer ${token}`,
    },
    credentials: "include",
  });

  if (res.status === 401) {
    const newToken = await renewAccessToken();
    if (!newToken) {
      removeAccessToken();
      throw new Error("No autorizado: no se pudo renovar el token");
    }

    res = await fetch(url, {
      ...options,
      headers: {
        ...options.headers,
        Authorization: `Bearer ${newToken}`,
      },
      credentials: "include",
    });
  }

  return res;
}