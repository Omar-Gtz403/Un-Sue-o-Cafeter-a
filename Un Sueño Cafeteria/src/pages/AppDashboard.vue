<template>
  <q-page class="q-pa-md page-background text-text-color">
    <!-- 🟦 HEADER -->
    <div class="header-card q-pa-lg q-mb-lg text-white">
      <div class="row items-center justify-between">
        <div>
          <div class="text-h3 text-weight-bold">☕ Un Sueño Cafetería</div>
          <div class="text-h5 q-mt-sm">Hola, {{ nombreUsuario }}</div>
          <div class="text-subtitle1 text-grey-2 q-mt-xs">
            Panel de Control - Resumen de Actividad
          </div>
        </div>
        <div class="text-right gt-xs">
          <div class="text-h6">{{ fechaActual }}</div>
          <div class="text-caption text-grey-3">Última actualización</div>
          <q-btn
            flat
            dense
            icon="download"
            label="Reporte"
            no-caps
            class="q-mt-sm bg-white text-primary"
            style="border-radius: 8px; padding: 4px 12px"
            @click="mostrarDialogoReporte = true"
          />
        </div>
      </div>
    </div>

    <!-- 📥 DIÁLOGO REPORTE -->
    <q-dialog v-model="mostrarDialogoReporte">
      <q-card style="min-width: 380px; border-radius: 16px">
        <q-card-section>
          <div class="text-h6 text-primary row items-center">
            <q-icon name="assessment" class="q-mr-sm" /> Generar Reporte
          </div>
          <div class="text-caption text-grey">
            Selecciona el rango de fechas
          </div>
        </q-card-section>

        <q-card-section class="q-pt-none">
          <div class="row q-col-gutter-sm">
            <div class="col-6">
              <q-input filled v-model="fechaInicio" label="Inicio">
                <template #append>
                  <q-icon name="event">
                    <q-popup-proxy cover>
                      <q-date v-model="fechaInicio" mask="YYYY-MM-DD" />
                    </q-popup-proxy>
                  </q-icon>
                </template>
              </q-input>
            </div>
            <div class="col-6">
              <q-input filled v-model="fechaFin" label="Fin">
                <template #append>
                  <q-icon name="event">
                    <q-popup-proxy cover>
                      <q-date v-model="fechaFin" mask="YYYY-MM-DD" />
                    </q-popup-proxy>
                  </q-icon>
                </template>
              </q-input>
            </div>
          </div>
        </q-card-section>

        <q-card-actions align="right" class="bg-grey-1">
          <q-btn flat label="Cancelar" v-close-popup />
          <q-btn
            unelevated
            icon="grid_on"
            label="Excel"
            color="primary"
            @click="descargarReporte('excel')"
          />
          <q-btn
            unelevated
            icon="picture_as_pdf"
            label="PDF"
            color="red"
            @click="descargarReporte('pdf')"
          />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- ⚡ ACCIONES RÁPIDAS -->
    <div class="q-mb-lg">
      <div class="text-h6 text-weight-bold q-mb-md">Acciones Rápidas</div>
      <div class="row q-col-gutter-md q-mb-xl">
        <div
          class="col-6 col-sm-3"
          v-for="accion in accionesRapidas"
          :key="accion.label"
        >
          <q-card
            class="action-card action-card-hover"
            @click="$router.push(accion.ruta)"
          >
            <q-card-section class="column flex-center q-py-lg">
              <q-avatar
                :color="accion.color + '-1'"
                :text-color="accion.color"
                size="lg"
              >
                <q-icon :name="accion.icon" size="lg" />
              </q-avatar>
              <div class="text-subtitle2 text-weight-bold q-mt-sm text-center">
                {{ accion.label }}
              </div>
              <div class="text-caption text-grey q-mt-xs">
                {{ accion.descripcion }}
              </div>
            </q-card-section>
          </q-card>
        </div>
      </div>
    </div>

    <!-- 📊 KPIs -->
    <div class="q-mb-lg">
      <div class="text-h6 text-weight-bold q-mb-md">Resumen de Resultados</div>
      <div class="row q-col-gutter-md q-mb-xl">
        <div
          class="col-12 col-sm-6 col-md-3"
          v-for="kpi in kpis"
          :key="kpi.label"
        >
          <q-card class="kpi-card kpi-card-hover q-pa-md">
            <div class="row items-center justify-between">
              <div>
                <div class="text-caption text-grey-7 text-weight-bold">
                  {{ kpi.label }}
                </div>
                <div
                  class="text-h5 text-weight-bold"
                  :class="'text-' + kpi.color"
                >
                  {{ kpi.value }}
                </div>
                <div class="text-caption text-grey-6 q-mt-xs">
                  {{ kpi.descripcion }}
                </div>
              </div>
              <q-avatar
                :color="kpi.color + '-1'"
                :text-color="kpi.color"
                size="lg"
              >
                <q-icon :name="kpi.icon" size="md" />
              </q-avatar>
            </div>
          </q-card>
        </div>
      </div>
    </div>

    <!-- 🍩 VENTAS POR CATEGORÍA -->
    <div class="row q-col-gutter-lg q-mb-xl">
      <div class="col-12">
        <q-card class="chart-card">
          <q-card-section>
            <div class="row items-center justify-between q-mb-md">
              <div>
                <div class="text-h6 text-weight-bold">
                  📊 Distribución de Ventas por Categoría
                </div>
                <div class="text-caption text-grey">
                  Análisis del desempeño de categorías
                </div>
              </div>
              <q-chip
                icon="category"
                color="primary"
                text-color="white"
                label="Top 10"
              />
            </div>

            <q-inner-loading :showing="!datosCategorias.datasets.length">
              <q-spinner color="teal" size="60px" />
            </q-inner-loading>

            <DonutChart
              v-if="datosCategorias.datasets.length"
              :chart-data="datosCategorias"
            />
          </q-card-section>
        </q-card>
      </div>
    </div>

    <!-- 📈 GRÁFICAS -->
    <div class="row q-col-gutter-lg">
      <div class="col-12 col-md-6">
        <q-card class="chart-card">
          <q-card-section>
            <div class="row items-center justify-between q-mb-md">
              <div>
                <div class="text-h6 text-weight-bold">📅 Ventas Diarias</div>
                <div class="text-caption text-grey">Últimos 7 días</div>
              </div>
            </div>
            <q-inner-loading :showing="!datosDiarios.datasets.length">
              <q-spinner color="primary" size="60px" />
            </q-inner-loading>

            <BarChart
              v-if="datosDiarios.datasets.length"
              :chart-data="datosDiarios"
              title="Ventas Diarias"
            />
          </q-card-section>
        </q-card>
      </div>

      <div class="col-12 col-md-6">
        <q-card class="chart-card">
          <q-card-section>
            <div class="row items-center justify-between q-mb-md">
              <div>
                <div class="text-h6 text-weight-bold">📈 Ventas Mensuales</div>
                <div class="text-caption text-grey">Comparativa mensual</div>
              </div>
            </div>
            <q-inner-loading :showing="!datosMensuales.datasets.length">
              <q-spinner color="secondary" size="60px" />
            </q-inner-loading>

            <BarChart
              v-if="datosMensuales.datasets.length"
              :chart-data="datosMensuales"
              title="Ventas Mensuales"
            />
          </q-card-section>
        </q-card>
      </div>

      <div class="col-12">
        <q-card class="chart-card">
          <q-card-section>
            <div class="row items-center justify-between q-mb-md">
              <div>
                <div class="text-h6 text-weight-bold">
                  ⭐ Top 10 Productos Más Vendidos
                </div>
                <div class="text-caption text-grey">
                  Productos con mejor desempeño
                </div>
              </div>
              <q-chip
                icon="local_cafe"
                color="orange"
                text-color="white"
                label="Top 10"
              />
            </div>
            <q-inner-loading :showing="!datosPlatillos.datasets.length">
              <q-spinner color="accent" size="60px" />
            </q-inner-loading>

            <BarChart
              v-if="datosPlatillos.datasets.length"
              :chart-data="datosPlatillos"
              title="Productos Más Vendidos"
            />
          </q-card-section>
        </q-card>
      </div>
    </div>
  </q-page>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from "vue";
