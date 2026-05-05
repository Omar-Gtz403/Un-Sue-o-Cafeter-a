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

    <!-- TICKET -->
    <div
      v-if="!loading && !error"
      class="ticket-container full-width flex flex-center column"
    >
      <div ref="ticketCard" class="ticket-card bg-white shadow-card">
        <!-- HEADER -->
        <div
          class="ticket-header bg-primary text-white text-center q-py-lg q-px-md"
        >
          <q-avatar size="64px" class="bg-white shadow-sm q-mb-sm">
            <img src="../assets/logo.jpg" class="padding-xs" />
          </q-avatar>

          <div class="text-h5 text-weight-bold">Un Sueño</div>
          <div class="text-caption opacity-80">Cafetería & Restaurante</div>
        </div>

        <!-- BODY -->
        <div class="q-pa-lg">
          <!-- INFO ESTABLECIMIENTO -->
          <div class="text-center text-caption text-grey-7 q-mb-lg">
            <div>Calle Berriozábal No. 51, MZ 004</div>
            <div>Col. San Javier, Tlalnepantla, Méx.</div>
            <div class="text-secondary">📞 +52 55 3573 0336</div>
          </div>

          <!-- META -->
          <div class="row justify-between q-mb-lg text-caption text-grey-7">
            <div>
              <div class="text-uppercase tracking-wider">Folio</div>
              <div class="font-mono text-dark text-weight-bold">
                #{{ folio }}
              </div>
            </div>

            <div class="text-right">
              <div class="text-uppercase tracking-wider">Fecha</div>
              <div class="text-dark">{{ fechaPedido }}</div>
            </div>
          </div>

          <q-separator class="q-mb-md" />

          <!-- PRODUCTOS -->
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
                <div class="text-caption text-grey-6">
                  {{ item.cantidad }} x ${{
                    Number(item.precioUnitario).toFixed(2)
                  }}
                </div>
              </div>

              <div
                class="col-4 text-right text-body2 text-weight-medium text-dark"
              >
                ${{
                  (Number(item.precioUnitario) * Number(item.cantidad)).toFixed(
                    2
                  )
                }}
              </div>
            </div>
          </div>

          <!-- TOTAL -->
          <div class="total-box q-pa-md q-mb-lg">
            <div class="row justify-between items-center">
              <div class="text-body1 text-grey-8">Total a pagar</div>
              <div class="text-h4 text-primary text-weight-bold">
                ${{ total.toFixed(2) }}
              </div>
            </div>
          </div>

          <!-- QR -->
          <div class="text-center q-mb-md">
            <div class="qr-wrapper inline-block q-pa-sm">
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

          <!-- FOOTER -->
          <div class="text-xs text-grey-6 text-center q-mt-lg">
            Este ticket es comprobante de compra.<br />
            Conserva tu folio para cualquier aclaración.
          </div>

          <div class="text-center text-xs text-grey-4 q-mt-sm">
            Gracias por tu preferencia ✨
          </div>
        </div>
      </div>

      <!-- ACTIONS -->
      <div class="ticket-actions q-mt-md">
        <q-btn
          color="dark"
          icon="download"
          label="Guardar Imagen"
          unelevated
          rounded
          @click="descargarTicket"
        />

        <q-btn
          color="secondary"
          icon="visibility"
          label="Ver Estatus"
          outline
          rounded
          class="bg-white"
          :to="{ path: '/status', query: { folio } }"
        />
      </div>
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

      try {
        const detalles = await api.get(`/ventas/folio/${folio.value}/detalles`);
        productos.value = detalles.data;

        const d = new Date(detalles.data[0]?.fecha || new Date());
        fechaPedido.value =
          d.toLocaleDateString("es-MX") +
          " " +
          d.toLocaleTimeString("es-MX", {
            hour: "2-digit",
            minute: "2-digit",
          });
      } catch {
        error.value = "No se pudo cargar el pedido.";
      } finally {
        loading.value = false;
      }
    };

    const descargarTicket = async () => {
      const canvas = await html2canvas(ticketCard.value, {
        scale: 2,
        backgroundColor: "#fff",
        useCORS: true,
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
  width: 100%;
}

.ticket-card {
  width: 100%;
  max-width: 400px;
  border-radius: $card-border-radius;
}

.ticket-header {
  border-radius: 0 0 24px 24px;
}

.ticket-actions {
  max-width: 400px;
  width: 100%;
  display: flex;
  justify-content: center;
  gap: 12px;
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

.total-box {
  background: $grey-2;
  border-radius: 14px;
}

.qr-wrapper {
  border: 1px solid $grey-3;
  border-radius: 14px;
}

.text-xs {
  font-size: 0.7rem;
}
</style>
