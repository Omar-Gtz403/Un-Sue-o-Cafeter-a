<template>
  <q-page class="bg-grey-1 menu-page">
    <div class="hero-section relative-position">
      <div
        class="absolute-full hero-overlay"
        :style="{ backgroundImage: `url(${heroImage})` }"
      />

      <div
        class="hero-content q-px-md q-py-xl text-white relative-position z-top"
      >
        <div class="row items-center justify-between q-mb-md">
          <div class="col-8">
            <h1 class="text-h4 text-weight-bold q-mb-xs shadow-text">
              Un Sueño
            </h1>
            <div class="text-subtitle1 opacity-90 shadow-text">Cafetería</div>
          </div>

          <div class="col-4 text-right">
            <q-badge
              :color="estaAbierto ? 'positive' : 'negative'"
              class="q-py-xs q-px-sm text-caption text-weight-bold"
            >
              {{ estadoTexto }}
            </q-badge>
          </div>
        </div>
      </div>
    </div>

    <!-- STICKY CATEGORÍAS -->
    <div
      class="sticky-categorias row items-center no-wrap"
      :class="{ compact: stickyCompact }"
    >
      <q-btn
        v-show="$q.screen.gt.sm"
        flat
        round
        dense
        icon="chevron_left"
        @click="scrollCats(-220)"
      />

      <q-scroll-area
        ref="scrollCatsRef"
        horizontal
        class="scroll-categorias col"
      >
        <div class="row no-wrap items-center q-px-md">
          <div
            v-for="cat in categoriasOrdenadas"
            :key="cat"
            :ref="(el) => (chipRefs[cat] = el)"
            class="category-pill"
            :class="{ active: categoriaActiva === cat }"
            @click="scrollToCategoria(cat)"
          >
            {{ cat }}
          </div>
        </div>
      </q-scroll-area>

      <q-btn
        v-show="$q.screen.gt.sm"
        flat
        round
        dense
        icon="chevron_right"
        @click="scrollCats(220)"
      />
    </div>

    <!-- CONTENIDO -->
    <div class="q-pa-md q-pb-xl container-width">
      <div
        v-for="(productos, categoria) in productosPorCategoria"
        :key="categoria"
        :ref="(el) => (categoriaRefs[categoria] = el)"
        class="categoria-section q-mb-xl"
      >
        <h2 class="text-h5 text-weight-bold q-mb-md">
          {{ categoria }}
        </h2>

        <div class="row q-col-gutter-lg">
          <div
            v-for="item in productos"
            :key="item.codigoBarras"
            class="col-12 col-md-6"
          >
            <q-card class="premium-card full-height">
              <q-card-section horizontal>
                <q-card-section class="col q-py-md q-pl-md q-pr-sm">
                  <div class="text-weight-bold q-mb-xs">
                    {{ item.nombreProducto }}
                  </div>

                  <div class="text-caption text-secondary">
                    {{ item.descripcion }}
                  </div>

                  <div class="row items-center justify-between q-mt-md">
                    <div class="text-primary text-weight-bold">
                      ${{ item.precioVenta.toFixed(2) }}
                    </div>

                    <q-btn
                      round
                      dense
                      color="primary"
                      icon="add"
                      @click="agregarAlCarrito(item)"
                    />
                  </div>
                </q-card-section>

                <q-img
                  :src="item.img || 'https://via.placeholder.com/150'"
                  class="col-5 image-cover"
                />
              </q-card-section>
            </q-card>
          </div>
        </div>
      </div>
    </div>

    <!-- BOTÓN CARRITO -->
    <q-page-sticky position="bottom-right" :offset="[18, 18]">
      <q-btn
        fab
        icon="shopping_cart"
        color="primary"
        @click="dialogVisible = true"
      >
        <q-badge v-if="totalItems" color="red" floating :label="totalItems" />
      </q-btn>
    </q-page-sticky>
    <q-dialog v-model="dialogVisible" position="bottom">
      <q-card class="carrito-card">
        <q-card-section class="row items-center justify-between carrito-header">
          <div class="text-h6 text-weight-bold">Tu pedido</div>
          <q-btn flat round icon="close" v-close-popup />
        </q-card-section>

        <q-separator />

        <q-card-section class="carrito-body">
          <div v-if="!carrito.length" class="text-center text-grey-6 q-pa-lg">
            🛒 Tu carrito está vacío
          </div>

          <q-card
            v-for="(item, i) in carrito"
            :key="i"
            flat
            bordered
            class="q-mb-sm carrito-item"
          >
            <div class="row no-wrap items-center">
              <q-img
                :src="item.img || 'https://via.placeholder.com/80'"
                ratio="1"
                class="carrito-img"
              />

              <div class="col q-pl-sm">
                <div class="text-weight-bold">
                  {{ item.nombreProducto }}
                </div>

                <div class="text-caption text-grey-7">
                  ${{ item.precioVenta.toFixed(2) }} c/u
                </div>

                <div class="row items-center justify-between q-mt-xs">
                  <div class="cantidad-control">
                    <q-btn
                      dense
                      round
                      flat
                      icon="remove"
                      @click="reducirCantidad(i)"
                    />
                    <span class="q-mx-sm text-weight-bold">
                      {{ item.cantidad }}
                    </span>
                    <q-btn
                      dense
                      round
                      flat
                      icon="add"
                      @click="incrementarCantidad(i)"
                    />
                  </div>

                  <div class="text-primary text-weight-bold">
                    ${{ (item.precioVenta * item.cantidad).toFixed(2) }}
                  </div>
                </div>
              </div>

              <q-btn
                flat
                round
                icon="delete"
                color="negative"
                @click="eliminarDelCarrito(i)"
              />
            </div>
          </q-card>
        </q-card-section>

        <q-separator />

        <q-card-section class="carrito-footer">
          <div class="row items-center justify-between">
            <div>
              <div class="text-caption text-grey-7">Total</div>
              <div class="text-h6 text-weight-bold">
                ${{ totalCarrito.toFixed(2) }}
              </div>
            </div>

            <q-btn
              color="primary"
              label="Confirmar pedido"
              icon="check_circle"
              unelevated
              :disable="!carrito.length"
              @click="confirmarPedido"
            />
          </div>
        </q-card-section>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from "vue";
