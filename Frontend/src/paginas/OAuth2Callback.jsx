import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { setAccessToken, removeAccessToken } from "../utils/authStorage";

export default function OAuth2Callback() {
  const navigate = useNavigate();

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const token = params.get("token");
    const error = params.get("error");

    if (error) {
      navigate("/login?error=oauth", { replace: true });
      return;
    }

    if (!token) {
      navigate("/login?error=no_token", { replace: true });
      return;
    }

    if (token.split(".").length !== 3) {
      navigate("/login?error=invalid_token", { replace: true });
      return;
    }

    setAccessToken(token);

    window.history.replaceState({}, document.title, window.location.pathname);

    fetch("http://localhost:8080/auth/userinfo", {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
        "Authorization": `Bearer ${token}`,
      },
      credentials: "include" 
    })
      .then((r) => {
        if (!r.ok) {
          console.error("Userinfo response status:", r.status, r.statusText);
          throw new Error("Failed to fetch profile");
        }
        return r.json();
      })
      .then((profile) => {
        navigate("/micuenta", { replace: true });
      })
      .catch((err) => {
        console.error("Error fetching profile:", err);
        removeAccessToken();
        navigate("/login?error=profile", { replace: true });
      });
  }, [navigate]);

  return <div>Autenticando...</div>;
}