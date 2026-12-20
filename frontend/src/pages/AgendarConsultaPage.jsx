
import { useEffect, useMemo, useState } from 'react';
import {
    listarEspecialidades,
    listarMedicosPorEspecialidade,
    listarVagasLivres,
} from '../services/agendamentoService';

const DIAS_CURTOS = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb'];
const DIAS_LONGOS = ['domingo', 'segunda-feira', 'terça-feira', 'quarta-feira', 'quinta-feira', 'sexta-feira', 'sábado'];
const MESES_CURTOS = ['jan', 'fev', 'mar', 'abr', 'mai', 'jun', 'jul', 'ago', 'set', 'out', 'nov', 'dez'];

function obterSegundaDaSemana(dataBase) {
    const d = new Date(dataBase);
    d.setHours(12, 0, 0, 0);
    const dia = d.getDay();
    const diff = dia === 0 ? 1 : 1 - dia;
    d.setDate(d.getDate() + diff);
    return d;
}

function paraISO(dateObj) {
    return dateObj.toISOString().split('T')[0];
}

function formatarDiaMes(dataISO) {
    const d = new Date(`${dataISO}T12:00:00`);
    return `${d.getDate()} ${MESES_CURTOS[d.getMonth()]}`;
}

export default function AgendarConsultaPage() {
    const hoje = useMemo(() => {
        const d = new Date();
        d.setHours(12, 0, 0, 0);
        return d;
    }, []);

    const segundaAtual = useMemo(() => obterSegundaDaSemana(hoje), [hoje]);
    const [inicioSemana, setInicioSemana] = useState(segundaAtual);

    const [especialidades, setEspecialidades] = useState([]);
    const [medicos, setMedicos] = useState([]);
    const [especialidadeId, setEspecialidadeId] = useState('1');
    const [medicoId, setMedicoId] = useState('10');
    const [editandoPasso1, setEditandoPasso1] = useState(true);

    const [vagasPorDia, setVagasPorDia] = useState({});
    const [vagasOcupadasLocal, setVagasOcupadasLocal] = useState([]);
    const [dataSelecionada, setDataSelecionada] = useState(paraISO(segundaAtual));
    const [vagaSelecionada, setVagaSelecionada] = useState(null);
    const [carregando, setCarregando] = useState(false);

    const [toastSucesso, setToastSucesso] = useState(null);
    const [minhasConsultas, setMinhasConsultas] = useState([]);

    const diasUteisSemana = useMemo(() => {
        return Array.from({ length: 5 }, (_, idx) => {
            const d = new Date(inicioSemana);
            d.setDate(inicioSemana.getDate() + idx);
            return {
                iso: paraISO(d),
                diaCurto: DIAS_CURTOS[d.getDay()],
                diaLongo: DIAS_LONGOS[d.getDay()],
                numero: d.getDate(),
                mesCurto: MESES_CURTOS[d.getMonth()],
            };
        });
    }, [inicioSemana]);

    useEffect(() => {
        listarEspecialidades().then(setEspecialidades);
    }, []);

    useEffect(() => {
        if (!especialidadeId) {
            setMedicos([]);
            setMedicoId('');
            return;
        }
        listarMedicosPorEspecialidade(especialidadeId).then((lista) => {
            setMedicos(lista);
            if (!lista.some((m) => String(m.id) === String(medicoId))) {
                setMedicoId(lista[0] ? String(lista[0].id) : '');
            }
        });
    }, [especialidadeId]);

    useEffect(() => {
        setVagaSelecionada(null);
        if (!medicoId) {
            setVagasPorDia({});
            return;
        }

        let ativo = true;
        setCarregando(true);

        Promise.all(
            diasUteisSemana.map(async (dia) => {
                const vagas = await listarVagasLivres(medicoId, dia.iso);
                return [dia.iso, vagas];
            })
        )
            .then((pares) => {
                if (!ativo) return;
                const mapa = Object.fromEntries(pares);
                setVagasPorDia(mapa);
                if (!diasUteisSemana.some((d) => d.iso === dataSelecionada)) {
                    setDataSelecionada(diasUteisSemana[0].iso);
                }
            })
            .finally(() => {
                if (ativo) setCarregando(false);
            });

        return () => {
            ativo = false;
        };
    }, [medicoId, diasUteisSemana]);

    const especialidadeObj = especialidades.find((e) => String(e.id) === String(especialidadeId));
    const medicoObj = medicos.find((m) => String(m.id) === String(medicoId));
    const diaObj = diasUteisSemana.find((d) => d.iso === dataSelecionada) || diasUteisSemana[0];

    const vagasLivresDoDia = (vagasPorDia[dataSelecionada] || []).filter(
        (v) => !vagasOcupadasLocal.includes(v.id)
    );

    function formatarHora(isoDateTime) {
        return new Date(isoDateTime).toLocaleTimeString('pt-PT', {
            hour: '2-digit',
            minute: '2-digit',
        });
    }

    function mudarSemana(offsetSemanas) {
        const nova = new Date(inicioSemana);
        nova.setDate(inicioSemana.getDate() + offsetSemanas * 7);
        if (nova < segundaAtual) return;
        setInicioSemana(nova);
        setDataSelecionada(paraISO(nova));
    }

    function handleConfirmarMarcacao() {
        if (!vagaSelecionada || !medicoObj || !especialidadeObj) return;

        const horaInicio = formatarHora(vagaSelecionada.inicio);
        const novaConsulta = {
            id: Date.now(),
            vagaId: vagaSelecionada.id,
            especialidade: especialidadeObj.nome,
            medico: medicoObj.nome,
            local: medicoObj.local,
            dataLabel: `${diaObj.diaCurto}, ${diaObj.numero} ${diaObj.mesCurto} · ${horaInicio}`,
            estado: 'Agendada',
        };

        setVagasOcupadasLocal((prev) => [...prev, vagaSelecionada.id]);
        setMinhasConsultas((prev) => [novaConsulta, ...prev]);
        setToastSucesso(
            `Consulta marcada para ${diaObj.diaLongo}, ${diaObj.numero} ${diaObj.mesCurto}, às ${horaInicio}. Enviámos a confirmação por email.`
        );
        setVagaSelecionada(null);
    }

    const tituloSemana = `Semana de ${diasUteisSemana[0].numero} a ${diasUteisSemana[4].numero} ${diasUteisSemana[4].mesCurto}`;

    return (
        <div className="agendamento-page">
            <div className="page-heading">
                <span className="page-eyebrow">
                    01 · PORTAL DO PACIENTE
                </span>

                <div className="page-title-row">
                    <h1>04 · Marcar consulta</h1>
                    <span className="page-counter">4/19</span>
                </div>

                <p>
                    Escolha a especialidade, o dia e o horário que lhe dá mais jeito.
                </p>
            </div>

            <div className="booking-progress">
                <div className="progress-step completed">
                    <span className="step-number">✓</span>
                    <strong>Especialidade e médico</strong>
                </div>

                <div className="progress-line active"></div>

                <div className="progress-step current">
                    <span className="step-number">2</span>
                    <strong>Data e hora</strong>
                </div>

                <div className="progress-line"></div>

                <div className="progress-step pending">
                    <span className="step-number">3</span>
                    <strong>Confirmar</strong>
                </div>
            </div>

            {toastSucesso && (
                <div className="toast-sucesso" role="status" aria-live="polite">
                    <span className="toast-icon">♡</span>
                    <div className="toast-body">
                        <strong>Consulta marcada</strong>
                        <p>{toastSucesso}</p>
                    </div>
                    <button
                        type="button"
                        className="toast-close"
                        aria-label="Fechar aviso"
                        onClick={() => setToastSucesso(null)}
                    >
                        ✕
                    </button>
                </div>
            )}

            <div className="agendamento-grid">
                <div className="agendamento-steps">
                    <section className="card-panel">
                        <div className="card-header-row">
                            <h2>1. Especialidade e médico</h2>
                            {!editandoPasso1 && especialidadeObj && medicoObj && (
                                <button
                                    type="button"
                                    className="btn-link"
                                    onClick={() => setEditandoPasso1(true)}
                                >
                                    ✎ Alterar
                                </button>
                            )}
                        </div>

                        {editandoPasso1 || !especialidadeObj || !medicoObj ? (
                            <div className="passo1-form">
                                <label className="field-group">
                                    <span>Especialidade</span>
                                    <select
                                        value={especialidadeId}
                                        onChange={(e) => {
                                            setEspecialidadeId(e.target.value);
                                            setVagaSelecionada(null);
                                        }}
                                    >
                                        <option value="">Selecione a especialidade...</option>
                                        {especialidades.map((esp) => (
                                            <option key={esp.id} value={esp.id}>
                                                {esp.nome}
                                            </option>
                                        ))}
                                    </select>
                                </label>

                                <label className="field-group">
                                    <span>Médico</span>
                                    <select
                                        value={medicoId}
                                        disabled={!especialidadeId}
                                        onChange={(e) => {
                                            setMedicoId(e.target.value);
                                            setVagaSelecionada(null);
                                        }}
                                    >
                                        <option value="">Selecione o médico...</option>
                                        {medicos.map((med) => (
                                            <option key={med.id} value={med.id}>
                                                {med.nome}
                                            </option>
                                        ))}
                                    </select>
                                </label>

                                {especialidadeObj && medicoObj && (
                                    <button
                                        type="button"
                                        className="btn-secundario"
                                        onClick={() => setEditandoPasso1(false)}
                                    >
                                        Concluir seleção
                                    </button>
                                )}
                            </div>
                        ) : (
                            <div className="passo1-resumo">
                                <div>
                                    <span className="meta-label">Especialidade</span>
                                    <strong>{especialidadeObj.nome}</strong>
                                </div>
                                <div>
                                    <span className="meta-label">Médico</span>
                                    <strong>{medicoObj.nome}</strong>
                                </div>
                            </div>
                        )}
                    </section>

                    <section className="card-panel">
                        <div className="card-header-row">
                            <h2>2. Data e hora</h2>
                            <div className="semana-nav">
                                <button
                                    type="button"
                                    className="btn-icon"
                                    disabled={inicioSemana <= segundaAtual}
                                    onClick={() => mudarSemana(-1)}
                                    aria-label="Semana anterior"
                                >
                                    ‹
                                </button>
                                <span>{tituloSemana}</span>
                                <button
                                    type="button"
                                    className="btn-icon"
                                    onClick={() => mudarSemana(1)}
                                    aria-label="Semana seguinte"
                                >
                                    ›
                                </button>
                            </div>
                        </div>

                        <div className="dias-semana-grid">
                            {diasUteisSemana.map((dia) => {
                                const livres = (vagasPorDia[dia.iso] || []).filter(
                                    (v) => !vagasOcupadasLocal.includes(v.id)
                                ).length;
                                const ativo = dia.iso === dataSelecionada;

                                let badgeClasse = 'badge-vagas zero';
                                let badgeTexto = 'Sem vagas';
                                if (livres >= 3) {
                                    badgeClasse = 'badge-vagas alto';
                                    badgeTexto = `${livres} vagas`;
                                } else if (livres > 0) {
                                    badgeClasse = 'badge-vagas baixo';
                                    badgeTexto = `${livres} ${livres === 1 ? 'vaga' : 'vagas'}`;
                                }

                                return (
                                    <button
                                        key={dia.iso}
                                        type="button"
                                        className={`dia-card ${ativo ? 'ativo' : ''}`}
                                        onClick={() => {
                                            setDataSelecionada(dia.iso);
                                            setVagaSelecionada(null);
                                        }}
                                    >
                                        <span className="dia-semana">{dia.diaCurto}</span>
                                        <strong className="dia-numero">{dia.numero}</strong>
                                        <span className={badgeClasse}>• {badgeTexto}</span>
                                    </button>
                                );
                            })}
                        </div>

                        <div className="horarios-header">
                            <span>
                                Horários livres ·{' '}
                                <strong>
                                    {diaObj.diaLongo.charAt(0).toUpperCase() + diaObj.diaLongo.slice(1)},{' '}
                                    {formatarDiaMes(diaObj.iso)}
                                </strong>
                            </span>
                            <small>Atualizados agora mesmo</small>
                        </div>

                        {carregando ? (
                            <p className="estado-info">A carregar horários livres...</p>
                        ) : vagasLivresDoDia.length > 0 ? (
                            <div className="horarios-grid">
                                {vagasLivresDoDia.map((vaga) => {
                                    const selecionada = vagaSelecionada?.id === vaga.id;
                                    return (
                                        <button
                                            key={vaga.id}
                                            type="button"
                                            className={`slot-pill ${selecionada ? 'selecionada' : ''}`}
                                            onClick={() => setVagaSelecionada(vaga)}
                                        >
                                            {formatarHora(vaga.inicio)}
                                        </button>
                                    );
                                })}
                            </div>
                        ) : (
                            <div className="sem-vagas-box">
                                <strong>Sem horários disponíveis</strong>
                                <p>
                                    Não há vagas de {especialidadeObj?.nome || 'consulta'} para este dia. Escolha
                                    outras datas ou entre na lista de espera: avisamos por email assim que surgir uma
                                    vaga.
                                </p>
                                <div className="sem-vagas-acoes">
                                    <button
                                        type="button"
                                        className="btn-primario-sm"
                                        onClick={() =>
                                            alert('Inscrição na lista de espera será ligada na Tarefa 24 (CU014).')
                                        }
                                    >
                                        Entrar na lista de espera
                                    </button>
                                    <button
                                        type="button"
                                        className="btn-secundario"
                                        onClick={() => mudarSemana(1)}
                                    >
                                        Escolher outras datas
                                    </button>
                                </div>
                            </div>
                        )}
                    </section>

                    {minhasConsultas.length > 0 && (
                        <section className="card-panel">
                            <h2>Consultas agendadas nesta sessão</h2>
                            <ul className="consultas-recentes">
                                {minhasConsultas.map((c) => (
                                    <li key={c.id}>
                                        <div>
                                            <strong>{c.especialidade}</strong> — {c.medico}
                                            <span>{c.dataLabel} · {c.local}</span>
                                        </div>
                                        <span className="pill-estado">{c.estado}</span>
                                    </li>
                                ))}
                            </ul>
                        </section>
                    )}
                </div>

                <aside className="card-panel resumo-panel">
                    <h2>Resumo da marcação</h2>

                    <dl className="resumo-lista">
                        <div className="resumo-item">
                            <span className="resumo-icon">♡</span>
                            <div>
                                <dt>Especialidade</dt>
                                <dd>{especialidadeObj?.nome || '—'}</dd>
                            </div>
                        </div>

                        <div className="resumo-item">
                            <span className="resumo-icon">♧</span>
                            <div>
                                <dt>Médico</dt>
                                <dd>{medicoObj?.nome || '—'}</dd>
                            </div>
                        </div>

                        <div className="resumo-item">
                            <span className="resumo-icon">▦</span>
                            <div>
                                <dt>Data e hora</dt>
                                <dd>
                                    {vagaSelecionada
                                        ? `${diaObj.diaCurto}, ${formatarDiaMes(diaObj.iso)} · ${formatarHora(vagaSelecionada.inicio)}`
                                        : 'Selecione um horário'}
                                </dd>
                            </div>
                        </div>

                        <div className="resumo-item">
                            <span className="resumo-icon">⌖</span>
                            <div>
                                <dt>Local</dt>
                                <dd>{medicoObj?.local || '—'}</dd>
                            </div>
                        </div>
                    </dl>

                    <p className="aviso-lembrete">
                        Receberá um email de confirmação e um lembrete 24 horas antes.
                    </p>

                    <button
                        type="button"
                        className="btn-confirmar"
                        disabled={!vagaSelecionada}
                        onClick={handleConfirmarMarcacao}
                    >
                        ✓ Confirmar marcação
                    </button>
                </aside>
            </div>
        </div>
    );
}
