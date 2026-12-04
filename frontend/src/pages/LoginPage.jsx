import { useState } from "react";
import { useAuth } from "../context/AuthContext";

export default function LoginPage() {
  const { login, loading, erroLogin, sessaoExpirada, setSessaoExpirada } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [erroLocal, setErroLocal] = useState("");

  async function handleSubmit(e) {
    e.preventDefault();
    setErroLocal("");

    if (!email.trim() || !password.trim()) {
      setErroLocal("Preencha o email e a palavra-passe.");
      return;
    }

    await login(email, password);
  }

  return (
    <main style={{ maxWidth: "400px", margin: "4rem auto", padding: "1.5rem" }}>
      <h1>Portal do Paciente — Login</h1>

      {sessaoExpirada && (
        <div
          role="alert"
          style={{
            padding: "0.75rem",
            marginBottom: "1rem",
            border: "1px solid #d97706",
            backgroundColor: "#fffbeb",
          }}
        >
          A sua sessão expirou por inatividade ou tempo limite. Inicie sessão novamente.
          <button
            type="button"
            onClick={() => setSessaoExpirada(false)}
            style={{ marginLeft: "0.5rem" }}
          >
            Fechar
          </button>
        </div>
      )}

      <form onSubmit={handleSubmit}>
        <div style={{ marginBottom: "1rem" }}>
          <label htmlFor="email" style={{ display: "block", marginBottom: "0.25rem" }}>
            Email
          </label>
          <input
            id="email"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="ex.: paciente@hospital.pt"
            disabled={loading}
            style={{ width: "100%", padding: "0.5rem" }}
          />
        </div>

        <div style={{ marginBottom: "1rem" }}>
          <label htmlFor="password" style={{ display: "block", marginBottom: "0.25rem" }}>
            Palavra-passe
          </label>
          <input
            id="password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="••••••••"
            disabled={loading}
            style={{ width: "100%", padding: "0.5rem" }}
          />
        </div>

        {(erroLocal || erroLogin) && (
          <p role="alert" style={{ color: "#b91c1c", marginBottom: "1rem" }}>
            {erroLocal || erroLogin}
          </p>
        )}

        <button type="submit" disabled={loading} style={{ padding: "0.6rem 1.2rem" }}>
          {loading ? "A entrar..." : "Entrar"}
        </button>
      </form>
    </main>
  );
}