import { api } from "src/boot/axios";
import BarChart from "src/components/BarChart.vue";
import DonutChart from "src/components/DonutChart.vue";
import { useRouter } from "vue-router";

const router = useRouter();
const datosCategorias = ref({ labels: [], datasets: [] });
const kpis = ref([]);
const datosDiarios = ref({ labels: [], datasets: [] });
const datosMensuales = ref({ labels: [], datasets: [] });
const datosPlatillos = ref({ labels: [], datasets: [] });
const mostrarDialogoReporte = ref(false);

const usuario = JSON.parse(localStorage.getItem("usuario"));
const nombreUsuario = computed(() => usuario?.nombreUsuario || "Usuario");
const fechaActual = computed(() =>
  new Date().toLocaleDateString("es-MX", {
    weekday: "long",
    year: "numeric",
    month: "long",
    day: "numeric",
  })
);

const accionesRapidas = [
  {
    label: "Nueva Venta",
    icon: "point_of_sale",
    color: "green",
    ruta: "/",
    descripcion: "Procesar una nueva venta",
  },
  {
    label: "Nuevo Producto",
    icon: "add_circle",
    color: "primary",
    ruta: "/registro",
    descripcion: "Agregar producto al menú",
  },
  {
    label: "Inventario",
    icon: "inventory_2",
    color: "orange",
    ruta: "/productos",
    descripcion: "Gestionar productos",
  },
  {
    label: "Usuarios",
    icon: "people",
    color: "purple",
    ruta: "/registrousuario",
    descripcion: "Administrar equipo",
  },
];

