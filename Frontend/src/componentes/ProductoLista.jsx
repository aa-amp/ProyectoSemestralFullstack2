import React from "react";

export default function ProductoLista({ productos, loading, onEdit, onDelete, apiBase }) {
  if (loading) return <p className="cargando">Cargando productos...</p>;
  if (!productos.length) return <p>No hay productos para mostrar.</p>;
  return (
    <ul className="productos-ul">
      {productos.map(p => (
        <li key={p.id} className="producto-item">
          <div className="producto-media">
            <img
              src={p.img ? (p.img.startsWith("http") ? p.img : `${apiBase}${p.img}`) : "/imagenes/placeholder.png"}
              alt={p.nombre}
              className="producto-img"
            />
          </div>
          <div className="producto-info">
            <span className="producto-id-inline">ID: {p.id}</span>
            <strong className="producto-nombre">{p.nombre}</strong>
            <p className="producto-desc">{p.descripcion}</p>
            <p className="producto-precio">Precio: {p.precio}</p>
            <p className="producto-categoria">Categoría: {p.categoriaNombre || "—"}</p>
            <p className="producto-caracteristicas">Características: {p.caracteristicas ? (Array.isArray(p.caracteristicas) ? p.caracteristicas.join(", ") : String(p.caracteristicas)) : "—"}</p>
          </div>
          <div className="producto-actions">
            <button className="btn-secondary" onClick={() => onEdit(p)}>Editar</button>
            <button className="btn-danger" onClick={() => onDelete(p.id)}>Eliminar</button>
          </div>
        </li>
      ))}
    </ul>
  );
}