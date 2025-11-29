import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { setAccessToken, removeAccessToken, setUserEmail, setRole } from "../utils/authStorage";

export default function OAuth2Callback() {
  const navigate = useNavigate();

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const tokenParam = params.get("token");
    const error = params.get("error");

    if (error) {
      navigate("/login?error=oauth", { replace: true });
      return;
    }

    if (!tokenParam) {
      navigate("/login?error=no_token", { replace: true });
      return;
    }

    let token;
    try {
      token = decodeURIComponent(tokenParam);
    } catch (e) {
      navigate("/login?error=invalid_token", { replace: true });
      return;
    }

    if (typeof token !== "string" || token.split(".").length !== 3) {
      navigate("/login?error=invalid_token", { replace: true });
      return;
    }

    setAccessToken(token);

    window.history.replaceState({}, document.title, window.location.pathname);

    fetch("http://localhost:8080/api/auth/userinfo", {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
        "Authorization": `Bearer ${token}`,
      },
      credentials: "include"
    })
      .then((r) => {
        if (!r.ok) {
          throw new Error("Failed to fetch profile");
        }
        return r.json();
      })
      .then((perfil) => {
        if (perfil.correo) setUserEmail(perfil.correo);
        if (perfil.rol) setRole(perfil.rol);

        window.dispatchEvent(new Event("storage"));

        navigate("/micuenta", { replace: true });
      })
      .catch(() => {
        removeAccessToken();
        navigate("/login?error=profile", { replace: true });
      });
  }, [navigate]);

  return <div>Autenticando...</div>;
}