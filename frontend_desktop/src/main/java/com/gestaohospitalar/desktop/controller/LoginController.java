package com.gestaohospitalar.desktop.controller;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.LoginResult;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import javafx.application.Platform;

public class LoginController {

    private final ClinicoApiService apiService;
    private final Runnable onLoginSucesso;

    public LoginController(ClinicoApiService apiService, Runnable onLoginSucesso) {
        this.apiService = apiService;
        this.onLoginSucesso = onLoginSucesso;
    }

    public void autenticar(
            String email,
            String password,
            Runnable onInicio,
            Runnable onFim,
            Consumer<String> onErro
    ) {
        if (onInicio != null) {
            onInicio.run();
        }

        CompletableFuture.runAsync(() -> {
            try {
                LoginResult resultado = apiService.login(email, password);
                SessionManager.getInstance().iniciarSessao(
                        resultado.token(),
                        resultado.nome(),
                        resultado.perfil()
                );

                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onLoginSucesso != null) {
                        onLoginSucesso.run();
                    }
                });
            } catch (Exception ex) {
                String mensagem = (ex.getMessage() != null && !ex.getMessage().isBlank())
                        ? ex.getMessage()
                        : "Não foi possível iniciar sessão.";
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onErro != null) {
                        onErro.accept(mensagem);
                    }
                });
            }
        });
    }
}