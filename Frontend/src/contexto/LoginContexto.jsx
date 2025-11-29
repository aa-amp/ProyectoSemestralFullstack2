import { createContext, useContext } from "react";
import { SHA1 } from "../utils/sha1";
import { removeAccessToken, removeUserEmail, removeRole, setUserEmail, setRole, setAccessToken } from "../utils/authStorage";
import { validarCorreo } from "../utils/validaciones";

const LoginContexto = createContext();

export function useLogin() {
  return useContext(LoginContexto);
}

export function LoginProvider({ children }) {
  function validarLogin(correo, clave) {
    const errores = [];
    if (!validarCorreo(correo)) errores.push("Correo inválido. Debe terminar en @duocuc.cl, @profesor.duoc.cl o @gmail.com.");
    if (clave.trim().length < 6) errores.push("Clave debe tener al menos 6 caracteres.");
    return errores;
  }

  function procesarLogin(correo, clave) {
    const errores = validarLogin(correo, clave);
    if (errores.length > 0) return { errores };
    const claveHasheada = SHA1(clave);
    return { claveHasheada };
  }

  function guardarSesion({ accessToken, usuarioEmail, role }) {
    if (accessToken) setAccessToken(accessToken);
    if (usuarioEmail) setUserEmail(usuarioEmail);
    if (role) setRole(role);
  }

  function logout() {
    try { removeAccessToken(); } catch (_) {}
    try { removeUserEmail(); } catch (_) {}
    try { removeRole(); } catch (_) {}
  }

  return (
    <LoginContexto.Provider value={{ procesarLogin, guardarSesion, logout }}>
      {children}
    </LoginContexto.Provider>
  );
}