import React, { useEffect, useMemo, useState } from 'react';
import {
  cancelarConsulta,
  listarMinhasConsultas,
  remarcarConsulta,
} from '../services/consultasApi';

export default function MinhasConsultasPage({ onSessaoExpirada, onNavigate, refreshKey = 0 }) {
  const [consultas, setConsultas] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [aviso, setAviso] = useState('');
  const [pesquisa, setPesquisa] = useState('');

  const [aba, setAba] = useState('proximas');
  const [filtroEstado, setFiltroEstado] = useState('TODAS');
  const [mostrarFiltro, setMostrarFiltro] = useState(false);

  const [consultaRemarcar, setConsultaRemarcar] = useState(null);
  const [novaData, setNovaData] = useState('');
  const [novaHora, setNovaHora] = useState('');

  const [consultaCancelar, setConsultaCancelar] = useState(null);

  useEffect(() => {
    carregarConsultas();
  }, [refreshKey]);

  const tratarErro = (e) => {
    if (e?.status === 401) {
      if (onSessaoExpirada) {
        onSessaoExpirada(e.message || 'A sua sessão expirou. Inicie sessão novamente.');
      }
      return true;
    }
    if (e?.status === 403) {
      setErro('Acesso negado: não tem permissão para aceder a estas consultas.');
      return true;
    }
    return false;
  };

  const carregarConsultas = async () => {
    setCarregando(true);
    setErro('');
    try {
      const data = await listarMinhasConsultas();
      setConsultas(Array.isArray(data) ? data : []);
    } catch (e) {
      if (!tratarErro(e)) {
        setErro(e?.message || 'Erro ao carregar consultas.');
      }
    } finally {
      setCarregando(false);
    }
  };

  const listaVisivel = useMemo(() => {
    const termo = pesquisa.trim().toLowerCase();
    return consultas.filter((c) => {
      const correspondeAba = aba === 'proximas' ? c.proxima !== false : c.proxima === false;
      const correspondeEstado = filtroEstado === 'TODAS' || c.estado === filtroEstado;
      const correspondePesquisa =
        !termo ||
        c.especialidade?.toLowerCase().includes(termo) ||
        c.medico?.toLowerCase().includes(termo) ||
        c.local?.toLowerCase().includes(termo) ||
        c.estado?.toLowerCase().includes(termo);
      return correspondeAba && correspondeEstado && correspondePesquisa;
    });
  }, [consultas, aba, filtroEstado, pesquisa]);

  const countProximas = consultas.filter((c) => c.proxima !== false).length;
  const countAnteriores = consultas.filter((c) => c.proxima === false).length;

  const abrirRemarcar = (consulta) => {
    setAviso('');
    setErro('');
    setConsultaCancelar(null);
    setConsultaRemarcar(consulta);
    setNovaData(consulta.data);
    setNovaHora(consulta.hora);
  };

  const submeterRemarcacao = async (e) => {
    e.preventDefault();
    if (!novaData || !novaHora) {
      setErro('Escolha uma nova data e hora.');
      return;
    }
    setErro('');
    try {
      await remarcarConsulta(consultaRemarcar.id, { data: novaData, hora: novaHora });
      setAviso(
        `Consulta de ${consultaRemarcar.especialidade} remarcada para ${novaData} às ${novaHora}.`
      );
      setConsultaRemarcar(null);
      await carregarConsultas();
    } catch (e) {
      if (!tratarErro(e)) {
        setErro(e?.message || 'Erro ao remarcar consulta.');
      }
    }
  };

  const confirmarCancelamento = async () => {
    if (!consultaCancelar) return;
    setErro('');
    try {
      await cancelarConsulta(consultaCancelar.id);
      setAviso(`Consulta de ${consultaCancelar.especialidade} cancelada.`);
      setConsultaCancelar(null);
      await carregarConsultas();
    } catch (e) {
      if (!tratarErro(e)) {
        setErro(e?.message || 'Erro ao cancelar consulta.');
      }
    }
  };

  const podeGerir = (estado) =>
    estado === 'Agendada' || estado === 'Atribuída pela lista de espera' || estado === 'Remarcada';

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
            <button type="button" style={styles.navItem} onClick={() => onNavigate?.('marcar')}>
              Marcar consulta
            </button>
            <button type="button" style={{ ...styles.navItem, ...styles.navItemActive }}>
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
            value={pesquisa}
            onChange={(e) => setPesquisa(e.target.value)}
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
              <h1 style={styles.h1}>As minhas consultas</h1>
              <p style={styles.subtitle}>Acompanhe, remarque ou cancele as suas consultas.</p>
            </div>
            <button
              type="button"
              style={styles.btnPrimary}
              onClick={() => onNavigate?.('marcar')}
            >
              + Marcar nova consulta
            </button>
          </div>

          {erro && <div style={styles.alertError}>{erro}</div>}
          {aviso && <div style={styles.alertSuccess}>{aviso}</div>}

          <div style={styles.toolbar}>
            <div style={styles.tabs}>
              <button
                type="button"
                onClick={() => setAba('proximas')}
                style={{ ...styles.tab, ...(aba === 'proximas' ? styles.tabActive : {}) }}
              >
                Próximas ({countProximas})
              </button>
              <button
                type="button"
                onClick={() => setAba('anteriores')}
                style={{ ...styles.tab, ...(aba === 'anteriores' ? styles.tabActive : {}) }}
              >
                Anteriores ({countAnteriores})
              </button>
            </div>

            <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
              {mostrarFiltro && (
                <select
                  value={filtroEstado}
                  onChange={(e) => setFiltroEstado(e.target.value)}
                  style={styles.select}
                >
                  <option value="TODAS">Todos os estados</option>
                  <option value="Agendada">Agendada</option>
                  <option value="Atribuída pela lista de espera">Atribuída pela lista de espera</option>
                  <option value="Remarcada">Remarcada</option>
                  <option value="Cancelada">Cancelada</option>
                  <option value="Concluída">Concluída</option>
                </select>
              )}
              <button
                type="button"
                style={styles.btnSecondary}
                onClick={() => setMostrarFiltro((v) => !v)}
              >
                Filtrar
              </button>
            </div>
          </div>

          {consultaRemarcar && (
            <form onSubmit={submeterRemarcacao} style={styles.cardForm}>
              <div style={{ fontWeight: 600, marginBottom: 10, color: '#0f172a', textAlign: 'left' }}>
                Remarcar — {consultaRemarcar.especialidade} ({consultaRemarcar.medico})
              </div>
              <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap', alignItems: 'flex-end' }}>
                <div>
                  <label style={styles.label}>Nova data</label>
                  <input
                    type="date"
                    value={novaData}
                    onChange={(e) => setNovaData(e.target.value)}
                    required
                    style={styles.input}
                  />
                </div>
                <div>
                  <label style={styles.label}>Nova hora</label>
                  <input
                    type="time"
                    value={novaHora}
                    onChange={(e) => setNovaHora(e.target.value)}
                    required
                    style={styles.input}
                  />
                </div>
                <button type="submit" style={styles.btnPrimary}>
                  Confirmar remarcação
                </button>
                <button
                  type="button"
                  style={styles.btnSecondary}
                  onClick={() => setConsultaRemarcar(null)}
                >
                  Fechar
                </button>
              </div>
            </form>
          )}

          {carregando ? (
            <div style={styles.card}>A carregar consultas...</div>
          ) : listaVisivel.length === 0 ? (
            <div style={styles.card}>Não existem consultas nesta secção.</div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              {listaVisivel.map((c) => (
                <div key={c.id} style={styles.consultaCard}>
                  <div style={styles.dateBox}>
                    <div style={{ fontSize: 11, textTransform: 'uppercase', color: '#64748b' }}>
                      {c.diaSemana || 'DATA'}
                    </div>
                    <div style={{ fontSize: 16, fontWeight: 700, color: '#0f766e' }}>
                      {c.diaMes || c.data}
                    </div>
                    <div style={{ fontSize: 12, color: '#334155' }}>
                      {c.hora} · {c.duracao || '30 min'}
                    </div>
                  </div>

                  <div style={{ flex: 1, textAlign: 'left' }}>
                    <div style={{ display: 'flex', gap: 8, alignItems: 'center', flexWrap: 'wrap' }}>
                      <span style={styles.especialidade}>{c.especialidade}</span>
                      <span
                        style={{
                          ...styles.badge,
                          backgroundColor: c.estado === 'Cancelada' ? '#fee2e2' : '#dcfce7',
                          color: c.estado === 'Cancelada' ? '#991b1b' : '#0f766e',
                        }}
                      >
                        {c.estado}
                      </span>
                    </div>
                    <div style={{ fontSize: 14, color: '#334155', marginTop: 4 }}>
                      com {c.medico}
                    </div>
                    {c.local && (
                      <div style={{ fontSize: 12, color: '#64748b', marginTop: 2 }}>{c.local}</div>
                    )}
                  </div>

                  <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
                    {podeGerir(c.estado) && (
                      <>
                        <button
                          type="button"
                          style={styles.btnSecondary}
                          onClick={() => abrirRemarcar(c)}
                        >
                          Remarcar
                        </button>
                        <button
                          type="button"
                          style={styles.btnDangerGhost}
                          onClick={() => setConsultaCancelar(c)}
                        >
                          Cancelar
                        </button>
                      </>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </main>
      </div>

      {consultaCancelar && (
        <div style={styles.modalBackdrop}>
          <div style={styles.modalCard}>
            <h3 style={{ marginTop: 0, color: '#0f172a', textAlign: 'left' }}>
              Cancelar a consulta de {consultaCancelar.diaMes || consultaCancelar.data}?
            </h3>
            <p style={{ fontSize: 14, color: '#475569', lineHeight: 1.5, textAlign: 'left' }}>
              A consulta de <strong>{consultaCancelar.especialidade}</strong> ({consultaCancelar.data}{' '}
              às {consultaCancelar.hora}) será cancelada. Esta ação não pode ser desfeita. O horário
              fica disponível para outros pacientes.
            </p>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10, marginTop: 18 }}>
              <button
                type="button"
                style={styles.btnSecondary}
                onClick={() => setConsultaCancelar(null)}
              >
                Manter consulta
              </button>
              <button type="button" style={styles.btnDanger} onClick={confirmarCancelamento}>
                Sim, cancelar
              </button>
            </div>
          </div>
        </div>
      )}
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
  toolbar: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    flexWrap: 'wrap',
    gap: 12,
    marginBottom: 16,
  },
  tabs: { display: 'flex', gap: 16, borderBottom: '1px solid #e2e8f0' },
  tab: {
    padding: '8px 4px',
    border: 'none',
    backgroundColor: 'transparent',
    color: '#64748b',
    cursor: 'pointer',
    fontSize: 14,
  },
  tabActive: {
    color: '#0f766e',
    fontWeight: 600,
    borderBottom: '2px solid #0f766e',
  },
  consultaCard: {
    backgroundColor: '#ffffff',
    border: '1px solid #e2e8f0',
    borderRadius: 10,
    padding: 16,
    display: 'flex',
    alignItems: 'center',
    gap: 18,
    flexWrap: 'wrap',
  },
  dateBox: {
    minWidth: 78,
    textAlign: 'center',
    padding: '8px 10px',
    borderRadius: 8,
    backgroundColor: '#f8fafc',
    border: '1px solid #e2e8f0',
  },
  especialidade: { fontWeight: 700, fontSize: 16, color: '#0f172a' },
  badge: { fontSize: 12, fontWeight: 600, padding: '3px 10px', borderRadius: 999 },
  card: {
    backgroundColor: '#ffffff',
    border: '1px solid #e2e8f0',
    borderRadius: 10,
    padding: 20,
    color: '#475569',
    textAlign: 'left',
  },
  cardForm: {
    backgroundColor: '#ffffff',
    border: '1px solid #cbd5e1',
    borderRadius: 10,
    padding: 16,
    marginBottom: 16,
  },
  label: { display: 'block', fontSize: 12, color: '#475569', marginBottom: 4, textAlign: 'left' },
  input: { padding: '8px 10px', borderRadius: 6, border: '1px solid #cbd5e1' },
  select: { padding: '8px 10px', borderRadius: 6, border: '1px solid #cbd5e1', backgroundColor: '#fff' },
  btnPrimary: {
    backgroundColor: '#0f766e',
    color: '#ffffff',
    border: 'none',
    borderRadius: 8,
    padding: '9px 14px',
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
  btnDangerGhost: {
    backgroundColor: 'transparent',
    color: '#dc2626',
    border: '1px solid transparent',
    borderRadius: 8,
    padding: '8px 12px',
    fontWeight: 500,
    fontSize: 13,
    cursor: 'pointer',
  },
  btnDanger: {
    backgroundColor: '#dc2626',
    color: '#ffffff',
    border: 'none',
    borderRadius: 8,
    padding: '9px 14px',
    fontWeight: 600,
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
    textAlign: 'left',
  },
  alertSuccess: {
    backgroundColor: '#dcfce7',
    color: '#166534',
    padding: 12,
    borderRadius: 8,
    marginBottom: 14,
    fontSize: 14,
    textAlign: 'left',
  },
  modalBackdrop: {
    position: 'fixed',
    inset: 0,
    backgroundColor: 'rgba(15, 23, 42, 0.45)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 16,
    zIndex: 50,
  },
  modalCard: {
    backgroundColor: '#ffffff',
    borderRadius: 12,
    padding: 22,
    maxWidth: 440,
    width: '100%',
    boxShadow: '0 10px 25px rgba(0, 0, 0, 0.15)',
  },
};