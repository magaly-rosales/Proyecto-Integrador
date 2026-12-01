import { obtenerToken } from "./api";

const API_URL = import.meta.env.VITE_API_URL;

async function enviar(ruta, datos) {
  const token = obtenerToken();

  if (!token) {
    throw new Error("Debes iniciar sesión nuevamente.");
  }

  let respuesta;
  try {
    respuesta = await fetch(`${API_URL}${ruta}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify(datos),
    });
  } catch {
    throw new Error("No se pudo conectar con el servidor. Verifica que el backend esté encendido.");
  }

  const cuerpo = await respuesta.json().catch(() => ({}));

  if (!respuesta.ok) {
    if (respuesta.status === 401) {
      throw new Error(cuerpo.error || "Tu sesión ha vencido o no es válida. Vuelve a iniciar sesión.");
    }

    if (respuesta.status === 403) {
      throw new Error(cuerpo.error || "No tienes permiso para realizar esta operación.");
    }

    throw new Error(cuerpo.error || `Error del servidor (código ${respuesta.status}).`);
  }

  return cuerpo;
}

export const guardarDatos = (id, datos) => enviar(`/api/perfil/${id}/datos`, datos);
export const cambiarPassword = (id, datos) => enviar(`/api/perfil/${id}/password`, datos);
export const guardarFoto = (id, foto) => enviar(`/api/perfil/${id}/foto`, { foto });
