package com.gestaohospitalar.desktop.service;

import com.gestaohospitalar.desktop.session.SessionManager;
import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ClinicoApiService {

    private static final String BASE_URL = System.getProperty("api.base.url", "http://localhost:8080");
    private static final String PRESCRICOES_PATH = System.getProperty("api.prescricoes.path", "/prescriptions");
    private static final String AGENDA_PATH = System.getProperty("api.agenda.path", "/slots/doctor");
    private static final String RENOVACOES_PATH = System.getProperty("api.renovacoes.path", "/prescriptions/renovacoes");
    private static final String HORARIOS_PATH = System.getProperty("api.horarios.path", "/schedules");

    private final HttpClient httpClient;

    public record LoginResult(Long userId, String token, String nome, String perfil) {}
    public record PacienteAtribuido(Long id, String nome, String numeroUtente, String estadoClinico, String quarto, boolean atribuido) {}
    public record NotaClinica(Long id, String texto, String autor, String dataHora) {}
    public record Diagnostico(Long id, String codigoCID, String descricao) {}
    public record AlertaClinicoDTO(String nivel, String titulo, String mensagem, boolean bloqueante) {}
    public record ConsultaAgenda(Long id, Long pacienteId, String hora, String pacienteNome, String processo, String tipo, String estado) {}
    public record PedidoRenovacao(Long id, Long pacienteId, String pacienteNome, String medicamento, String posologia, String estado, String resumoClinico) {}
    public record BlocoHorario(Long id, String diaSemana, String inicio, String fim, int duracaoMinutos) {}
    public record VagaDisponivel(Long id, String inicio, String fim, String estado) {}
    public record ConsultaPaciente(Long id, String dataHora, String especialidade, String medico, String estado) {}
    public record PrescricaoPaciente(Long id, String resumo, String validade, String estado) {}
    public record PerfilUtente(String nome, String email, String numeroUtente, String dataNascimento, String morada, String codigoPostal, String localidade, String telefone) {}

    public static class SessaoExpiradaException extends RuntimeException {
        public SessaoExpiradaException(String message) { super(message); }
    }

    public static class AcessoNegadoException extends RuntimeException {
        public AcessoNegadoException(String message) { super(message); }
    }

    public static class ConflitoVagaException extends RuntimeException {
        public ConflitoVagaException(String message) { super(message); }
    }

    public static class AlertaClinicoException extends RuntimeException {
        private final List<AlertaClinicoDTO> alertas;
        public AlertaClinicoException(String message, List<AlertaClinicoDTO> alertas) {
            super(message);
            this.alertas = alertas;
        }
        public List<AlertaClinicoDTO> getAlertas() { return alertas; }
    }

    public ClinicoApiService() {
        CookieManager cookieManager = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .cookieHandler(cookieManager)
                .build();
    }

    public LoginResult login(String email, String password) throws IOException, InterruptedException {
        String emailLimpo = email == null ? "" : email.trim();
        String senha = password == null ? "" : password;

        String jsonBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}",
                escapeJson(emailLimpo), escapeJson(senha));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/login"))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalArgumentException("Credenciais inválidas. Verifique os dados e tente novamente.");
        }

        String body = response.body();
        Long userId = extractJsonLong(body, "id");
        String token = extractJsonString(body, "token");
        String nome = firstNonBlank(extractJsonString(body, "nome"), extractJsonString(body, "name"), emailLimpo);
        String perfil = firstNonBlank(extractJsonString(body, "perfil"), extractJsonString(body, "role"), "CLINICO");

        return new LoginResult(userId, token, nome, perfil);
    }

    public List<PacienteAtribuido> listarPacientesAtribuidosEnfermeiro() throws IOException, InterruptedException {
        SessionManager session = exigirSessao();
        HttpResponse<String> response = sendGet(BASE_URL + "/patients", session);
        validarResposta(response, session, "Não foi possível carregar a lista de pacientes.");
        return parsePacientesJson(response.body());
    }

    public PerfilUtente obterDadosPaciente(Long pacienteId) throws IOException, InterruptedException {
        SessionManager session = exigirSessao();
        HttpResponse<String> response = sendGet(BASE_URL + "/patients/" + pacienteId, session);
        validarResposta(response, session, "Não foi possível carregar os dados do utente.");
        String body = response.body();
        return new PerfilUtente(
                firstNonBlank(extractJsonString(body, "nome"), session.getNome(), "Utente"),
                firstNonBlank(extractJsonString(body, "email"), ""),
                firstNonBlank(extractJsonString(body, "numeroUtente"), String.format("%09d", pacienteId)),
                firstNonBlank(extractJsonString(body, "dataNascimento"), "—"),
                firstNonBlank(extractJsonString(body, "morada"), ""),
                firstNonBlank(extractJsonString(body, "codigoPostal"), ""),
                firstNonBlank(extractJsonString(body, "localidade"), ""),
                firstNonBlank(extractJsonString(body, "telefone"), extractJsonString(body, "telemovel"), "")
        );
    }

    public List<NotaClinica> listarNotasClinicasPaciente(Long pacienteId) throws IOException, InterruptedException {
        if (pacienteId == null) throw new IllegalArgumentException("O ID do paciente é obrigatório.");
        SessionManager session = exigirSessao();
        HttpResponse<String> response = sendGet(BASE_URL + "/patients/" + pacienteId + "/notes", session);
        validarResposta(response, session, "Não foi possível carregar as notas clínicas do paciente.");
        return parseNotasJson(response.body());
    }

    public List<ConsultaPaciente> listarConsultasPaciente(Long pacienteId) throws IOException, InterruptedException {
        if (pacienteId == null) throw new IllegalArgumentException("O ID do paciente é obrigatório.");
        SessionManager session = exigirSessao();
        HttpResponse<String> response = sendGet(BASE_URL + "/patients/" + pacienteId + "/appointments", session);
        validarResposta(response, session, "Não foi possível carregar as consultas do utente.");
        return parseConsultasPacienteJson(response.body());
    }

    public List<PrescricaoPaciente> listarPrescricoesPaciente(Long pacienteId) throws IOException, InterruptedException {
        if (pacienteId == null) throw new IllegalArgumentException("O ID do paciente é obrigatório.");
        SessionManager session = exigirSessao();
        HttpResponse<String> response = sendGet(BASE_URL + "/patients/prescriptions/" + pacienteId, session);
        validarResposta(response, session, "Não foi possível carregar as prescrições do utente.");
        return parsePrescricoesPacienteJson(response.body());
    }

    public List<VagaDisponivel> listarVagasMedicoData(Long medicoId, String dataIso) throws IOException, InterruptedException {
        if (medicoId == null) throw new IllegalArgumentException("O ID do médico é obrigatório.");
        if (dataIso == null || dataIso.isBlank()) throw new IllegalArgumentException("A data é obrigatória.");
        SessionManager session = exigirSessao();
        HttpResponse<String> response = sendGet(BASE_URL + "/slots/doctor/" + medicoId + "/" + dataIso.trim(), session);
        validarResposta(response, session, "Não foi possível carregar as vagas disponíveis.");
        return parseVagasJson(response.body());
    }

    public String marcarConsultaPaciente(Long vagaId, Long pacienteId) throws IOException, InterruptedException {
        if (vagaId == null || pacienteId == null) throw new IllegalArgumentException("Vaga e utente são obrigatórios.");
        SessionManager session = exigirSessao();
        HttpResponse<String> response = sendJson("POST", BASE_URL + "/schedule/" + vagaId + "/" + pacienteId, "{}", session);
        validarResposta(response, session, "Não foi possível marcar a consulta.");
        return response.body();
    }

    public String cancelarConsultaPaciente(Long consultaId) throws IOException, InterruptedException {
        if (consultaId == null) throw new IllegalArgumentException("O ID da consulta é obrigatório.");
        SessionManager session = exigirSessao();
        HttpResponse<String> response = sendJson("PUT", BASE_URL + "/schedule/" + consultaId + "/cancel", "{}", session);
        validarResposta(response, session, "Não foi possível cancelar a consulta.");
        return response.body();
    }

    public String remarcarConsultaPaciente(Long consultaId, Long novaVagaId) throws IOException, InterruptedException {
        if (consultaId == null || novaVagaId == null) throw new IllegalArgumentException("Consulta e nova vaga são obrigatórias.");
        SessionManager session = exigirSessao();
        HttpResponse<String> response = sendJson(
                "PUT",
                BASE_URL + "/schedule/" + consultaId + "/reschedule/" + novaVagaId,
                "{}",
                session
        );
        validarResposta(response, session, "Não foi possível remarcar a consulta.");
        return response.body();
    }

    public NotaClinica criarNotaClinica(Long medicoId, Long pacienteId, String texto) throws IOException, InterruptedException {
        if (medicoId == null || pacienteId == null) throw new IllegalArgumentException("Os IDs de médico e paciente são obrigatórios.");
        if (texto == null || texto.isBlank()) throw new IllegalArgumentException("O texto da nota clínica não pode estar vazio.");
        SessionManager session = exigirSessao();

        String jsonBody = String.format("{\"texto\":\"%s\"}", escapeJson(texto.trim()));
        HttpResponse<String> response = sendJson("POST", BASE_URL + "/notes/" + medicoId + "/" + pacienteId, jsonBody, session);
        validarResposta(response, session, "Não foi possível criar a nota clínica.");

        String body = response.body();
        return new NotaClinica(
                extractJsonLong(body, "id"),
                firstNonBlank(extractJsonString(body, "texto"), extractJsonString(body, "conteudo"), texto.trim()),
                firstNonBlank(extractJsonString(body, "autor"), extractJsonString(body, "medicoNome"), "Médico #" + medicoId),
                firstNonBlank(extractJsonString(body, "dataHora"), extractJsonString(body, "createdAt"), extractJsonString(body, "data"), "")
        );
    }

    public NotaClinica editarNotaClinica(Long notaId, Long pacienteId, String texto) throws IOException, InterruptedException {
        if (notaId == null || pacienteId == null) throw new IllegalArgumentException("Os IDs da nota e do paciente são obrigatórios.");
        if (texto == null || texto.isBlank()) throw new IllegalArgumentException("O texto da nota clínica não pode estar vazio.");
        SessionManager session = exigirSessao();

        String jsonBody = String.format("{\"texto\":\"%s\"}", escapeJson(texto.trim()));
        HttpResponse<String> response = sendJson("PUT", BASE_URL + "/notes/" + notaId + "/" + pacienteId, jsonBody, session);
        validarResposta(response, session, "Não foi possível atualizar a nota clínica.");

        String body = response.body();
        return new NotaClinica(
                firstNonNull(extractJsonLong(body, "id"), notaId),
                firstNonBlank(extractJsonString(body, "texto"), extractJsonString(body, "conteudo"), texto.trim()),
                firstNonBlank(extractJsonString(body, "autor"), extractJsonString(body, "medicoNome"), "Clínico"),
                firstNonBlank(extractJsonString(body, "dataHora"), extractJsonString(body, "createdAt"), extractJsonString(body, "data"), "")
        );
    }

    public Diagnostico criarDiagnostico(Long medicoId, Long pacienteId, String codigoCID, String descricao)
            throws IOException, InterruptedException {
        if (medicoId == null || pacienteId == null) throw new IllegalArgumentException("Os IDs de médico e paciente são obrigatórios.");
        if (codigoCID == null || codigoCID.isBlank() || descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Preencha o código CID e a descrição do diagnóstico.");
        }
        SessionManager session = exigirSessao();

        String jsonBody = String.format("{\"codigoCID\":\"%s\",\"descricao\":\"%s\"}",
                escapeJson(codigoCID.trim()), escapeJson(descricao.trim()));
        HttpResponse<String> response = sendJson("POST", BASE_URL + "/diagnostic/" + medicoId + "/" + pacienteId, jsonBody, session);
        validarResposta(response, session, "Não foi possível registar o diagnóstico.");

        String body = response.body();
        return new Diagnostico(
                extractJsonLong(body, "id"),
                firstNonBlank(extractJsonString(body, "codigoCID"), codigoCID.trim()),
                firstNonBlank(extractJsonString(body, "descricao"), descricao.trim())
        );
    }

    public String emitirPrescricao(Long medicoId, Long consultaId, Long medicamentoId, String payloadJson)
            throws IOException, InterruptedException {
        SessionManager session = exigirSessao();
        String path = BASE_URL + PRESCRICOES_PATH + "/" + medicoId + "/" + consultaId + "/" + medicamentoId;
        HttpResponse<String> response = sendJson("POST", path, payloadJson, session);

        if (response.statusCode() == 409 && response.body() != null && !response.body().isBlank()) {
            String trimmed = response.body().trim();
            List<AlertaClinicoDTO> alertas = trimmed.startsWith("[")
                    ? parseAlertasJson(trimmed)
                    : List.of(new AlertaClinicoDTO(
                            "BLOQUEANTE",
                            "Alerta Clínico",
                            firstNonBlank(
                                    extractJsonString(trimmed, "message"),
                                    extractJsonString(trimmed, "error"),
                                    "Justificação clínica obrigatória para este medicamento."
                            ),
                            true
                    ));
            throw new AlertaClinicoException("Foram detetados alertas clínicos na prescrição.", alertas);
        }

        validarResposta(response, session, "Não foi possível emitir a prescrição.");
        return response.body();
    }

    public List<ConsultaAgenda> listarAgendaDia(Long medicoId, String dataIso) throws IOException, InterruptedException {
        SessionManager session = exigirSessao();
        String url;
        if ("/consultas/agenda".equals(AGENDA_PATH)) {
            url = BASE_URL + AGENDA_PATH + "?medicoId=" + medicoId + "&data=" + dataIso;
        } else if (AGENDA_PATH.startsWith("/slots/doctor")) {
            url = BASE_URL + AGENDA_PATH + "/" + medicoId + "/" + dataIso;
        } else {
            url = BASE_URL + AGENDA_PATH + "?medicoId=" + medicoId + "&data=" + dataIso;
        }

        HttpResponse<String> response = sendGet(url, session);
        validarResposta(response, session, "Não foi possível carregar a agenda do dia.");
        return parseAgendaJson(response.body());
    }

    public void confirmarPresencaConsulta(Long consultaId) throws IOException, InterruptedException {
        SessionManager session = exigirSessao();
        HttpResponse<String> response = sendJson("PATCH", BASE_URL + "/consultas/" + consultaId + "/presenca", "{}", session);
        validarResposta(response, session, "Não foi possível confirmar a presença.");
    }

    public List<PedidoRenovacao> listarRenovacoesPendentes() throws IOException, InterruptedException {
        SessionManager session = exigirSessao();
        HttpResponse<String> response = sendGet(BASE_URL + RENOVACOES_PATH, session);
        validarResposta(response, session, "Não foi possível carregar os pedidos de renovação.");
        return parseRenovacoesJson(response.body());
    }

    public void decidirRenovacao(Long pedidoId, boolean aprovar, String motivoRecusa) throws IOException, InterruptedException {
        if (!aprovar && (motivoRecusa == null || motivoRecusa.isBlank())) {
            throw new IllegalArgumentException("O motivo é obrigatório para recusar uma renovação.");
        }
        SessionManager session = exigirSessao();
        String acao = aprovar ? "aprovar" : "recusar";
        String body = aprovar ? "{}" : String.format("{\"motivo\":\"%s\"}", escapeJson(motivoRecusa.trim()));
        HttpResponse<String> response = sendJson("POST", BASE_URL + RENOVACOES_PATH + "/" + pedidoId + "/" + acao, body, session);
        validarResposta(response, session, "Não foi possível processar o pedido de renovação.");
    }

    public List<BlocoHorario> listarHorarios(Long medicoId) throws IOException, InterruptedException {
        SessionManager session = exigirSessao();
        String url = HORARIOS_PATH.startsWith("/schedules")
                ? BASE_URL + HORARIOS_PATH + "/doctor/" + medicoId
                : BASE_URL + HORARIOS_PATH + "?medicoId=" + medicoId;
        HttpResponse<String> response = sendGet(url, session);
        validarResposta(response, session, "Não foi possível carregar o horário de trabalho.");
        return parseHorariosJson(response.body());
    }

    public void guardarEGerarVagas(Long medicoId, String payloadJson) throws IOException, InterruptedException {
        SessionManager session = exigirSessao();
        String url = HORARIOS_PATH.startsWith("/schedules")
                ? BASE_URL + HORARIOS_PATH + "/doctor/" + medicoId
                : BASE_URL + HORARIOS_PATH + "/" + medicoId;
        HttpResponse<String> response = sendJson("POST", url, payloadJson, session);
        validarResposta(response, session, "Não foi possível guardar o horário de trabalho.");
    }

    private SessionManager exigirSessao() {
        SessionManager session = SessionManager.getInstance();
        if (!session.isAutenticado()) {
            session.expirarSessao();
            throw new SessaoExpiradaException("A sua sessão expirou. Inicie sessão novamente.");
        }
        session.renovarInatividade();
        return session;
    }

    private HttpResponse<String> sendGet(String url, SessionManager session) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .GET();
        aplicarBearerSeExistir(builder, session);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> sendJson(String method, String url, String jsonBody, SessionManager session)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .method(method, HttpRequest.BodyPublishers.ofString(jsonBody));
        aplicarBearerSeExistir(builder, session);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void aplicarBearerSeExistir(HttpRequest.Builder builder, SessionManager session) {
        String token = session.getToken();
        if (token != null && !token.isBlank() && !token.startsWith("session-")) {
            builder.header("Authorization", "Bearer " + token);
        }
    }

    private static void validarResposta(HttpResponse<String> response, SessionManager session, String mensagemErro)
            throws IOException {
        int code = response.statusCode();
        if (code == 401) {
            session.expirarSessao();
            throw new SessaoExpiradaException("A sua sessão expirou. Inicie sessão novamente.");
        }
        if (code == 403) {
            throw new AcessoNegadoException("Acesso negado: não tem permissão para esta operação.");
        }
        if (code == 409) {
            throw new ConflitoVagaException("Conflito detetado: o horário já foi ocupado ou o estado mudou.");
        }
        if (code < 200 || code >= 300) {
            throw new IOException(mensagemErro + " (HTTP " + code + ")");
        }
    }

    private static List<VagaDisponivel> parseVagasJson(String json) {
        List<VagaDisponivel> out = new ArrayList<>();
        for (String obj : splitJsonObjects(json)) {
            Long id = extractJsonLong(obj, "id");
            String inicio = firstNonBlank(extractJsonString(obj, "inicio"), extractJsonString(obj, "horaInicio"), "");
            String fim = firstNonBlank(extractJsonString(obj, "fim"), extractJsonString(obj, "horaFim"), "");
            String estado = firstNonBlank(extractJsonString(obj, "estado"), "DISPONIVEL");
            if (id != null || !inicio.isBlank()) {
                out.add(new VagaDisponivel(id, inicio, fim, estado));
            }
        }
        return out;
    }

    private static List<ConsultaPaciente> parseConsultasPacienteJson(String json) {
        List<ConsultaPaciente> out = new ArrayList<>();
        for (String obj : splitJsonObjects(json)) {
            Long id = extractJsonLong(obj, "id");
            String dataHora = firstNonBlank(
                    extractJsonString(obj, "horarioConsulta"),
                    extractJsonString(obj, "dataHora"),
                    extractJsonString(obj, "inicio"),
                    extractJsonString(obj, "data"),
                    ""
            );
            String especialidade = firstNonBlank(
                    extractJsonString(obj, "especialidade"),
                    extractJsonString(obj, "tipo"),
                    ""
            );
            String medico = firstNonBlank(
                    extractJsonString(obj, "medico"),
                    extractJsonString(obj, "medicoNome"),
                    ""
            );
            String estado = firstNonBlank(
                    extractJsonString(obj, "estado"),
                    extractJsonString(obj, "status"),
                    "AGENDADA"
            );
            if (id != null || !dataHora.isBlank()) {
                out.add(new ConsultaPaciente(id, dataHora, especialidade, medico, estado));
            }
        }
        return out;
    }

    private static List<PrescricaoPaciente> parsePrescricoesPacienteJson(String json) {
        List<PrescricaoPaciente> out = new ArrayList<>();
        for (String obj : splitJsonObjects(json)) {
            Long id = extractJsonLong(obj, "id");
            String medicamento = firstNonBlank(
                    extractJsonString(obj, "medicamento"),
                    extractJsonString(obj, "nomeMedicamento"),
                    extractJsonString(obj, "descricao"),
                    extractJsonString(obj, "observacoes")
            );
            String posologia = firstNonBlank(
                    extractJsonString(obj, "posologia"),
                    extractJsonString(obj, "dose")
            );
            String alertaMsg = extractJsonString(obj, "mensagem");
            String alertaNivel = extractJsonString(obj, "nivelAlerta");

            String resumo;
            if (medicamento != null && !medicamento.isBlank()) {
                resumo = medicamento + (posologia != null && !posologia.isBlank() ? " • " + posologia : "");
            } else if (alertaMsg != null && !alertaMsg.isBlank()) {
                resumo = "Prescrição com alerta"
                        + (alertaNivel != null && !alertaNivel.isBlank() ? " (" + alertaNivel + ")" : "")
                        + ": " + alertaMsg;
            } else {
                resumo = "Prescrição clínica";
            }

            String validade = firstNonBlank(
                    extractJsonString(obj, "validade"),
                    extractJsonString(obj, "dataEmissao"),
                    ""
            );
            String estado = firstNonBlank(extractJsonString(obj, "estado"), "ATIVA");
            if (id != null || !resumo.isBlank()) {
                out.add(new PrescricaoPaciente(id, resumo, validade, estado));
            }
        }
        return out;
    }

    private static List<PacienteAtribuido> parsePacientesJson(String json) {
        List<PacienteAtribuido> out = new ArrayList<>();
        for (String obj : splitJsonObjects(json)) {
            Long id = extractJsonLong(obj, "id");
            String nome = extractJsonString(obj, "nome");
            String utente = extractJsonString(obj, "numeroUtente");
            Boolean atribuido = extractJsonBoolean(obj, "atribuido");
            if (id != null || nome != null || utente != null) {
                out.add(new PacienteAtribuido(id, nome, utente, "Processo clínico",
                        id != null ? "Processo #" + id : "—", atribuido == null || atribuido));
            }
        }
        return out;
    }

    private static List<NotaClinica> parseNotasJson(String json) {
        List<NotaClinica> out = new ArrayList<>();
        for (String obj : splitJsonObjects(json)) {
            Long id = extractJsonLong(obj, "id");
            String texto = firstNonBlank(
                    extractJsonString(obj, "texto"),
                    extractJsonString(obj, "conteudo"),
                    extractJsonString(obj, "descricao")
            );
            String autor = firstNonBlank(
                    extractJsonString(obj, "autor"),
                    extractJsonString(obj, "medicoNome"),
                    extractJsonString(obj, "nomeMedico"),
                    "Clínico"
            );
            String dataHora = firstNonBlank(
                    extractJsonString(obj, "dataHora"),
                    extractJsonString(obj, "createdAt"),
                    extractJsonString(obj, "data"),
                    ""
            );
            if (id != null || texto != null) {
                out.add(new NotaClinica(id, texto, autor, dataHora));
            }
        }
        return out;
    }

    private static List<AlertaClinicoDTO> parseAlertasJson(String json) {
        List<AlertaClinicoDTO> out = new ArrayList<>();
        for (String obj : splitJsonObjects(json)) {
            String nivel = firstNonBlank(extractJsonString(obj, "nivel"), extractJsonString(obj, "tipo"), "AVISO");
            boolean bloqueante = "BLOQUEANTE".equalsIgnoreCase(nivel) || "GRAVE".equalsIgnoreCase(nivel)
                    || Boolean.TRUE.equals(extractJsonBoolean(obj, "bloqueante"));
            out.add(new AlertaClinicoDTO(
                    nivel,
                    firstNonBlank(extractJsonString(obj, "titulo"), nivel),
                    firstNonBlank(extractJsonString(obj, "mensagem"), extractJsonString(obj, "descricao"), ""),
                    bloqueante
            ));
        }
        return out;
    }

    private static List<ConsultaAgenda> parseAgendaJson(String json) {
        List<ConsultaAgenda> out = new ArrayList<>();
        for (String obj : splitJsonObjects(json)) {
            String hora = firstNonBlank(extractJsonString(obj, "hora"), extractJsonString(obj, "inicio"), "");
            if (hora != null && hora.contains("T")) {
                int tIndex = hora.indexOf('T');
                hora = hora.substring(tIndex + 1, Math.min(hora.length(), tIndex + 6));
            }
            out.add(new ConsultaAgenda(
                    extractJsonLong(obj, "id"),
                    extractJsonLong(obj, "pacienteId"),
                    hora,
                    firstNonBlank(extractJsonString(obj, "pacienteNome"), "Vaga livre"),
                    firstNonBlank(extractJsonString(obj, "processo"), "—"),
                    firstNonBlank(extractJsonString(obj, "tipo"), "Vaga"),
                    firstNonBlank(extractJsonString(obj, "estado"), "LIVRE")
            ));
        }
        return out;
    }

    private static List<PedidoRenovacao> parseRenovacoesJson(String json) {
        List<PedidoRenovacao> out = new ArrayList<>();
        for (String obj : splitJsonObjects(json)) {
            out.add(new PedidoRenovacao(
                    extractJsonLong(obj, "id"),
                    extractJsonLong(obj, "pacienteId"),
                    firstNonBlank(extractJsonString(obj, "pacienteNome"), ""),
                    firstNonBlank(extractJsonString(obj, "medicamento"), ""),
                    firstNonBlank(extractJsonString(obj, "posologia"), ""),
                    firstNonBlank(extractJsonString(obj, "estado"), "PENDENTE"),
                    firstNonBlank(extractJsonString(obj, "resumoClinico"), "")
            ));
        }
        return out;
    }

    private static List<BlocoHorario> parseHorariosJson(String json) {
        List<BlocoHorario> out = new ArrayList<>();
        for (String obj : splitJsonObjects(json)) {
            Long dur = firstNonNull(
                    extractJsonLong(obj, "duracaoConsulta"),
                    extractJsonLong(obj, "duracaoMinutos")
            );
            out.add(new BlocoHorario(
                    extractJsonLong(obj, "id"),
                    firstNonBlank(extractJsonString(obj, "diaSemana"), "MONDAY"),
                    firstNonBlank(extractJsonString(obj, "horaInicio"), extractJsonString(obj, "inicio"), "09:00"),
                    firstNonBlank(extractJsonString(obj, "horaFim"), extractJsonString(obj, "fim"), "12:00"),
                    dur != null ? dur.intValue() : 30
            ));
        }
        return out;
    }

    private static String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }

    private static Long firstNonNull(Long a, Long b) { return a != null ? a : b; }

    private static List<String> splitJsonObjects(String json) {
        List<String> objects = new ArrayList<>();
        if (json == null || json.isBlank()) return objects;
        int depth = 0, start = -1;
        boolean inString = false, escaped = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) { escaped = false; continue; }
            if (c == '\\') { escaped = true; continue; }
            if (c == '"') { inString = !inString; continue; }
            if (inString) continue;
            if (c == '{') { if (depth == 0) start = i; depth++; }
            else if (c == '}') {
                depth--;
                if (depth == 0 && start >= 0) { objects.add(json.substring(start, i + 1)); start = -1; }
            }
        }
        return objects;
    }

    private static Long extractJsonLong(String json, String key) {
        if (json == null) return null;
        String pattern = "\"" + key + "\"";
        int keyIndex = json.indexOf(pattern);
        if (keyIndex < 0) return null;
        int colon = json.indexOf(":", keyIndex + pattern.length());
        if (colon < 0) return null;
        int i = colon + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        int start = i;
        while (i < json.length() && (Character.isDigit(json.charAt(i)) || json.charAt(i) == '-')) i++;
        if (start == i) return null;
        try { return Long.parseLong(json.substring(start, i)); } catch (NumberFormatException e) { return null; }
    }

    private static Boolean extractJsonBoolean(String json, String key) {
        if (json == null) return null;
        String pattern = "\"" + key + "\"";
        int keyIndex = json.indexOf(pattern);
        if (keyIndex < 0) return null;
        int colon = json.indexOf(":", keyIndex + pattern.length());
        if (colon < 0) return null;
        String tail = json.substring(colon + 1).trim();
        if (tail.startsWith("true")) return true;
        if (tail.startsWith("false")) return false;
        return null;
    }

    private static String extractJsonString(String json, String key) {
        if (json == null) return null;
        String pattern = "\"" + key + "\"";
        int keyIndex = json.indexOf(pattern);
        if (keyIndex < 0) return null;
        int colon = json.indexOf(":", keyIndex + pattern.length());
        if (colon < 0) return null;
        int i = colon + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        if (i >= json.length() || json.startsWith("null", i) || json.charAt(i) != '"') return null;
        int end = json.indexOf("\"", i + 1);
        return end < 0 ? null : json.substring(i + 1, end);
    }
}