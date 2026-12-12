const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
export const USE_MOCK = true; // Muda para false quando o backend Spring Boot estiver ligado

// --- DTOs / Normalizadores ---

export function toConsultaDTO(raw) {
  const data = raw.data || '2026-12-20';
  const partes = formatarDataCurta(data);
  return {
    id: raw.id,
    diaSemana: raw.diaSemana || partes.diaSemana,
    diaMes: raw.diaMes || partes.diaMes,
    hora: raw.hora || '09:00',
    duracao: raw.duracao || '30 min',
    especialidade: raw.especialidade || raw.especialidadeNome || 'Consulta Geral',
    medico: raw.medico || raw.medicoNome || 'Médico a atribuir',
    medicoId: raw.medicoId ?? null,
    local: raw.local || 'Edifício A · Piso 1',
    data,
    estado: raw.estado || 'Agendada',
    origem: raw.origem || '',
    proxima:
      raw.proxima !== undefined
        ? Boolean(raw.proxima)
        : raw.estado !== 'Concluída' && raw.estado !== 'Cancelada',
  };
}

export function toMarcarConsultaRequestDTO({ especialidadeId, medicoId, data, hora, motivo }) {
  return {
    especialidadeId: Number(especialidadeId),
    medicoId: Number(medicoId),
    data,
    hora,
    motivo: motivo?.trim() || '',
  };
}

export function toRemarcarConsultaRequestDTO({ data, hora }) {
  return { data, hora };
}

function formatarDataCurta(isoDate) {
  const meses = ['jan', 'fev', 'mar', 'abr', 'mai', 'jun', 'jul', 'ago', 'set', 'out', 'nov', 'dez'];
  const dias = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb'];
  const dt = new Date(`${isoDate}T00:00:00`);
  if (Number.isNaN(dt.getTime())) {
    return { diaSemana: 'DATA', diaMes: isoDate };
  }
  return {
    diaSemana: dias[dt.getDay()],
    diaMes: `${dt.getDate()} ${meses[dt.getMonth()]}`,
  };
}

// --- Dados Mock ---

const MOCK_ESPECIALIDADES = [
  { id: 1, nome: 'Cardiologia' },
  { id: 2, nome: 'Ortopedia' },
  { id: 3, nome: 'Medicina Geral e Familiar' },
  { id: 4, nome: 'Dermatologia' },
];

const MOCK_MEDICOS = [
  { id: 10, nome: 'Dr.ª Helena Sousa', especialidadeId: 1, local: 'Edifício A · Piso 2 · Gabinete 12' },
  { id: 11, nome: 'Dr. Miguel Tavares', especialidadeId: 1, local: 'Edifício A · Piso 2 · Gabinete 14' },
  { id: 12, nome: 'Dr. Rui Costa', especialidadeId: 2, local: 'Edifício B · Piso 1 · Gabinete 04' },
  { id: 13, nome: 'Dr.ª Sofia Almeida', especialidadeId: 3, local: 'Edifício A · Piso 1 · Gabinete 03' },
  { id: 14, nome: 'Dr. Tiago Neves', especialidadeId: 4, local: 'Edifício C · Piso 1 · Gabinete 08' },
];

const MOCK_VAGAS_POR_MEDICO = {
  10: [
    { id: 'v1', data: '2026-12-16', hora: '09:30' },
    { id: 'v2', data: '2026-12-16', hora: '11:00' },
    { id: 'v3', data: '2026-12-18', hora: '14:30' },
  ],
  11: [
    { id: 'v4', data: '2026-12-17', hora: '10:00' },
    { id: 'v5', data: '2026-12-19', hora: '16:00' },
  ],
  12: [
    { id: 'v6', data: '2026-12-15', hora: '09:00' },
    { id: 'v7', data: '2026-12-17', hora: '15:30' },
  ],
  13: [
    { id: 'v8', data: '2026-12-14', hora: '10:30' },
    { id: 'v9', data: '2026-12-16', hora: '14:00' },
  ],
  14: [
    { id: 'v10', data: '2026-12-18', hora: '11:30' },
  ],
};

