import { useEffect, useState } from "react";

export default function Clima(lat = -33.45, lon = -70.66) {
  const [clima, setClima] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function fetchClima() {
      try {
        const res = await fetch(
          `https://api.open-meteo.com/v1/forecast?latitude=${lat}&longitude=${lon}&current_weather=true`
        );
        if (!res.ok) throw new Error("Error al obtener clima");
        const data = await res.json();
        setClima({
          temp: data.current_weather.temperature,
          wind: data.current_weather.windspeed,
          desc: data.current_weather.weathercode
        });
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    }
    fetchClima();
  }, [lat, lon]);

  return { clima, loading, error };
}