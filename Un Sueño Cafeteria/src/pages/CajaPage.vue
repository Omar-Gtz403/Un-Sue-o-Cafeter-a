<template>
  <q-page class="q-pa-md flex flex-center">
    <!-- LOADING -->
    <q-inner-loading :showing="loading" class="z-top">
      <q-spinner color="primary" size="60px" />
      <div class="text-primary q-mt-md text-weight-bold">
        Cargando usuarios...
      </div>
    </q-inner-loading>

    <q-card class="q-pa-lg shadow-3 full-width" style="max-width: 600px">
      <q-card-section class="text-center">
        <div class="text-h4 text-weight-bold text-primary q-mb-sm">
          Administrar Cajas
        </div>
        <div class="text-subtitle2 text-grey-7">
          Gestiona la apertura y cierre de cajas por usuario
        </div>
      </q-card-section>

      <q-separator spaced />

      <!-- Selector de usuario -->
      <q-card-section>
        <div class="text-subtitle1 text-weight-medium q-mb-xs">
          Seleccionar Usuario
        </div>
        <q-select
          v-model="usuarioSeleccionado"
          :options="usuarios"
          option-label="nombreUsuario"
          option-value="id"
          label="Usuario"
          outlined
          dense
          color="primary"
          @update:model-value="verificarCaja"
        >
          <template v-slot:prepend>
            <q-icon name="person" color="primary" />
          </template>
        </q-select>
      </q-card-section>

      <!-- Caja abierta -->
      <q-card-section v-if="cajaAbierta" class="text-center">
        <q-banner rounded class="bg-positive text-white q-mb-md">
          <template v-slot:avatar>
            <q-icon name="check_circle" color="white" />
          </template>
          <div class="text-h6">Caja Abierta</div>
          <div>Usuario: {{ usuarioSeleccionado.nombreUsuario }}</div>
        </q-banner>

        <div class="row q-col-gutter-md q-mb-lg text-left">
          <div class="col-6">
            <div class="text-caption text-grey-8">Fecha Apertura</div>
            <div class="text-body1 text-weight-bold">
              {{ formatearFecha(caja.fechaApertura) }}
            </div>
          </div>
          <div class="col-6">
            <div class="text-caption text-grey-8">Monto Inicial</div>
            <div class="text-body1 text-weight-bold text-primary">
              ${{ caja.montoInicial }}
            </div>
          </div>
        </div>

        <q-input
          v-model="montoFinal"
          label="Monto final (Cierre)"
          type="number"
          outlined
          dense
          color="primary"
          class="q-mb-md"
          prefix="$"
        />

        <q-btn
          color="negative"
          label="Cerrar Caja"
          icon="lock"
          class="full-width"
          unelevated
          @click="cerrarCaja"
        />
      </q-card-section>

      <!-- Caja cerrada / sin abrir -->
      <q-card-section v-else>
        <div v-if="usuarioSeleccionado" class="text-center">
          <q-banner rounded class="bg-grey-3 text-dark q-mb-md">
            <template v-slot:avatar>
              <q-icon name="info" color="dark" />
            </template>
            La caja de este usuario está cerrada.
          </q-banner>

          <q-input
            v-model="montoInicial"
            label="Monto inicial"
            type="number"
            outlined
            dense
            color="primary"
            class="q-mb-lg"
            prefix="$"
          />

          <q-btn
            color="primary"
            label="Abrir Caja"
            icon="key"
            class="full-width"
            unelevated
            @click="abrirCaja"
          />
        </div>
        <div v-else class="text-center text-grey-6 q-pa-md">
          <q-icon name="arrow_upward" size="30px" />
          <div>Selecciona un usuario para continuar</div>
        </div>
      </q-card-section>
    </q-card>
  </q-page>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useQuasar } from "quasar";
import { api } from "src/boot/axios";

const $q = useQuasar();

// Datos del usuario logueado
const usuarioLogueado = JSON.parse(localStorage.getItem("usuario"));

// Variables reactivas
const usuarios = ref([]);
const loading = ref(true);
const usuarioSeleccionado = ref(null);
const caja = ref({});
const cajaAbierta = ref(false);
const montoInicial = ref(0);
const montoFinal = ref(0);

onMounted(() => {
  obtenerUsuarios();
});

const obtenerUsuarios = async () => {
  loading.value = true;
  try {
    const res = await api.get("/usuarios");
    usuarios.value = res.data;
  } catch (e) {
    $q.notify({ type: "negative", message: "Error al obtener usuarios" });
  } finally {
    loading.value = false;
  }
};

// Verificar si el usuario tiene una caja abierta
const verificarCaja = async () => {
  if (!usuarioSeleccionado.value) return;

  try {
    // Nota: en el original usaba 'axios' directamente, aqui usamos 'api'
    const res = await api.get(`/caja/estado/${usuarioSeleccionado.value.id}`);
    if (res.data && res.data.estado === "ABIERTA") {
      cajaAbierta.value = true;
      caja.value = res.data;
    } else {
      cajaAbierta.value = false;
      caja.value = {};
    }
  } catch (e) {
    cajaAbierta.value = false;
  }
};

// Abrir caja
const abrirCaja = async () => {
  try {
    await api.post("/caja/abrir", {
      usuarioId: usuarioSeleccionado.value.id,
      montoInicial: montoInicial.value,
    });
    $q.notify({ type: "positive", message: "Caja abierta correctamente" });
    verificarCaja();
  } catch (e) {
    $q.notify({ type: "negative", message: "Error al abrir caja" });
  }
};

// Cerrar caja
const cerrarCaja = async () => {
  try {
    await api.post("/caja/cerrar", {
      usuarioId: usuarioSeleccionado.value.id,
      montoFinal: montoFinal.value,
    });
    $q.notify({ type: "positive", message: "Caja cerrada correctamente" });
    montoFinal.value = 0; // Reset
    verificarCaja();
  } catch (e) {
    $q.notify({ type: "negative", message: "Error al cerrar caja" });
  }
};

// Formatear fecha
const formatearFecha = (fecha) => {
  return new Date(fecha).toLocaleString();
};
</script>

<style scoped>
/* Sin estilos personalizados, usando solo Quasar classes */
</style>
