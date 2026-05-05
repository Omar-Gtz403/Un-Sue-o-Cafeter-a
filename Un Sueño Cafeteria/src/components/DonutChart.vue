<template>
  <div class="donut-container">
    <Doughnut :data="getChartData()" :options="options" />
  </div>
</template>

<script setup>
import { Doughnut } from "vue-chartjs";
import { Chart as ChartJS, ArcElement, Tooltip, Legend } from "chart.js";

ChartJS.register(ArcElement, Tooltip, Legend);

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
};

const props = defineProps({
  chartData: {
    type: Object,
    required: true,
  },
});

// Paleta de colores para el donut
const donutColors = [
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
  "#a89999",
];

// Configurar datos con colores
const getChartData = () => {
  const data = { ...props.chartData };
  if (data.datasets && data.datasets[0]) {
    data.datasets[0].backgroundColor = donutColors;
    data.datasets[0].borderColor = "#ffffff";
    data.datasets[0].borderWidth = 2;
  }
  return data;
};

// Opciones optimizadas para performance y diseño profesional
const options = {
  responsive: true,
  maintainAspectRatio: false,
  animation: false,
  cutout: "55%",
  plugins: {
    legend: {
      position: "bottom",
      labels: {
        boxWidth: 14,
        padding: 15,
        color: colors.textColor,
        font: { size: 12, weight: "500" },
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
          const label = context.label || "";
          const value = context.parsed || 0;
          const total = context.dataset.data.reduce((a, b) => a + b, 0);
          const percentage = ((value / total) * 100).toFixed(1);
          return ` ${label}: ${value} (${percentage}%)`;
        },
      },
    },
  },
};
</script>

<style scoped>
.donut-container {
  width: 100%;
  height: 320px;
  background: white;
  border-radius: 12px;
  padding: 20px;
}
</style>
