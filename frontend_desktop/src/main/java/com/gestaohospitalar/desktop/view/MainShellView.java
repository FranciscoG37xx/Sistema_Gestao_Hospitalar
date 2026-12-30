package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.util.HashMap;
import java.util.Map;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.InputEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class MainShellView {

    public enum Rota {
        AGENDA,
        PESQUISA_PACIENTE,
        PROCESSO_PACIENTE,
        NOVA_PRESCRICAO,
        RENOVACOES,
        HORARIO_TRABALHO,
        ENFERMEIRO_PACIENTES,
        ENFERMEIRO_LEITURA,
        PACIENTE_CONSULTAS,
        PACIENTE_PRESCRICOES,
        PACIENTE_PROCESSO
    }

    private final BorderPane root = new BorderPane();
    private final Map<Rota, Button> navButtons = new HashMap<>();
    private final Label lblRenovacoesBadge = new Label("0");
    private final Label lblTituloEcran = new Label("Agenda do dia");
    private final ClinicoApiService apiService;
    private final Runnable onLogout;

    private final AgendaPrescricaoView agendaPrescricaoView;
    private final ProcessoPacienteView processoPacienteView;
    private final RenovacoesView renovacoesView;
    private final HorarioTrabalhoView horarioTrabalhoView;
    private final EnfermeiroPacientesView enfermeiroView;
    private final PacientePortalView pacientePortalView;

    private boolean avisoSessaoAberto = false;

    public MainShellView(ClinicoApiService apiService, Runnable onLogout) {
        this.apiService = apiService;
        this.onLogout = onLogout;

        Runnable logoutLimpo = () -> {
            SessionManager.getInstance().expirarSessao();
            if (this.onLogout != null) {
                this.onLogout.run();
            }
        };

        this.agendaPrescricaoView = new AgendaPrescricaoView(apiService, logoutLimpo);
        this.processoPacienteView = new ProcessoPacienteView(apiService, this::abrirNovaPrescricao);
        this.renovacoesView = new RenovacoesView(apiService);
        this.horarioTrabalhoView = new HorarioTrabalhoView(apiService);
        this.enfermeiroView = new EnfermeiroPacientesView(apiService);
        this.pacientePortalView = new PacientePortalView(apiService);
        this.pacientePortalView.setOnSecaoAlterada(secao -> lblTituloEcran.setText(switch (secao) {
            case INICIO -> "Início";
            case MARCAR_CONSULTA -> "Marcar consulta";
            case CONSULTAS -> "As minhas consultas";
            case PRESCRICOES -> "As minhas prescrições";
            case PROCESSO -> "Histórico clínico";
            case NOTIFICACOES -> "Notificações";
            case DADOS_PESSOAIS -> "Dados pessoais";
        }));

        lblTituloEcran.getStyleClass().add("page-title");

        root.setTop(criarTopBar());
        root.setLeft(criarSidebar(logoutLimpo));
        root.setBottom(criarFooter());

        if (isPerfilPaciente()) {
            navegarPara(Rota.PACIENTE_CONSULTAS);
        } else if (isPerfilEnfermeiro()) {
            navegarPara(Rota.ENFERMEIRO_PACIENTES);
        } else {
            navegarPara(Rota.AGENDA);
            atualizarContadorRenovacoes();
        }

        configurarMonitorSessao(logoutLimpo);
    }

    public Parent getRoot() {
        return root;
    }

    private Node criarTopBar() {
        SessionManager session = SessionManager.getInstance();
        String nome = session.getNome() != null ? session.getNome() : "Utilizador";
        Label avatar = new Label(iniciais(nome));
        avatar.getStyleClass().add("badge-ok");

        VBox infoUser = new VBox(1, new Label(nome), new Label(formatarPerfilDisplay(safePerfil())));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(12);
        bar.getChildren().add(lblTituloEcran);

        if (!isPerfilPaciente()) {
            TextField pesquisa = new TextField();
            pesquisa.setPromptText("Pesquisar paciente, n.º de utente...");
            pesquisa.setPrefWidth(360);
            pesquisa.setOnAction(e -> {
                String termo = pesquisa.getText();
                if (isPerfilEnfermeiro()) {
                    enfermeiroView.filtrar(termo);
                    navegarPara(Rota.ENFERMEIRO_PACIENTES);
                } else {
                    processoPacienteView.pesquisar(termo);
                    navegarPara(Rota.PROCESSO_PACIENTE);
                }
            });
            bar.getChildren().add(pesquisa);
        }

        bar.getChildren().addAll(spacer, avatar, infoUser);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("topbar");
        return bar;
    }

    private Node criarSidebar(Runnable logoutLimpo) {
        VBox side = new VBox(6);
        side.getStyleClass().add("sidebar");

        Label brand = new Label("Smart Hospital");
        brand.getStyleClass().add("page-title");
        Label sub = new Label(isPerfilPaciente() ? "Portal do Utente • Desktop" : "Módulo Clínico • Desktop");
        sub.getStyleClass().add("page-subtitle");

        side.getChildren().addAll(brand, sub, new Region());

        if (isPerfilPaciente()) {
            side.getChildren().addAll(
                    criarNavBtn(Rota.PACIENTE_CONSULTAS, "As minhas consultas"),
                    criarNavBtn(Rota.PACIENTE_PRESCRICOES, "As minhas prescrições"),
                    criarNavBtn(Rota.PACIENTE_PROCESSO, "O meu processo")
            );
        } else if (isPerfilEnfermeiro()) {
            side.getChildren().addAll(
                    criarNavBtn(Rota.ENFERMEIRO_PACIENTES, "Os meus pacientes"),
                    criarNavBtn(Rota.PESQUISA_PACIENTE, "Pesquisar paciente"),
                    criarNavBtn(Rota.ENFERMEIRO_LEITURA, "Processo (só leitura)")
            );
        } else {
            HBox renovRow = new HBox(8);
            Button btnRenov = criarNavBtn(Rota.RENOVACOES, "Renovações");
            HBox.setHgrow(btnRenov, Priority.ALWAYS);
            lblRenovacoesBadge.getStyleClass().add("badge-warn");
            renovRow.getChildren().addAll(btnRenov, lblRenovacoesBadge);
            renovRow.setAlignment(Pos.CENTER_LEFT);

            side.getChildren().addAll(
                    criarNavBtn(Rota.AGENDA, "Agenda do dia"),
                    criarNavBtn(Rota.PESQUISA_PACIENTE, "Pesquisar paciente"),
                    criarNavBtn(Rota.PROCESSO_PACIENTE, "Processo do paciente"),
                    renovRow,
                    criarNavBtn(Rota.HORARIO_TRABALHO, "Horário de trabalho")
            );
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnSair = new Button("Terminar sessão");
        btnSair.getStyleClass().add("btn-secondary");
        btnSair.setMaxWidth(Double.MAX_VALUE);
        btnSair.setOnAction(e -> logoutLimpo.run());

        side.getChildren().addAll(spacer, btnSair);
        return side;
    }

    private Button criarNavBtn(Rota rota, String texto) {
        Button btn = new Button(texto);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> navegarPara(rota));
        navButtons.put(rota, btn);
        return btn;
    }

    private Node criarFooter() {
        Label status = new Label("• Ligado ao servidor");
        status.getStyleClass().add("badge-ok");
        Label sessao = new Label("Sessão termina após 15 min sem atividade");
        Label audit = new Label("Acessos registados para auditoria");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox footer = new HBox(16, status, sessao, spacer, audit);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.getStyleClass().add("statusbar");
        return footer;
    }

    public void navegarPara(Rota rota) {
        navButtons.values().forEach(b -> b.getStyleClass().remove("nav-btn-active"));
        Button ativo = navButtons.get(rota);
        if (ativo != null) {
            ativo.getStyleClass().add("nav-btn-active");
        }

        if (isPerfilPaciente() && !isRotaPaciente(rota)) {
            rota = Rota.PACIENTE_CONSULTAS;
        }

        switch (rota) {
            case AGENDA -> {
                lblTituloEcran.setText("Agenda do dia");
                agendaPrescricaoView.carregarAgenda();
                root.setCenter(agendaPrescricaoView.getRoot());
            }
            case PESQUISA_PACIENTE -> {
                lblTituloEcran.setText("Pesquisar paciente");
                if (isPerfilEnfermeiro()) {
                    enfermeiroView.carregar();
                    root.setCenter(enfermeiroView.getRoot());
                } else {
                    root.setCenter(processoPacienteView.getRoot());
                }
            }
            case PROCESSO_PACIENTE -> {
                lblTituloEcran.setText("Processo do paciente");
                root.setCenter(processoPacienteView.getRoot());
            }
            case NOVA_PRESCRICAO -> {
                lblTituloEcran.setText("Nova prescrição");
                root.setCenter(agendaPrescricaoView.getRoot());
            }
            case RENOVACOES -> {
                lblTituloEcran.setText("Pedidos de renovação");
                renovacoesView.carregar();
                root.setCenter(renovacoesView.getRoot());
            }
            case HORARIO_TRABALHO -> {
                lblTituloEcran.setText("Horário de trabalho");
                horarioTrabalhoView.carregar();
                root.setCenter(horarioTrabalhoView.getRoot());
            }
            case ENFERMEIRO_PACIENTES -> {
                lblTituloEcran.setText("Os meus pacientes");
                enfermeiroView.carregar();
                root.setCenter(enfermeiroView.getRoot());
            }
            case ENFERMEIRO_LEITURA -> {
                lblTituloEcran.setText("Processo (só leitura)");
                enfermeiroView.carregar();
                root.setCenter(enfermeiroView.getRoot());
            }
            case PACIENTE_CONSULTAS -> {
                lblTituloEcran.setText("As minhas consultas");
                pacientePortalView.abrirSecao(PacientePortalView.Secao.CONSULTAS);
                root.setCenter(pacientePortalView.getRoot());
            }
            case PACIENTE_PRESCRICOES -> {
                lblTituloEcran.setText("As minhas prescrições");
                pacientePortalView.abrirSecao(PacientePortalView.Secao.PRESCRICOES);
                root.setCenter(pacientePortalView.getRoot());
            }
            case PACIENTE_PROCESSO -> {
                lblTituloEcran.setText("O meu processo");
                pacientePortalView.abrirSecao(PacientePortalView.Secao.PROCESSO);
                root.setCenter(pacientePortalView.getRoot());
            }
        }
    }

    private void configurarMonitorSessao(Runnable logoutLimpo) {
        SessionManager session = SessionManager.getInstance();
        session.configurarCallbacks(
                restante -> abrirModalAvisoSessao(logoutLimpo),
                () -> {
                    avisoSessaoAberto = false;
                    FeedbackModals.mostrarSessaoTerminada();
                    logoutLimpo.run();
                }
        );

        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.addEventFilter(InputEvent.ANY, ev -> {
                    if (!avisoSessaoAberto && SessionManager.getInstance().isAutenticado()) {
                        SessionManager.getInstance().renovarInatividade();
                    }
                });
            }
        });

        Platform.runLater(() -> {
            if (SessionManager.getInstance().isAutenticado()) {
                SessionManager.getInstance().renovarInatividade();
            }
        });
    }

    private void abrirModalAvisoSessao(Runnable logoutLimpo) {
        if (avisoSessaoAberto) {
            return;
        }
        avisoSessaoAberto = true;
        SessionManager session = SessionManager.getInstance();

        FeedbackModals.mostrarAvisoSessao(
                () -> {
                    avisoSessaoAberto = false;
                    session.renovarInatividade();
                },
                () -> {
                    avisoSessaoAberto = false;
                    logoutLimpo.run();
                }
        );
    }

    private void abrirNovaPrescricao(Long pacienteId, String nome) {
        processoPacienteView.pesquisar(pacienteId != null ? String.valueOf(pacienteId) : null);
        navegarPara(Rota.NOVA_PRESCRICAO);
    }

    private void atualizarContadorRenovacoes() {
        if (isPerfilEnfermeiro() || isPerfilPaciente()) {
            lblRenovacoesBadge.setText("0");
            return;
        }
        try {
            int total = apiService.listarRenovacoesPendentes().size();
            lblRenovacoesBadge.setText(String.valueOf(total));
        } catch (Exception ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : "";
            lblRenovacoesBadge.setText(msg.contains("404") ? "—" : "0");
        }
    }

    private static boolean isRotaPaciente(Rota rota) {
        return rota == Rota.PACIENTE_CONSULTAS
                || rota == Rota.PACIENTE_PRESCRICOES
                || rota == Rota.PACIENTE_PROCESSO;
    }

    private static boolean isPerfilEnfermeiro() {
        return "ENFERMEIRO".equalsIgnoreCase(safePerfil());
    }

    private static boolean isPerfilPaciente() {
        return "PACIENTE".equalsIgnoreCase(safePerfil());
    }

    private static String safePerfil() {
        String p = SessionManager.getInstance().getPerfil();
        return p == null || p.isBlank() ? "MEDICO" : p;
    }

    private static String formatarPerfilDisplay(String perfil) {
        return switch (perfil.toUpperCase()) {
            case "ENFERMEIRO" -> "Enfermeiro";
            case "PACIENTE" -> "Paciente";
            case "MEDICO", "CLINICO" -> "Médico";
            default -> perfil;
        };
    }

    private static String iniciais(String nome) {
        String[] parts = nome.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}