<template>
  <div class="chart-container">
    <Bar :data="getChartData()" :options="chartOptions" />
  </div>
</template>

<script setup>
import { Bar } from "vue-chartjs";
import {
  Chart,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
} from "chart.js";

Chart.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend);

// Colores de Quasar
const colors = {
  primary: "#e6a4b4",
  primaryDark: "#d68c9c",
  secondary: "#8e5a73",
  accent: "#d4af37",
  positive: "#6b9e78",
  negative: "#c85a5a",
  info: "#8faac2",
  warning: "#e3b063",
  textColor: "#3d3235",
  grey3: "#ebe0e3",
};

const props = defineProps({
  chartData: {
    type: Object,
    required: true,
  },
  title: {
    type: String,
    default: "Gráfica de Ventas",
  },
});

// Configurar colores de barras dinámicamente
const getChartData = () => {
  const data = { ...props.chartData };
  if (data.datasets && data.datasets[0]) {
    // Alternar colores para mejor visualización
    data.datasets[0].backgroundColor = [
      colors.primary,
      colors.secondary,
      colors.accent,
      colors.positive,
      colors.warning,
      colors.info,
      colors.primaryDark,
      colors.negative,
      "#d4a574",
      "#b896a3",
    ];
    data.datasets[0].borderColor = colors.secondary;
    data.datasets[0].borderWidth = 0;
  }
  return data;
};

const chartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  animation: false,
  plugins: {
    title: {
      display: true,
      text: props.title,
      color: colors.secondary,
      font: { size: 16, weight: "bold" },
      padding: { top: 0, bottom: 20 },
    },
    legend: {
      display: true,
      position: "top",
      labels: {
        color: colors.textColor,
        font: { size: 13, weight: "500" },
        boxWidth: 15,
        padding: 15,
        usePointStyle: true,
      },
    },
    tooltip: {
      enabled: true,
      backgroundColor: colors.secondary,
      titleColor: "#fff",
      bodyColor: "#fff",
      borderColor: colors.accent,
      borderWidth: 2,
      padding: 12,
      borderRadius: 8,
      titleFont: { size: 13, weight: "bold" },
      bodyFont: { size: 12 },
      callbacks: {
        label: function (context) {
          return " $" + context.parsed.y.toLocaleString("es-MX");
        },
      },
    },
  },
  scales: {
    x: {
      grid: { display: false, drawBorder: false },
      ticks: {
        color: colors.textColor,
        font: { size: 12 },
        maxRotation: 45,
        minRotation: 0,
      },
    },
    y: {
      beginAtZero: true,
      grid: {
        color: colors.grey3,
        drawBorder: false,
      },
      ticks: {
        color: colors.textColor,
        font: { size: 12 },
        callback: function (value) {
          return "$" + value.toLocaleString("es-MX");
        },
      },
    },
  },
};
</script>

<style scoped>
.chart-container {
  width: 100%;
  height: 300px;
  background: white;
  border-radius: 12px;
  padding: 20px;
}
</style>