function hoyISO() {
  return new Date().toISOString().substring(0, 10);
}
const fechaInicio = ref(hoyISO());
const fechaFin = ref(hoyISO());

function moneda(v) {
  return new Intl.NumberFormat("es-MX", {
    style: "currency",
    currency: "MXN",
  }).format(v || 0);
}

// 🔹 Carga dashboard rápido
async function cargarDashboard() {
  const { data } = await api.get("/ventas/dashboard");

  kpis.value = [
    {
      label: "Ingresos Hoy",
      value: moneda(data.kpis.ventasHoy),
      icon: "attach_money",
      color: "green",
      descripcion: "Total del día actual",
    },
    {
      label: "Pedidos Procesados",
      value: data.kpis.pedidosHoy,
      icon: "receipt_long",
      color: "blue",
      descripcion: "Órdenes completadas hoy",
    },
    {
      label: "Ingresos Mensuales",
      value: moneda(data.kpis.ventasMes),
      icon: "calendar_month",
      color: "purple",
      descripcion: "Total acumulado del mes",
    },
    {
      label: "Ticket Promedio",
      value: moneda(data.kpis.ticketPromedio),
      icon: "trending_up",
      color: "orange",
      descripcion: "Venta promedio por orden",
    },
  ];

  datosDiarios.value = {
    labels: data.diarias.map((d) => d.fecha),
    datasets: [{ label: "Ventas", data: data.diarias.map((d) => d.total) }],
  };
  datosMensuales.value = {
    labels: data.mensuales.map((m) => m.mes),
    datasets: [{ label: "Ventas", data: data.mensuales.map((m) => m.total) }],
  };
}

