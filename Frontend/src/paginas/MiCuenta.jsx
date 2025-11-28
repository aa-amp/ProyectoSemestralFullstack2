import React, { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import "../estilos/styles.css";
import { authFetch } from "../utils/authFetch";
import AdminControl from "../componentes/AdminControl";

const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

export default function MiCuenta() {
  const [perfil, setPerfil] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    let mounted = true;
    authFetch(`${API_BASE}/api/auth/userinfo`)
      .then((res) => {
        if (!res.ok) throw new Error("No autorizado");
        return res.json();
      })
      .then((data) => {
        if (mounted) setPerfil(data);
      })
      .catch((err) => {
        console.error("Error al obtener perfil:", err);
        try { localStorage.removeItem("accessToken"); } catch (_) {}
        try { localStorage.removeItem("role"); } catch (_) {}
        navigate("/login?error=auth", { replace: true });
      });
    return () => { mounted = false; };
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

  const isAdmin = (perfil.rol || "").toUpperCase().includes("ADMIN");

  return (
    <div className="page-wrapper">
      <main className="mi-cuenta-container">
        <h1>Mi Cuenta Personal</h1>
        <p><strong>Nombre:</strong> {perfil.nombreCompleto || "Sin nombre"}</p>
        <p><strong>Correo:</strong> {perfil.correo || "Sin correo"}</p>
        <p><strong>RUT:</strong> {perfil.rut || "No registrado"}</p>
        <p><strong>Rol:</strong> {perfil.rol || "Sin rol"}</p>

        <p>Bienvenido a tu perfíl.</p>

        {isAdmin && (
          <section style={{ marginTop: 20 }}>
            <h2>Panel de Administración</h2>
            <p>Como administrador puedes agregar, editar o eliminar productos.</p>
            <AdminControl />
          </section>
        )}

        <Link to="/" className="boton-reging">
          Volver a Inicio
        </Link>
      </main>
    </div>
  );
}