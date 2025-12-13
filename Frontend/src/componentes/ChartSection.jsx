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

  const coloresBarras = [
    "rgba(255, 99, 132, 0.6)",
    "rgba(54, 162, 235, 0.6)",
    "rgba(255, 206, 86, 0.6)",
    "rgba(75, 192, 192, 0.6)",
    "rgba(153, 102, 255, 0.6)",
    "rgba(255, 159, 64, 0.6)",
    "rgba(199, 199, 199, 0.6)",
    "rgba(255, 99, 71, 0.6)",
    "rgba(60, 179, 113, 0.6)",
    "rgba(106, 90, 205, 0.6)",
    "rgba(255, 215, 0, 0.6)",
    "rgba(0, 191, 255, 0.6)",
    "rgba(220, 20, 60, 0.6)"
  ];

  const data = {
    labels: ventas.labels,
    datasets: [
      {
        label: "Cantidad vendida",
        data: ventas.values,
        backgroundColor: ventas.labels.map((_, i) => coloresBarras[i % coloresBarras.length]),
        borderColor: ventas.labels.map((_, i) => coloresBarras[i % coloresBarras.length].replace("0.6", "1")),
        borderWidth: 1
      },
    ],
  };

  const options = {
    responsive: true,
    plugins: {
      legend: {
        labels: {
          generateLabels: chart => {
            const labels = ChartJS.defaults.plugins.legend.labels.generateLabels(chart);
            labels.forEach(label => {
              label.fillStyle = "rgba(255, 0, 0, 0.8)";
            });
            return labels;
          }
        },
        position: "top"
      },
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