// 🔹 Carga platillos top
async function cargarPlatillos() {
  const { data } = await api.get("/ventas/reportes/top-platillos");

  // Tomar top 10
  const top = data.slice(0, 10);
  const resto = data.slice(10);

  const totalOtros = resto.reduce((acc, p) => acc + p.cantidad, 0);

  const labels = top.map((p) => p.nombre);
  const valores = top.map((p) => p.cantidad);

  datosPlatillos.value = structuredClone({
    labels,
    datasets: [{ label: "Platillos", data: valores }],
  });
}

// 🔹 Carga categorías con top 10 + "Otros"
async function cargarCategorias() {
  const { data } = await api.get("/ventas/dashboard/categorias");

  const top = data.slice(0, 10);
  const resto = data.slice(10);
  const totalOtros = resto.reduce((acc, c) => acc + c.total, 0);

  const labels = top.map((c) => c.categoria);
  const valores = top.map((c) => c.total);

  if (totalOtros > 0) {
    labels.push("Otros");
    valores.push(totalOtros);
  }

  datosCategorias.value = structuredClone({
    labels,
    datasets: [
      {
        data: valores,
        backgroundColor: [
          "#26A69A",
          "#42A5F5",
          "#7E57C2",
          "#FFA726",
          "#66BB6A",
          "#EC407A",
          "#AB47BC",
          "#FF7043",
          "#29B6F6",
          "#9CCC65",
          "#BDBDBD",
        ],
      },
    ],
  });
}

// 🔹 Descargar reporte
function descargarReporte(tipo) {
  const url =
    tipo === "pdf"
      ? "/ventas/reportes/ventas/pdf"
      : "/ventas/reportes/ventas/excel";
  window.open(
    `${api.defaults.baseURL}${url}?inicio=${fechaInicio.value}&fin=${fechaFin.value}`,
    "_blank"
  );
}

// 🔹 Mounted con carga escalonada
onMounted(async () => {
  await cargarDashboard(); // KPIs rápidos
  setTimeout(() => cargarCategorias(), 20); // Donut
  setTimeout(() => cargarPlatillos(), 50); // Chart pesado
});
</script>

<style scoped lang="scss">
// Importar variables de Quasar
$primary: #e6a4b4;
$primary-dark: #d68c9c;
$secondary: #8e5a73;
$accent: #d4af37;
$positive: #6b9e78;
$negative: #c85a5a;
$info: #8faac2;
$warning: #e3b063;
$text-color: #3d3235;
$grey-1: #fafafa;
$grey-2: #f5f0f2;
$grey-3: #ebe0e3;
$shadow-card: 0 10px 30px -10px rgba(142, 90, 115, 0.15);

.page-background {
  background: linear-gradient(135deg, $grey-1 0%, $grey-2 100%);
  min-height: 100vh;
}

.header-card {
  border-radius: 24px;
  background: linear-gradient(135deg, var(--q-primary), var(--q-secondary));
  box-shadow: $shadow-card;
  position: relative;
  overflow: hidden;

  &::before {
    content: "";
    position: absolute;
    top: -50%;
    right: -20%;
    width: 300px;
    height: 300px;
    background: rgba(255, 255, 255, 0.05);
    border-radius: 50%;
  }
}

.action-card {
  border-radius: 16px;
  background: white;
  box-shadow: 0 2px 8px rgba($text-color, 0.08);
  border: 1px solid $grey-3;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

  &.action-card-hover:hover {
    transform: translateY(-6px);
    box-shadow: $shadow-card;
    border-color: $grey-3;
  }
}

.kpi-card {
  border-radius: 16px;
  background: white;
  box-shadow: 0 2px 8px rgba($text-color, 0.08);
  border: 1px solid $grey-3;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

  &.kpi-card-hover:hover {
    transform: translateY(-4px);
    box-shadow: $shadow-card;
  }
}

.chart-card {
  border-radius: 16px;
  background: white;
  box-shadow: 0 2px 8px rgba($text-color, 0.08);
  border: 1px solid $grey-3;
}
</style>
