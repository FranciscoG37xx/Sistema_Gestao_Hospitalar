import { AuthProvider, useAuth } from "./context/AuthContext";
import LoginPage from "./pages/LoginPage";
import MinhasConsultasPage from "./pages/MinhasConsultasPage";

function PortalContent() {
  const { isAuthenticated, utilizador, logout } = useAuth();

  if (!isAuthenticated) {
    return <LoginPage />;
  }

  return (
    <div style={{ maxWidth: "860px", margin: "2rem auto", padding: "1rem" }}>
      <header
        style={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          gap: "1rem",
          flexWrap: "wrap",
        }}
      >
        <div>
          <h2>Portal do Paciente</h2>
          <p>
            Sessão iniciada como: <strong>{utilizador?.nome || utilizador?.email}</strong>
          </p>
        </div>
        <button type="button" onClick={logout}>
          Terminar sessão
        </button>
      </header>

      <hr style={{ margin: "1rem 0" }} />
      <MinhasConsultasPage />
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <PortalContent />
    </AuthProvider>
  );
}