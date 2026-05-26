<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue';
import {
  cambiarEstadoPedido,
  actualizarPedido,
  crearPedido,
  eliminarPedido,
  listarPedidos,
  obtenerHistorialPedido,
} from './api';
import type { Pedido, PedidoEstado, PedidoFormulario, PedidoHistorialItem } from './types';

const WS_URL = (import.meta.env.VITE_WS_URL ?? import.meta.env.VITE_API_URL ?? 'http://localhost:8081/api/pedidos')
  .replace(/\/api\/pedidos$/, '')
  .replace(/\/$/, '') + '/ws';

const pedidos = ref<Pedido[]>([]);
const cargando = ref(false);
const mensajeError = ref('');
const mensajeExito = ref('');
const ultimaActualizacion = ref('');

const modalFormularioAbierto = ref(false);
const modalEstadoAbierto = ref(false);
const modalHistorialAbierto = ref(false);
const modoEdicion = ref(false);
const pedidoActivo = ref<Pedido | null>(null);
const historialPedido = ref<PedidoHistorialItem[]>([]);
const estadosPermitidos = ref<PedidoEstado[]>([]);
const estadoSeleccionado = ref<PedidoEstado | ''>('');
const guardando = ref(false);
let realtimeSocket: WebSocket | null = null;

const formulario = ref<PedidoFormulario>({
  numeroPedido: '',
  cliente: '',
  descripcion: '',
});

const tituloFormulario = computed(() => (modoEdicion.value ? 'Editar pedido' : 'Nuevo pedido'));

const etiquetasEstado: Record<PedidoEstado, string> = {
  PENDIENTE: 'Pendiente',
  EN_ALMACEN: 'En almacén',
  EN_REPARTO: 'En reparto',
  ENTREGADO: 'Entregado',
};

const clasesEstado: Record<PedidoEstado, string> = {
  PENDIENTE: 'badge badge--pendiente',
  EN_ALMACEN: 'badge badge--almacen',
  EN_REPARTO: 'badge badge--reparto',
  ENTREGADO: 'badge badge--entregado',
};

const transicionesPermitidas: Record<PedidoEstado, PedidoEstado[]> = {
  PENDIENTE: ['EN_ALMACEN'],
  EN_ALMACEN: ['EN_REPARTO'],
  EN_REPARTO: ['ENTREGADO'],
  ENTREGADO: [],
};

const resumenPedidos = computed(() => ({
  total: pedidos.value.length,
  pendientes: pedidos.value.filter((pedido) => pedido.estado === 'PENDIENTE').length,
  enProceso: pedidos.value.filter((pedido) => pedido.estado === 'EN_ALMACEN' || pedido.estado === 'EN_REPARTO').length,
  entregados: pedidos.value.filter((pedido) => pedido.estado === 'ENTREGADO').length,
}));

const fechaUltimaActualizacion = computed(() => {
  if (!ultimaActualizacion.value) {
    return 'Sin sincronizar todavía';
  }

  return new Intl.DateTimeFormat('es-ES', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(ultimaActualizacion.value));
});

function limpiarMensajes() {
  mensajeError.value = '';
  mensajeExito.value = '';
}

async function cargarPedidos() {
  cargando.value = true;
  limpiarMensajes();
  try {
    pedidos.value = await listarPedidos();
    ultimaActualizacion.value = new Date().toISOString();
  } catch (error) {
    mensajeError.value = error instanceof Error ? error.message : 'No se pudieron cargar los pedidos.';
  } finally {
    cargando.value = false;
  }
}

function conectarActualizacionEnTiempoReal() {
  const socket = new WebSocket(WS_URL.replace(/^http/, 'ws'));

  socket.addEventListener('message', () => {
    void cargarPedidos();
  });

  socket.addEventListener('close', () => {
    if (realtimeSocket === socket) {
      realtimeSocket = null;
    }
  });

  realtimeSocket = socket;
}

function abrirNuevoPedido() {
  modoEdicion.value = false;
  pedidoActivo.value = null;
  formulario.value = { numeroPedido: '', cliente: '', descripcion: '' };
  modalFormularioAbierto.value = true;
  limpiarMensajes();
}

function abrirEdicion(pedido: Pedido) {
  modoEdicion.value = true;
  pedidoActivo.value = pedido;
  formulario.value = {
    numeroPedido: pedido.numeroPedido,
    cliente: pedido.cliente,
    descripcion: pedido.descripcion,
  };
  modalFormularioAbierto.value = true;
  limpiarMensajes();
}

function cerrarFormulario() {
  modalFormularioAbierto.value = false;
}

