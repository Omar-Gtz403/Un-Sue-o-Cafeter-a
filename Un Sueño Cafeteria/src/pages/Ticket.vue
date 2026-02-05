<template>
  <q-page class="q-pa-md flex flex-center column bg-grey-1">
    <!-- LOADING -->
    <q-inner-loading :showing="loading">
      <q-spinner-dots size="60px" color="primary" />
      <div class="text-primary text-weight-bold q-mt-md tracking-wide">
        GENERANDO TICKET...
      </div>
    </q-inner-loading>

    <!-- ERROR -->
    <div
      v-if="!loading && error"
      class="text-center text-negative q-mt-xl bg-white q-pa-xl rounded-borders shadow-sm"
    >
      <q-icon name="error_outline" size="48px" class="q-mb-md" />
      <div class="text-h6">Lo sentimos</div>
      <div>{{ error }}</div>
      <q-btn
        label="Volver al inicio"
        to="/"
        flat
        color="primary"
        class="q-mt-md"
      />
    </div>

    <!-- TICKET CARD -->
    <div
      v-if="!loading && !error"
      class="ticket-container full-width flex flex-center"
    >
      <div
        ref="ticketCard"
        class="ticket-card bg-white shadow-card relative-position overflow-hidden"
      >
        <!-- Brand Header -->
        <div
          class="ticket-header bg-primary text-white text-center q-py-lg q-px-md relative-position"
        >
          <div class="absolute-bottom-left full-width jagged-border"></div>
          <q-avatar size="64px" class="bg-white shadow-sm q-mb-sm">
            <img src="../assets/logo.jpg" class="padding-xs" />
          </q-avatar>
          <div class="text-h5 text-weight-bold">Un Sueño</div>
          <div class="text-caption opacity-80">Cafetería & Restaurante</div>
        </div>

        <div class="q-pa-lg">
          <!-- Meta Info -->
          <div
            class="row items-center justify-between q-mb-lg text-grey-7 text-caption"
          >
            <div class="column">
              <span class="text-uppercase tracking-wider">Folio</span>
              <span class="text-body1 text-dark text-weight-bold font-mono"
                >#{{ folio }}</span
              >
            </div>
            <div class="column text-right">
              <span class="text-uppercase tracking-wider">Fecha</span>
              <span class="text-body2 text-dark">{{ fechaPedido }}</span>
            </div>
          </div>

          <q-separator class="q-mb-md" />

          <!-- Product List -->
          <div class="q-mb-lg">
            <div
              class="text-caption text-uppercase text-grey-6 q-mb-sm tracking-wide"
            >
              Detalle de Consumo
            </div>
            <div
              v-for="item in productos"
              :key="item.nombreProducto"
              class="row justify-between items-center q-py-sm border-bottom-dashed"
            >
              <div class="col-8">
                <div class="text-body2 text-weight-bold text-dark">
                  {{ item.nombreProducto }}
                </div>
                <div class="text-caption text-secondary">
                  x{{ item.cantidad }} pieza(s)
                </div>
              </div>
              <div class="col-4 text-right text-body2 text-weight-medium">
                ${{
                  (Number(item.precioUnitario) * Number(item.cantidad)).toFixed(
                    2
                  )
                }}
              </div>
            </div>
          </div>

          <!-- Total -->
          <div
            class="row justify-between items-center bg-grey-1 q-pa-md rounded-borders q-mb-lg"
          >
            <div class="text-body1 text-grey-8">Total a Pagar</div>
            <div class="text-h4 text-primary text-weight-bold">
              ${{ total.toFixed(2) }}
            </div>
          </div>

          <!-- QR Section -->
          <div class="text-center q-mb-md">
            <div
              class="qr-wrapper q-pa-sm bg-white shadow-sm inline-block rounded-borders border-grey"
            >
              <qrcode-vue
                :value="qrValue"
                :size="140"
                level="H"
                render-as="svg"
              />
            </div>
            <div class="text-caption text-grey-6 q-mt-sm">
              Escanea para recoger tu pedido
            </div>
          </div>

          <div class="text-center text-xs text-grey-4 q-mt-lg">
            Gracias por tu preferencia
          </div>
        </div>
      </div>
    </div>

    <!-- ACTIONS FAB -->
    <div
      v-if="!loading && !error"
      class="fixed-bottom q-pa-md row justify-center q-gutter-x-md z-max glass-panel full-width"
    >
      <q-btn
        color="dark"
        icon="download"
        label="Guardar Imagen"
        unelevated
        rounded
        class="col-auto"
        @click="descargarTicket"
      />
      <q-btn
        color="secondary"
        icon="visibility"
        label="Ver Estatus"
        outline
        rounded
        class="col-auto bg-white"
        :to="{ path: '/status', query: { folio } }"
      />
    </div>
  </q-page>