import { Notify, useQuasar } from "quasar";
import { api } from "src/boot/axios";
import { useRouter } from "vue-router";
import heroImage from "../assets/fondo.jpg";

const router = useRouter();
const $q = useQuasar();

const HORA_APERTURA = 11;
const HORA_CIERRE = 20;

const ahora = ref(new Date());
let timer;

const menu = ref([]);
const carrito = ref(JSON.parse(localStorage.getItem("carrito")) || []);
const dialogVisible = ref(false);
const loadingConfirmar = ref(false);

const categoriaRefs = ref({});
const chipRefs = ref({});
const scrollCatsRef = ref(null);
const categoriaActiva = ref("");
const stickyCompact = ref(false);

let observer;
let scrollingByClick = false;

onMounted(() => {
  timer = setInterval(() => (ahora.value = new Date()), 60000);
  window.addEventListener("scroll", onScroll);
  getMenu();
});

onUnmounted(() => {
  clearInterval(timer);
  window.removeEventListener("scroll", onScroll);
  if (observer) observer.disconnect();
});

watch(carrito, (v) => localStorage.setItem("carrito", JSON.stringify(v)), {
  deep: true,
});

const estaAbierto = computed(() => {
  const h = ahora.value.getHours();
  return h >= HORA_APERTURA && h < HORA_CIERRE;
});

const estadoTexto = computed(() => (estaAbierto.value ? "ABIERTO" : "CERRADO"));

