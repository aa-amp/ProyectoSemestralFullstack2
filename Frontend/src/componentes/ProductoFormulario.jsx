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
      <label>Categoría (elige una)</label>
      <fieldset>
        {categorias.map(cat => (
          <label key={cat.id} style={{ display: "block", marginBottom: 6 }}>
            <input
              type="radio"
              name="categoriaId"
              value={cat.id}
              checked={String(form.categoriaId || "") === String(cat.id)}
              onChange={onChange}
            />
            {" "}{cat.nombre}
          </label>
        ))}
        <label style={{ display: "block", marginBottom: 6 }}>
          <input
            type="radio"
            name="categoriaId"
            value=""
            checked={!form.categoriaId}
            onChange={onChange}
          />
          {" "}- Sin categoría -
        </label>
      </fieldset>
      <label>Características</label>
      <fieldset>
        <label style={{ display: "inline-block", marginRight: 12 }}>
          <input type="checkbox" name="vegano" checked={!!(form.caracteristicas && form.caracteristicas.vegano)} onChange={onChange} />
          {" "}Vegano
        </label>
        <label style={{ display: "inline-block", marginRight: 12 }}>
          <input type="checkbox" name="alcohol" checked={!!(form.caracteristicas && form.caracteristicas.alcohol)} onChange={onChange} />
          {" "}Alcohol
        </label>
        <label style={{ display: "inline-block", marginRight: 12 }}>
          <input type="checkbox" name="sinGluten" checked={!!(form.caracteristicas && form.caracteristicas.sinGluten)} onChange={onChange} />
          {" "}Sin gluten
        </label>
      </fieldset>
      <div className="admin-form-buttons">
        <button type="submit" className="btn-primary">{editing ? "Guardar cambios" : "Crear producto"}</button>
        {editing && <button type="button" className="btn-secondary" onClick={onCancel}>Cancelar</button>}
      </div>
    </form>
  );
}