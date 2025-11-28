// Frontend/src/componentes/ProductoUser.jsx
import { useState, useCallback } from "react";
import { authFetch } from "../utils/authFetch";

const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

export function useProductoUser() {
  const [productos, setProductos] = useState([]);
  const [loading, setLoading] = useState(false);
  const [mensaje, setMensaje] = useState("");

  const fetchProductos = useCallback(async () => {
    setMensaje("");
    try {
      setLoading(true);
      const res = await authFetch(`${API_BASE}/api/productos`, { method: "GET" });
      if (!res.ok) throw new Error("Error al obtener productos");
      const data = await res.json();
      setProductos(data || []);
    } catch (err) {
      setMensaje(err.message || "Error cargando productos");
    } finally {
      setLoading(false);
    }
  }, []);

  const fetchProductoById = useCallback(async (id) => {
    setMensaje("");
    try {
      setLoading(true);
      const res = await authFetch(`${API_BASE}/api/productos/${id}`, { method: "GET" });
      if (res.status === 404) {
        setProductos([]);
        return null;
      }
      if (!res.ok) throw new Error("Error al obtener producto");
      const p = await res.json();
      setProductos([p]);
      return p;
    } catch (err) {
      setMensaje(err.message || "Error buscando producto");
      setProductos([]);
      return null;
    } finally {
      setLoading(false);
    }
  }, []);

  const crearProducto = useCallback(async (body) => {
    setMensaje("");
    try {
      const res = await authFetch(`${API_BASE}/api/productos`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
      });
      if (!res.ok) throw new Error(await res.text().catch(() => "Error creando producto"));
      await fetchProductos();
      setMensaje("Producto creado correctamente");
    } catch (err) {
      setMensaje(err.message || "Error creando producto");
      throw err;
    }
  }, [fetchProductos]);

  const actualizarProducto = useCallback(async (id, body) => {
    setMensaje("");
    try {
      const res = await authFetch(`${API_BASE}/api/productos/${id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
      });
      if (!res.ok) throw new Error(await res.text().catch(() => "Error actualizando producto"));
      await fetchProductos();
      setMensaje("Producto actualizado");
    } catch (err) {
      setMensaje(err.message || "Error actualizando producto");
      throw err;
    }
  }, [fetchProductos]);

  const eliminarProducto = useCallback(async (id) => {
    setMensaje("");
    try {
      const res = await authFetch(`${API_BASE}/api/productos/${id}`, { method: "DELETE" });
      if (!res.ok) throw new Error(await res.text().catch(() => "Error eliminando producto"));
      await fetchProductos();
      setMensaje("Producto eliminado");
    } catch (err) {
      setMensaje(err.message || "Error eliminando producto");
      throw err;
    }
  }, [fetchProductos]);

  return { productos, setProductos, loading, mensaje, fetchProductos, fetchProductoById, crearProducto, actualizarProducto, eliminarProducto };
}