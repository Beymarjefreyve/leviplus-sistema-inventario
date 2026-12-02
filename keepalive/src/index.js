// Mantiene despierto el backend de Render consultando su estado cada 10 minutos
// durante el horario de atención (ver "crons" en wrangler.jsonc).
// Usa el endpoint de liveness: no toca la base de datos, así que no despierta Neon.

const URL_BACKEND = "https://leviplus-sistema-inventario.onrender.com/actuator/health/liveness";

export default {
  async scheduled(_evento, _env, ctx) {
    ctx.waitUntil(consultar());
  },
};

async function consultar() {
  try {
    // Si el servicio estaba dormido, el primer intento puede tardar; se le da hasta 90 s.
    const respuesta = await fetch(URL_BACKEND, { signal: AbortSignal.timeout(90_000) });
    console.log(`keepalive: ${respuesta.status}`);
  } catch (error) {
    console.log(`keepalive: error ${error}`);
  }
}
