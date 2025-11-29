import React, { useEffect, useState } from "react";
import { useProductoUser } from "./ProductoUser";
import ProductoFormulario from "./ProductoFormulario";
import ProductoLista from "./ProductoLista";

const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

export default function AdminControl() {
  const {
    productos,
    setProductos,
    loading,
    mensaje,
    fetchProductos,
    fetchProductoById,
    crearProducto,
    actualizarProducto,
    eliminarProducto
  } = useProductoUser();

  const [form, setForm] = useState({
    id: null,
    nombre: "",
    descripcion: "",
    precio: "",
    img: "",
    categoriaId: "",
    caracteristicas: { vegano: false, alcohol: false, sinGluten: false }
  });
  const [editingId, setEditingId] = useState(null);
  const [showProducts, setShowProducts] = useState(false);
  const [buscarId, setBuscarId] = useState("");
  const [categorias, setCategorias] = useState([]);
  const [localMensaje, setLocalMensaje] = useState("");

  useEffect(() => {
    fetchCategorias();
  }, []);

  async function fetchCategorias() {
    try {
      const res = await fetch(`${API_BASE}/api/categorias`);
      if (!res.ok) throw new Error("Error al obtener categorías");
      const data = await res.json();
      setCategorias(data || []);
    } catch (err) {
      console.error(err);
    }
  }

  function onChange(e) {
    const { name, value, type, checked } = e.target;
    if (type === "checkbox") {
      setForm(prev => ({ ...prev, caracteristicas: { ...(prev.caracteristicas || {}), [name]: checked } }));
      return;
    }
    setForm(prev => ({ ...prev, [name]: value }));
  }

  async function handleFetchProductos() {
    setLocalMensaje("");
    try {
      await fetchProductos();
      setShowProducts(true);
    } catch (err) {
      console.error(err);
      setLocalMensaje(err.message || "Error cargando productos");
    }
  }

  async function handleBuscarPorId(e) {
    e?.preventDefault();
    setLocalMensaje("");
    if (!buscarId) return;
    try {
      const p = await fetchProductoById(buscarId);
      if (p) {
        const dto = {
          id: p.id,
          nombre: p.nombre,
          descripcion: p.descripcion,
          precio: p.precio,
          img: p.img,
          categoriaId: p.categoriaId ?? (p.categoria ? p.categoria.id : ""),
          categoriaNombre: p.categoriaNombre ?? (p.categoria ? p.categoria.nombre : ""),
          caracteristicas: p.caracteristicas
        };
        const caracteristicasObj = { vegano: false, alcohol: false, sinGluten: false };
        if (dto.caracteristicas) {
          const list = Array.isArray(dto.caracteristicas) ? dto.caracteristicas : String(dto.caracteristicas).split(",").map(s => s.trim()).filter(Boolean);
          list.forEach(k => {
            if (k === "vegano") caracteristicasObj.vegano = true;
            if (k === "alcohol") caracteristicasObj.alcohol = true;
            if (k === "sinGluten") caracteristicasObj.sinGluten = true;
          });
        }
        setForm({
          id: dto.id,
          nombre: dto.nombre || "",
          descripcion: dto.descripcion || "",
          precio: String(dto.precio ?? ""),
          img: dto.img || "",
          categoriaId: dto.categoriaId || "",
          caracteristicas: caracteristicasObj
        });
        setEditingId(dto.id);
        setShowProducts(true);
      } else {
        setForm({ id: null, nombre: "", descripcion: "", precio: "", img: "", categoriaId: "", caracteristicas: { vegano: false, alcohol: false, sinGluten: false } });
        setEditingId(null);
        setShowProducts(true);
      }
    } catch (err) {
      console.error(err);
      setLocalMensaje(err.message || "Error buscando producto");
    }
  }

  async function onSubmit(e) {
    e.preventDefault();
    setLocalMensaje("");
    const body = {
      nombre: form.nombre,
      descripcion: form.descripcion,
      precio: parseInt(form.precio || "0", 10),
      img: form.img || null,
      categoriaId: form.categoriaId || null,
      caracteristicas: Object.keys(form.caracteristicas || {}).filter(k => form.caracteristicas[k])
    };
    try {
      if (editingId) {
        await actualizarProducto(editingId, body);
        setEditingId(null);
      } else {
        await crearProducto(body);
      }
      setForm({ id: null, nombre: "", descripcion: "", precio: "", img: "", categoriaId: "", caracteristicas: { vegano: false, alcohol: false, sinGluten: false } });
      await fetchProductos();
      setShowProducts(true);
    } catch (err) {
      console.error(err);
      setLocalMensaje(err.message || "Error guardando producto");
    }
  }

  function startEdit(p) {
    const caracteristicasObj = { vegano: false, alcohol: false, sinGluten: false };
    if (p.caracteristicas) {
      const list = Array.isArray(p.caracteristicas) ? p.caracteristicas : String(p.caracteristicas).split(",").map(s => s.trim()).filter(Boolean);
      list.forEach(k => {
        if (k === "vegano") caracteristicasObj.vegano = true;
        if (k === "alcohol") caracteristicasObj.alcohol = true;
        if (k === "sinGluten") caracteristicasObj.sinGluten = true;
      });
    }
    setEditingId(p.id);
    setForm({
      id: p.id,
      nombre: p.nombre || "",
      descripcion: p.descripcion || "",
      precio: String(p.precio ?? ""),
      img: p.img || "",
      categoriaId: p.categoriaId || "",
      caracteristicas: caracteristicasObj
    });
  }

  async function onDelete(id) {
    if (!confirm("¿Eliminar este producto?")) return;
    setLocalMensaje("");
    try {
      await eliminarProducto(id);
      await fetchProductos();
      setShowProducts(true);
    } catch (err) {
      console.error(err);
      setLocalMensaje(err.message || "Error eliminando producto");
    }
  }

  return (
    <div className="admin-control-container">
      <div className="admin-control-header">
        <div className="admin-control-actions">
          <button type="button" onClick={handleFetchProductos} className="btn-primary">Cargar todos los productos</button>
          <form className="buscar-id-form" onSubmit={handleBuscarPorId} style={{ display: "inline-flex", gap: 8, marginLeft: 12 }}>
            <input
              name="buscarId"
              value={buscarId}
              onChange={(e) => setBuscarId(e.target.value)}
              placeholder="Buscar por ID"
              className="input-small"
            />
            <button type="submit" className="btn-secondary">Buscar</button>
          </form>
        </div>
      </div>

      <div className="admin-form-wrapper">
        <h4>{editingId ? "Editar producto" : "Crear producto"}</h4>
        <ProductoFormulario
          form={form}
          categorias={categorias}
          onChange={onChange}
          onSubmit={onSubmit}
          onCancel={() => { setEditingId(null); setForm({ id: null, nombre: "", descripcion: "", precio: "", img: "", categoriaId: "", caracteristicas: { vegano: false, alcohol: false, sinGluten: false } }); }}
          editing={!!editingId}
        />
      </div>

      <div className="admin-messages">
        {localMensaje && <div className="mensaje">{localMensaje}</div>}
        {!localMensaje && mensaje && <div className="mensaje">{mensaje}</div>}
      </div>

      {showProducts && (
        <div className="admin-products-list">
          <ProductoLista productos={productos} loading={loading} onEdit={startEdit} onDelete={onDelete} apiBase={API_BASE} />
        </div>
      )}
    </div>
  );
}