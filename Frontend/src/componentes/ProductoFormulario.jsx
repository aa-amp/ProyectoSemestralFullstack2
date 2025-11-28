import React from "react";

export default function ProductoFormulario({ form, categorias, onChange, onSubmit, onCancel, editing }) {
  return (
    <form className="admin-form" onSubmit={onSubmit}>
      {editing && (
        <>
          <label>ID</label>
          <input name="id" value={form.id || ""} readOnly disabled className="input-id" />
        </>
      )}
      <label>Nombre</label>
      <input name="nombre" value={form.nombre} onChange={onChange} required />
      <label>Descripción</label>
      <textarea name="descripcion" value={form.descripcion} onChange={onChange} />
      <label>Precio</label>
      <input name="precio" type="number" value={form.precio} onChange={onChange} required />
      <label>Imagen (ruta o URL)</label>
      <input name="img" value={form.img} onChange={onChange} />
      <label>Categoría</label>
      <select name="categoriaId" value={form.categoriaId} onChange={onChange}>
        <option value="">-- Sin categoría --</option>
        {categorias.map(cat => (
          <option key={cat.id} value={cat.id}>{cat.nombre}</option>
        ))}
      </select>
      <div className="admin-form-buttons">
        <button type="submit" className="btn-primary">{editing ? "Guardar cambios" : "Crear producto"}</button>
        {editing && <button type="button" className="btn-secondary" onClick={onCancel}>Cancelar</button>}
      </div>
    </form>
  );
}