import { useEffect, useState } from "react";
import { Bar } from "react-chartjs-2";
import { Chart as ChartJS, Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale } from "chart.js";

ChartJS.register(Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale);

function ChartSection() {
  const [ventas, setVentas] = useState({ labels: [], values: [] });

  useEffect(() => {
    fetch("http://localhost:8080/api/productos/productos-mas-vendidos")
      .then(res => res.json())
      .then(data => {
        const labels = data.map(item => item.nombre);
        const values = data.map(item => item.totalVendidos);
        setVentas({ labels, values });
      })
      .catch(err => console.error("Error al obtener productos más vendidos:", err));
  }, []);

  const data = {
    labels: ventas.labels,
    datasets: [
      {
        label: "Cantidad vendida",
        data: ventas.values,
        backgroundColor: "rgba(75,192,192,0.5)",
        borderColor: "rgba(75,192,192,1)",
        borderWidth: 1,
      },
    ],
  };

  const options = {
    responsive: true,
    plugins: {
      legend: { position: "top" },
      title: { display: true, text: "Productos más vendidos" },
    },
  };

  return (
    <section className="section bg-light">
      <div className="container">
        <h2 className="mb-4">Gráfico de Productos Más Vendidos</h2>
        <Bar data={data} options={options} />
      </div>
    </section>
  );
}

export default ChartSection;