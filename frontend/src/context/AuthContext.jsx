import { createContext, useCallback, useContext, useEffect, useRef, useState } from "react";
import { loginRequest } from "../services/authService";

const AuthContext = createContext(null);

const TOKEN_KEY = "hospital_auth_token";
const USER_KEY = "hospital_auth_user";
const INACTIVITY_TIMEOUT_MS = 15 * 60 * 1000; // 15 minutos

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => sessionStorage.getItem(TOKEN_KEY) || "");
  const [utilizador, setUtilizador] = useState(() => {
    const saved = sessionStorage.getItem(USER_KEY);
    return saved ? JSON.parse(saved) : null;
  });
  const [sessaoExpirada, setSessaoExpirada] = useState(false);
  const [loading, setLoading] = useState(false);
  const [erroLogin, setErroLogin] = useState("");

  const timerRef = useRef(null);

  const limparSessao = useCallback((expirada = false) => {
    if (timerRef.current) {
      clearTimeout(timerRef.current);
      timerRef.current = null;
    }
    sessionStorage.removeItem(TOKEN_KEY);
    sessionStorage.removeItem(USER_KEY);
    setToken("");
    setUtilizador(null);
    setSessaoExpirada(expirada);
  }, []);

  const resetInactivityTimer = useCallback(() => {
    if (!token) return;

    if (timerRef.current) {
      clearTimeout(timerRef.current);
    }

    timerRef.current = setTimeout(() => {
      limparSessao(true);
    }, INACTIVITY_TIMEOUT_MS);
  }, [token, limparSessao]);

  useEffect(() => {
    if (!token) return;

    const events = ["mousemove", "mousedown", "keydown", "scroll", "touchstart"];
    const handleActivity = () => resetInactivityTimer();

    resetInactivityTimer();
    events.forEach((eventName) => window.addEventListener(eventName, handleActivity));

    return () => {
      if (timerRef.current) clearTimeout(timerRef.current);
      events.forEach((eventName) => window.removeEventListener(eventName, handleActivity));
    };
  }, [token, resetInactivityTimer]);

  async function login(email, password) {
    setLoading(true);
    setErroLogin("");
    setSessaoExpirada(false);

    try {
      const data = await loginRequest(email, password);
      const novoToken = data.token || "";
      const dadosUtilizador = data.utilizador || { email };

      sessionStorage.setItem(TOKEN_KEY, novoToken);
      sessionStorage.setItem(USER_KEY, JSON.stringify(dadosUtilizador));

      setToken(novoToken);
      setUtilizador(dadosUtilizador);
      return true;
    } catch (err) {
      setErroLogin(err.message || "Credenciais inválidas. Verifique os dados e tente novamente.");
      return false;
    } finally {
      setLoading(false);
    }
  }

  function logout() {
    limparSessao(false);
  }

  return (
    <AuthContext.Provider
      value={{
        token,
        utilizador,
        isAuthenticated: Boolean(token),
        sessaoExpirada,
        setSessaoExpirada,
        loading,
        erroLogin,
        login,
        logout,
        limparSessao,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error("useAuth deve ser usado dentro de AuthProvider");
  }
  return ctx;
}