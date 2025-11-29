import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import RegistroCo from "../componentes/RegistroCo";
import { validarRut, limpiarRut, validarCorreo } from "../utils/validaciones";
import { SHA1 } from "../utils/sha1";

const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

export default function Registro() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ nombre: "", apellido: "", correo: "", clave: "", rut: "" });
  const [errores, setErrores] = useState([]);
  const [mensajeExito, setMensajeExito] = useState("");
  const [loading, setLoading] = useState(false);

  function onChange(e) {
    const { name, value } = e.target;
    if (name === "nombre" || name === "apellido") {
      setForm(prev => ({ ...prev, [name]: value.replace(/[^a-zA-ZáéíóúÁÉÍÓÚñÑ\s]/g, "") }));
    } else {
      setForm(prev => ({ ...prev, [name]: value }));
    }
  }

  async function onSubmit(e) {
    e.preventDefault();
    const erroresTemp = [];

    if (!form.nombre.trim()) erroresTemp.push("Debe ingresar el nombre.");
    if (!/^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]+$/.test(form.nombre)) erroresTemp.push("El nombre solo puede contener letras.");
    if (!form.apellido.trim()) erroresTemp.push("Debe ingresar el apellido.");
    if (!/^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]+$/.test(form.apellido)) erroresTemp.push("El apellido solo puede contener letras.");
    if (!validarCorreo((form.correo || "").trim().toLowerCase())) erroresTemp.push("Correo inválido. Debe terminar en @duocuc.cl, @profesor.duoc.cl o @gmail.com.");
    if ((form.clave || "").length < 6) erroresTemp.push("Contraseña debe tener al menos 6 caracteres.");
    if (!validarRut(form.rut)) erroresTemp.push("RUT inválido.");

    if (erroresTemp.length > 0) {
      setErrores(erroresTemp);
      setMensajeExito("");
      return;
    }

    setErrores([]);
    setLoading(true);

    const payload = {
      correo: (form.correo || "").trim().toLowerCase(),
      clave: SHA1(form.clave || ""),
      nombreCompleto: `${form.nombre.trim()} ${form.apellido.trim()}`.trim(),
      rut: limpiarRut(form.rut)
    };

    try {
      const res = await fetch(`${API_BASE}/api/auth/registrar`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
        credentials: "include"
      });

      if (res.status === 201) {
        setMensajeExito("Registro exitoso, redirigiendo a login para que ingrese con sus credenciales");
        setTimeout(() => navigate("/login"), 1600);
        return;
      }

      if (res.status === 409) {
        const body = await res.json().catch(() => ({ error: "Usuario ya existe" }));
        setErrores([body.error || "Usuario ya existe"]);
        return;
      }

      if (res.status === 400) {
        const body = await res.json().catch(() => ({ error: "Datos inválidos" }));
        setErrores([body.error || "Datos inválidos"]);
        return;
      }

      const text = await res.text().catch(() => "Error en el servidor");
      setErrores([text || "Error en el servidor"]);
    } catch (err) {
      setErrores([err.message || "Error de red al registrar"]);
    } finally {
      setLoading(false);
    }
  }

  return (
    <RegistroCo
      form={form}
      onChange={onChange}
      onSubmit={onSubmit}
      loading={loading}
      errores={errores}
      mensajeExito={mensajeExito}
    />
  );
}