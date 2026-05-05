<template>
  <q-page class="bg-grey-1 menu-page">
    <div class="hero-section relative-position">
      <div
        class="absolute-full hero-overlay"
        :style="{ backgroundImage: `url(${heroImage})` }"
      />
      <div class="absolute-full hero-gradient" />

      <div
        class="hero-content q-px-md q-pb-lg full-height column justify-end text-white relative-position z-top"
      >
        <div class="row items-end justify-between q-col-gutter-md">
          <div class="col-12 col-md-8">
            <div
              class="text-subtitle1 text-weight-medium q-mb-none text-accent"
            >
              Bienvenido a
            </div>
            <h1 class="text-h3 text-weight-bold q-my-none hero-title">
              Un Sueño
            </h1>
            <div class="text-h6 text-weight-light opacity-80 q-mb-md">
              Cafetería & Restaurante
            </div>

            <div class="row items-center q-gutter-x-lg text-body2 hero-info">
              <div class="row items-center">
                <q-icon
                  name="place"
                  color="accent"
                  size="18px"
                  class="q-mr-xs"
                />
                <span>Plaza Las Flores</span>
              </div>
              <div class="row items-center">
                <q-icon
                  name="phone"
                  color="accent"
                  size="18px"
                  class="q-mr-xs"
                />
                <span>963 123 4567</span>
              </div>
            </div>
          </div>

          <div class="col-12 col-md-4 text-right self-center">
            <div
              class="status-pill inline-row items-center"
              :class="estaAbierto ? 'open' : 'closed'"
            >
              <div class="status-indicator"></div>
              <span class="text-weight-bold letter-spacing-1">{{
                estaAbierto ? "ABIERTO AHORA" : "CERRADO"
              }}</span>
            </div>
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

    <!-- SPINNER LOADING -->
    <div
      v-if="loading"
      class="q-pa-xl row flex-center text-center"
      style="min-height: 60vh"
    >
      <div class="column items-center q-gutter-md">
        <q-spinner color="primary" size="80px" />
        <div class="text-h6 text-primary text-weight-bold">
          Cargando menú...
        </div>
        <div class="text-body2 text-grey-7">
          Estamos preparando los mejores platillos para ti
        </div>
      </div>
    </div>

    <!-- CONTENIDO -->
    <div v-show="!loading" class="q-pa-md q-pb-xl container-width">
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

    <!-- DRAWER CARRITO -->
    <q-dialog
      v-model="dialogVisible"
      position="right"
      maximized
      transition-show="slide-left"
      transition-hide="slide-right"
    >
      <q-card class="carrito-drawer column bg-grey-1">
        <!-- HEADER -->
        <q-card-section
          class="row items-center justify-between q-py-md q-px-lg bg-white shadow-1 z-top"
        >
          <div class="column">
            <div class="text-h6 text-weight-bold text-dark">Tu Pedido</div>
            <div class="text-caption text-grey-7">
              {{ totalItems }} artículo{{ totalItems !== 1 ? "s" : "" }}
            </div>
          </div>
          <q-btn flat round icon="close" v-close-popup color="grey-8" />
        </q-card-section>

        <!-- BODY -->
        <q-card-section class="col scroll q-pa-md">
          <div
            v-if="!carrito.length"
            class="column items-center justify-center full-height text-grey-6 q-py-xl"
          >
            <q-icon name="shopping_cart" size="64px" color="grey-4" />
            <div class="text-h6 q-mt-md text-grey-5">Tu carrito está vacío</div>
            <div class="text-body2 q-mt-sm">
              ¡Agrega algunos platillos deliciosos!
            </div>
            <q-btn
              flat
              color="primary"
              label="Ver menú"
              class="q-mt-lg"
              v-close-popup
            />
          </div>

          <div v-else class="column q-gutter-y-md">
            <div
              v-for="(item, i) in carrito"
              :key="i"
              class="cart-item-card row no-wrap bg-white shadow-sm"
            >
              <q-img
                :src="item.img || 'https://via.placeholder.com/100'"
                class="cart-item-img"
              />

              <div class="col q-pa-sm column justify-between">
                <div class="row justify-between items-start">
                  <div class="text-subtitle2 text-weight-bold ellipsis-2-lines">
                    {{ item.nombreProducto }}
                  </div>
                  <q-btn
                    flat
                    round
                    dense
                    icon="close"
                    size="xs"
                    color="grey-5"
                    @click="eliminarDelCarrito(i)"
                  />
                </div>

                <div class="row items-center justify-between q-mt-sm">
                  <div class="text-primary text-weight-bold">
                    ${{ (item.precioVenta * item.cantidad).toFixed(2) }}
                  </div>

                  <div class="qty-control row items-center">
                    <q-btn
                      dense
                      flat
                      round
                      icon="remove"
                      size="sm"
                      color="grey-7"
                      @click="reducirCantidad(i)"
                    />
                    <span class="q-mx-sm text-weight-bold text-caption">{{
                      item.cantidad
                    }}</span>
                    <q-btn
                      dense
                      flat
                      round
                      icon="add"
                      size="sm"
                      color="primary"
                      @click="incrementarCantidad(i)"
                    />
                  </div>
                </div>
              </div>
            </div>
          </div>
        </q-card-section>

        <!-- FOOTER -->
        <q-separator />

        <q-card-section class="bg-white q-pa-lg z-top shadow-up-2">
          <div class="row items-center justify-between q-mb-md">
            <div class="text-subtitle1 text-grey-8">Total</div>
            <div class="text-h5 text-weight-bold text-primary">
              ${{ totalCarrito.toFixed(2) }}
            </div>
          </div>

          <q-btn
            color="primary"
            class="full-width q-py-md text-weight-bold shadow-2 custom-btn"
            label="Confirmar Pedido"
            :disable="!carrito.length"
            :loading="loadingConfirmar"
            rounded
            unelevated
            @click="confirmarPedido"
          >
            <template v-slot:loading>
              <q-spinner-dots class="on-left" />
              Procesando...
            </template>
          </q-btn>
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

