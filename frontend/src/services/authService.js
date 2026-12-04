const API_BASE_URL = import.meta.env.VITE_API_URL || "http://localhost:8080";
const USE_MOCK = true; // Muda para false quando o endpoint real do backend estiver pronto

export async function loginRequest(email, password) {
  if (USE_MOCK) {
    await new Promise((resolve) => setTimeout(resolve, 400));

    // Credenciais de teste locais: paciente@hospital.pt / 123456
    if (email.trim().toLowerCase() === "paciente@hospital.pt" && password === "123456") {
      return {
        token: "mock-token-paciente-123456",
        utilizador: {
          nome: "Ana Silva",
          email: "paciente@hospital.pt",
          perfil: "PACIENTE",
        },
      };
    }

    throw new Error("Credenciais inválidas. Verifique os dados e tente novamente.");
  }

  const response = await fetch(`${API_BASE_URL}/api/auth/login`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ email, password }),
  });

  if (!response.ok) {
    throw new Error("Credenciais inválidas. Verifique os dados e tente novamente.");
  }

  return response.json();
}

export async function apiFetch(endpoint, token, options = {}) {
  const headers = {
    "Content-Type": "application/json",
    ...(options.headers || {}),
  };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers,
  });

  if (response.status === 401) {
    const expiredError = new Error("Sessão expirada.");
    expiredError.code = "SESSION_EXPIRED";
    throw expiredError;
  }

  return response;
}
