import axios from 'axios';

const api = axios.create({
    baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080',
});

const USAR_MOCK = true;

const MOCK_ESPECIALIDADES = [
    { id: 1, nome: 'Cardiologia' },
    { id: 2, nome: 'Ortopedia' },
    { id: 3, nome: 'Medicina Geral e Familiar' },
];

const MOCK_MEDICOS = [
    { id: 10, nome: 'Dr.ª Helena Sousa', local: 'Edifício A · Piso 2', especialidadeId: 1 },
    { id: 11, nome: 'Dr. João Martins', local: 'Edifício A · Piso 1', especialidadeId: 1 },
    { id: 12, nome: 'Dr. Rui Costa', local: 'Edifício B · Piso 1', especialidadeId: 2 },
    { id: 13, nome: 'Dr.ª Sofia Almeida', local: 'Edifício A · Piso 0', especialidadeId: 3 },
];

// Gera horários simulados alinhados com o protótipo (Quarta-feira sem vagas para testar estado alternativo)
function gerarVagasMock(medicoId, dataISO) {
    const diaSemana = new Date(`${dataISO}T12:00:00`).getDay();
    if (diaSemana === 0 || diaSemana === 6 || diaSemana === 3) return [];

    const horariosPorDia = {
        1: ['09:00', '09:30', '10:30', '11:00', '14:00', '15:30'],
        2: ['10:00', '11:30'],
        4: ['09:00', '09:30', '10:00', '14:30', '16:00'],
        5: ['11:00'],
    };

    const horas = horariosPorDia[diaSemana] || ['09:30', '10:30'];
    return horas.map((hora, idx) => {
        const [h, m] = hora.split(':').map(Number);
        const fimMin = m + 30;
        const horaFim = `${String(fimMin >= 60 ? h + 1 : h).padStart(2, '0')}:${String(fimMin % 60).padStart(2, '0')}`;
        return {
            id: Number(`${medicoId}${dataISO.replaceAll('-', '')}${idx}`),
            inicio: `${dataISO}T${hora}:00`,
            fim: `${dataISO}T${horaFim}:00`,
            estado: 'LIVRE',
        };
    });
}

export async function listarEspecialidades() {
    if (USAR_MOCK) return MOCK_ESPECIALIDADES;
    const { data } = await api.get('/especialidades');
    return data;
}

export async function listarMedicosPorEspecialidade(especialidadeId) {
    if (USAR_MOCK) {
        return MOCK_MEDICOS.filter((m) => m.especialidadeId === Number(especialidadeId));
    }
    const { data } = await api.get('/medicos', { params: { especialidadeId } });
    return data;
}

// Endpoint do Fábio (Tarefa 17): GET /slots/doctor/{id}/{data}
export async function listarVagasLivres(medicoId, dataISO) {
    if (USAR_MOCK) {
        return gerarVagasMock(medicoId, dataISO).filter((v) => v.estado === 'LIVRE');
    }
    const { data } = await api.get(`/slots/doctor/${medicoId}/${dataISO}`);
    return data.filter((vaga) => vaga.estado === 'LIVRE');
}