package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.NotaClinica;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PacienteAtribuido;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class EnfermeiroPacientesView {

    private final ClinicoApiService apiService;
    private final VBox root = new VBox(12);

    private final TextField txtFiltro = new TextField();
    private final Label lblKpiTotal = new Label("0");
    private final Label lblKpiAtribuidos = new Label("0");
    private final Label lblKpiSemAcesso = new Label("0");

    private final VBox listaPacientesCards = new VBox(8);
    private final ListView<NotaClinica> listaNotasLeitura = new ListView<>();
    private final Label lblHeaderProcesso = new Label("Selecione um paciente atribuído para consultar o processo");
    private final Label lblEstado = new Label();

    private List<PacienteAtribuido> todos = new ArrayList<>();

    public EnfermeiroPacientesView(ClinicoApiService apiService) {
        this.apiService = apiService;
        root.setPadding(new Insets(16));

        HBox kpis = new HBox(12,
                criarKpiCard("Pacientes na lista", lblKpiTotal, "badge-info"),
                criarKpiCard("Atribuídos a si", lblKpiAtribuidos, "badge-ok"),
                criarKpiCard("Sem atribuição", lblKpiSemAcesso, "badge-neutral")
        );

        VBox cardLista = new VBox(12);
        cardLista.getStyleClass().add("figma-card");

        Label titulo = new Label("Os meus pacientes");
        titulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        Label sub = new Label("Procure por nome, n.º de utente ou quarto.");
        sub.getStyleClass().add("page-subtitle");

        txtFiltro.setPromptText("Pesquisar paciente, n.º de utente ou quarto...");
        txtFiltro.textProperty().addListener((obs, oldV, newV) -> aplicarFiltro(newV));

        Label bannerRestrito = new Label("🔒  Acesso restrito — Só pode abrir processos de pacientes atribuídos a si. Se precisar de acesso, contacte o médico responsável.");
        bannerRestrito.getStyleClass().add("alert-restricted");
        bannerRestrito.setWrapText(true);
        bannerRestrito.setMaxWidth(Double.MAX_VALUE);

        cardLista.getChildren().addAll(new VBox(2, titulo, sub), txtFiltro, listaPacientesCards, bannerRestrito);

        VBox cardLeitura = new VBox(10);
        cardLeitura.getStyleClass().add("figma-card");

        Label badgeLeitura = new Label("●  Modo de consulta só leitura");
        badgeLeitura.getStyleClass().add("badge-warn");
        lblHeaderProcesso.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        listaNotasLeitura.setPrefHeight(170);
        listaNotasLeitura.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(NotaClinica item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.autor() + "  •  " + item.dataHora() + "\n" + item.texto());
            }
        });

        cardLeitura.getChildren().addAll(new HBox(10, lblHeaderProcesso, badgeLeitura), listaNotasLeitura);

        ScrollPane scroll = new ScrollPane(new VBox(14, kpis, cardLista, cardLeitura));
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        lblEstado.setWrapText(true);
        lblEstado.setVisible(false);
        lblEstado.setManaged(false);

        root.getChildren().addAll(scroll, lblEstado);
    }

    public Parent getRoot() {
        return root;
    }

    public void carregar() {
        esconderEstado();
        try {
            todos = apiService.listarPacientesAtribuidosEnfermeiro();
            long atribuidos = todos.stream().filter(PacienteAtribuido::atribuido).count();
            lblKpiTotal.setText(String.valueOf(todos.size()));
            lblKpiAtribuidos.setText(String.valueOf(atribuidos));
            lblKpiSemAcesso.setText(String.valueOf(Math.max(0, todos.size() - atribuidos)));
            aplicarFiltro(txtFiltro.getText());
        } catch (Exception ex) {
            mostrarEstado("Erro ao carregar pacientes: " + ex.getMessage(), true);
        }
    }

    public void filtrar(String termo) {
        txtFiltro.setText(termo == null ? "" : termo);
        if (todos.isEmpty()) {
            carregar();
        } else {
            aplicarFiltro(termo);
        }
    }

    private void aplicarFiltro(String termo) {
        listaPacientesCards.getChildren().clear();
        String f = termo == null ? "" : termo.trim().toLowerCase();
        List<PacienteAtribuido> filtrados = todos.stream()
                .filter(p -> f.isEmpty()
                        || (p.nome() != null && p.nome().toLowerCase().contains(f))
                        || (p.numeroUtente() != null && p.numeroUtente().toLowerCase().contains(f))
                        || (p.quarto() != null && p.quarto().toLowerCase().contains(f)))
                .toList();

        if (filtrados.isEmpty()) {
            Label v = new Label("Nenhum paciente encontrado.");
            v.getStyleClass().add("page-subtitle");
            listaPacientesCards.getChildren().add(v);
            return;
        }

        for (PacienteAtribuido item : filtrados) {
            HBox row = new HBox(12);
            row.getStyleClass().add("figma-row-card");
            row.setAlignment(Pos.CENTER_LEFT);

            Label av = new Label(iniciais(item.nome()));
            av.getStyleClass().add("avatar-circle");

            Label nome = new Label(item.nome() != null ? item.nome() : "Utente");
            nome.setStyle("-fx-font-weight: bold;");
            Label meta = new Label((item.quarto() != null ? item.quarto() : "Processo clínico")
                    + (item.numeroUtente() != null && !item.numeroUtente().isBlank()
                            ? "  •  Utente " + item.numeroUtente() : ""));
            meta.getStyleClass().add("page-subtitle");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Label badge = new Label(item.atribuido() ? "●  Atribuída a si" : "●  Não atribuída a si");
            badge.getStyleClass().add(item.atribuido() ? "badge-ok" : "badge-neutral");

            Button btnAbrir = new Button(item.atribuido() ? "→ Abrir processo" : "Sem acesso");
            btnAbrir.getStyleClass().add(item.atribuido() ? "btn-primary" : "figma-btn-outline");
            btnAbrir.setDisable(!item.atribuido());
            btnAbrir.setOnAction(e -> {
                if (!item.atribuido()) {
                    FeedbackModals.mostrarAcessoNegado(null);
                } else {
                    abrirProcessoLeitura(item);
                }
            });

            row.getChildren().addAll(av, new VBox(2, nome, meta), sp, badge, btnAbrir);
            listaPacientesCards.getChildren().add(row);
        }
    }

    private void abrirProcessoLeitura(PacienteAtribuido paciente) {
        lblHeaderProcesso.setText(paciente.nome() + " (" + paciente.quarto() + ")");
        try {
            List<NotaClinica> notas = apiService.listarNotasClinicasPaciente(paciente.id());
            listaNotasLeitura.setItems(FXCollections.observableArrayList(notas));
            mostrarEstado("O seu acesso a este processo foi registado em auditoria.", false);
        } catch (ClinicoApiService.AcessoNegadoException ex) {
            FeedbackModals.mostrarAcessoNegado(null);
        } catch (Exception ex) {
            mostrarEstado("Erro ao abrir processo: " + ex.getMessage(), true);
        }
    }

    private VBox criarKpiCard(String titulo, Label valor, String badgeStyle) {
        VBox c = new VBox(6);
        c.getStyleClass().add("figma-card");
        HBox.setHgrow(c, Priority.ALWAYS);
        Label t = new Label(titulo);
        t.getStyleClass().add("page-subtitle");
        valor.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label b = new Label("● Consulta");
        b.getStyleClass().add(badgeStyle);
        c.getChildren().addAll(t, valor, b);
        return c;
    }

    private void mostrarEstado(String msg, boolean erro) {
        lblEstado.setText(msg);
        lblEstado.getStyleClass().setAll(erro ? "alert-banner-error" : "badge-ok");
        lblEstado.setVisible(true);
        lblEstado.setManaged(true);
    }

    private void esconderEstado() {
        lblEstado.setVisible(false);
        lblEstado.setManaged(false);
    }

    private static String iniciais(String nome) {
        if (nome == null || nome.isBlank()) return "UT";
        String[] p = nome.trim().split("\\s+");
        if (p.length == 1) return p[0].substring(0, Math.min(2, p[0].length())).toUpperCase();
        return ("" + p[0].charAt(0) + p[p.length - 1].charAt(0)).toUpperCase();
    }
}