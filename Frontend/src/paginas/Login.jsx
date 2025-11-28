// Frontend/src/paginas/Login.jsx
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import "../estilos/botongoogle.css";
import { authFetch } from "../utils/authFetch"; // usa authFetch para userinfo
import { setAccessToken } from "../utils/authStorage"; // si tienes helper para guardar token

const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

export default function Login() {
  const [correo, setCorreo] = useState("");
  const [clave, setClave] = useState("");
  const [errores, setErrores] = useState([]);
  const navigate = useNavigate();

  const manejarEnvio = async (e) => {
    e.preventDefault();
    setErrores([]);
    try {
      const resp = await fetch(`${API_BASE}/api/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ correo, clave }),
        credentials: "include" // permite cookie refresh si backend la setea
      });

      if (!resp.ok) {
        const text = await resp.text().catch(() => "Credenciales inválidas");
        setErrores([text || "Credenciales inválidas"]);
        return;
      }

      const data = await resp.json().catch(() => null);
      const accessToken = data?.accessToken;
      if (!accessToken) {
        setErrores(["No se recibió token de acceso"]);
        return;
      }

      // Guarda el token usando tu helper si existe, si no usa localStorage
      try {
        // si tienes setAccessToken en authStorage, úsalo; si no, guarda en localStorage
        if (typeof setAccessToken === "function") {
          setAccessToken(accessToken);
        } else {
          localStorage.setItem("accessToken", accessToken);
        }
      } catch (e) {
        localStorage.setItem("accessToken", accessToken);
      }

      // Obtener perfil usando authFetch (maneja renovación si hace falta)
      const userResp = await authFetch(`${API_BASE}/api/auth/userinfo`, { method: "GET" });

      if (!userResp.ok) {
        // limpiar token si userinfo falla
        try { localStorage.removeItem("accessToken"); } catch (_) {}
        setErrores(["No se pudo obtener información del usuario"]);
        return;
      }

      const perfil = await userResp.json();
      if (perfil.rol) localStorage.setItem("role", perfil.rol);
      if (perfil.correo) localStorage.setItem("usuarioEmail", perfil.correo);

      // Redirigir a MiCuenta
      navigate("/micuenta");
    } catch (err) {
      console.error("Error en login:", err);
      setErrores([err.message || "Error en el login"]);
    }
  };

  return (
    <div className="page-wrapper">
      <div className="login-container">
        <h1>Ingreso de Usuario</h1>
        <form id="loginForm" onSubmit={manejarEnvio}>
          <input
            id="nombre"
            type="email"
            value={correo}
            onChange={(e) => setCorreo(e.target.value)}
            placeholder="Correo institucional"
            required
          />
          <input
            id="clave"
            type="password"
            value={clave}
            onChange={(e) => setClave(e.target.value)}
            placeholder="Clave"
            required
          />
          <input type="submit" value="Ingresar" />
        </form>

        <button
          type="button"
          onClick={() => {
            window.location.href = `${API_BASE}/oauth2/authorization/google`;
          }}
          className="google-login-button"
        >
          <img
            src="https://developers.google.com/identity/images/g-logo.png"
            alt="Google logo"
            style={{ width: 20, marginRight: 8 }}
          />
          Ingresar con Google
        </button>

        {errores.length > 0 && (
          <div id="errorLogin">
            {errores.map((err, i) => (
              <p key={i}>{err}</p>
            ))}
          </div>
        )}

        <p>
          <a href="/registro" className="texto-link">
            Registrarme y crear mi cuenta.
          </a>
        </p>
      </div>
    </div>
  );
}