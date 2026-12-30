package com.gestaohospitalar.desktop.controller;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.LoginResult;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.util.function.Consumer;

public class LoginController {

    private final ClinicoApiService apiService;
    private final Runnable onLoginSucesso;

    public LoginController(ClinicoApiService apiService, Runnable onLoginSucesso) {
        this.apiService = apiService;
        this.onLoginSucesso = onLoginSucesso;
    }

    public void autenticar(String email, String password,
                           Runnable onStart,
                           Runnable onFinish,
                           Consumer<String> onErro) {
        if (onStart != null) onStart.run();
        try {
            LoginResult res = apiService.login(email, password);
            SessionManager.getInstance().iniciarSessao(
                    res.userId(),
                    res.token(),
                    res.nome(),
                    res.perfil()
            );
            if (onLoginSucesso != null) onLoginSucesso.run();
        } catch (Exception ex) {
            if (onErro != null) onErro.accept(ex.getMessage());
        } finally {
            if (onFinish != null) onFinish.run();
        }
    }
}