</template>

<script>
import { ref, onMounted, computed } from "vue";
import { useRoute } from "vue-router";
import QrcodeVue from "qrcode.vue";
import html2canvas from "html2canvas";
import { api } from "src/boot/axios";

export default {
  name: "TicketPedido",
  components: { QrcodeVue },
  setup() {
    const route = useRoute();
    const folio = ref(route.query.folio || null);

    const productos = ref([]);
    const qrValue = ref(folio.value);
    const ticketCard = ref(null);
    const fechaPedido = ref("");
    const error = ref("");
    const loading = ref(true);

    const total = computed(() =>
      productos.value.reduce(
        (acc, p) => acc + Number(p.precioUnitario) * Number(p.cantidad),
        0
      )
    );

    const cargarDetalles = async () => {
      loading.value = true;
      error.value = "";

      if (!folio.value) {
        error.value = "Folio inválido o inexistente.";
        loading.value = false;
        return;
      }

      try {
        const res = await api.get(`/ventas/folio/${folio.value}`);

        if (!res.data || [0, 5].includes(res.data.status)) {
          error.value = "El pedido no está disponible.";
          loading.value = false;
          return;
        }

        const detalles = await api.get(`/ventas/folio/${folio.value}/detalles`);

        if (!detalles.data.length) {
          error.value = "No se encontraron productos.";
          loading.value = false;
          return;
        }

        productos.value = detalles.data;

        // Validar fecha
        const d = new Date(detalles.data[0].fecha || new Date());
        fechaPedido.value =
          d.toLocaleDateString("es-MX") +
          " " +
          d.toLocaleTimeString("es-MX", {
            hour: "2-digit",
            minute: "2-digit",
          });
      } catch (err) {
        console.error(err);
        error.value = "No se pudo cargar el pedido.";
      } finally {
        loading.value = false;
      }
    };

    const descargarTicket = async () => {
      if (!ticketCard.value) return;

      const canvas = await html2canvas(ticketCard.value, {
        scale: 2,
        backgroundColor: "#fff",
        useCORS: true, // Important for images
      });

      const link = document.createElement("a");
      link.href = canvas.toDataURL("image/png");
      link.download = `Ticket-UnSueno-${folio.value}.png`;
      link.click();
    };

    onMounted(cargarDetalles);

    return {
      folio,
      productos,
      total,
      qrValue,
      ticketCard,
      fechaPedido,
      descargarTicket,
      error,
      loading,
    };
  },
};
</script>

<style scoped lang="scss">
.ticket-container {
  padding-bottom: 100px; // Space for fixed actions
}

.ticket-card {
  width: 100%;
  max-width: 400px;
  border-radius: 20px;
}

.ticket-header {
  border-radius: 0 0 40% 40% / 0 0 10% 10%; // Subtle curve
  padding-bottom: 32px;
}

.padding-xs {
  padding: 4px;
}
.opacity-80 {
  opacity: 0.8;
}
.tracking-wide {
  letter-spacing: 0.05em;
}
.tracking-wider {
  letter-spacing: 0.1em;
}
.font-mono {
  font-family: "Courier New", Courier, monospace;
}

.border-bottom-dashed {
  border-bottom: 1px dashed $grey-3;
  &:last-child {
    border-bottom: none;
  }
}

.border-grey {
  border: 1px solid $grey-3;
}

.rounded-borders {
  border-radius: 12px;
}

.glass-panel {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

.text-xs {
  font-size: 0.7rem;
}
</style>
