package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.AcessoNegadoException;
import com.gestaohospitalar.desktop.service.ClinicoApiService.NotaClinica;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PacienteAtribuido;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class EnfermeiroPacientesView {

    private final ClinicoApiService apiService;
    private final VBox root = new VBox(12);
    private final TextField txtFiltro = new TextField();
    private final ListView<PacienteAtribuido> listaPacientes = new ListView<>();
    private final ListView<String> listaNotas = new ListView<>();
    private final Label lblEstado = new Label();
    private List<PacienteAtribuido> todosPacientes = new ArrayList<>();

    public EnfermeiroPacientesView(ClinicoApiService apiService) {
        this.apiService = apiService;
        root.setPadding(new Insets(18));

        Label titulo = new Label("Enfermagem — Utentes Atribuídos (Modo Só Leitura)");
        titulo.getStyleClass().add("page-title");
        Label aviso = new Label("Consulta clínica em modo de leitura. Tentativas de acesso a processos não atribuídos são bloqueadas.");
        aviso.getStyleClass().add("badge-warn");

        txtFiltro.setPromptText("Filtrar por nome ou n.º de utente...");
        txtFiltro.textProperty().addListener((obs, o, n) -> aplicarFiltro());

        Button btnAtualizar = new Button("Atualizar lista");
        btnAtualizar.getStyleClass().add("btn-secondary");
        btnAtualizar.setOnAction(e -> carregar());

        Button btnAbrirProcesso = new Button("Consultar processo");
        btnAbrirProcesso.getStyleClass().add("btn-primary");
        btnAbrirProcesso.setOnAction(e -> abrirProcessoSelecionado());

        listaPacientes.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(PacienteAtribuido item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String tag = item.atribuido() ? "[Atribuído]" : "[Não atribuído]";
                    setText("#" + item.id() + " • " + item.nome() + " (Utente: " + item.numeroUtente() + ") " + tag);
                }
            }
        });

        listaPacientes.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                abrirProcessoSelecionado();
            }
        });

        listaPacientes.setPrefHeight(210);
        listaNotas.setPrefHeight(210);

        root.getChildren().addAll(
                titulo,
                aviso,
                new HBox(10, txtFiltro, btnAtualizar, btnAbrirProcesso),
                new Label("Lista de utentes"),
                listaPacientes,
                new Label("Notas clínicas do utente selecionado (apenas leitura)"),
                listaNotas,
                lblEstado
        );
    }

    public Parent getRoot() {
        return root;
    }

    public void filtrar(String termo) {
        txtFiltro.setText(termo != null ? termo : "");
        aplicarFiltro();
    }

    public void carregar() {
        lblEstado.setText("");
        try {
            todosPacientes = apiService.listarPacientesAtribuidosEnfermeiro();
            aplicarFiltro();
        } catch (Exception ex) {
            lblEstado.setText("Erro ao carregar pacientes: " + ex.getMessage());
        }
    }

    private void aplicarFiltro() {
        String q = txtFiltro.getText() == null ? "" : txtFiltro.getText().trim().toLowerCase();
        List<PacienteAtribuido> filtrados = todosPacientes.stream()
                .filter(p -> q.isEmpty()
                        || (p.nome() != null && p.nome().toLowerCase().contains(q))
                        || (p.numeroUtente() != null && p.numeroUtente().toLowerCase().contains(q))
                        || (p.id() != null && String.valueOf(p.id()).equals(q)))
                .toList();
        listaPacientes.setItems(FXCollections.observableArrayList(filtrados));
    }

    private void abrirProcessoSelecionado() {
        PacienteAtribuido sel = listaPacientes.getSelectionModel().getSelectedItem();
        if (sel == null || sel.id() == null) {
            lblEstado.setText("Selecione um utente da lista.");
            return;
        }
        if (!sel.atribuido()) {
            listaNotas.getItems().clear();
            FeedbackModals.mostrarAcessoNegado(() -> listaPacientes.getSelectionModel().clearSelection());
            return;
        }
        try {
            List<NotaClinica> notas = apiService.listarNotasClinicasPaciente(sel.id());
            if (notas.isEmpty()) {
                listaNotas.setItems(FXCollections.observableArrayList("Sem notas clínicas registadas para este utente."));
            } else {
                listaNotas.setItems(FXCollections.observableArrayList(
                        notas.stream()
                                .map(n -> "[" + n.dataHora() + "] " + n.autor() + ": " + n.texto())
                                .toList()
                ));
            }
            lblEstado.setText("A visualizar processo de " + sel.nome() + " em modo só leitura.");
        } catch (AcessoNegadoException ex) {
            listaNotas.getItems().clear();
            FeedbackModals.mostrarAcessoNegado(() -> listaPacientes.getSelectionModel().clearSelection());
        } catch (Exception ex) {
            lblEstado.setText("Erro ao ler processo: " + ex.getMessage());
        }
    }
}