async function guardarPedido() {
  guardando.value = true;
  limpiarMensajes();
  try {
    if (modoEdicion.value && pedidoActivo.value) {
      await actualizarPedido(pedidoActivo.value.id, formulario.value);
      mensajeExito.value = 'Pedido actualizado correctamente.';
    } else {
      await crearPedido(formulario.value);
      mensajeExito.value = 'Pedido creado correctamente.';
    }

    modalFormularioAbierto.value = false;
    await cargarPedidos();
  } catch (error) {
    mensajeError.value = error instanceof Error ? error.message : 'No se pudo guardar el pedido.';
  } finally {
    guardando.value = false;
  }
}

async function borrarPedido(pedido: Pedido) {
  const confirmado = window.confirm(`¿Eliminar el pedido ${pedido.numeroPedido}?`);
  if (!confirmado) {
    return;
  }

  limpiarMensajes();
  try {
    await eliminarPedido(pedido.id);
    mensajeExito.value = 'Pedido eliminado correctamente.';
    await cargarPedidos();
  } catch (error) {
    mensajeError.value = error instanceof Error ? error.message : 'No se pudo eliminar el pedido.';
  }
}

function abrirCambioEstado(pedido: Pedido) {
  pedidoActivo.value = pedido;
  estadosPermitidos.value = transicionesPermitidas[pedido.estado];
  estadoSeleccionado.value = estadosPermitidos.value[0] ?? '';
  modalEstadoAbierto.value = true;
  limpiarMensajes();
}

function cerrarCambioEstado() {
  modalEstadoAbierto.value = false;
}

async function confirmarCambioEstado() {
  if (!pedidoActivo.value || !estadoSeleccionado.value) {
    return;
  }

  guardando.value = true;
  limpiarMensajes();
  try {
    await cambiarEstadoPedido(pedidoActivo.value.id, estadoSeleccionado.value);
    mensajeExito.value = 'Estado actualizado correctamente.';
    modalEstadoAbierto.value = false;
    await cargarPedidos();
  } catch (error) {
    mensajeError.value = error instanceof Error ? error.message : 'No se pudo cambiar el estado.';
  } finally {
    guardando.value = false;
  }
}

async function abrirHistorial(pedido: Pedido) {
  pedidoActivo.value = pedido;
  limpiarMensajes();
  modalHistorialAbierto.value = true;

  try {
    historialPedido.value = await obtenerHistorialPedido(pedido.id);
  } catch (error) {
    mensajeError.value = error instanceof Error ? error.message : 'No se pudo cargar el histórico.';
  }
}

function cerrarHistorial() {
  modalHistorialAbierto.value = false;
}

function formatearFecha(valor: string) {
  return new Intl.DateTimeFormat('es-ES', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(valor));
}

function etiquetaEstado(estado: PedidoEstado) {
  return etiquetasEstado[estado];
}

onMounted(() => {
  void cargarPedidos();
  conectarActualizacionEnTiempoReal();
});

onUnmounted(() => {
  realtimeSocket?.close();
});
</script>

