import React, { useState, useEffect } from "react";
import { useCarrito } from "../contexto/CarritoContexto";
import { Link } from "react-router-dom";
import "../estilos/styles.css";

export default function Carrito() {
  const { carrito, syncFromServer, agregarProducto, eliminarProducto, eliminarTodoProducto, vaciarCarrito } = useCarrito();
  const [mensaje, setMensaje] = useState(null);
  const [tipoMensaje, setTipoMensaje] = useState("");

  useEffect(() => {
    const usuarioEmail = localStorage.getItem("usuarioEmail") || "test@ejemplo.cl";
    syncFromServer(usuarioEmail);
  }, [syncFromServer]);

  useEffect(() => {
    console.log("Carrito completo:", carrito);
    if (carrito && carrito.length > 0) {
      console.log("Primer item carrito:", carrito[0]);
    }
  }, [carrito]);

  const total = carrito.reduce((acc, item) => {
    const precio = typeof item.precio === "number" ? item.precio : parseInt(String(item.precio).replace(/\D/g, "")) || 0;
    return acc + precio * (item.cantidad || 1);
  }, 0);

  const handleVaciar = async () => {
    await vaciarCarrito();
    setMensaje("Carrito Vaciado");
    setTipoMensaje("error");
  };

  const handleFinalizar = async () => {
    await vaciarCarrito();
    setMensaje("Compra Finalizada!!");
    setTipoMensaje("exito");
  };

  const formatPrice = (p) => {
    if (p == null || p === "") return "";
    if (typeof p === "number") {
      return p.toLocaleString("es-CL", { style: "currency", currency: "CLP", maximumFractionDigits: 0 });
    }
    if (typeof p === "string") {
      const num = parseInt(p.replace(/\D/g, ""), 10);
      if (!isNaN(num)) return num.toLocaleString("es-CL", { style: "currency", currency: "CLP", maximumFractionDigits: 0 });
      return p;
    }
    return String(p);
  };

  return (
    <div className="page-wrapper">
      <main>
        <div className="banda-negra">
          <h1>Carrito de compras</h1>
        </div>

        {mensaje && (
          <div className={`mensaje ${tipoMensaje}`}>
            {mensaje}
          </div>
        )}

        {carrito.length > 0 ? (
          <>
            <ul className="productos-grid">
              {carrito.map((item, index) => (
                <li key={item.productoCarritoId ?? item.id ?? index} className="producto-card">
                  <img
                    src={item.img ? encodeURI(item.img) : "/imagenes/placeholder.png"}
                    alt={item.nombre ?? "Producto"}
                    onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = "/imagenes/placeholder.png"; }}
                    className="producto-img"
                  />
                  <div className="producto-card-content">
                    <h3>{item.nombre}</h3>
                    <p className="descripcion">{item.descripcion && item.descripcion.trim() ? item.descripcion : "Sin descripción disponible"}</p>
                    <p className="precio">{formatPrice(item.precio)}</p>
                    <p>Cantidad: {item.cantidad}</p>
                    <div className="acciones-card">
                      <button className="btn-cantidad" onClick={() => eliminarProducto(item.productoCarritoId ?? item.id)}>-</button>
                      <button className="btn-cantidad" onClick={() => agregarProducto({
                        id: item.id ?? item.productoId,
                        cantidad: 1,
                        nombre: item.nombre,
                        descripcion: item.descripcion,
                        precio: item.precio,
                        img: item.img
                      })}>+</button>
                      <button className="btn-eliminar" onClick={async () => {
                        const id = item.productoCarritoId ?? item.id;
                        try {
                          await eliminarTodoProducto(id);
                          console.log("Eliminado OK");
                        } catch (err) {
                          console.error("Eliminar error:", err);
                        }
                      }}>
                        Eliminar
                      </button>
                    </div>
                  </div>
                </li>
              ))}
            </ul>

            <div className="carrito-total">
              <p className="strong-grande">Total: {total.toLocaleString("es-CL", { style: "currency", currency: "CLP", maximumFractionDigits: 0 })}</p>
              <button className="btn-comprar" onClick={handleVaciar}>Vaciar carrito</button>
              <button className="btn-comprar" onClick={handleFinalizar}>Finalizar compra</button>
            </div>
          </>
        ) : (
          !mensaje && <p>Tu carrito está vacío.</p>
        )}

        <Link to="/" className="boton-reging">
          Volver a Inicio
        </Link>
      </main>
    </div>
  );
}