const HORA_APERTURA = 0;
const HORA_CIERRE = 24;

const ahora = ref(new Date());
let timer;

const menu = ref([]);
const loading = ref(true);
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
  loading.value = true;
  try {
    const res = await api.get("/productos");
    menu.value = res.data;
    await nextTick();
    initObserver();
  } catch (error) {
    $q.notify({
      type: "negative",
      message: "Error al cargar el menú",
    });
  } finally {
    loading.value = false;
  }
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
.hero-content {
  position: relative;
  z-index: 101;
}

.hero-section {
  position: relative;
  z-index: 100;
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

/* ============================= */
/* HERO REFINEMENTS */
/* ============================= */

.hero-gradient {
  background: linear-gradient(
    to bottom,
    rgba(0, 0, 0, 0.2) 0%,
    rgba(0, 0, 0, 0.6) 100%
  );
}

.hero-title {
  text-shadow: 0 4px 12px rgba(0, 0, 0, 0.4);
  font-family: "Playfair Display", serif; /* Optional: if available, otherwise inherit */
  letter-spacing: -0.5px;
}

.status-pill {
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(8px);
  padding: 8px 16px;
  border-radius: 99px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  display: inline-flex;
}

.status-pill.open {
  background: rgba($positive, 0.9);
  border-color: transparent;
  box-shadow: 0 4px 12px rgba($positive, 0.4);
}

.status-pill.closed {
  background: rgba($dark, 0.8);
  border-color: rgba(255, 255, 255, 0.2);
}

.status-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: white;
  margin-right: 8px;
  animation: pulse 2s infinite;
}

.status-pill.closed .status-indicator {
  background: $grey-5;
  animation: none;
}

@keyframes pulse {
  0% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.6;
    transform: scale(0.9);
  }
  100% {
    opacity: 1;
    transform: scale(1);
  }
}

/* ============================= */
/* CART DRAWER */
/* ============================= */

.carrito-drawer {
  width: 100%;
  max-width: 400px;
  height: 100%;
}

@media (max-width: 600px) {
  .carrito-drawer {
    max-width: 100vw;
  }
}

.cart-item-card {
  border-radius: 16px;
  overflow: hidden;
  transition: transform 0.2s ease;
  border: 1px solid transparent;
}

.cart-item-card:hover {
  border-color: rgba($primary, 0.3);
}

.cart-item-img {
  width: 90px;
  height: 90px;
  object-fit: cover;
}

.qty-control {
  background: $grey-2;
  border-radius: 8px;
  padding: 2px;
}

.custom-btn {
  font-size: 1.1rem;
  letter-spacing: 0.5px;
}
</style>
