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
            if (onSessaoExpirada != null) {
                Platform.runLater(onSessaoExpirada);
            }
            return;
        }

        if (onStartLoading != null) {
            onStartLoading.run();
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
            onSuccess.accept(task.getValue());
        });

        task.setOnFailed(event -> {
            if (onStopLoading != null) {
                onStopLoading.run();
            }
            Throwable ex = task.getException();
            if (ex instanceof SessaoExpiradaException) {
                if (onSessaoExpirada != null) {
                    Platform.runLater(onSessaoExpirada);
                }
            } else if (ex instanceof AcessoNegadoException) {
                onAcessoNegado.accept(ex.getMessage());
            } else {
                onErroGeral.accept("Não foi possível carregar a lista de pacientes atribuídos.");
            }
        });

        Thread worker = new Thread(task, "pacientes-enfermeiro-thread");
        worker.setDaemon(true);
        worker.start();
    }

    public void logout() {
        SessionManager.getInstance().terminarSessao();
        if (onSessaoExpirada != null) {
            Platform.runLater(onSessaoExpirada);
        }
    }
}