const totalItems = computed(() =>
  carrito.value.reduce((a, i) => a + i.cantidad, 0)
);

const totalCarrito = computed(() =>
  carrito.value.reduce((t, i) => t + i.precioVenta * i.cantidad, 0)
);

const onScroll = () => {
  stickyCompact.value = window.scrollY > 90;
};

const getMenu = async () => {
  const res = await api.get("/productos");
  menu.value = res.data;
  await nextTick();
  initObserver();
};

const productosPorCategoria = computed(() => {
  const g = {};
  menu.value
    .filter((p) => p.activo && p.categoria?.activo)
    .forEach((p) => {
      const c = p.categoria.nombre;
      if (!g[c]) g[c] = [];
      g[c].push(p);
    });
  return g;
});

const categoriasOrdenadas = computed(() =>
  Object.keys(productosPorCategoria.value)
);

const agregarAlCarrito = (item) => {
  if (!estaAbierto.value) {
    Notify.create({ type: "warning", message: "Establecimiento cerrado" });
    return;
  }

  const i = carrito.value.findIndex(
    (p) => p.codigoBarras === item.codigoBarras
  );

  i !== -1
    ? carrito.value[i].cantidad++
    : carrito.value.push({ ...item, cantidad: 1 });

  Notify.create({ type: "positive", message: "Agregado al carrito" });
};

const incrementarCantidad = (i) => carrito.value[i].cantidad++;

const reducirCantidad = (i) =>
  carrito.value[i].cantidad > 1
    ? carrito.value[i].cantidad--
    : carrito.value.splice(i, 1);

const eliminarDelCarrito = (i) => carrito.value.splice(i, 1);

const confirmarPedido = async () => {
  try {
    loadingConfirmar.value = true;

    const venta = {
      total: totalCarrito.value,
      status: 0,
      detalles: carrito.value.map((i) => ({
        codigoBarras: i.codigoBarras,
        cantidad: i.cantidad,
        precioUnitario: i.precioVenta,
      })),
    };

    const res = await api.post("/ventas", venta);

    carrito.value = [];
    dialogVisible.value = false;

    $q.notify({ type: "positive", message: "Pedido registrado" });

    router.push({
      path: "/pagos",
      query: {
        folio: res.data.folio,
        total: venta.total,
      },
    });
  } catch (err) {
    $q.notify({
      type: "negative",
      message: "Error al registrar el pedido",
    });
  } finally {
    loadingConfirmar.value = false;
  }
};

const centrarChipActivo = async (cat) => {
  await nextTick();
  const chip = chipRefs.value[cat];
  const scroll = scrollCatsRef.value;
  if (!chip || !scroll) return;

  const chipRect = chip.getBoundingClientRect();
  const cont = scroll.$el.querySelector(".q-scrollarea__container");
  const contRect = cont.getBoundingClientRect();

  const offset =
    chipRect.left - contRect.left - contRect.width / 2 + chipRect.width / 2;

  scroll.setScrollPosition(
    "horizontal",
    scroll.getScrollPosition().left + offset,
    300
  );
};

const scrollToCategoria = (cat) => {
  scrollingByClick = true;
  categoriaActiva.value = cat;
  centrarChipActivo(cat);

  categoriaRefs.value[cat]?.scrollIntoView({
    behavior: "smooth",
    block: "start",
  });

  setTimeout(() => (scrollingByClick = false), 700);
};

const scrollCats = (amount) => {
  const pos = scrollCatsRef.value.getScrollPosition().left;
  scrollCatsRef.value.setScrollPosition("horizontal", pos + amount, 300);
};

const initObserver = () => {
  observer = new IntersectionObserver(
    (entries) => {
      if (scrollingByClick) return;
      entries.forEach((e) => {
        if (e.isIntersecting) {
          const cat = Object.keys(categoriaRefs.value).find(
            (k) => categoriaRefs.value[k] === e.target
          );
          if (cat) {
            categoriaActiva.value = cat;
            centrarChipActivo(cat);
          }
        }
      });
    },
    { rootMargin: "-120px 0px -60% 0px" }
  );

  Object.values(categoriaRefs.value).forEach((el) => observer.observe(el));
};
</script>

