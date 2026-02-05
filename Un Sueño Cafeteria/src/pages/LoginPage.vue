<template>
  <q-page class="login-page row items-stretch">
    <!-- LEFT PANEL: Brand Visual -->
    <div
      class="col-12 col-md-6 bg-primary flex flex-center relative-position overflow-hidden"
    >
      <div class="absolute-full pattern-overlay"></div>
      <div class="z-top text-center q-pa-xl text-white">
        <q-avatar size="120px" class="q-mb-md shadow-lg bg-white">
          <img src="../assets/logo.jpg" class="padding-small" />
        </q-avatar>
        <div class="text-h3 text-weight-bold q-mb-xs">Un Sueño</div>
        <div class="text-h6 text-weight-regular opacity-80">
          Cafetería & Restaurante
        </div>
      </div>
    </div>

    <!-- RIGHT PANEL: Login Form -->
    <div
      class="col-12 col-md-6 bg-white column justify-center items-center q-pa-xl"
    >
      <div class="full-width" style="max-width: 400px">
        <div class="q-mb-xl">
          <h1 class="text-h4 text-weight-bold q-mb-sm text-dark">Bienvenido</h1>
          <p class="text-grey-7">
            Ingresa tus credenciales para acceder al sistema.
          </p>
        </div>

        <q-form @submit.prevent="login" class="q-gutter-y-md">
          <q-input
            v-model="credenciales.nombreUsuario"
            outlined
            label="Usuario"
            class="premium-input"
            bg-color="grey-1"
            :disable="loading"
          >
            <template v-slot:prepend>
              <q-icon name="person" class="text-grey-5" />
            </template>
          </q-input>

          <q-input
            v-model="credenciales.password"
            outlined
            type="password"
            label="Contraseña"
            class="premium-input"
            bg-color="grey-1"
            :disable="loading"
          >
            <template v-slot:prepend>
              <q-icon name="lock" class="text-grey-5" />
            </template>
          </q-input>

          <div class="row items-center justify-between q-mt-md">
            <!-- Placeholder for "Forgot password" or similar if needed -->
            <q-space />
          </div>

          <q-btn
            type="submit"
            label="Iniciar Sesión"
            color="primary"
            class="full-width q-py-md text-weight-bold shadow-lg"
            unelevated
            rounded
            :loading="loading"
          />
        </q-form>

        <div class="text-center q-mt-xl text-caption text-grey-5">
          © {{ new Date().getFullYear() }} Un Sueño v2.0
        </div>
      </div>
    </div>
  </q-page>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { Notify } from "quasar";
import { api } from "boot/axios";

const router = useRouter();
const loading = ref(false);

const credenciales = ref({
  nombreUsuario: "",
  password: "",
  // Default values for quick testing if needed, or keep empty
});

const login = async () => {
  if (!credenciales.value.nombreUsuario || !credenciales.value.password) {
    Notify.create({
      type: "warning",
      message: "Por favor ingresa usuario y contraseña",
      position: "top",
    });
    return;
  }

  loading.value = true;

  try {
    const { data } = await api.post("/auth/login", credenciales.value);

    localStorage.setItem("usuario", JSON.stringify(data));

    Notify.create({
      type: "positive",
      message: `¡Hola de nuevo, ${data.nombreUsuario}!`,
      position: "top",
    });

    const rutas = data?.rol?.permisos?.map((p) => p.ruta) || [];
    router.push(rutas.length ? rutas[0] : "/");
  } catch {
    Notify.create({
      type: "negative",
      message: "Credenciales incorrectas",
      position: "top",
    });
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped lang="scss">
.login-page {
  min-height: 100vh;
}

.pattern-overlay {
  background-image: radial-gradient(
    circle farthest-corner at 10% 20%,
    rgba(255, 255, 255, 0.1) 0%,
    rgba(255, 255, 255, 0.05) 90%
  );
  background-size: 20px 20px;
}

.padding-small {
  padding: 6px;
}

.opacity-80 {
  opacity: 0.85;
}

// Custom input styling to override Quasar defaults slightly for a cleaner look
:deep(.premium-input .q-field__control) {
  border-radius: 12px;
}
</style>
