package com.gestaohospitalar.desktop.service;

import com.gestaohospitalar.desktop.session.SessionManager;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ClinicoApiService {

    private static final String BASE_URL = System.getProperty("api.base.url", "http://localhost:8080");
    private static final boolean USE_MOCK = false; // Muda para false quando for para usar a API real

    private final HttpClient httpClient;

    public record LoginResult(String token, String nome, String perfil) {
    }

    public record PacienteAtribuido(Long id, String nome, String numeroUtente, String estadoClinico, String quarto) {
    }

    public record NotaClinica(Long id, String texto, String autor, String dataHora) {
    }

    public record Diagnostico(Long id, String codigoCID, String descricao) {
    }

    public static class SessaoExpiradaException extends RuntimeException {
        public SessaoExpiradaException(String message) {
            super(message);
        }
    }

    public static class AcessoNegadoException extends RuntimeException {
        public AcessoNegadoException(String message) {
            super(message);
        }
    }

    public ClinicoApiService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public LoginResult login(String email, String password) throws IOException, InterruptedException {
        String emailLimpo = email == null ? "" : email.trim();
        String senha = password == null ? "" : password;

        if (USE_MOCK) {
            Thread.sleep(200);
            if ("enfermeiro@hospital.pt".equalsIgnoreCase(emailLimpo) && "123456".equals(senha)) {
                return new LoginResult("mock-token-clinico-123", "Enf. Ricardo Sousa", "ENFERMEIRO");
            }
            if ("semacesso@hospital.pt".equalsIgnoreCase(emailLimpo) && "123456".equals(senha)) {
                return new LoginResult("mock-token-sem-permissao", "Utilizador Sem Permissão", "OUTRO");
            }
            throw new IllegalArgumentException("Credenciais inválidas. Verifique os dados e tente novamente.");
        }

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
        String token = extractJsonString(body, "token");
        String nome = extractJsonString(body, "nome");
        if (nome == null || nome.isBlank()) {
            nome = extractJsonString(body, "name");
        }
        String perfil = extractJsonString(body, "perfil");
        if (perfil == null || perfil.isBlank()) {
            perfil = extractJsonString(body, "role");
        }

        String tokenEfetivo = (token != null && !token.isBlank())
                ? token
                : "session-" + Math.abs(emailLimpo.hashCode());

        return new LoginResult(
                tokenEfetivo,
                nome != null && !nome.isBlank() ? nome : emailLimpo,
                perfil != null && !perfil.isBlank() ? perfil : "CLINICO"
        );
    }

    public List<PacienteAtribuido> listarPacientesAtribuidosEnfermeiro() throws IOException, InterruptedException {
        SessionManager session = SessionManager.getInstance();
        if (!session.isAutenticado()) {
            session.expirarSessao();
            throw new SessaoExpiradaException("A sua sessão expirou. Inicie sessão novamente.");
        }

        session.renovarInatividade();

        if (USE_MOCK) {
            Thread.sleep(200);
            if (!session.temPerfil("ENFERMEIRO")) {
                throw new AcessoNegadoException("Acesso negado: não tem permissão para consultar a lista de pacientes atribuídos.");
            }
            return List.of(
                    new PacienteAtribuido(101L, "Maria Ferreira", "123456789", "Processo clínico", "Registo #101"),
                    new PacienteAtribuido(102L, "António Silva", "987654321", "Processo clínico", "Registo #102"),
                    new PacienteAtribuido(103L, "Carla Mendes", "456789123", "Processo clínico", "Registo #103")
            );
        }

        HttpRequest request = autenticarGet(URI.create(BASE_URL + "/patients"), session);
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        validarResposta(response, session, "Não foi possível carregar a lista de pacientes.");
        return parsePacientesJson(response.body());
    }

    public List<NotaClinica> listarNotasClinicasPaciente(Long pacienteId) throws IOException, InterruptedException {
        if (pacienteId == null) {
            throw new IllegalArgumentException("O ID do paciente é obrigatório.");
        }

        SessionManager session = SessionManager.getInstance();
        if (!session.isAutenticado()) {
            session.expirarSessao();
            throw new SessaoExpiradaException("A sua sessão expirou. Inicie sessão novamente.");
        }

        session.renovarInatividade();

        if (USE_MOCK) {
            Thread.sleep(150);
            return List.of(
                    new NotaClinica(1L, "Observação clínica inicial registada.", "Equipa Clínica", "Hoje")
            );
        }

        HttpRequest request = autenticarGet(URI.create(BASE_URL + "/patients/" + pacienteId + "/notes"), session);
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        validarResposta(response, session, "Não foi possível carregar as notas clínicas do paciente.");
        return parseNotasJson(response.body());
    }

    public NotaClinica criarNotaClinica(Long medicoId, Long pacienteId, String texto) throws IOException, InterruptedException {
        if (medicoId == null || pacienteId == null) {
            throw new IllegalArgumentException("Os IDs de médico e paciente são obrigatórios.");
        }
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O texto da nota clínica não pode estar vazio.");
        }

        SessionManager session = SessionManager.getInstance();
        if (!session.isAutenticado()) {
            session.expirarSessao();
            throw new SessaoExpiradaException("A sua sessão expirou. Inicie sessão novamente.");
        }

        session.renovarInatividade();

        if (USE_MOCK) {
            Thread.sleep(150);
            return new NotaClinica(99L, texto.trim(), "Médico #" + medicoId, "Agora");
        }

        String jsonBody = String.format("{\"texto\":\"%s\"}", escapeJson(texto.trim()));

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/notes/" + medicoId + "/" + pacienteId))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody));

        if (session.getToken() != null && !session.getToken().isBlank() && !session.getToken().startsWith("session-")) {
            builder.header("Authorization", "Bearer " + session.getToken());
        }

        HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        validarResposta(response, session, "Não foi possível criar a nota clínica.");

        String body = response.body();
        Long id = extractJsonLong(body, "id");
        String textoResposta = extractJsonString(body, "texto");
        String autor = extractJsonString(body, "autor");
        String dataHora = extractJsonString(body, "dataHora");

        return new NotaClinica(
                id,
                textoResposta != null ? textoResposta : texto.trim(),
                autor != null ? autor : "Médico #" + medicoId,
                dataHora != null ? dataHora : ""
        );
    }

    public NotaClinica editarNotaClinica(Long notaId, Long pacienteId, String texto) throws IOException, InterruptedException {
        if (notaId == null || pacienteId == null) {
            throw new IllegalArgumentException("Os IDs da nota e do paciente são obrigatórios.");
        }
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O texto da nota clínica não pode estar vazio.");
        }

        SessionManager session = SessionManager.getInstance();
        if (!session.isAutenticado()) {
            session.expirarSessao();
            throw new SessaoExpiradaException("A sua sessão expirou. Inicie sessão novamente.");
        }

        session.renovarInatividade();

        if (USE_MOCK) {
            Thread.sleep(150);
            return new NotaClinica(notaId, texto.trim(), "Editado", "Agora");
        }

        String jsonBody = String.format("{\"texto\":\"%s\"}", escapeJson(texto.trim()));

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/notes/" + notaId + "/" + pacienteId))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody));

        if (session.getToken() != null && !session.getToken().isBlank() && !session.getToken().startsWith("session-")) {
            builder.header("Authorization", "Bearer " + session.getToken());
        }

        HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        validarResposta(response, session, "Não foi possível atualizar a nota clínica.");

        String body = response.body();
        Long idResp = extractJsonLong(body, "id");
        String textoResp = extractJsonString(body, "texto");
        String autor = extractJsonString(body, "autor");
        String dataHora = extractJsonString(body, "dataHora");

        return new NotaClinica(
                idResp != null ? idResp : notaId,
                textoResp != null ? textoResp : texto.trim(),
                autor != null ? autor : "Clínico",
                dataHora != null ? dataHora : ""
        );
    }

    public Diagnostico criarDiagnostico(Long medicoId, Long pacienteId, String codigoCID, String descricao)
            throws IOException, InterruptedException {
        if (medicoId == null || pacienteId == null) {
            throw new IllegalArgumentException("Os IDs de médico e paciente são obrigatórios.");
        }
        if (codigoCID == null || codigoCID.isBlank() || descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Preencha o código CID e a descrição do diagnóstico.");
        }

        SessionManager session = SessionManager.getInstance();
        if (!session.isAutenticado()) {
            session.expirarSessao();
            throw new SessaoExpiradaException("A sua sessão expirou. Inicie sessão novamente.");
        }

        session.renovarInatividade();

        if (USE_MOCK) {
            Thread.sleep(150);
            return new Diagnostico(1L, codigoCID.trim().toUpperCase(), descricao.trim());
        }

        String jsonBody = String.format("{\"codigoCID\":\"%s\",\"descricao\":\"%s\"}",
                escapeJson(codigoCID.trim()), escapeJson(descricao.trim()));

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/diagnostic/" + medicoId + "/" + pacienteId))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody));

        if (session.getToken() != null && !session.getToken().isBlank() && !session.getToken().startsWith("session-")) {
            builder.header("Authorization", "Bearer " + session.getToken());
        }

        HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        validarResposta(response, session, "Não foi possível registar o diagnóstico.");

        String body = response.body();
        Long id = extractJsonLong(body, "id");
        String cidResp = extractJsonString(body, "codigoCID");
        String descResp = extractJsonString(body, "descricao");

        return new Diagnostico(
                id,
                cidResp != null ? cidResp : codigoCID.trim(),
                descResp != null ? descResp : descricao.trim()
        );
    }

    private static HttpRequest autenticarGet(URI uri, SessionManager session) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(uri)
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .GET();

        if (session.getToken() != null && !session.getToken().isBlank() && !session.getToken().startsWith("session-")) {
            builder.header("Authorization", "Bearer " + session.getToken());
        }

        return builder.build();
    }

    private static void validarResposta(HttpResponse<String> response, SessionManager session, String mensagemErro)
            throws IOException {
        if (response.statusCode() == 401) {
            session.expirarSessao();
            throw new SessaoExpiradaException("A sua sessão expirou. Inicie sessão novamente.");
        }
        if (response.statusCode() == 403) {
            throw new AcessoNegadoException("Acesso negado: não tem permissão para esta operação.");
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException(mensagemErro);
        }
    }

    private static List<PacienteAtribuido> parsePacientesJson(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }

        List<String> objetos = splitJsonObjects(json);
        List<PacienteAtribuido> resultado = new ArrayList<>();

        for (String obj : objetos) {
            Long id = extractJsonLong(obj, "id");
            String nome = extractJsonString(obj, "nome");
            String numeroUtente = extractJsonString(obj, "numeroUtente");

            if (id != null || nome != null || numeroUtente != null) {
                String registo = id != null ? "Processo #" + id : "—";
                resultado.add(new PacienteAtribuido(
                        id,
                        nome,
                        numeroUtente,
                        "Processo clínico",
                        registo
                ));
            }
        }

        return resultado;
    }

    private static List<NotaClinica> parseNotasJson(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }

        List<String> objetos = splitJsonObjects(json);
        List<NotaClinica> resultado = new ArrayList<>();

        for (String obj : objetos) {
            Long id = extractJsonLong(obj, "id");
            String texto = extractJsonString(obj, "texto");
            String autor = extractJsonString(obj, "autor");
            String dataHora = extractJsonString(obj, "dataHora");

            if (id != null || texto != null) {
                resultado.add(new NotaClinica(id, texto, autor, dataHora));
            }
        }

        return resultado;
    }

    private static List<String> splitJsonObjects(String json) {
        List<String> objects = new ArrayList<>();
        int depth = 0;
        int start = -1;
        boolean inString = false;
        boolean escaped = false;

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);

            if (escaped) {
                escaped = false;
                continue;
            }
            if (c == '\\') {
                escaped = true;
                continue;
            }
            if (c == '"') {
                inString = !inString;
                continue;
            }
            if (inString) {
                continue;
            }

            if (c == '{') {
                if (depth == 0) {
                    start = i;
                }
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start >= 0) {
                    objects.add(json.substring(start, i + 1));
                    start = -1;
                }
            }
        }

        return objects;
    }

    private static Long extractJsonLong(String json, String key) {
        if (json == null) return null;
        String pattern = "\"" + key + "\"";
        int keyIndex = json.indexOf(pattern);
        if (keyIndex < 0) return null;
        int colonIndex = json.indexOf(":", keyIndex + pattern.length());
        if (colonIndex < 0) return null;

        int i = colonIndex + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) {
            i++;
        }

        int start = i;
        while (i < json.length() && (Character.isDigit(json.charAt(i)) || json.charAt(i) == '-')) {
            i++;
        }

        if (start == i) return null;
        try {
            return Long.parseLong(json.substring(start, i));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String extractJsonString(String json, String key) {
        if (json == null) return null;
        String pattern = "\"" + key + "\"";
        int keyIndex = json.indexOf(pattern);
        if (keyIndex < 0) return null;
        int colonIndex = json.indexOf(":", keyIndex + pattern.length());
        if (colonIndex < 0) return null;

        int i = colonIndex + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) {
            i++;
        }

        if (i < json.length() && json.startsWith("null", i)) {
            return null;
        }

        if (i >= json.length() || json.charAt(i) != '"') {
            return null;
        }

        int firstQuote = i;
        int secondQuote = json.indexOf("\"", firstQuote + 1);
        if (secondQuote < 0) return null;
        return json.substring(firstQuote + 1, secondQuote);
    }
}