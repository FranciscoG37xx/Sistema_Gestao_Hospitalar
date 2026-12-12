import React, { useEffect, useState } from 'react';
import {
  listarEspecialidades,
  listarMedicosPorEspecialidade,
  listarVagasMedico,
  marcarConsulta,
} from '../services/consultasApi';

export default function MarcarConsultaPage({ onSessaoExpirada, onNavigate, onConsultaMarcada }) {
  const [especialidades, setEspecialidades] = useState([]);
  const [medicos, setMedicos] = useState([]);
  const [vagas, setVagas] = useState([]);

  const [especialidadeId, setEspecialidadeId] = useState('');
  const [medicoId, setMedicoId] = useState('');
  const [dataFiltro, setDataFiltro] = useState('');
  const [vagaSelecionada, setVagaSelecionada] = useState(null);
  const [motivo, setMotivo] = useState('');

  const [carregando, setCarregando] = useState(false);
  const [submetendo, setSubmetendo] = useState(false);
  const [erro, setErro] = useState('');

  useEffect(() => {
    (async () => {
      try {
        const lista = await listarEspecialidades();
        setEspecialidades(lista);
      } catch (e) {
        tratarErro(e);
      }
    })();
  }, []);

  const tratarErro = (e) => {
    if (e?.status === 401 && onSessaoExpirada) {
      onSessaoExpirada(e.message);
      return;
    }
    setErro(e?.message || 'Ocorreu um erro inesperado.');
  };

  const handleSelecionarEspecialidade = async (novoId) => {
    setEspecialidadeId(novoId);
    setMedicoId('');
    setVagas([]);
    setVagaSelecionada(null);
    setErro('');
    if (!novoId) {
      setMedicos([]);
      return;
    }
    try {
      setCarregando(true);
      const lista = await listarMedicosPorEspecialidade(novoId);
      setMedicos(lista);
    } catch (e) {
      tratarErro(e);
    } finally {
      setCarregando(false);
    }
  };

  const handleSelecionarMedico = async (novoMedicoId, data = dataFiltro) => {
    setMedicoId(novoMedicoId);
    setVagaSelecionada(null);
    setErro('');
    if (!novoMedicoId) {
      setVagas([]);
      return;
    }
    try {
      setCarregando(true);
      const lista = await listarVagasMedico(novoMedicoId, data);
      setVagas(lista);
    } catch (e) {
      tratarErro(e);
    } finally {
      setCarregando(false);
    }
  };

  const handleMudarDataFiltro = async (novaData) => {
    setDataFiltro(novaData);
    if (medicoId) {
      await handleSelecionarMedico(medicoId, novaData);
    }
  };

  const handleConfirmar = async (e) => {
    e.preventDefault();
    if (!especialidadeId || !medicoId || !vagaSelecionada) {
      setErro('Selecione a especialidade, o médico e um horário disponível.');
      return;
    }
    setErro('');
    setSubmetendo(true);
    try {
      const criada = await marcarConsulta({
        especialidadeId,
        medicoId,
        data: vagaSelecionada.data,
        hora: vagaSelecionada.hora,
        motivo,
      });
      onConsultaMarcada?.(criada);
      onNavigate?.('consultas');
    } catch (e) {
      tratarErro(e);
    } finally {
      setSubmetendo(false);
    }
  };

  const medicoAtual = medicos.find((m) => String(m.id) === String(medicoId));

  return (
    <div style={styles.shell}>
      <aside style={styles.sidebar}>
        <div>
          <div style={styles.brandBox}>
            <div style={styles.brandIcon}>+</div>
            <div>
              <div style={styles.brandTitle}>Smart Hospital</div>
              <div style={styles.brandSub}>Portal do Paciente</div>
            </div>
          </div>

          <div style={styles.menuLabel}>MENU</div>
          <nav style={styles.navList}>
            <button type="button" style={styles.navItem} onClick={() => onNavigate?.('inicio')}>
              Início
            </button>
            <button type="button" style={{ ...styles.navItem, ...styles.navItemActive }}>
              Marcar consulta
            </button>
            <button type="button" style={styles.navItem} onClick={() => onNavigate?.('consultas')}>
              As minhas consultas
            </button>
            <button type="button" style={styles.navItem} onClick={() => onNavigate?.('prescricoes')}>
              Prescrições
            </button>
            <button type="button" style={styles.navItem} onClick={() => onNavigate?.('historico')}>
              Histórico clínico
            </button>
            <button type="button" style={styles.navItem} onClick={() => onNavigate?.('notificacoes')}>
              Notificações
            </button>
            <button type="button" style={styles.navItem} onClick={() => onNavigate?.('dados')}>
              Dados pessoais
            </button>
          </nav>
        </div>

        <div style={styles.sessionBox}>
          <div style={styles.sessionTitle}>Sessão segura</div>
          <div style={styles.sessionText}>Termina automaticamente após 15 min sem atividade.</div>
        </div>
      </aside>

      <div style={styles.mainArea}>
        <header style={styles.topbar}>
          <input
            type="search"
            placeholder="Pesquisar consultas, médicos, prescrições..."
            style={styles.searchInput}
          />
          <div style={styles.userBadge}>
            <span style={styles.avatar}>AM</span>
            <div style={{ textAlign: 'left' }}>
              <div style={{ fontSize: 13, fontWeight: 600, color: '#0f172a' }}>Ana Martins</div>
              <div style={{ fontSize: 11, color: '#64748b' }}>Paciente</div>
            </div>
          </div>
        </header>

        <main style={styles.content}>
          <div style={styles.pageHeader}>
            <div>
              <h1 style={styles.h1}>Marcar nova consulta</h1>
              <p style={styles.subtitle}>
                Escolha a especialidade, o médico pretendido e um dos horários disponíveis.
              </p>
            </div>
            <button
              type="button"
              style={styles.btnSecondary}
              onClick={() => onNavigate?.('consultas')}
            >
              Voltar às minhas consultas
            </button>
          </div>

          {erro && <div style={styles.alertError}>{erro}</div>}

          <form onSubmit={handleConfirmar} style={styles.card}>
            <div style={styles.grid2}>
              <div>
                <label style={styles.label}>1. Especialidade *</label>
                <select
                  value={especialidadeId}
                  onChange={(e) => handleSelecionarEspecialidade(e.target.value)}
                  style={styles.select}
                  required
                >
                  <option value="">Selecione uma especialidade...</option>
                  {especialidades.map((esp) => (
                    <option key={esp.id} value={esp.id}>
                      {esp.nome}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label style={styles.label}>2. Médico *</label>
                <select
                  value={medicoId}
                  onChange={(e) => handleSelecionarMedico(e.target.value)}
                  style={styles.select}
                  disabled={!especialidadeId || carregando}
                  required
                >
                  <option value="">
                    {especialidadeId ? 'Selecione um médico...' : 'Escolha primeiro a especialidade'}
                  </option>
                  {medicos.map((med) => (
                    <option key={med.id} value={med.id}>
                      {med.nome}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            {medicoAtual && (
              <div style={styles.infoLocal}>
                Local de atendimento: <strong>{medicoAtual.local}</strong>
              </div>
            )}

            <div style={{ marginTop: 18 }}>
              <div
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  flexWrap: 'wrap',
                  gap: 10,
                }}
              >
                <label style={styles.label}>3. Vagas disponíveis *</label>
                <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                  <span style={{ fontSize: 12, color: '#64748b' }}>Filtrar por data:</span>
                  <input
                    type="date"
                    value={dataFiltro}
                    onChange={(e) => handleMudarDataFiltro(e.target.value)}
                    style={styles.input}
                    disabled={!medicoId}
                  />
                  {dataFiltro && (
                    <button
                      type="button"
                      style={styles.btnSecondary}
                      onClick={() => handleMudarDataFiltro('')}
                    >
                      Limpar
                    </button>
                  )}
                </div>
              </div>

              {!medicoId ? (
                <div style={styles.emptyVagas}>Selecione um médico para consultar os horários livres.</div>
              ) : carregando ? (
                <div style={styles.emptyVagas}>A carregar vagas...</div>
              ) : vagas.length === 0 ? (
                <div style={styles.emptyVagas}>Sem vagas disponíveis para os critérios selecionados.</div>
              ) : (
                <div style={styles.vagasGrid}>
                  {vagas.map((vaga) => {
                    const selecionada = vagaSelecionada?.id === vaga.id;
                    return (
                      <button
                        key={vaga.id}
                        type="button"
                        onClick={() => setVagaSelecionada(vaga)}
                        style={{
                          ...styles.vagaBtn,
                          ...(selecionada ? styles.vagaBtnActive : {}),
                        }}
                      >
                        <div style={{ fontSize: 12, color: selecionada ? '#0f766e' : '#64748b' }}>
                          {vaga.data}
                        </div>
                        <div style={{ fontSize: 15, fontWeight: 700, marginTop: 2 }}>{vaga.hora}</div>
                      </button>
                    );
                  })}
                </div>
              )}
            </div>

            <div style={{ marginTop: 18 }}>
              <label style={styles.label}>4. Motivo / Observações (opcional)</label>
              <textarea
                rows={3}
                value={motivo}
                onChange={(e) => setMotivo(e.target.value)}
                placeholder="Descreva brevemente o motivo da consulta..."
                style={styles.textarea}
              />
            </div>

            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10, marginTop: 20 }}>
              <button
                type="button"
                style={styles.btnSecondary}
                onClick={() => onNavigate?.('consultas')}
              >
                Cancelar
              </button>
              <button
                type="submit"
                style={styles.btnPrimary}
                disabled={submetendo || !vagaSelecionada}
              >
                {submetendo ? 'A marcar...' : 'Confirmar marcação'}
              </button>
            </div>
          </form>
        </main>
      </div>
    </div>
  );
}

const styles = {
  shell: {
    display: 'flex',
    minHeight: '100vh',
    backgroundColor: '#f8fafc',
    fontFamily: 'system-ui, -apple-system, sans-serif',
  },
  sidebar: {
    width: 230,
    backgroundColor: '#ffffff',
    borderRight: '1px solid #e2e8f0',
    padding: 18,
    display: 'flex',
    flexDirection: 'column',
    justifyContent: 'space-between',
  },
  brandBox: { display: 'flex', gap: 10, alignItems: 'center', marginBottom: 24 },
  brandIcon: {
    width: 34,
    height: 34,
    borderRadius: 8,
    backgroundColor: '#0f766e',
    color: '#ffffff',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    fontWeight: 700,
    fontSize: 18,
  },
  brandTitle: { fontWeight: 700, fontSize: 14, color: '#0f172a' },
  brandSub: { fontSize: 11, color: '#64748b' },
  menuLabel: { fontSize: 11, fontWeight: 700, color: '#94a3b8', marginBottom: 8, textAlign: 'left' },
  navList: { display: 'flex', flexDirection: 'column', gap: 4 },
  navItem: {
    textAlign: 'left',
    padding: '9px 12px',
    borderRadius: 8,
    border: 'none',
    backgroundColor: 'transparent',
    color: '#334155',
    cursor: 'pointer',
    fontSize: 14,
  },
  navItemActive: { backgroundColor: '#f0fdfa', color: '#0f766e', fontWeight: 600 },
  sessionBox: {
    backgroundColor: '#f8fafc',
    border: '1px solid #e2e8f0',
    borderRadius: 8,
    padding: 12,
    marginTop: 20,
    textAlign: 'left',
  },
  sessionTitle: { fontSize: 12, fontWeight: 600, color: '#0f172a' },
  sessionText: { fontSize: 11, color: '#64748b', marginTop: 4 },
  mainArea: { flex: 1, display: 'flex', flexDirection: 'column' },
  topbar: {
    backgroundColor: '#ffffff',
    borderBottom: '1px solid #e2e8f0',
    padding: '12px 24px',
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: 16,
  },
  searchInput: {
    flex: 1,
    maxWidth: 420,
    padding: '8px 14px',
    borderRadius: 8,
    border: '1px solid #cbd5e1',
    fontSize: 14,
  },
  userBadge: { display: 'flex', alignItems: 'center', gap: 10 },
  avatar: {
    width: 34,
    height: 34,
    borderRadius: '50%',
    backgroundColor: '#ccfbf1',
    color: '#0f766e',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    fontWeight: 700,
    fontSize: 12,
  },
  content: { padding: 24, maxWidth: 980, width: '100%' },
  pageHeader: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    flexWrap: 'wrap',
    gap: 12,
    marginBottom: 20,
    textAlign: 'left',
  },
  h1: { margin: 0, fontSize: 24, color: '#0f172a' },
  subtitle: { margin: '4px 0 0', fontSize: 14, color: '#64748b' },
  card: {
    backgroundColor: '#ffffff',
    border: '1px solid #e2e8f0',
    borderRadius: 10,
    padding: 20,
    textAlign: 'left',
  },
  grid2: { display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))', gap: 16 },
  label: { display: 'block', fontSize: 13, fontWeight: 600, color: '#334155', marginBottom: 6 },
  select: {
    width: '100%',
    padding: '9px 12px',
    borderRadius: 8,
    border: '1px solid #cbd5e1',
    backgroundColor: '#ffffff',
    fontSize: 14,
  },
  input: { padding: '7px 10px', borderRadius: 8, border: '1px solid #cbd5e1', fontSize: 13 },
  textarea: {
    width: '100%',
    padding: '9px 12px',
    borderRadius: 8,
    border: '1px solid #cbd5e1',
    fontSize: 14,
    fontFamily: 'inherit',
    boxSizing: 'border-box',
  },
  infoLocal: {
    marginTop: 12,
    padding: '8px 12px',
    borderRadius: 8,
    backgroundColor: '#f0fdfa',
    color: '#0f766e',
    fontSize: 13,
  },
  emptyVagas: {
    marginTop: 8,
    padding: 16,
    borderRadius: 8,
    backgroundColor: '#f8fafc',
    border: '1px dashed #cbd5e1',
    color: '#64748b',
    fontSize: 13,
  },
  vagasGrid: {
    marginTop: 10,
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fill, minmax(130px, 1fr))',
    gap: 10,
  },
  vagaBtn: {
    padding: '10px 12px',
    borderRadius: 8,
    border: '1px solid #cbd5e1',
    backgroundColor: '#ffffff',
    color: '#0f172a',
    cursor: 'pointer',
    textAlign: 'center',
  },
  vagaBtnActive: {
    border: '2px solid #0f766e',
    backgroundColor: '#f0fdfa',
    color: '#0f766e',
  },
  btnPrimary: {
    backgroundColor: '#0f766e',
    color: '#ffffff',
    border: 'none',
    borderRadius: 8,
    padding: '9px 16px',
    fontWeight: 600,
    fontSize: 13,
    cursor: 'pointer',
  },
  btnSecondary: {
    backgroundColor: '#ffffff',
    color: '#0f172a',
    border: '1px solid #cbd5e1',
    borderRadius: 8,
    padding: '8px 13px',
    fontWeight: 500,
    fontSize: 13,
    cursor: 'pointer',
  },
  alertError: {
    backgroundColor: '#fee2e2',
    color: '#991b1b',
    padding: 12,
    borderRadius: 8,
    marginBottom: 14,
    fontSize: 14,
  },
};