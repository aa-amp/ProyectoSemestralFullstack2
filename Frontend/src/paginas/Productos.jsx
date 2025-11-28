import React, { useEffect, useState } from "react";
import axios from "axios";
import "../estilos/styles.css";
import ProductoCard from "../componentes/ProductoCard";

const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

export default function Productos() {
  const [productos, setProductos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let mounted = true;
    setLoading(true);
    setError(null);

    axios.get(`${API_BASE}/api/productos`)
      .then((res) => {
        if (!mounted) return;
        const mapped = (res.data || []).map(p => {
          const imgUrl = p.img && (p.img.startsWith("http://") || p.img.startsWith("https://"))
            ? p.img
            : `${API_BASE}${p.img || ""}`;
          const precio = typeof p.precio === "number" ? p.precio : parseInt(p.precio, 10) || p.precio;
          return {
            id: p.id,
            img: imgUrl,
            nombre: p.nombre ?? p.title ?? "",
            descripcion: p.descripcion ?? p.desc ?? "",
            precio: precio,
            categoriaId: p.categoriaId
          };
        });
        console.log("Productos mapeados:", mapped);
        setProductos(mapped);
      })
      .catch((err) => {
        console.error("Error cargando productos:", err);
        if (!mounted) return;
        setError("No se pudieron cargar los productos. Revisa el backend.");
      })
      .finally(() => {
        if (mounted) setLoading(false);
      });

    return () => { mounted = false; };
  }, []);

  if (loading) {
    return (
      <div className="page-wrapper">
        <main>
          <div className="banda-negra"><h1>Todos nuestros productos</h1></div>
          <section><p>Cargando productos...</p></section>
        </main>
      </div>
    );
  }

  if (error) {
    return (
      <div className="page-wrapper">
        <main>
          <div className="banda-negra"><h1>Todos nuestros productos</h1></div>
          <section><p className="error">{error}</p></section>
        </main>
      </div>
    );
  }

  const productosOrdenados = [...productos].sort((a, b) =>
    (a.nombre || "").localeCompare(b.nombre || "", "es", { sensitivity: "base" })
  );

  return (
    <div className="page-wrapper">
      <main>
        <div className="banda-negra">
          <h1>Todos nuestros productos</h1>
        </div>
        <section>
          <div className="productos-grid">
            {productosOrdenados.map((product) => (
              <ProductoCard key={product.id} product={product} />
            ))}
          </div>
        </section>
      </main>
    </div>
  );
}