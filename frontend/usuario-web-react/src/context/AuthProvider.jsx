import { useState, useEffect, useCallback } from "react";
import { AuthContext } from "./AuthContext";
import { iniciarSesion, registrarUsuario } from "../services/auth";

const CLAVE = "senasapp_usuario";

function obtenerVencimiento(token) {
  try {
    const payload = token.split(".")[1];
    const base64 = payload.replace(/-/g, "+").replace(/_/g, "/");
    const datos = JSON.parse(atob(base64));
    const vencimiento = datos.exp * 1000;

    return Number.isFinite(vencimiento) ? vencimiento : 0;
  } catch {
    return 0;
  }
}

// Lee el usuario guardado: primero "recordado" (localStorage), luego el de esta pestaña (sessionStorage)
function leerGuardado() {
  try {
    const datos = JSON.parse(
      localStorage.getItem(CLAVE) ?? sessionStorage.getItem(CLAVE)
    );

    if (
      !datos?.tokenUsuario ||
      obtenerVencimiento(datos.tokenUsuario) <= Date.now()
    ) {
      return null;
    }

    return datos;
  } catch {
    return null;
  }
}

export default function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(leerGuardado);

  // recordar = true  -> la sesión sigue al cerrar el navegador (localStorage)
  // recordar = false -> la sesión dura solo mientras la pestaña esté abierta (sessionStorage)
  // sin indicar     -> se mantiene donde ya estaba (así Perfil puede actualizar sin cambiarlo)
  const guardar = (datos, recordar) => {
    setUsuario(datos);
    try {
      const persistente = recordar ?? sessionStorage.getItem(CLAVE) === null;
      const destino = persistente ? localStorage : sessionStorage;
      const otro = persistente ? sessionStorage : localStorage;
      destino.setItem(CLAVE, JSON.stringify(datos));
      otro.removeItem(CLAVE);
    } catch {
      /* si no se puede guardar, la sesión dura hasta recargar la página */
    }
  };

  // Devuelve los datos del usuario. Si es administrador NO se guarda la sesión aquí:
  // el admin entra por su propio panel (Django).
  const login = async (email, password, recordar = true) => {
    const datos = await iniciarSesion({ email, password });

    if (!datos.tokenAdmin) {
      if (
        !datos.tokenUsuario ||
        obtenerVencimiento(datos.tokenUsuario) <= Date.now()
      ) {
        throw new Error("No se recibió un token de autenticación válido.");
      }

      guardar(datos, recordar);
    }

    return datos;
  };

  // Al registrarse, entra directo a la app y la sesión se recuerda
  const registro = async (nombre, email, password) => {
    await registrarUsuario({ nombre, email, password });
    await login(email, password, true);
  };

  const logout = useCallback(() => {
    setUsuario(null);
    try {
      localStorage.removeItem(CLAVE);
      sessionStorage.removeItem(CLAVE);
    } catch {
      /* nada que borrar */
    }
  }, []);

  const token = usuario?.tokenUsuario;

  useEffect(() => {
    if (!token) return;

    const vencimiento = obtenerVencimiento(token);

    const verificar = () => {
      if (vencimiento <= Date.now()) {
        logout();
      }
    };

    const temporizador = setTimeout(
      verificar,
      Math.max(0, vencimiento - Date.now())
    );

    window.addEventListener("focus", verificar);
    document.addEventListener("visibilitychange", verificar);

    return () => {
      clearTimeout(temporizador);
      window.removeEventListener("focus", verificar);
      document.removeEventListener("visibilitychange", verificar);
    };
  }, [token, logout]);

  const actualizar = (datos) => {
    if (!usuario) return;

    guardar({
      ...usuario,
      ...datos,
      tokenUsuario: usuario.tokenUsuario,
    });
  };

  return (
    <AuthContext.Provider value={{ usuario, login, registro, logout, actualizar }}>
      {children}
    </AuthContext.Provider>
  );
}
