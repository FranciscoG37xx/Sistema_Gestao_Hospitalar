import React, { useEffect, useState } from 'react';

const API_BASE_URL = 'http://localhost:8080/api';
const USE_MOCK = true; // Mudar para false quando o endpoint do backend estiver disponível

const MOCK_CONSULTAS = [
  {
    id: 1,
    especialidade: 'Cardiologia',
    medico: 'Dr. António Silva',
    data: '2026-12-15',
    hora: '10:30',
    estado: 'AGENDADA',
  },
  {
    id: 2,
    especialidade: 'Dermatologia',
    medico: 'Dra. Beatriz Costa',
    data: '2026-12-22',
    hora: '14:15',
    estado: 'AGENDADA',
  },
  {
    id: 3,
    especialidade: 'Medicina Geral e Familiar',
    medico: 'Dr. Carlos Mendes',
    data: '2026-11-10',
    hora: '09:00',
    estado: 'CONCLUIDA',
  },
];

export default function MinhasConsultasPage({ onSessaoExpirada }) {
  const [consultas, setConsultas] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [mensagemSucesso, setMensagemSucesso] = useState('');

  const [consultaARemarcar, setConsultaARemarcar] = useState(null);
  const [novaData, setNovaData] = useState('');
  const [novaHora, setNovaHora] = useState('');

  useEffect(() => {
    carregarConsultas();
  }, []);

  const getToken = () => localStorage.getItem('token') || '';

  const tratarRespostaErro = (status) => {
    if (status === 401) {
      localStorage.removeItem('token');
      if (onSessaoExpirada) {
        onSessaoExpirada('A sua sessão expirou. Inicie sessão novamente.');
      } else {
        window.location.href = '/login?expired=true';
      }
      return true;
    }
    if (status === 403) {
      setErro('Acesso negado: não tem permissão para aceder a estas consultas.');
      return true;
    }
    return false;
  };

  const carregarConsultas = async () => {
    setCarregando(true);
    setErro('');
    try {
      if (USE_MOCK) {
        setConsultas(MOCK_CONSULTAS);
        return;
      }

      const response = await fetch(`${API_BASE_URL}/consultas/minhas`, {
        headers: {
          Authorization: `Bearer ${getToken()}`,
          'Content-Type': 'application/json',
        },
      });

      if (tratarRespostaErro(response.status)) return;
      if (!response.ok) throw new Error('Erro ao carregar a lista de consultas.');

      const data = await response.json();
      setConsultas(data);
    } catch (err) {
      setErro(err.message || 'Não foi possível obter as suas consultas.');
    } finally {
      setCarregando(false);
    }
  };

  const abrirRemarcacao = (consulta) => {
    setMensagemSucesso('');
    setErro('');
    setConsultaARemarcar(consulta);
    setNovaData(consulta.data);
    setNovaHora(consulta.hora);
  };

  const confirmarRemarcacao = async (e) => {
    e.preventDefault();
    if (!novaData || !novaHora) {
      setErro('Selecione uma nova data e hora para remarcar a consulta.');
      return;
    }

    setErro('');
    try {
      if (USE_MOCK) {
        setConsultas((prev) =>
          prev.map((c) =>
            c.id === consultaARemarcar.id
              ? { ...c, data: novaData, hora: novaHora, estado: 'REMARCADA' }
              : c
          )
        );
        setMensagemSucesso(
          `Consulta de ${consultaARemarcar.especialidade} remarcada para ${novaData} às ${novaHora}.`
        );
        setConsultaARemarcar(null);
        return;
      }

      const response = await fetch(
        `${API_BASE_URL}/consultas/${consultaARemarcar.id}/remarcar`,
        {
          method: 'PUT',
          headers: {
            Authorization: `Bearer ${getToken()}`,
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({ data: novaData, hora: novaHora }),
        }
      );

      if (tratarRespostaErro(response.status)) return;
      if (!response.ok) throw new Error('Não foi possível remarcar a consulta.');

      setMensagemSucesso('Consulta remarcada com sucesso.');
      setConsultaARemarcar(null);
      await carregarConsultas();
    } catch (err) {
      setErro(err.message || 'Erro ao remarcar consulta.');
    }
  };

  const cancelarConsulta = async (consulta) => {
    const confirmou = window.confirm(
      `Tem a certeza que pretende cancelar a consulta de ${consulta.especialidade} (${consulta.data} às ${consulta.hora})?`
    );
    if (!confirmou) return;

    setErro('');
    setMensagemSucesso('');
    try {
      if (USE_MOCK) {
        setConsultas((prev) =>
          prev.map((c) => (c.id === consulta.id ? { ...c, estado: 'CANCELADA' } : c))
        );
        setMensagemSucesso(`Consulta de ${consulta.especialidade} cancelada com sucesso.`);
        if (consultaARemarcar?.id === consulta.id) setConsultaARemarcar(null);
        return;
      }

      const response = await fetch(
        `${API_BASE_URL}/consultas/${consulta.id}/cancelar`,
        {
          method: 'PUT',
          headers: {
            Authorization: `Bearer ${getToken()}`,
            'Content-Type': 'application/json',
          },
        }
      );

      if (tratarRespostaErro(response.status)) return;
      if (!response.ok) throw new Error('Não foi possível cancelar a consulta.');

      setMensagemSucesso('Consulta cancelada com sucesso.');
      if (consultaARemarcar?.id === consulta.id) setConsultaARemarcar(null);
      await carregarConsultas();
    } catch (err) {
      setErro(err.message || 'Erro ao cancelar consulta.');
    }
  };

  const podeAlterar = (estado) => estado === 'AGENDADA' || estado === 'REMARCADA';

  return (
    <div style={{ maxWidth: '900px', margin: '32px auto', padding: '0 16px', fontFamily: 'sans-serif' }}>
      <h2 style={{ marginBottom: '8px', color: '#1e293b' }}>As Minhas Consultas</h2>
      <p style={{ marginTop: 0, marginBottom: '20px', color: '#64748b' }}>
        Consulte o estado das suas marcações e efetue remarcações ou cancelamentos.
      </p>

      {erro && (
        <div
          style={{
            padding: '12px',
            marginBottom: '16px',
            backgroundColor: '#fee2e2',
            color: '#991b1b',
            borderRadius: '6px',
          }}
        >
          {erro}
        </div>
      )}

      {mensagemSucesso && (
        <div
          style={{
            padding: '12px',
            marginBottom: '16px',
            backgroundColor: '#dcfce7',
            color: '#166534',
            borderRadius: '6px',
          }}
        >
          {mensagemSucesso}
        </div>
      )}

      {consultaARemarcar && (
        <form
          onSubmit={confirmarRemarcacao}
          style={{
            padding: '16px',
            marginBottom: '20px',
            backgroundColor: '#f8fafc',
            border: '1px solid #cbd5e1',
            borderRadius: '8px',
          }}
        >
          <h3 style={{ marginTop: 0, fontSize: '16px', color: '#0f172a' }}>
            Remarcar Consulta — {consultaARemarcar.especialidade} ({consultaARemarcar.medico})
          </h3>
          <div style={{ display: 'flex', gap: '12px', flexWrap: 'wrap', alignItems: 'flex-end' }}>
            <div>
              <label style={{ display: 'block', fontSize: '13px', marginBottom: '4px' }}>Nova Data</label>
              <input
                type="date"
                value={novaData}
                onChange={(e) => setNovaData(e.target.value)}
                required
                style={{ padding: '8px', borderRadius: '4px', border: '1px solid #cbd5e1' }}
              />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: '13px', marginBottom: '4px' }}>Nova Hora</label>
              <input
                type="time"
                value={novaHora}
                onChange={(e) => setNovaHora(e.target.value)}
                required
                style={{ padding: '8px', borderRadius: '4px', border: '1px solid #cbd5e1' }}
              />
            </div>
            <button
              type="submit"
              style={{
                padding: '9px 16px',
                backgroundColor: '#0284c7',
                color: '#fff',
                border: 'none',
                borderRadius: '4px',
                cursor: 'pointer',
                fontWeight: '600',
              }}
            >
              Confirmar Remarcação
            </button>
            <button
              type="button"
              onClick={() => setConsultaARemarcar(null)}
              style={{
                padding: '9px 16px',
                backgroundColor: '#e2e8f0',
                color: '#334155',
                border: 'none',
                borderRadius: '4px',
                cursor: 'pointer',
              }}
            >
              Fechar
            </button>
          </div>
        </form>
      )}

      {carregando ? (
        <p>A carregar consultas...</p>
      ) : consultas.length === 0 ? (
        <p style={{ color: '#64748b' }}>Não tem consultas registadas de momento.</p>
      ) : (
        <div style={{ overflowX: 'auto' }}>
          <table
            style={{
              width: '100%',
              borderCollapse: 'collapse',
              backgroundColor: '#fff',
              boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
            }}
          >
            <thead>
              <tr style={{ backgroundColor: '#f1f5f9', textAlign: 'left', borderBottom: '2px solid #e2e8f0' }}>
                <th style={{ padding: '12px' }}>Especialidade</th>
                <th style={{ padding: '12px' }}>Médico</th>
                <th style={{ padding: '12px' }}>Data</th>
                <th style={{ padding: '12px' }}>Hora</th>
                <th style={{ padding: '12px' }}>Estado</th>
                <th style={{ padding: '12px' }}>Ações</th>
              </tr>
            </thead>
            <tbody>
              {consultas.map((consulta) => (
                <tr key={consulta.id} style={{ borderBottom: '1px solid #e2e8f0' }}>
                  <td style={{ padding: '12px', fontWeight: '500' }}>{consulta.especialidade}</td>
                  <td style={{ padding: '12px' }}>{consulta.medico}</td>
                  <td style={{ padding: '12px' }}>{consulta.data}</td>
                  <td style={{ padding: '12px' }}>{consulta.hora}</td>
                  <td style={{ padding: '12px' }}>
                    <span
                      style={{
                        padding: '4px 8px',
                        borderRadius: '12px',
                        fontSize: '12px',
                        fontWeight: '600',
                        backgroundColor:
                          consulta.estado === 'CANCELADA'
                            ? '#fee2e2'
                            : consulta.estado === 'CONCLUIDA'
                            ? '#e2e8f0'
                            : '#dbeafe',
                        color:
                          consulta.estado === 'CANCELADA'
                            ? '#991b1b'
                            : consulta.estado === 'CONCLUIDA'
                            ? '#475569'
                            : '#1e40af',
                      }}
                    >
                      {consulta.estado}
                    </span>
                  </td>
                  <td style={{ padding: '12px' }}>
                    {podeAlterar(consulta.estado) ? (
                      <div style={{ display: 'flex', gap: '8px' }}>
                        <button
                          type="button"
                          onClick={() => abrirRemarcacao(consulta)}
                          style={{
                            padding: '6px 12px',
                            backgroundColor: '#0284c7',
                            color: '#fff',
                            border: 'none',
                            borderRadius: '4px',
                            cursor: 'pointer',
                            fontSize: '13px',
                          }}
                        >
                          Remarcar
                        </button>
                        <button
                          type="button"
                          onClick={() => cancelarConsulta(consulta)}
                          style={{
                            padding: '6px 12px',
                            backgroundColor: '#dc2626',
                            color: '#fff',
                            border: 'none',
                            borderRadius: '4px',
                            cursor: 'pointer',
                            fontSize: '13px',
                          }}
                        >
                          Cancelar
                        </button>
                      </div>
                    ) : (
                      <span style={{ color: '#94a3b8', fontSize: '13px' }}>Sem ações disponíveis</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}