import { useCallback, useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import {
  cancelarConsulta,
  listarHorariosLivres,
  listarMinhasConsultas,
  remarcarConsulta,
} from "../services/consultasService";

function formatarDataHora(isoString) {
  const data = new Date(isoString);
  if (Number.isNaN(data.getTime())) return isoString;
  return data.toLocaleString("pt-PT", {
    dateStyle: "short",
    timeStyle: "short",
  });
}

function isConsultaFutura(consulta) {
  const agora = new Date();
  const dataConsulta = new Date(consulta.dataHora);
  const estadosBloqueados = ["REALIZADA", "CANCELADA", "FALTOU"];
  return !estadosBloqueados.includes(consulta.estado) && dataConsulta > agora;
}

export default function MinhasConsultasPage() {
  const { token, limparSessao } = useAuth();
  const [consultas, setConsultas] = useState([]);
  const [loading, setLoading] = useState(true);
  const [erro, setErro] = useState("");
  const [mensagem, setMensagem] = useState("");

  // Estado da remarcação
  const [consultaARemarcar, setConsultaARemarcar] = useState(null);
  const [horariosLivres, setHorariosLivres] = useState([]);
  const [novoHorario, setNovoHorario] = useState("");
  const [aGuardar, setAGuardar] = useState(false);

  const carregarConsultas = useCallback(async () => {
    setLoading(true);
    setErro("");
    try {
      const lista = await listarMinhasConsultas(token);
      setConsultas(lista);
    } catch (err) {
      if (err.code === "SESSION_EXPIRED") {
        limparSessao(true);
        return;
      }
      setErro(err.message || "Erro ao carregar consultas.");
    } finally {
      setLoading(false);
    }
  }, [token, limparSessao]);

  useEffect(() => {
    carregarConsultas();
  }, [carregarConsultas]);

  async function handleCancelar(consulta) {
    setMensagem("");
    setErro("");

    if (!isConsultaFutura(consulta)) {
      setErro("As consultas já realizadas ou canceladas não podem ser alteradas.");
      return;
    }

    const confirmou = window.confirm(
      `Tem a certeza de que pretende cancelar a consulta de ${formatarDataHora(consulta.dataHora)} com ${consulta.medico}?`
    );
    if (!confirmou) return;

    try {
      await cancelarConsulta(token, consulta.id);
      setMensagem("Consulta cancelada com sucesso. A vaga foi libertada.");
      await carregarConsultas();
    } catch (err) {
      if (err.code === "SESSION_EXPIRED") {
        limparSessao(true);
        return;
      }
      setErro(err.message || "Não foi possível cancelar a consulta.");
    }
  }

  async function abrirRemarcacao(consulta) {
    setMensagem("");
    setErro("");

    if (!isConsultaFutura(consulta)) {
      setErro("As consultas já realizadas ou canceladas não podem ser alteradas.");
      return;
    }

    setConsultaARemarcar(consulta);
    setNovoHorario("");
    setHorariosLivres([]);

    try {
      const vagas = await listarHorariosLivres(token, consulta.medico);
      setHorariosLivres(vagas);
      if (vagas.length > 0) {
        setNovoHorario(vagas[0]);
      }
    } catch (err) {
      if (err.code === "SESSION_EXPIRED") {
        limparSessao(true);
        return;
      }
      setErro(err.message || "Erro ao obter horários disponíveis.");
    }
  }

  async function confirmarRemarcacao(e) {
    e.preventDefault();
    if (!consultaARemarcar || !novoHorario) return;

    setAGuardar(true);
    setErro("");
    setMensagem("");

    try {
      await remarcarConsulta(token, consultaARemarcar.id, novoHorario);
      setMensagem("Consulta remarcada com sucesso.");
      setConsultaARemarcar(null);
      await carregarConsultas();
    } catch (err) {
      if (err.code === "SESSION_EXPIRED") {
        limparSessao(true);
        return;
      }
      setErro(err.message || "Não foi possível remarcar a consulta.");
    } finally {
      setAGuardar(false);
    }
  }

  return (
    <section>
      <h3>As minhas consultas</h3>

      {mensagem && (
        <p role="status" style={{ color: "#15803d", marginBottom: "0.75rem" }}>
          {mensagem}
        </p>
      )}

      {erro && (
        <p role="alert" style={{ color: "#b91c1c", marginBottom: "0.75rem" }}>
          {erro}
        </p>
      )}

      {loading ? (
        <p>A carregar consultas...</p>
      ) : consultas.length === 0 ? (
        <p>Ainda não tem consultas registadas.</p>
      ) : (
        <ul style={{ listStyle: "none", padding: 0, display: "grid", gap: "0.75rem" }}>
          {consultas.map((consulta) => {
            const podeAlterar = isConsultaFutura(consulta);

            return (
              <li
                key={consulta.id}
                style={{
                  border: "1px solid #d1d5db",
                  borderRadius: "6px",
                  padding: "0.9rem",
                  display: "flex",
                  justifyContent: "space-between",
                  alignItems: "center",
                  gap: "1rem",
                  flexWrap: "wrap",
                }}
              >
                <div>
                  <strong>{formatarDataHora(consulta.dataHora)}</strong> — {consulta.medico} (
                  {consulta.especialidade})
                  <div>
                    Estado: <strong>{consulta.estado}</strong>
                    {!podeAlterar && (
                      <span style={{ marginLeft: "0.5rem", fontSize: "0.9rem" }}>
                        (Consultas realizadas ou canceladas não podem ser alteradas)
                      </span>
                    )}
                  </div>
                </div>

                <div style={{ display: "flex", gap: "0.5rem" }}>
                  <button
                    type="button"
                    disabled={!podeAlterar}
                    onClick={() => abrirRemarcacao(consulta)}
                  >
                    Remarcar
                  </button>
                  <button
                    type="button"
                    disabled={!podeAlterar}
                    onClick={() => handleCancelar(consulta)}
                  >
                    Cancelar
                  </button>
                </div>
              </li>
            );
          })}
        </ul>
      )}

      {consultaARemarcar && (
        <form
          onSubmit={confirmarRemarcacao}
          style={{
            marginTop: "1.25rem",
            padding: "1rem",
            border: "1px solid #2563eb",
            borderRadius: "6px",
          }}
        >
          <h4>
            Remarcar consulta — {consultaARemarcar.medico} ({consultaARemarcar.especialidade})
          </h4>
          <p>Horário atual: {formatarDataHora(consultaARemarcar.dataHora)}</p>

          {horariosLivres.length === 0 ? (
            <p>Sem horários livres disponíveis para este médico neste momento.</p>
          ) : (
            <div style={{ marginBottom: "0.75rem" }}>
              <label htmlFor="novoHorario" style={{ display: "block", marginBottom: "0.25rem" }}>
                Escolha um novo horário livre:
              </label>
              <select
                id="novoHorario"
                value={novoHorario}
                onChange={(e) => setNovoHorario(e.target.value)}
                disabled={aGuardar}
                style={{ padding: "0.45rem" }}
              >
                {horariosLivres.map((slot) => (
                  <option key={slot} value={slot}>
                    {formatarDataHora(slot)}
                  </option>
                ))}
              </select>
            </div>
          )}

          <div style={{ display: "flex", gap: "0.5rem" }}>
            <button type="submit" disabled={aGuardar || horariosLivres.length === 0}>
              {aGuardar ? "A guardar..." : "Confirmar remarcação"}
            </button>
            <button
              type="button"
              disabled={aGuardar}
              onClick={() => setConsultaARemarcar(null)}
            >
              Fechar
            </button>
          </div>
        </form>
      )}
    </section>
  );
}