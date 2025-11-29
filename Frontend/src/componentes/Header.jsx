import React, { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import "../estilos/styles.css";
import { getUserEmail, getRole, clearSession } from "../utils/authStorage";

export default function Header() {
  const [email, setEmail] = useState(getUserEmail());
  const [role, setRole] = useState(getRole());
  const navigate = useNavigate();

  useEffect(() => {
    function syncSession() {
      setEmail(getUserEmail());
      setRole(getRole());
    }
    window.addEventListener("storage", syncSession);
    return () => window.removeEventListener("storage", syncSession);
  }, []);

  function formatDisplayName(val) {
    if (!val) return "Invitado";
    return val.split("@")[0];
  }

  const roleClass = role ? (role.toLowerCase().includes("admin") ? "admin" : "user") : "anon";

  function handleLogout() {
    clearSession(); 
    setEmail(null);
    setRole(null);
    navigate("/login");
  }

  return (
    <>
      <header className="site-header">
        <Link to="/" className="logo-link">
          <img src="/imagenes/logobazar.png" alt="Bazar del barrio" className="logo" />
        </Link>

        <h1 className="site-title">
          <Link to="/" className="site-title-link">Bazar del barrio</Link>
        </h1>

        <Link to="/carrito" className="carrito" aria-label="Carrito">
          <img src="/imagenes/logocarrito.png" alt="Carrito de compras" className="carrito-logo" />
        </Link>
      </header>

      <nav className="main-nav">
        <ul>
          <li><Link to="/">Inicio</Link></li>
          <li><Link to="/productos">Productos</Link></li>
          <li><Link to="/nosotros">Nosotros</Link></li>
          <li><Link to="/contacto">Contacto</Link></li>
          <li><Link to="/ayuda">Ayuda y preguntas frecuentes</Link></li>
          <li><Link to="/micuenta">Mi Cuenta</Link></li>
        </ul>
      </nav>

      <div className="ingreso">
        <div className="user-badge">
          <span className={`role-icon ${roleClass}`} aria-hidden="true"></span>
          <span className="user-name">{formatDisplayName(email)}</span>
        </div>

        {email ? (
          <button className="boton-reging" onClick={handleLogout}>Cerrar sesión</button>
        ) : (
          <>
            <Link to="/login" className="boton-reging">Ingreso Cuenta</Link>
            <Link to="/registro" className="boton-reging">Registrarse</Link>
          </>
        )}
      </div>
    </>
  );
}