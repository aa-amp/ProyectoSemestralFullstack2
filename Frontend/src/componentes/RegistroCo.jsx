import React from "react";
import { Link } from "react-router-dom";
import { validarRut, validarCorreo } from "../utils/validaciones";
import "../estilos/styles.css";

export default function RegistroCo({ form, onChange, onSubmit, loading, errores, mensajeExito }) {
  const correoValido = validarCorreo(form.correo || "");
  return (
    <div className="page-wrapper">
      <div className="registro-container">
        <h2>Formulario de Registro</h2>
        <form onSubmit={onSubmit} noValidate>
          <input name="nombre" type="text" placeholder="Nombre" value={form.nombre} onChange={onChange} />
          <input name="apellido" type="text" placeholder="Apellido" value={form.apellido} onChange={onChange} />
          <input
            name="correo"
            type="text"
            placeholder="Correo"
            value={form.correo}
            onChange={onChange}
            style={{ borderColor: form.correo && form.correo.length > 1 ? (correoValido ? "green" : "red") : "" }}
          />
          {!correoValido && form.correo && form.correo.length > 0 && (
            <p className="error-pequeno">El correo debe terminar en @duocuc.cl, @profesor.duoc.cl o @gmail.com</p>
          )}
          <input name="clave" type="password" placeholder="Contraseña" value={form.clave} onChange={onChange} />
          <input
            name="rut"
            type="text"
            placeholder="RUT"
            value={form.rut}
            onChange={onChange}
            style={{ borderColor: form.rut && form.rut.length > 1 ? (validarRut(form.rut) ? "green" : "red") : "" }}
          />
          <button type="submit" disabled={loading}>{loading ? "Registrando..." : "Registrarse"}</button>
        </form>

        {errores && errores.length > 0 && (
          <div className="error-general">
            {errores.map((err, i) => (<p key={i}>{err}</p>))}
          </div>
        )}

        {mensajeExito && (
          <div className="mensaje-exito">{mensajeExito}</div>
        )}

        <p>
          <Link to="/login" className="texto-link">Ingresar a mi cuenta</Link>
        </p>
      </div>
    </div>
  );
}