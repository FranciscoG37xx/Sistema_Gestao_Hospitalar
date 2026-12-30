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
import javafx.scene.layout.StackPane;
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
        PACIENTE_INICIO,
        PACIENTE_MARCAR,
        PACIENTE_CONSULTAS,
        PACIENTE_PRESCRICOES,
        PACIENTE_PROCESSO,
        PACIENTE_NOTIFICACOES,
        PACIENTE_DADOS
    }

    private final BorderPane root = new BorderPane();
    private final Map<Rota, Button> navButtons = new HashMap<>();
    private final Label lblRenovacoesBadge = new Label("0");
    private final Label lblNotificacoesBadge = new Label("3");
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

        this.agendaPrescricaoView = new AgendaPrescricaoView(
                apiService,
                logoutLimpo,
                this::abrirNovaPrescricao,
                () -> navegarPara(Rota.RENOVACOES)
        );
        this.processoPacienteView = new ProcessoPacienteView(apiService, this::abrirNovaPrescricao);
        this.renovacoesView = new RenovacoesView(apiService);
        this.horarioTrabalhoView = new HorarioTrabalhoView(apiService);
        this.enfermeiroView = new EnfermeiroPacientesView(apiService);
        this.pacientePortalView = new PacientePortalView(apiService);
        this.pacientePortalView.setOnSecaoAlterada(secao -> {
            Rota r = switch (secao) {
                case INICIO -> Rota.PACIENTE_INICIO;
                case MARCAR_CONSULTA -> Rota.PACIENTE_MARCAR;
                case CONSULTAS -> Rota.PACIENTE_CONSULTAS;
                case PRESCRICOES -> Rota.PACIENTE_PRESCRICOES;
                case PROCESSO -> Rota.PACIENTE_PROCESSO;
                case NOTIFICACOES -> Rota.PACIENTE_NOTIFICACOES;
                case DADOS_PESSOAIS -> Rota.PACIENTE_DADOS;
            };
            marcarNavAtivo(r);
        });

        root.setTop(criarTopBar());
        root.setLeft(criarSidebar(logoutLimpo));
        root.setBottom(criarFooter());

        if (isPerfilPaciente()) {
            navegarPara(Rota.PACIENTE_INICIO);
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
        avatar.getStyleClass().add("avatar-circle");

        Label lblNome = new Label(nome);
        lblNome.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label lblCargo = new Label(formatarPerfilDisplay(safePerfil()));
        lblCargo.getStyleClass().add("page-subtitle");
        VBox infoUser = new VBox(1, lblNome, lblCargo);

        TextField pesquisa = new TextField();
        pesquisa.setPromptText(isPerfilPaciente()
                ? "Pesquisar consultas, médicos, prescrições..."
                : "Pesquisar paciente, n.º de utente...");
        pesquisa.setPrefWidth(360);
        pesquisa.setOnAction(e -> {
            String termo = pesquisa.getText();
            if (isPerfilPaciente()) {
                navegarPara(Rota.PACIENTE_CONSULTAS);
            } else if (isPerfilEnfermeiro()) {
                enfermeiroView.filtrar(termo);
                navegarPara(Rota.ENFERMEIRO_PACIENTES);
            } else {
                agendaPrescricaoView.filtrarPorTexto(termo);
                navegarPara(Rota.AGENDA);
            }
        });

        Button btnSino = new Button("🔔");
        btnSino.getStyleClass().add("figma-btn-outline");
        btnSino.setOnAction(e -> {
            if (isPerfilPaciente()) {
                navegarPara(Rota.PACIENTE_NOTIFICACOES);
            } else {
                navegarPara(Rota.RENOVACOES);
            }
        });

        lblNotificacoesBadge.getStyleClass().add("topbar-notif-badge");
        StackPane sinoHost = new StackPane(btnSino, lblNotificacoesBadge);
        StackPane.setAlignment(lblNotificacoesBadge, Pos.TOP_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(14, pesquisa, spacer, sinoHost, avatar, infoUser);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("topbar");
        return bar;
    }

    private Node criarSidebar(Runnable logoutLimpo) {
        VBox side = new VBox(6);
        side.getStyleClass().add("sidebar");

        Label brandIcon = new Label("♥");
        brandIcon.getStyleClass().add("sidebar-brand-icon");
        Label brand = new Label("Smart Hospital");
        brand.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label(isPerfilPaciente() ? "Portal do Paciente" : "Módulo Clínico • Desktop");
        sub.getStyleClass().add("page-subtitle");
        HBox brandTop = new HBox(10, brandIcon, new VBox(1, brand, sub));
        brandTop.setAlignment(Pos.CENTER_LEFT);

        Label menuLbl = new Label("MENU");
        menuLbl.getStyleClass().add("section-label");
        menuLbl.setStyle("-fx-padding: 16 0 4 6;");

        side.getChildren().addAll(brandTop, menuLbl);

        if (isPerfilPaciente()) {
            side.getChildren().addAll(
                    criarNavBtn(Rota.PACIENTE_INICIO, "🏠  Início"),
                    criarNavBtn(Rota.PACIENTE_MARCAR, "📅  Marcar consulta"),
                    criarNavBtn(Rota.PACIENTE_CONSULTAS, "🕒  As minhas consultas"),
                    criarNavBtn(Rota.PACIENTE_PRESCRICOES, "💊  Prescrições"),
                    criarNavBtn(Rota.PACIENTE_PROCESSO, "📄  Histórico clínico"),
                    criarNavBtn(Rota.PACIENTE_NOTIFICACOES, "🔔  Notificações"),
                    criarNavBtn(Rota.PACIENTE_DADOS, "👤  Dados pessoais")
            );
        } else if (isPerfilEnfermeiro()) {
            side.getChildren().addAll(
                    criarNavBtn(Rota.ENFERMEIRO_PACIENTES, "👥  Os meus pacientes"),
                    criarNavBtn(Rota.PESQUISA_PACIENTE, "🔍  Pesquisar paciente")
            );
        } else {
            HBox renovRow = new HBox(8);
            Button btnRenov = criarNavBtn(Rota.RENOVACOES, "📋  Renovações");
            HBox.setHgrow(btnRenov, Priority.ALWAYS);
            lblRenovacoesBadge.getStyleClass().add("badge-ok");
            renovRow.getChildren().addAll(btnRenov, lblRenovacoesBadge);
            renovRow.setAlignment(Pos.CENTER_LEFT);

            side.getChildren().addAll(
                    criarNavBtn(Rota.AGENDA, "📅  Agenda do dia"),
                    criarNavBtn(Rota.PESQUISA_PACIENTE, "🔍  Pesquisar paciente"),
                    renovRow,
                    criarNavBtn(Rota.HORARIO_TRABALHO, "🕒  Horário de trabalho")
            );
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnSair = new Button("→  Terminar sessão");
        btnSair.getStyleClass().add("nav-btn");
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

    private void marcarNavAtivo(Rota rota) {
        navButtons.values().forEach(b -> b.getStyleClass().remove("nav-btn-active"));
        Button ativo = navButtons.get(rota);
        if (ativo != null) {
            ativo.getStyleClass().add("nav-btn-active");
        }
    }

    private Node criarFooter() {
        SessionManager session = SessionManager.getInstance();
        String nome = session.getNome() != null ? session.getNome() : "Utilizador";
        Label status = new Label("• Ligado ao servidor");
        status.getStyleClass().add("badge-ok");
        Label user = new Label("👤  " + nome + " • " + formatarPerfilDisplay(safePerfil()));
        Label sessao = new Label("🕒  Sessão termina após 15 min sem atividade");
        Label audit = new Label("🛡  Acessos registados para auditoria");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label versao = new Label("Smart Hospital Desktop • v1.0");
        HBox footer = new HBox(18, status, user, sessao, audit, spacer, versao);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.getStyleClass().add("statusbar");
        return footer;
    }

    public void navegarPara(Rota rota) {
        if (isPerfilPaciente() && !isRotaPaciente(rota)) {
            rota = Rota.PACIENTE_INICIO;
        }
        marcarNavAtivo(rota);

        switch (rota) {
            case AGENDA -> {
                agendaPrescricaoView.carregarAgenda();
                root.setCenter(agendaPrescricaoView.getRoot());
            }
            case NOVA_PRESCRICAO -> {
                agendaPrescricaoView.setModo(AgendaPrescricaoView.Modo.PRESCRICAO);
                root.setCenter(agendaPrescricaoView.getRoot());
            }
            case PESQUISA_PACIENTE, PROCESSO_PACIENTE -> {
                if (isPerfilEnfermeiro()) {
                    enfermeiroView.carregar();
                    root.setCenter(enfermeiroView.getRoot());
                } else {
                    root.setCenter(processoPacienteView.getRoot());
                }
            }
            case RENOVACOES -> {
                renovacoesView.carregar();
                root.setCenter(renovacoesView.getRoot());
                atualizarContadorRenovacoes();
            }
            case HORARIO_TRABALHO -> {
                horarioTrabalhoView.carregar();
                root.setCenter(horarioTrabalhoView.getRoot());
            }
            case ENFERMEIRO_PACIENTES, ENFERMEIRO_LEITURA -> {
                enfermeiroView.carregar();
                root.setCenter(enfermeiroView.getRoot());
            }
            case PACIENTE_INICIO -> {
                pacientePortalView.abrirSecao(PacientePortalView.Secao.INICIO);
                root.setCenter(pacientePortalView.getRoot());
            }
            case PACIENTE_MARCAR -> {
                pacientePortalView.abrirSecao(PacientePortalView.Secao.MARCAR_CONSULTA);
                root.setCenter(pacientePortalView.getRoot());
            }
            case PACIENTE_CONSULTAS -> {
                pacientePortalView.abrirSecao(PacientePortalView.Secao.CONSULTAS);
                root.setCenter(pacientePortalView.getRoot());
            }
            case PACIENTE_PRESCRICOES -> {
                pacientePortalView.abrirSecao(PacientePortalView.Secao.PRESCRICOES);
                root.setCenter(pacientePortalView.getRoot());
            }
            case PACIENTE_PROCESSO -> {
                pacientePortalView.abrirSecao(PacientePortalView.Secao.PROCESSO);
                root.setCenter(pacientePortalView.getRoot());
            }
            case PACIENTE_NOTIFICACOES -> {
                pacientePortalView.abrirSecao(PacientePortalView.Secao.NOTIFICACOES);
                root.setCenter(pacientePortalView.getRoot());
            }
            case PACIENTE_DADOS -> {
                pacientePortalView.abrirSecao(PacientePortalView.Secao.DADOS_PESSOAIS);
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
        if (avisoSessaoAberto) return;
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
        marcarNavAtivo(Rota.NOVA_PRESCRICAO);
        agendaPrescricaoView.abrirParaPaciente(pacienteId, nome);
        root.setCenter(agendaPrescricaoView.getRoot());
    }

    private void atualizarContadorRenovacoes() {
        if (isPerfilEnfermeiro() || isPerfilPaciente()) {
            lblRenovacoesBadge.setText("0");
            return;
        }
        try {
            int total = apiService.listarRenovacoesPendentes().size();
            lblRenovacoesBadge.setText(String.valueOf(total));
            lblNotificacoesBadge.setText(String.valueOf(total));
        } catch (Exception ex) {
            lblRenovacoesBadge.setText("0");
            lblNotificacoesBadge.setText("0");
        }
    }

    private static boolean isRotaPaciente(Rota rota) {
        return rota.name().startsWith("PACIENTE_");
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
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}