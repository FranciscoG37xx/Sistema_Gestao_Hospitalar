package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.AcessoNegadoException;
import com.gestaohospitalar.desktop.service.ClinicoApiService.AlertaClinicoDTO;
import com.gestaohospitalar.desktop.service.ClinicoApiService.AlertaClinicoException;
import com.gestaohospitalar.desktop.service.ClinicoApiService.NotaClinica;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PerfilUtente;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.util.List;
import java.util.function.BiConsumer;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ProcessoPacienteView {

    private final ClinicoApiService apiService;
    private final BiConsumer<Long, String> onAbrirNovaPrescricao;
    private final VBox root = new VBox(12);

    private final TextField txtPacienteId = new TextField("1");
    private final Label lblCabecalhoUtente = new Label("Nenhum utente carregado.");
    private final ListView<String> listaNotas = new ListView<>();
    private final TextArea txtNovaNota = new TextArea();
    private final TextField txtCid = new TextField();
    private final TextField txtDescDiagnostico = new TextField();

    private final TextField txtConsultaId = new TextField("1");
    private final TextField txtMedicamentoId = new TextField("1");
    private final TextField txtPosologia = new TextField();
    private final TextField txtJustificacaoAlerta = new TextField();
    private final Label lblEstado = new Label();

    private Long pacienteAtualId = null;
    private String pacienteAtualNome = "";

    public ProcessoPacienteView(ClinicoApiService apiService, BiConsumer<Long, String> onAbrirNovaPrescricao) {
        this.apiService = apiService;
        this.onAbrirNovaPrescricao = onAbrirNovaPrescricao;
        root.setPadding(new Insets(18));

        Label titulo = new Label("Processo Clínico do Utente");
        titulo.getStyleClass().add("page-title");

        txtPacienteId.setPromptText("ID do utente");
        Button btnCarregar = new Button("Abrir processo");
        btnCarregar.getStyleClass().add("btn-primary");
        btnCarregar.setOnAction(e -> carregarProcesso());

        Button btnIrPrescricao = new Button("Ir para Agenda / Prescrição");
        btnIrPrescricao.getStyleClass().add("btn-secondary");
        btnIrPrescricao.setOnAction(e -> {
            if (this.onAbrirNovaPrescricao != null) {
                this.onAbrirNovaPrescricao.accept(pacienteAtualId, pacienteAtualNome);
            }
        });

        txtNovaNota.setPromptText("Escreva uma nova evolução ou nota clínica...");
        txtNovaNota.setPrefRowCount(2);
        Button btnAdicionarNota = new Button("Guardar nota clínica");
        btnAdicionarNota.getStyleClass().add("btn-primary");
        btnAdicionarNota.setOnAction(e -> guardarNota());

        txtCid.setPromptText("Código CID (ex.: I10)");
        txtDescDiagnostico.setPromptText("Descrição do diagnóstico");
        Button btnGuardarDiag = new Button("Registar diagnóstico");
        btnGuardarDiag.getStyleClass().add("btn-secondary");
        btnGuardarDiag.setOnAction(e -> guardarDiagnostico());

        GridPane gridPresc = new GridPane();
        gridPresc.setHgap(10);
        gridPresc.setVgap(8);
        txtPosologia.setPromptText("Ex.: 1 comprimido de 8/8h durante 7 dias");
        txtJustificacaoAlerta.setPromptText("Obrigatório se surgir alerta clínico bloqueante");
        gridPresc.addRow(0, new Label("ID Consulta"), txtConsultaId, new Label("ID Medicamento"), txtMedicamentoId);
        gridPresc.addRow(1, new Label("Posologia"), txtPosologia);
        gridPresc.addRow(2, new Label("Justificação clínica"), txtJustificacaoAlerta);

        Button btnEmitirPresc = new Button("Emitir prescrição");
        btnEmitirPresc.getStyleClass().add("btn-primary");
        btnEmitirPresc.setOnAction(e -> emitirPrescricao());

        listaNotas.setPrefHeight(160);

        root.getChildren().addAll(
                titulo,
                new HBox(10, new Label("ID Utente:"), txtPacienteId, btnCarregar, btnIrPrescricao),
                lblCabecalhoUtente,
                new Label("Histórico de notas clínicas"),
                listaNotas,
                txtNovaNota,
                btnAdicionarNota,
                new HBox(10, txtCid, txtDescDiagnostico, btnGuardarDiag),
                new Label("Prescrição rápida no processo"),
                gridPresc,
                btnEmitirPresc,
                lblEstado
        );
    }

    public Parent getRoot() {
        return root;
    }

    public void pesquisar(String termo) {
        if (termo != null && !termo.isBlank()) {
            txtPacienteId.setText(termo.trim());
        }
        carregarProcesso();
    }

    private void carregarProcesso() {
        lblEstado.setText("");
        try {
            Long id = Long.parseLong(txtPacienteId.getText().trim());
            PerfilUtente perfil = apiService.obterDadosPaciente(id);
            List<NotaClinica> notas = apiService.listarNotasClinicasPaciente(id);

            pacienteAtualId = id;
            pacienteAtualNome = perfil.nome();
            lblCabecalhoUtente.setText("Utente #" + id + " • " + perfil.nome() + " • N.º Utente: " + perfil.numeroUtente());

            if (notas.isEmpty()) {
                listaNotas.setItems(FXCollections.observableArrayList("Sem notas clínicas registadas."));
            } else {
                listaNotas.setItems(FXCollections.observableArrayList(
                        notas.stream()
                                .map(n -> "[" + n.dataHora() + "] " + n.autor() + ": " + n.texto())
                                .toList()
                ));
            }
        } catch (AcessoNegadoException ex) {
            FeedbackModals.mostrarAcessoNegado(() -> lblCabecalhoUtente.setText("Acesso bloqueado."));
        } catch (NumberFormatException ex) {
            lblEstado.setText("Introduza um ID numérico de utente.");
        } catch (Exception ex) {
            lblEstado.setText("Erro ao carregar processo: " + ex.getMessage());
        }
    }

    private void guardarNota() {
        if (pacienteAtualId == null) {
            lblEstado.setText("Abra primeiro o processo de um utente.");
            return;
        }
        try {
            Long medicoId = SessionManager.getInstance().getUserId();
            apiService.criarNotaClinica(medicoId, pacienteAtualId, txtNovaNota.getText());
            txtNovaNota.clear();
            carregarProcesso();
            lblEstado.setText("Nota clínica registada com sucesso.");
        } catch (Exception ex) {
            lblEstado.setText("Erro ao guardar nota: " + ex.getMessage());
        }
    }

    private void guardarDiagnostico() {
        if (pacienteAtualId == null) {
            lblEstado.setText("Abra primeiro o processo de um utente.");
            return;
        }
        try {
            Long medicoId = SessionManager.getInstance().getUserId();
            apiService.criarDiagnostico(medicoId, pacienteAtualId, txtCid.getText(), txtDescDiagnostico.getText());
            txtCid.clear();
            txtDescDiagnostico.clear();
            lblEstado.setText("Diagnóstico registado com sucesso.");
        } catch (Exception ex) {
            lblEstado.setText("Erro ao registar diagnóstico: " + ex.getMessage());
        }
    }

    private void emitirPrescricao() {
        try {
            Long medicoId = SessionManager.getInstance().getUserId();
            Long consultaId = Long.parseLong(txtConsultaId.getText().trim());
            Long medicamentoId = Long.parseLong(txtMedicamentoId.getText().trim());
            String posologia = txtPosologia.getText() != null ? txtPosologia.getText().trim() : "";
            String just = txtJustificacaoAlerta.getText() != null ? txtJustificacaoAlerta.getText().trim() : "";

            String payload = String.format(
                    "{\"posologia\":\"%s\",\"justificacao\":\"%s\"}",
                    posologia.replace("\"", "\\\""),
                    just.replace("\"", "\\\"")
            );

            apiService.emitirPrescricao(medicoId, consultaId, medicamentoId, payload);
            txtPosologia.clear();
            txtJustificacaoAlerta.clear();
            lblEstado.setText("Prescrição emitida com sucesso.");
        } catch (AlertaClinicoException ex) {
            StringBuilder sb = new StringBuilder("Alerta clínico detetado: ");
            for (AlertaClinicoDTO a : ex.getAlertas()) {
                sb.append("[").append(a.nivel()).append("] ").append(a.mensagem()).append(" ");
            }
            sb.append("Preencha a justificação clínica para confirmar.");
            lblEstado.setText(sb.toString());
        } catch (Exception ex) {
            lblEstado.setText("Erro na prescrição: " + ex.getMessage());
        }
    }
}