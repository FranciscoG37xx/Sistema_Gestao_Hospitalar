package com.gestaohospitalar.desktop.service;

import com.gestaohospitalar.desktop.session.SessionManager;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class ClinicoApiService {

    private static final String BASE_URL = System.getProperty("api.base.url", "http://localhost:8080");
    private static final boolean USE_MOCK = true; // Muda para false quando ligares aos endpoints reais

    private final HttpClient httpClient;

    public record LoginResult(String token, String nome, String perfil) {
    }

    public record PacienteAtribuido(Long id, String nome, String numeroUtente, String estadoClinico, String quarto) {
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
                .uri(URI.create(BASE_URL + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalArgumentException("Credenciais inválidas. Verifique os dados e tente novamente.");
        }

        String token = extractJsonString(response.body(), "token");
        String nome = extractJsonString(response.body(), "nome");
        String perfil = extractJsonString(response.body(), "perfil");

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Credenciais inválidas. Verifique os dados e tente novamente.");
        }

        return new LoginResult(
                token,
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
                    new PacienteAtribuido(101L, "Maria Ferreira", "123456789", "Estável", "Enf. A - Cama 02"),
                    new PacienteAtribuido(102L, "António Silva", "987654321", "Em observação", "Enf. A - Cama 05"),
                    new PacienteAtribuido(103L, "Carla Mendes", "456789123", "Estável", "Enf. B - Cama 01")
            );
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/enfermagem/pacientes"))
                .header("Authorization", "Bearer " + session.getToken())
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 401) {
            session.expirarSessao();
            throw new SessaoExpiradaException("A sua sessão expirou. Inicie sessão novamente.");
        }

        if (response.statusCode() == 403) {
            throw new AcessoNegadoException("Acesso negado: não tem permissão para consultar esta lista.");
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Não foi possível carregar a lista de pacientes atribuídos.");
        }

        return List.of();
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
        if (keyIndex < 0 || colonIndex < 0) return null;
        int firstQuote = json.indexOf("\"", colonIndex + 1);
        if (firstQuote < 0) return null;
        int secondQuote = json.indexOf("\"", firstQuote + 1);
        if (secondQuote < 0) return null;
        return json.substring(firstQuote + 1, secondQuote);
    }
}