<template>
  <q-layout view="lHh Lpr lFf" class="layout-root">
    <q-header elevated class="app-header">
      <q-toolbar class="q-px-md">
        <q-btn
          flat
          dense
          round
          icon="menu"
          class="q-mr-sm text-secondary"
          @click="drawer = !drawer"
        />

        <q-avatar size="42px" class="app-avatar">
          <img src="../assets/logo.jpg" />
        </q-avatar>

        <q-toolbar-title class="q-ml-sm">
          <div class="text-weight-bold text-subtitle1 text-secondary">
            {{ tituloPagina }}
          </div>

          <div class="text-caption header-subtitle">
            {{ subtitulo }}
          </div>
        </q-toolbar-title>

        <q-space />

        <template v-if="!usuario">
          <q-btn
            flat
            round
            icon="restaurant_menu"
            class="text-secondary"
            @click="irA('/')"
          />
          <q-btn
            flat
            round
            icon="receipt_long"
            class="text-secondary"
            @click="irA('/status')"
          >
            <q-badge v-if="pedidoActivo" color="negative" floating rounded />
          </q-btn>
        </template>
      </q-toolbar>
    </q-header>

    <q-drawer v-model="drawer" show-if-above bordered class="app-drawer">
      <div class="drawer-header">
        <q-avatar size="76px" class="drawer-avatar q-mb-sm">
          <img src="../assets/logo.jpg" />
        </q-avatar>

        <div class="text-subtitle1 text-weight-bold">
          {{ usuario ? usuario.nombreUsuario : "Bienvenido" }}
        </div>

        <div class="text-caption text-secondary">
          {{ usuario ? usuario.rol?.nombre : "Pedido en restaurante" }}
        </div>
      </div>

      <q-separator />

      <q-scroll-area class="drawer-scroll">
        <q-list padding>
          <template v-if="usuario && rutasRol.length">
            <div class="drawer-section">Administración</div>

            <q-item
              v-for="r in rutasRol"
              :key="r"
              clickable
              v-ripple
              :active="route.path === r"
              active-class="item-activo"
              @click="irA(r)"
            >
              <q-item-section avatar>
                <q-icon :name="iconos[r]" />
              </q-item-section>
              <q-item-section>
                {{ titulos[r] }}
              </q-item-section>
            </q-item>
          </template>

          <template v-if="!usuario">
            <div class="drawer-section">Tu pedido</div>

            <q-item
              clickable
              v-ripple
              :active="route.path === '/'"
              active-class="item-activo"
              @click="irA('/')"
            >
              <q-item-section avatar>
                <q-icon name="restaurant_menu" />
              </q-item-section>
              <q-item-section>Menú</q-item-section>
            </q-item>

            <q-item
              clickable
              v-ripple
              :active="route.path === '/status'"
              active-class="item-activo"
              @click="irA('/status')"
            >
              <q-item-section avatar>
                <q-icon name="receipt_long" />
              </q-item-section>
              <q-item-section>
                Mi pedido
                <div class="text-caption text-secondary">
                  Estado y seguimiento
                </div>
              </q-item-section>
            </q-item>

            <q-separator spaced />

            <div class="drawer-context q-pa-md">
              <div class="text-subtitle2 text-weight-bold q-mb-sm">
                Pedido en local
              </div>

              <div class="row items-center q-mb-xs">
                <q-icon name="check_circle" size="18px" color="positive" />
                <span class="text-caption q-ml-sm">Preparado al momento</span>
              </div>

              <div class="row items-center q-mb-xs">
                <q-icon name="schedule" size="18px" />
                <span class="text-caption q-ml-sm">
                  Tiempo estimado 15–25 min
                </span>
              </div>

              <div class="row items-center">
                <q-icon name="payments" size="18px" />
                <span class="text-caption q-ml-sm">Pago 100% en línea</span>
              </div>
            </div>

            <div class="drawer-brand q-pa-md text-center">
              <div class="text-caption text-secondary">
                ☕ Cafetería Un Sueño
              </div>
            </div>
          </template>

          <template v-if="usuario">
            <q-separator spaced />
            <q-item clickable v-ripple @click="cerrarSesion">
              <q-item-section avatar>
                <q-icon name="logout" color="negative" />
              </q-item-section>
              <q-item-section class="text-negative">
                Cerrar sesión
              </q-item-section>
            </q-item>
          </template>
        </q-list>
      </q-scroll-area>
    </q-drawer>

    <q-page-container>
      <router-view />
    </q-page-container>

    <q-footer class="app-footer">
      <div class="q-pa-sm text-caption text-center">
        © {{ new Date().getFullYear() }} Cafetería Un Sueño ☕
      </div>
    </q-footer>
  </q-layout>
