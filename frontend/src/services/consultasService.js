import { apiFetch } from "./authService";

const USE_MOCK = true; // Muda para false quando ligares aos endpoints reais do backend

let mockConsultas = [
  {
    id: 1,
    dataHora: "2026-12-12T10:30:00",
    medico: "Dr. João Mendes",
    especialidade: "Clínica Geral",
    estado: "AGENDADA",
  },
  {
    id: 2,
    dataHora: "2026-12-18T14:00:00",
    medico: "Dra. Sofia Costa",
    especialidade: "Cardiologia",
    estado: "AGENDADA",
  },
  {
    id: 3,
    dataHora: "2026-10-05T09:00:00",
    medico: "Dr. João Mendes",
    especialidade: "Clínica Geral",
    estado: "REALIZADA",
  },
];

const mockVagasPorMedico = {
  "Dr. João Mendes": ["2026-12-15T11:00:00", "2026-12-16T15:30:00", "2026-12-17T09:30:00"],
  "Dra. Sofia Costa": ["2026-12-19T10:00:00", "2026-12-21T16:00:00"],
};

export async function listarMinhasConsultas(token) {
  if (USE_MOCK) {
    await new Promise((r) => setTimeout(r, 300));
    return [...mockConsultas];
  }

  const res = await apiFetch("/api/consultas/minhas", token);
  if (!res.ok) {
    throw new Error("Não foi possível carregar as suas consultas.");
  }
  return res.json();
}

export async function listarHorariosLivres(token, medico) {
  if (USE_MOCK) {
    await new Promise((r) => setTimeout(r, 250));
    return mockVagasPorMedico[medico] || ["2026-12-20T10:00:00", "2026-12-22T14:30:00"];
  }

  const res = await apiFetch(`/api/vagas/livres?medico=${encodeURIComponent(medico)}`, token);
  if (!res.ok) {
    throw new Error("Não foi possível obter os horários livres.");
  }
  return res.json();
}

export async function cancelarConsulta(token, consultaId) {
  if (USE_MOCK) {
    await new Promise((r) => setTimeout(r, 300));
    mockConsultas = mockConsultas.map((c) =>
      c.id === consultaId ? { ...c, estado: "CANCELADA" } : c
    );
    return { ok: true };
  }

  const res = await apiFetch(`/api/consultas/${consultaId}/cancelar`, token, {
    method: "PATCH",
  });
  if (!res.ok) {
    throw new Error("Não foi possível cancelar a consulta.");
  }
  return res.json();
}

export async function remarcarConsulta(token, consultaId, novaDataHora) {
  if (USE_MOCK) {
    await new Promise((r) => setTimeout(r, 300));
    mockConsultas = mockConsultas.map((c) =>
      c.id === consultaId ? { ...c, dataHora: novaDataHora, estado: "AGENDADA" } : c
    );
    return { ok: true };
  }

  const res = await apiFetch(`/api/consultas/${consultaId}/remarcar`, token, {
    method: "PATCH",
    body: JSON.stringify({ novaDataHora }),
  });
  if (res.status === 409) {
    throw new Error("Esse horário já não está disponível. Escolha outro horário livre.");
  }
  if (!res.ok) {
    throw new Error("Não foi possível remarcar a consulta.");
  }
  return res.json();
}