<style scoped lang="scss">
@use "sass:color";
.menu-page {
  padding-bottom: 80px;
  background: $grey-1;
  color: $text-color;
  font-family: $typography-font-family;
}

.container-width {
  max-width: 900px;
  margin: 0 auto;
}

.categoria-section {
  scroll-margin-top: 120px;
}

.hero-section {
  height: 220px;
  display: flex;
  align-items: flex-end;
}

.hero-overlay {
  background-position: center;
  background-size: cover;
  background-repeat: no-repeat;
}

.shadow-text {
  text-shadow: 0 2px 6px rgba(44, 36, 38, 0.35);
}

/* ============================= */
/* STICKY CATEGORÍAS (PREMIUM) */
/* ============================= */

.sticky-categorias {
  position: sticky;
  top: 56px;
  height: 56px;
  padding: 0 8px;
  background: $grey-1;
  display: flex;
  align-items: center;
  overflow: hidden;
  z-index: 200;
  border-bottom: 1px solid $grey-3;
  box-shadow: $shadow-sm;
  transition: height 0.25s ease, box-shadow 0.25s ease;
}

.sticky-categorias.compact {
  height: 44px;
  box-shadow: $shadow-md;
}

.scroll-categorias {
  height: 100%;
  display: flex;
  align-items: center;
}

.scroll-categorias :deep(.q-scrollarea__bar),
.scroll-categorias :deep(.q-scrollarea__thumb) {
  display: none !important;
}

/* ============================= */
/* CATEGORY CHIPS */
/* ============================= */

.category-pill {
  height: 36px;
  padding: 0 18px;
  margin: 6px 6px;

  display: flex;
  align-items: center;
  justify-content: center;

  border-radius: 999px;
  background: $grey-2;
  color: $text-color;
  font-weight: 600;
  font-size: 0.9rem;
  letter-spacing: 0.2px;

  white-space: nowrap;
  cursor: pointer;

  transition: background 0.25s ease, color 0.25s ease, box-shadow 0.25s ease,
    transform 0.2s ease;
}

.category-pill:hover {
  background: color.adjust($secondary, $lightness: 32%);
}

.category-pill.active {
  background: $secondary;
  color: white;
  box-shadow: $shadow-card;
  transform: translateY(-1px);
}

.sticky-categorias.compact .category-pill {
  height: 32px;
  font-size: 0.85rem;
  margin: 4px 5px;
}

/* ============================= */
/* CARDS */
/* ============================= */

.premium-card {
  border-radius: $card-border-radius;
  background: white;
  box-shadow: $shadow-card;
  transition: transform 0.2s ease, box-shadow 0.25s ease;
}

.premium-card:hover {
  transform: translateY(-2px);
  box-shadow: $shadow-lg;
}

.image-cover {
  min-height: 140px;
  border-top-right-radius: $card-border-radius;
  border-bottom-right-radius: $card-border-radius;
}
.carrito-card {
  border-radius: 20px 20px 0 0;
  max-height: 85vh;
  display: flex;
  flex-direction: column;
}

.carrito-header {
  background: $primary;
  color: white;
}

.carrito-body {
  overflow-y: auto;
}

.carrito-item {
  border-radius: 14px;
  background: white;
}

.carrito-img {
  width: 80px;
  min-width: 80px;
  border-radius: 12px;
}

.cantidad-control {
  display: flex;
  align-items: center;
  border-radius: 999px;
  background: #f3f3f3;
  padding: 2px 6px;
}

.carrito-footer {
  background: white;
  box-shadow: 0 -6px 16px rgba(0, 0, 0, 0.12);
}
</style>
