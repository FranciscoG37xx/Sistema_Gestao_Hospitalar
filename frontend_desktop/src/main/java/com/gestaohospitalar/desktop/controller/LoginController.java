package com.gestaohospitalar.desktop.controller;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.LoginResult;
import com.gestaohospitalar.desktop.session.SessionManager;
import javafx.application.Platform;
import javafx.concurrent.Task;

import java.util.function.Consumer;

public class LoginController {

    private static final String MENSAGEM_ERRO_GENERICA =
            "Credenciais inválidas. Verifique os dados e tente novamente.";

    private final ClinicoApiService apiService;
    private final Runnable onLoginSucesso;

    public LoginController(ClinicoApiService apiService, Runnable onLoginSucesso) {
        this.apiService = apiService;
        this.onLoginSucesso = onLoginSucesso;
    }

    public void autenticar(
            String email,
            String password,
            Runnable onStartLoading,
            Runnable onStopLoading,
            Consumer<String> onError
    ) {
        String emailLimpo = email == null ? "" : email.trim();
        if (emailLimpo.isBlank() || password == null || password.isBlank()) {
            notificarErro(onError, MENSAGEM_ERRO_GENERICA);
            return;
        }

        if (onStartLoading != null) {
            Platform.runLater(onStartLoading);
        }

        Task<LoginResult> task = new Task<>() {
            @Override
            protected LoginResult call() throws Exception {
                return apiService.login(emailLimpo, password);
            }
        };

        task.setOnSucceeded(event -> {
            if (onStopLoading != null) {
                onStopLoading.run();
            }
            LoginResult result = task.getValue();
            if (result == null) {
                notificarErro(onError, MENSAGEM_ERRO_GENERICA);
                return;
            }
            SessionManager.getInstance().iniciarSessao(result.token(), result.nome(), result.perfil());
            if (onLoginSucesso != null) {
                Platform.runLater(onLoginSucesso);
            }
        });

        task.setOnFailed(event -> {
            if (onStopLoading != null) {
                onStopLoading.run();
            }
            notificarErro(onError, MENSAGEM_ERRO_GENERICA);
        });

        Thread worker = new Thread(task, "login-clinico-thread");
        worker.setDaemon(true);
        worker.start();
    }

    private void notificarErro(Consumer<String> onError, String mensagem) {
        if (onError != null) {
            Platform.runLater(() -> onError.accept(mensagem));
        }
    }
}