<template>
  <div class="app-shell">
    <main class="app-layout">
      <section class="hero card">
        <div class="hero-copy">
          <p class="eyebrow">Gestión</p>
          <h1>Pedidos</h1>
          <p class="hero-text">CRUD, cambio de estado y visualización del historial.</p>
          <div class="hero-meta"></div>
        </div>

        <div class="hero-side">
          <div class="hero-stats">
            <article class="stat-card stat-card--accent">
              <span>Total</span>
              <strong>{{ resumenPedidos.total }}</strong>
            </article>
            <article class="stat-card">
              <span>Pendientes</span>
              <strong>{{ resumenPedidos.pendientes }}</strong>
            </article>
            <article class="stat-card">
              <span>En proceso</span>
              <strong>{{ resumenPedidos.enProceso }}</strong>
            </article>
            <article class="stat-card">
              <span>Entregados</span>
              <strong>{{ resumenPedidos.entregados }}</strong>
            </article>
          </div>

          <button class="primary-button primary-button--large" @click="abrirNuevoPedido">Crear pedido</button>
        </div>
      </section>

      <section class="alerts">
        <p v-if="mensajeError" class="alert alert--error">{{ mensajeError }}</p>
        <p v-if="mensajeExito" class="alert alert--success">{{ mensajeExito }}</p>
      </section>

      <section class="card table-card">
        <div class="table-header">
          <div>
            <p class="section-kicker">Listado principal</p>
            <h2>Pedidos</h2>
            <p>Vista operativa con edición, eliminación, cambio de estado e historial.</p>
          </div>
          <div class="table-actions">
            <span class="table-note">Última actualización: {{ fechaUltimaActualizacion }}</span>
            <button class="secondary-button" @click="cargarPedidos">Refrescar</button>
          </div>
        </div>

        <div v-if="cargando" class="state-box">Cargando pedidos...</div>
        <div v-else-if="!pedidos.length" class="state-box empty-state">
          <strong>No hay pedidos registrados.</strong>
          <span>Usa el botón “Crear pedido” para empezar con un nuevo registro.</span>
        </div>

        <div v-else class="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Número</th>
                <th>Cliente</th>
                <th>Descripción</th>
                <th>Fecha de creación</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="pedido in pedidos" :key="pedido.id">
                <td>{{ pedido.numeroPedido }}</td>
                <td>{{ pedido.cliente }}</td>
                <td class="description-cell">{{ pedido.descripcion }}</td>
                <td>{{ formatearFecha(pedido.fechaCreacion) }}</td>
                <td>
                  <span :class="clasesEstado[pedido.estado]">{{ etiquetaEstado(pedido.estado) }}</span>
                </td>
                <td>
                  <div class="actions">
                    <button class="text-button" @click="abrirEdicion(pedido)">Editar</button>
                    <button class="text-button" @click="borrarPedido(pedido)">Eliminar</button>
                    <button class="text-button" @click="abrirCambioEstado(pedido)">Cambiar estado</button>
                    <button class="text-button" @click="abrirHistorial(pedido)">Ver historial</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </main>

    <div v-if="modalFormularioAbierto" class="modal-overlay" @click.self="cerrarFormulario">
      <div class="modal card">
        <div class="modal-header">
          <div>
            <p class="section-kicker section-kicker--modal">Formulario</p>
            <h3>{{ tituloFormulario }}</h3>
          </div>
          <button class="icon-button" @click="cerrarFormulario">×</button>
        </div>

        <label>
          Número de pedido
          <input v-model="formulario.numeroPedido" type="text" placeholder="PED-001" />
        </label>

        <label>
          Cliente
          <input v-model="formulario.cliente" type="text" placeholder="Nombre del cliente" />
        </label>

        <label>
          Descripción
          <textarea v-model="formulario.descripcion" rows="4" placeholder="Detalle del pedido"></textarea>
        </label>

        <div class="modal-actions">
          <button class="secondary-button" @click="cerrarFormulario">Cancelar</button>
          <button class="primary-button" :disabled="guardando" @click="guardarPedido">
            {{ guardando ? 'Guardando...' : 'Guardar' }}
          </button>
        </div>
      </div>
    </div>

    <div v-if="modalEstadoAbierto" class="modal-overlay" @click.self="cerrarCambioEstado">
      <div class="modal card">
        <div class="modal-header">
          <div>
            <p class="section-kicker section-kicker--modal">Transición</p>
            <h3>Cambiar estado</h3>
          </div>
          <button class="icon-button" @click="cerrarCambioEstado">×</button>
        </div>

        <p v-if="pedidoActivo">
          Pedido <strong>{{ pedidoActivo.numeroPedido }}</strong> desde {{ etiquetaEstado(pedidoActivo.estado) }}
        </p>

        <label>
          Nuevo estado
          <select v-model="estadoSeleccionado">
            <option disabled value="">Selecciona un estado</option>
            <option v-for="estado in estadosPermitidos" :key="estado" :value="estado">
              {{ etiquetaEstado(estado) }}
            </option>
          </select>
        </label>

        <p v-if="!estadosPermitidos.length" class="state-box state-box--compact">
          No hay cambios de estado disponibles para este pedido.
        </p>

        <div class="modal-actions">
          <button class="secondary-button" @click="cerrarCambioEstado">Cancelar</button>
          <button class="primary-button" :disabled="!estadoSeleccionado || guardando" @click="confirmarCambioEstado">
            {{ guardando ? 'Actualizando...' : 'Confirmar' }}
          </button>
        </div>
      </div>
    </div>

    <div v-if="modalHistorialAbierto" class="modal-overlay" @click.self="cerrarHistorial">
      <div class="modal card modal--history">
        <div class="modal-header">
          <div>
            <p class="section-kicker section-kicker--modal">Trazabilidad</p>
            <h3>Historial de cambios</h3>
          </div>
          <button class="icon-button" @click="cerrarHistorial">×</button>
        </div>

        <p v-if="pedidoActivo">
          Pedido <strong>{{ pedidoActivo.numeroPedido }}</strong>
        </p>

        <div v-if="!historialPedido.length" class="state-box state-box--compact">
          No existen cambios de estado registrados.
        </div>

        <ul v-else class="history-list">
          <li v-for="item in historialPedido" :key="`${item.estado}-${item.fechaCambio}`">
            <span :class="clasesEstado[item.estado]">{{ etiquetaEstado(item.estado) }}</span>
            <span>{{ formatearFecha(item.fechaCambio) }}</span>
          </li>
        </ul>

        <div class="modal-actions">
          <button class="primary-button" @click="cerrarHistorial">Cerrar</button>
        </div>
      </div>
    </div>
  </div>
</template>
