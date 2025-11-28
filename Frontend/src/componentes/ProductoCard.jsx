import React from "react";
import { useCarrito } from "../contexto/CarritoContexto";
import { showToast } from "../utils/MensajeFlotanteBTNComprar";

export default function ProductoCard({ product }) {
  const { agregarProducto } = useCarrito();

  const nombre = product?.nombre ?? product?.title ?? "";
  const descripcion = product?.descripcion ?? product?.desc ?? "";
  const precioRaw = product?.precio ?? product?.price ?? "";
  const img = product?.img ?? "";

  const formatPrice = (p) => {
    if (p == null || p === "") return "";
    if (typeof p === "number") {
      return p.toLocaleString("es-CL", { style: "currency", currency: "CLP", maximumFractionDigits: 0 });
    }
    if (typeof p === "string") {
      const num = parseInt(p.replace(/\D/g, ""), 10);
      if (!isNaN(num)) {
        return num.toLocaleString("es-CL", { style: "currency", currency: "CLP", maximumFractionDigits: 0 });
      }
      return p;
    }
    return String(p);
  };

  const handleBuy = () => {
    const payload = {
      id: product?.id,
      nombre,
      descripcion,
      precio: typeof precioRaw === "number" ? precioRaw : parseInt(String(precioRaw).replace(/\D/g, ""), 10) || precioRaw,
      img
    };
    agregarProducto(payload);
    showToast(`Producto agregado: ${nombre} ${formatPrice(precioRaw)}`);
  };

  return (
    <div className="producto-card">
      <img src={img} alt={nombre} />
      <div className="producto-card-content">
        <h3 className="producto-nombre">{nombre}</h3>
        <p className="descripcion">{descripcion}</p>
        <p className="precio">{formatPrice(precioRaw)}</p>
        <button className="btn-comprar" onClick={handleBuy}>Comprar</button>
      </div>
    </div>
  );
}