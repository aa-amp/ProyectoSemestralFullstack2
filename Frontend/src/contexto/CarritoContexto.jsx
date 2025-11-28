import React, { createContext, useContext, useCallback, useState } from "react";
import axios from "axios";

const CarritoContexto = createContext();

const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

const getAuthHeaders = () => {
  const token = localStorage.getItem("access_token");
  return token ? { Authorization: `Bearer ${token}` } : {};
};

const normalizeItemFromServer = (it) => {
  const productoId = it.productoId ?? it.producto?.id ?? null;
  const productoCarritoId = it.productoCarritoId ?? it.id ?? it.carritoId ?? null;
  const rawImg = it.img ?? it.image ?? it.producto?.img ?? it.producto?.image ?? "";
  const img = rawImg
    ? (rawImg.startsWith("http://") || rawImg.startsWith("https://") ? rawImg : `${API_BASE}${rawImg.startsWith("/") ? rawImg : `/${rawImg}`}`)
    : "";
  const nombre = it.nombre ?? it.title ?? it.producto?.nombre ?? "";
  const descripcion = it.descripcion ?? it.desc ?? it.producto?.descripcion ?? "";
  const precio = typeof it.precio === "number" ? it.precio : (parseInt(it.precio ?? it.price ?? 0, 10) || 0);
  const cantidad = it.cantidad ?? it.qty ?? it.producto?.cantidad ?? 1;
  return {
    id: productoId,
    productoCarritoId,
    img,
    nombre,
    descripcion,
    precio,
    cantidad
  };
};

export function CarritoProvider({ children }) {
  const [carrito, setCarrito] = useState([]);
  const [loading, setLoading] = useState(false);

  const syncFromServer = useCallback(async (usuarioEmail) => {
    if (!usuarioEmail) return;
    setLoading(true);
    try {
      const resp = await axios.get(`${API_BASE}/api/carrito`, {
        params: { usuarioEmail },
        headers: getAuthHeaders()
      });
      const items = (resp.data.items || []).map(normalizeItemFromServer);
      setCarrito(items);
    } catch (e) {
      console.error("Error sincronizando carrito:", e);
    } finally {
      setLoading(false);
    }
  }, []);

  const agregarProducto = async (producto) => {
    const usuarioEmail = localStorage.getItem("usuarioEmail") || "test@ejemplo.cl";
    setCarrito(prev => {
      const existente = prev.find(p => p.id === producto.id);
      if (existente) {
        return prev.map(p => p.id === producto.id ? { ...p, cantidad: (p.cantidad || 1) + (producto.cantidad || 1) } : p);
      } else {
        const localItem = {
          id: producto.id,
          productoCarritoId: producto.productoCarritoId ?? null,
          img: producto.img ?? "",
          nombre: producto.nombre ?? producto.title ?? "",
          descripcion: producto.descripcion ?? producto.desc ?? "",
          precio: typeof producto.precio === "number" ? producto.precio : (parseInt(producto.precio ?? producto.price ?? 0, 10) || 0),
          cantidad: producto.cantidad || 1
        };
        return [...prev, localItem];
      }
    });

    try {
      const body = {
        productoId: producto.id,
        cantidad: producto.cantidad || 1,
        usuarioEmail
      };
      const resp = await axios.post(`${API_BASE}/api/carrito/agregar`, body, { headers: getAuthHeaders() });
      const items = (resp.data.items || []).map(normalizeItemFromServer);
      setCarrito(items);
    } catch (e) {
      console.error("Error agregando producto en backend, manteniendo estado local:", e);
    }
  };

  const eliminarProducto = async (identifier) => {
    if (!identifier) return;
    const usuarioEmail = localStorage.getItem("usuarioEmail") || "test@ejemplo.cl";

    setCarrito(prev =>
      prev
        .map(p => {
          if (p.productoCarritoId === identifier || p.id === identifier) {
            return { ...p, cantidad: Math.max(0, (p.cantidad || 1) - 1) };
          }
          return p;
        })
        .filter(p => (p.cantidad || 0) > 0)
    );

    try {
      const resp = await axios.post(`${API_BASE}/api/carrito/decrementar`, { carritoId: identifier, usuarioEmail }, { headers: getAuthHeaders() });
      const items = (resp.data.items || []).map(normalizeItemFromServer);
      setCarrito(items);
    } catch (e) {
      console.error("Error al decrementar item en backend:", e);
      try { await syncFromServer(usuarioEmail); } catch (_) {}
    }
  };

  const eliminarTodoProducto = async (identifier) => {
    if (!identifier) return;
    const usuarioEmail = localStorage.getItem("usuarioEmail") || "test@ejemplo.cl";

    setCarrito(prev => prev.filter(p => p.productoCarritoId !== identifier && p.id !== identifier));

    try {
      const resp = await axios.delete(`${API_BASE}/api/carrito/${identifier}`, { params: { usuarioEmail }, headers: getAuthHeaders() });
      const items = (resp.data.items || []).map(normalizeItemFromServer);
      setCarrito(items);
    } catch (e) {
      console.error("Error al eliminar item en backend:", e);
      try { await syncFromServer(usuarioEmail); } catch (_) {}
    }
  };

  const vaciarCarrito = async () => {
    const usuarioEmail = localStorage.getItem("usuarioEmail") || "test@ejemplo.cl";
    // Optimista: limpiar UI inmediatamente
    setCarrito([]);
    try {
      const resp = await axios.post(`${API_BASE}/api/carrito/checkout`, { usuarioEmail }, { headers: getAuthHeaders() });
      // El backend devuelve los items marcados como comprados.
      // Para que el carrito quede vacío en la UI debemos mantener el estado vacío,
      // y no reponerlo con los items devueltos por checkout.
      // Si quieres verificar el resultado del backend, puedes usar resp.data.items.
      // Aseguramos sincronizar con el servidor para confirmar que no quedan items activos.
      try {
        await syncFromServer(usuarioEmail);
      } catch (syncErr) {
        // Si la sincronización falla, dejamos el carrito vacío en la UI (estado optimista).
        console.warn("No se pudo sincronizar tras checkout:", syncErr);
      }
    } catch (e) {
      console.error("Error al vaciar carrito en backend:", e);
      // En caso de error, re-sincronizamos para recuperar estado real del servidor
      try { await syncFromServer(usuarioEmail); } catch (_) {}
    }
  };

  return (
    <CarritoContexto.Provider
      value={{
        carrito,
        agregarProducto,
        eliminarProducto,
        eliminarTodoProducto,
        vaciarCarrito,
        syncFromServer,
        loading
      }}
    >
      {children}
    </CarritoContexto.Provider>
  );
}

export function useCarrito() {
  return useContext(CarritoContexto);
}