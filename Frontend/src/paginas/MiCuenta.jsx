import React, { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import "../estilos/styles.css";
import { authFetch } from "../utils/authFetch";

export default function MiCuenta() {
  const [perfil, setPerfil] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    authFetch("http://localhost:8080/auth/userinfo")
      .then((res) => {
        if (!res.ok) throw new Error("No autorizado");
        return res.json();
      })
      .then((data) => setPerfil(data))
      .catch((err) => {
        console.error("Error al obtener perfil:", err);
        navigate("/login?error=auth", { replace: true });
      });
  }, [navigate]);

  if (!perfil) {
    return (
      <div className="page-wrapper">
        <main className="mi-cuenta-container">
          <h1>Cargando perfil...</h1>
        </main>
      </div>
    );
  }

  return (
    <div className="page-wrapper">
      <main className="mi-cuenta-container">
        <h1>Mi Cuenta Personal</h1>
        <p><strong>Nombre:</strong> {perfil.nombreCompleto || "Sin nombre"}</p>
        <p><strong>Correo:</strong> {perfil.correo || "Sin correo"}</p>
        <p><strong>RUT:</strong> {perfil.rut || "No registrado"}</p>
        <p><strong>Rol:</strong> {perfil.rol || "Sin rol"}</p>

        <p>
          Información sobre su cuenta.
        </p>

        <Link to="/" className="boton-reging">
          Volver a Inicio
        </Link>
      </main>
    </div>
  );
}