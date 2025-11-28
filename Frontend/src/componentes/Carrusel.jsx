import React, { useEffect, useRef, useState } from 'react';
import '../estilos/carrusel.css';

export default function Carrusel({ items = [], onBuy }) {
  const trackRef = useRef(null);
  const carruselRef = useRef(null);
  const [index, setIndex] = useState(0);

  const getCardWidth = () => {
    const card = trackRef.current?.querySelector('.producto-card');
    if (!card) return 300;
    const style = getComputedStyle(card);
    return card.offsetWidth + (parseInt(style.marginRight) || 0);
  };

  const getMaxTranslate = () => {
    if (!trackRef.current || !carruselRef.current) return 0;
    return Math.max(trackRef.current.scrollWidth - carruselRef.current.offsetWidth, 0);
  };

  const updateCarousel = () => {
    if (!trackRef.current || !carruselRef.current) return;
    const translate = index * getCardWidth();
    trackRef.current.style.transform = `translateX(-${Math.min(translate, getMaxTranslate())}px)`;
  };

  useEffect(() => {
    updateCarousel();
  }, [index, items]);

  useEffect(() => {
    const handleResize = () => {
      if (!trackRef.current || !carruselRef.current) return;
      if (index * getCardWidth() > getMaxTranslate()) {
        setIndex(Math.floor(getMaxTranslate() / getCardWidth()));
      }
    };
    window.addEventListener('resize', handleResize);
    return () => window.removeEventListener('resize', handleResize);
  }, [index, items]);

  const next = () => {
    const nextIndex = index + 1;
    if (nextIndex * getCardWidth() > getMaxTranslate() + getCardWidth()) {
      setIndex(0);
    } else {
      setIndex(nextIndex);
    }
  };

  const prev = () => {
    const prevIndex = index - 1;
    if (prevIndex < 0) {
      setIndex(Math.max(0, (trackRef.current?.children.length || 1) - 1));
    } else {
      setIndex(prevIndex);
    }
  };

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

  const normalize = (product) => {
    const nombre = product?.nombre ?? product?.title ?? "";
    const descripcion = product?.descripcion ?? product?.desc ?? "";
    const precioRaw = product?.precio ?? product?.price ?? "";
    const rawImg = product?.img ?? product?.image ?? "";
    const img = rawImg ? encodeURI(rawImg) : "";
    return { ...product, nombre, descripcion, precioRaw, img };
  };

  return (
    <div className="carrusel" ref={carruselRef}>
      <button className="carrusel-btn prev" onClick={prev} aria-label="Anterior">‹</button>
      <div className="carrusel-track" ref={trackRef}>
        {items.map((raw) => {
          const p = normalize(raw);
          return (
            <div key={p.id ?? p.nombre ?? Math.random()} className="producto-card">
              <img
                src={p.img || "/imagenes/placeholder.png"}
                alt={p.nombre}
                onError={(e) => { e.currentTarget.onerror = null; e.currentTarget.src = "/imagenes/placeholder.png"; }}
              />
              <div className="producto-card-content">
                <h3>{p.nombre}</h3>
                <p className="descripcion">{p.descripcion}</p>
                <p className="precio">{formatPrice(p.precioRaw)}</p>
                <button
                  className="btn-comprar"
                  onClick={() => {
                    const payload = {
                      id: p.id,
                      nombre: p.nombre,
                      descripcion: p.descripcion,
                      precio: typeof p.precioRaw === "number" ? p.precioRaw : parseInt(String(p.precioRaw).replace(/\D/g, ""), 10) || p.precioRaw,
                      img: p.img
                    };
                    onBuy && onBuy(payload);
                  }}
                >
                  Comprar
                </button>
              </div>
            </div>
          );
        })}
      </div>
      <button className="carrusel-btn next" onClick={next} aria-label="Siguiente">›</button>
    </div>
  );
}