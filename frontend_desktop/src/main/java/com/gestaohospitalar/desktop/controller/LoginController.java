package com.gestaohospitalar.desktop.controller;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.LoginResult;
import com.gestaohospitalar.desktop.session.SessionManager;
import javafx.application.Platform;
import javafx.concurrent.Task;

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
            java.util.function.Consumer<String> onError
    ) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            onError.accept(MENSAGEM_ERRO_GENERICA);
            return;
        }

        if (onStartLoading != null) {
            onStartLoading.run();
        }

        Task<LoginResult> task = new Task<>() {
            @Override
            protected LoginResult call() throws Exception {
                return apiService.login(email, password);
            }
        };

        task.setOnSucceeded(event -> {
            if (onStopLoading != null) {
                onStopLoading.run();
            }
            LoginResult result = task.getValue();
            SessionManager.getInstance().iniciarSessao(result.token(), result.nome(), result.perfil());
            if (onLoginSucesso != null) {
                Platform.runLater(onLoginSucesso);
            }
        });

        task.setOnFailed(event -> {
            if (onStopLoading != null) {
                onStopLoading.run();
            }
            onError.accept(MENSAGEM_ERRO_GENERICA);
        });

        Thread worker = new Thread(task, "login-clinico-thread");
        worker.setDaemon(true);
        worker.start();
    }
}