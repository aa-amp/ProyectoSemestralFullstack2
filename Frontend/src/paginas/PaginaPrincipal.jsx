import React, { useEffect, useState } from "react";
import axios from "axios";
import "../estilos/styles.css";
import Carrusel from "../componentes/Carrusel";
import ProductoCard from "../componentes/ProductoCard";
import { useCarrito } from "../contexto/CarritoContexto";
import { showToast } from "../utils/MensajeFlotanteBTNComprar";

const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

export default function HomePage() {
  const { agregarProducto } = useCarrito();
  const [productos, setProductos] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let mounted = true;
    setLoading(true);
    axios.get(`${API_BASE}/api/productos`)
      .then((res) => {
        if (!mounted) return;
        const mapped = (res.data || []).map(p => {
          const rawImg = p.img ?? p.image ?? "";
          const imgUrl = rawImg && (rawImg.startsWith("http://") || rawImg.startsWith("https://"))
            ? rawImg
            : rawImg
              ? `${API_BASE}${rawImg.startsWith("/") ? rawImg : `/${rawImg}`}`
              : "";
          const precio = typeof p.precio === "number" ? p.precio : parseInt(p.precio, 10) || p.precio || 0;
          return {
            id: p.id,
            img: imgUrl,
            nombre: p.nombre ?? p.title ?? "",
            descripcion: p.descripcion ?? p.desc ?? "",
            precio: precio,
            categoriaId: p.categoriaId
          };
        });
        setProductos(mapped);
      })
      .catch((err) => {
        console.error("Error cargando productos en HomePage:", err);
      })
      .finally(() => {
        if (mounted) setLoading(false);
      });
    return () => { mounted = false; };
  }, []);

  const handleBuy = (product) => {
    const payload = {
      id: product?.id,
      nombre: product?.nombre ?? product?.title ?? "",
      descripcion: product?.descripcion ?? product?.desc ?? "",
      precio: product?.precio ?? product?.price ?? 0,
      img: product?.img ?? product?.image ?? ""
    };
    agregarProducto(payload);
    showToast(`Producto agregado: ${payload.nombre} ${typeof payload.precio === "number" ? payload.precio.toLocaleString("es-CL", { style: "currency", currency: "CLP", maximumFractionDigits: 0 }) : payload.precio}`);
  };

  const productosDestacados = [...productos]
    .sort((a, b) => (a.nombre || "").localeCompare(b.nombre || "", "es", { sensitivity: "base" }))
    .slice(0, 8);

  return (
    <div className="page-wrapper">
      <main>
        <section className="destacados">
          <div className="banda-negra">
            <h1>Productos destacados</h1>
          </div>
          <Carrusel items={productosDestacados} onBuy={handleBuy} />
        </section>

        <section>
          <div className="banda-negra">
            <h1>Todos nuestros productos</h1>
          </div>
          <div className="productos-grid">
            {productos.map((p) => (
              <ProductoCard key={p.id} product={p} />
            ))}
          </div>
        </section>
      </main>
    </div>
  );
}