let mockConsultasStore = [
  toConsultaDTO({
    id: 1,
    hora: '10:30',
    especialidade: 'Cardiologia',
    medico: 'Dr.ª Helena Sousa',
    medicoId: 10,
    local: 'Edifício A · Piso 2 · Gabinete 12',
    data: '2026-11-19',
    estado: 'Agendada',
    proxima: true,
  }),
  toConsultaDTO({
    id: 2,
    hora: '15:00',
    especialidade: 'Ortopedia',
    medico: 'Dr. Rui Costa',
    medicoId: 12,
    local: 'Edifício B · Piso 1 · Gabinete 04',
    data: '2026-12-03',
    estado: 'Atribuída pela lista de espera',
    origem: 'Lista de espera',
    proxima: true,
  }),
  toConsultaDTO({
    id: 3,
    hora: '09:00',
    especialidade: 'Medicina Geral e Familiar',
    medico: 'Dr. Rui Costa',
    medicoId: 12,
    local: 'Edifício A · Piso 1',
    data: '2026-06-20',
    estado: 'Concluída',
    proxima: false,
  }),
];

// --- Cliente HTTP ---

export class ApiError extends Error {
  constructor(message, status) {
    super(message);
    this.status = status;
  }
}

async function request(path, options = {}) {
  const token = localStorage.getItem('token') || '';
  const res = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options.headers || {}),
    },
  });

  if (res.status === 401) {
    localStorage.removeItem('token');
    throw new ApiError('A sua sessão expirou. Inicie sessão novamente.', 401);
  }
  if (res.status === 403) {
    throw new ApiError('Acesso negado: não tem permissão para esta operação.', 403);
  }
  if (!res.ok) {
    let msg = 'Erro na comunicação com o servidor.';
    try {
      const body = await res.json();
      if (body?.message) msg = body.message;
    } catch {
      // ignora erro de parse
    }
    throw new ApiError(msg, res.status);
  }

  if (res.status === 204) return null;
  return res.json();
}

// --- Métodos de Marcação, Remarcação e Cancelamento ---

export async function listarEspecialidades() {
  if (USE_MOCK) return MOCK_ESPECIALIDADES;
  return request('/especialidades');
}

export async function listarMedicosPorEspecialidade(especialidadeId) {
  if (USE_MOCK) {
    return MOCK_MEDICOS.filter((m) => m.especialidadeId === Number(especialidadeId));
  }
  return request(`/medicos?especialidadeId=${encodeURIComponent(especialidadeId)}`);
}

export async function listarVagasMedico(medicoId, dataFiltro = '') {
  if (USE_MOCK) {
    const vagas = MOCK_VAGAS_POR_MEDICO[Number(medicoId)] || [];
    return dataFiltro ? vagas.filter((v) => v.data === dataFiltro) : vagas;
  }
  const query = dataFiltro ? `?data=${encodeURIComponent(dataFiltro)}` : '';
  return request(`/medicos/${encodeURIComponent(medicoId)}/vagas${query}`);
}

export async function listarMinhasConsultas() {
  if (USE_MOCK) return [...mockConsultasStore];
  const data = await request('/consultas/minhas');
  return Array.isArray(data) ? data.map(toConsultaDTO) : [];
}

export async function marcarConsulta(dados) {
  const payload = toMarcarConsultaRequestDTO(dados);
  if (USE_MOCK) {
    const esp = MOCK_ESPECIALIDADES.find((e) => e.id === payload.especialidadeId);
    const med = MOCK_MEDICOS.find((m) => m.id === payload.medicoId);
    const nova = toConsultaDTO({
      id: Date.now(),
      data: payload.data,
      hora: payload.hora,
      especialidade: esp?.nome || 'Consulta',
      medico: med?.nome || 'Médico',
      medicoId: payload.medicoId,
      local: med?.local || 'Edifício A · Piso 1',
      estado: 'Agendada',
      proxima: true,
    });
    mockConsultasStore = [nova, ...mockConsultasStore];
    return nova;
  }
  const data = await request('/consultas', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
  return toConsultaDTO(data);
}

export async function remarcarConsulta(consultaId, { data, hora }) {
  const payload = toRemarcarConsultaRequestDTO({ data, hora });
  if (USE_MOCK) {
    mockConsultasStore = mockConsultasStore.map((c) =>
      c.id === consultaId
        ? toConsultaDTO({ ...c, data: payload.data, hora: payload.hora, estado: 'Remarcada' })
        : c
    );
    return mockConsultasStore.find((c) => c.id === consultaId);
  }
  const res = await request(`/consultas/${consultaId}/remarcar`, {
    method: 'PUT',
    body: JSON.stringify(payload),
  });
  return toConsultaDTO(res);
}

export async function cancelarConsulta(consultaId) {
  if (USE_MOCK) {
    mockConsultasStore = mockConsultasStore.map((c) =>
      c.id === consultaId ? { ...c, estado: 'Cancelada', proxima: false } : c
    );
    return;
  }
  await request(`/consultas/${consultaId}/cancelar`, { method: 'PUT' });
}