</template>

<script setup>
import { ref, computed } from "vue";
import { useRouter, useRoute } from "vue-router";

const drawer = ref(false);
const router = useRouter();
const route = useRoute();

const usuario = JSON.parse(localStorage.getItem("usuario"));
const rutasRol = usuario?.rol?.permisos?.map((p) => p.ruta) || [];

const pedidoActivo = computed(() => {
  return !!localStorage.getItem("pedidoActivo");
});

const titulos = {
  "/dashboard": "Dashboard",
  "/registro": "Registrar Productos",
  "/pedidos": "Tablero de Pedidos",
  "/inventario": "Inventario",
  "/pagos": "Pagos",
  "/status": "Mi Pedido",
  "/rol": "Crear Roles",
  "/scan": "Escanear QR",
  "/categorias": "Administrador de Categorías",
  "/productos": "Administrador de Productos",
  "/registrousuario": "Registrar Usuarios",
  "/": "Menú",
  "/caja": "Caja",
};

const iconos = {
  "/dashboard": "dashboard",
  "/registro": "folder",
  "/pedidos": "shopping_cart",
  "/inventario": "inventory",
  "/pagos": "credit_card",
  "/status": "receipt_long",
  "/rol": "verified_user",
  "/scan": "qr_code_scanner",
  "/categorias": "category",
  "/productos": "inventory_2",
  "/registrousuario": "person",
  "/": "restaurant_menu",
  "/caja": "payments",
};

const tituloPagina = computed(() => titulos[route.path] || "Marisquería");

const subtitulo = computed(() => {
  if (!usuario && route.path === "/") return "Explora nuestros platillos";
  if (!usuario && route.path === "/status")
    return "Sigue tu pedido en tiempo real";
  return "";
});

const irA = (ruta) => {
  drawer.value = false;
  router.push(ruta);
};

const cerrarSesion = () => {
  localStorage.removeItem("usuario");
  router.push("/login");
};
</script>

<style scoped lang="scss">
.layout-root {
  background: $grey-1;
  color: $text-color;
  font-family: $typography-font-family;
}

/* HEADER */

.app-header {
  background: $grey-1;
  border-bottom: 1px solid $grey-3;
}

.app-avatar {
  box-shadow: $shadow-sm;
}

.header-subtitle {
  color: $text-color-secondary;
}

/* DRAWER */

.app-drawer {
  background: $grey-1;
  border-right: 1px solid $grey-3;
  z-index: 500 !important;
}

.drawer-header {
  padding: 24px;
  text-align: center;
  background: rgba($primary, 0.12);
}

.drawer-avatar {
  box-shadow: $shadow-md;
}

.drawer-scroll {
  height: calc(100% - 220px);
}

.drawer-section {
  font-size: 0.75rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  margin: 24px 16px 8px;
  color: $text-color-secondary;
}

/* ITEMS */

.q-item {
  border-radius: 14px;
  margin: 4px 8px;
  color: $text-color-secondary;
  transition: background 0.2s ease, color 0.2s ease, transform 0.2s ease;
}

.q-item:hover {
  background: $grey-2;
  color: $dark;
  transform: translateX(4px);
}

.item-activo {
  background: rgba($primary, 0.18) !important;
  color: $secondary !important;
  font-weight: 600;

  .q-icon {
    color: $secondary;
  }
}

/* CONTEXT */

.drawer-context {
  background: rgba($primary, 0.12);
  border-radius: 16px;
}

.drawer-brand {
  opacity: 0.75;
}

/* FOOTER */

.app-footer {
  background: $grey-1;
  border-top: 1px solid $grey-3;
  color: $text-color-secondary;
}
</style>
