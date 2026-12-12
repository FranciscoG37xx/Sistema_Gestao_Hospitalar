package com.gestaohospitalar.desktop.controller;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.AcessoNegadoException;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PacienteAtribuido;
import com.gestaohospitalar.desktop.service.ClinicoApiService.SessaoExpiradaException;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.util.List;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.concurrent.Task;

public class PacientesEnfermeiroController {

    private static final String MENSAGEM_ACESSO_NEGADO_PADRAO =
            "Acesso negado: não tem permissão para aceder a esta lista de pacientes.";
    private static final String MENSAGEM_ERRO_GERAL =
            "Não foi possível carregar a lista de pacientes atribuídos.";

    private final ClinicoApiService apiService;
    private final Runnable onSessaoExpirada;

    public PacientesEnfermeiroController(ClinicoApiService apiService, Runnable onSessaoExpirada) {
        this.apiService = apiService;
        this.onSessaoExpirada = onSessaoExpirada;
    }

    public void carregarPacientes(
            Runnable onStartLoading,
            Runnable onStopLoading,
            Consumer<List<PacienteAtribuido>> onSuccess,
            Consumer<String> onAcessoNegado,
            Consumer<String> onErroGeral
    ) {
        if (!SessionManager.getInstance().isAutenticado()) {
            SessionManager.getInstance().expirarSessao();
            notificarSessaoExpirada();
            return;
        }

        if (onStartLoading != null) {
            Platform.runLater(onStartLoading);
        }

        Task<List<PacienteAtribuido>> task = new Task<>() {
            @Override
            protected List<PacienteAtribuido> call() throws Exception {
                return apiService.listarPacientesAtribuidosEnfermeiro();
            }
        };

        task.setOnSucceeded(event -> {
            if (onStopLoading != null) {
                onStopLoading.run();
            }
            if (onSuccess != null) {
                Platform.runLater(() -> onSuccess.accept(task.getValue()));
            }
        });

        task.setOnFailed(event -> {
            if (onStopLoading != null) {
                onStopLoading.run();
            }
            Throwable ex = task.getException();
            if (ex instanceof SessaoExpiradaException) {
                notificarSessaoExpirada();
            } else if (ex instanceof AcessoNegadoException) {
                String msg = (ex.getMessage() == null || ex.getMessage().isBlank())
                        ? MENSAGEM_ACESSO_NEGADO_PADRAO
                        : ex.getMessage();
                if (onAcessoNegado != null) {
                    Platform.runLater(() -> onAcessoNegado.accept(msg));
                }
            } else {
                if (onErroGeral != null) {
                    Platform.runLater(() -> onErroGeral.accept(MENSAGEM_ERRO_GERAL));
                }
            }
        });

        Thread worker = new Thread(task, "pacientes-enfermeiro-thread");
        worker.setDaemon(true);
        worker.start();
    }

    public void logout() {
        SessionManager.getInstance().terminarSessao();
        notificarSessaoExpirada();
    }

    private void notificarSessaoExpirada() {
        if (onSessaoExpirada != null) {
            Platform.runLater(onSessaoExpirada);
        }
    }
}