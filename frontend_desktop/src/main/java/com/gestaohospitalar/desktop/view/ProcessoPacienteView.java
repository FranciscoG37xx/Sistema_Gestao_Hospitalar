package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.NotaClinica;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PacienteAtribuido;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PrescricaoPaciente;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class ProcessoPacienteView {

    private enum Aba {
        NOTAS,
        PRESCRICOES,
        EXAMES,
        HISTORICO,
        DOCUMENTOS
    }

    private final ClinicoApiService apiService;
    private final BiConsumer<Long, String> onAbrirPrescricao;
    private final VBox root = new VBox(14);

    private final TextField txtPesquisa = new TextField();
    private final Label lblResultadosTitulo = new Label("Pacientes registados");
    private final VBox listaPacientesCards = new VBox(8);

    // Cabeçalho do paciente
    private final Label lblBreadcrumb = new Label("Agenda  >  Selecione um paciente");
    private final Label lblAvatar = new Label("—");
    private final Label lblPacienteHeader = new Label("Selecione um paciente");
    private final Label lblPacienteMeta = new Label("Procure por nome, n.º de utente ou processo.");
    private final HBox faixaAlergias = new HBox(8);

    // Abas
    private Aba abaAtual = Aba.NOTAS;
    private final Button tabNotas = new Button("Notas e diagnósticos");
    private final Button tabPresc = new Button("Prescrições");
    private final Button tabExames = new Button("Exames");
    private final Button tabHist = new Button("Histórico");
    private final Button tabDocs = new Button("Documentos");

    // Conteúdo principal por aba
    private final VBox hostAba = new VBox(14);
    private final TextArea txtNota = new TextArea();
    private final TextField txtCid = new TextField();
    private final DatePicker dpDataNota = new DatePicker(LocalDate.now());
    private final VBox listaNotasCards = new VBox(10);
    private final VBox listaPrescCards = new VBox(10);
    private NotaClinica notaEmEdicao;

    // Coluna direita (resumo clínico)
    private final VBox boxDiagnosticosAtivos = new VBox(8);
    private final VBox boxPrescricoesAtivas = new VBox(8);
    private final VBox boxExamesPendentes = new VBox(8);

    private final Label lblEstado = new Label();

    private List<PacienteAtribuido> todosPacientes = new ArrayList<>();
    private List<NotaClinica> notasCache = List.of();
    private List<PrescricaoPaciente> prescricoesCache = List.of();
    private PacienteAtribuido pacienteSelecionado;

    public ProcessoPacienteView(ClinicoApiService apiService, BiConsumer<Long, String> onAbrirPrescricao) {
        this.apiService = apiService;
        this.onAbrirPrescricao = onAbrirPrescricao;
        root.setPadding(new Insets(18, 24, 16, 24));
        root.setStyle("-fx-background-color: #f8fafc;");

        VBox topoPesquisa = criarBarraPesquisa();
        VBox headerPaciente = criarHeaderPaciente();
        HBox barraAbas = criarBarraAbas();

        VBox colEsq = new VBox(14, headerPaciente, barraAbas, hostAba);
        HBox.setHgrow(colEsq, Priority.ALWAYS);

        VBox colDir = criarColunaDireitaResumo();
        colDir.setPrefWidth(310);
        colDir.setMinWidth(290);

        HBox corpo = new HBox(18, colEsq, colDir);
        corpo.setAlignment(Pos.TOP_LEFT);

        ScrollPane scroll = new ScrollPane(new VBox(14, topoPesquisa, corpo));
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        lblEstado.setWrapText(true);
        lblEstado.setVisible(false);
        lblEstado.setManaged(false);

        root.getChildren().addAll(scroll, lblEstado);
        configurarAba(Aba.NOTAS);
        carregarListaPacientes(null);
    }

    public Parent getRoot() {
        return root;
    }

    public void pesquisar(String termo) {
        if (termo != null) {
            txtPesquisa.setText(termo);
        }
        carregarListaPacientes(txtPesquisa.getText());
    }

    private VBox criarBarraPesquisa() {
        VBox box = new VBox(10);
        box.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 16 20;");

        txtPesquisa.setPromptText("Pesquisar paciente por nome, n.º de utente ou processo...");
        txtPesquisa.textProperty().addListener((o, a, b) -> aplicarFiltro(b));
        HBox.setHgrow(txtPesquisa, Priority.ALWAYS);

        Button btnPesquisar = new Button("Pesquisar");
        btnPesquisar.getStyleClass().add("btn-primary");
        btnPesquisar.setOnAction(e -> carregarListaPacientes(txtPesquisa.getText()));

        lblResultadosTitulo.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        box.getChildren().addAll(new HBox(10, txtPesquisa, btnPesquisar), lblResultadosTitulo, listaPacientesCards);
        return box;
    }

    private VBox criarHeaderPaciente() {
        VBox card = new VBox(14);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;");

        lblBreadcrumb.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        lblAvatar.setStyle("-fx-background-color: #ccfbf1; -fx-text-fill: #0f766e; -fx-font-weight: bold; -fx-font-size: 18px; -fx-background-radius: 999; -fx-min-width: 54; -fx-min-height: 54; -fx-alignment: CENTER;");
        lblPacienteHeader.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        lblPacienteMeta.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #64748b;");

        Button btnExame = new Button("🧪  Requisitar exame");
        btnExame.getStyleClass().add("figma-btn-outline");
        btnExame.setOnAction(e -> configurarAba(Aba.EXAMES));

        Button btnAtestado = new Button("📄  Gerar atestado");
        btnAtestado.getStyleClass().add("figma-btn-outline");
        btnAtestado.setOnAction(e -> configurarAba(Aba.DOCUMENTOS));

        Button btnNovaPresc = new Button("+  Nova prescrição");
        btnNovaPresc.getStyleClass().add("btn-primary");
        btnNovaPresc.setOnAction(e -> {
            if (pacienteSelecionado == null) {
                mostrarEstado("Selecione primeiro um paciente.", true);
                return;
            }
            if (onAbrirPrescricao != null) {
                onAbrirPrescricao.accept(pacienteSelecionado.id(), pacienteSelecionado.nome());
            }
        });

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox topo = new HBox(14, lblAvatar, new VBox(3, lblPacienteHeader, lblPacienteMeta), sp, btnExame, btnAtestado, btnNovaPresc);
        topo.setAlignment(Pos.CENTER_LEFT);

        faixaAlergias.setStyle("-fx-background-color: #fef2f2; -fx-border-color: #fecaca; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 14;");
        faixaAlergias.setAlignment(Pos.CENTER_LEFT);
        Label lblAl = new Label("⚠  Alergias");
        lblAl.setStyle("-fx-font-weight: bold; -fx-text-fill: #b91c1c;");
        Label pill1 = new Label("• Penicilina · Grave");
        pill1.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 3 10;");
        Label pill2 = new Label("• Ibuprofeno · Moderada");
        pill2.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #b45309; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 3 10;");
        faixaAlergias.getChildren().addAll(lblAl, pill1, pill2);

        card.getChildren().addAll(lblBreadcrumb, topo, faixaAlergias);
        return card;
    }

    private HBox criarBarraAbas() {
        HBox bar = new HBox(18);
        bar.setStyle("-fx-border-color: transparent transparent #e2e8f0 transparent; -fx-padding: 0 0 6 0;");

        tabNotas.setOnAction(e -> configurarAba(Aba.NOTAS));
        tabPresc.setOnAction(e -> configurarAba(Aba.PRESCRICOES));
        tabExames.setOnAction(e -> configurarAba(Aba.EXAMES));
        tabHist.setOnAction(e -> configurarAba(Aba.HISTORICO));
        tabDocs.setOnAction(e -> configurarAba(Aba.DOCUMENTOS));

        bar.getChildren().addAll(tabNotas, tabPresc, tabExames, tabHist, tabDocs);
        return bar;
    }

    private void configurarAba(Aba aba) {
        this.abaAtual = aba;
        Button[] todos = {tabNotas, tabPresc, tabExames, tabHist, tabDocs};
        Aba[] valores = {Aba.NOTAS, Aba.PRESCRICOES, Aba.EXAMES, Aba.HISTORICO, Aba.DOCUMENTOS};
        for (int i = 0; i < todos.length; i++) {
            boolean ativa = valores[i] == abaAtual;
            todos[i].setStyle(ativa
                    ? "-fx-background-color: transparent; -fx-text-fill: #0f766e; -fx-font-weight: bold; -fx-border-color: transparent transparent #0f766e transparent; -fx-border-width: 0 0 2 0; -fx-padding: 8 4; -fx-cursor: hand;"
                    : "-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-font-weight: 600; -fx-border-color: transparent; -fx-padding: 8 4; -fx-cursor: hand;");
        }

        hostAba.getChildren().clear();
        switch (aba) {
            case NOTAS -> hostAba.getChildren().addAll(criarCardNovaNota(), criarCardNotasAnteriores());
            case PRESCRICOES -> hostAba.getChildren().add(criarCardPrescricoesAba());
            case EXAMES -> hostAba.getChildren().add(criarCardSimples("Exames", "Sem requisições de exames adicionais para a data selecionada."));
            case HISTORICO -> hostAba.getChildren().add(criarCardSimples("Histórico clínico", "Consulte as notas e prescrições registadas neste processo."));
            case DOCUMENTOS -> hostAba.getChildren().add(criarCardSimples("Documentos", "Atestados médicos e declarações emitidas para o utente."));
        }
    }

    private VBox criarCardNovaNota() {
        VBox card = new VBox(12);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;");

        Label tit = new Label("Nova nota clínica");
        tit.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label pill = new Label("• Consulta de hoje");
        pill.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #15803d; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 3 10;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox top = new HBox(8, tit, sp, pill);
        top.setAlignment(Pos.CENTER_LEFT);

        txtNota.setPromptText("Descreva a observação clínica, sintomas e plano terapêutico...");
        txtNota.setPrefRowCount(4);

        txtCid.setPromptText("CID-10 (ex.: I10 — Hipertensão essencial)");
        HBox.setHgrow(txtCid, Priority.ALWAYS);

        VBox boxCid = new VBox(4, new Label("Diagnóstico (CID)"), txtCid);
        HBox.setHgrow(boxCid, Priority.ALWAYS);
        VBox boxData = new VBox(4, new Label("Data"), dpDataNota);

        Button btnGuardar = new Button("✓  Guardar nota");
        btnGuardar.getStyleClass().add("btn-primary");
        btnGuardar.setOnAction(e -> guardarOuAtualizarNota());

        Region spBtn = new Region();
        HBox.setHgrow(spBtn, Priority.ALWAYS);

        card.getChildren().addAll(
                top,
                new VBox(4, new Label("Nota"), txtNota),
                new HBox(12, boxCid, boxData),
                new HBox(spBtn, btnGuardar)
        );
        return card;
    }

    private VBox criarCardNotasAnteriores() {
        VBox card = new VBox(12);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;");
        Label tit = new Label("Notas anteriores");
        tit.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        card.getChildren().addAll(tit, listaNotasCards);
        renderNotasAnteriores();
        return card;
    }

    private VBox criarCardPrescricoesAba() {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;");
        Label tit = new Label("Prescrições do paciente");
        tit.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        card.getChildren().addAll(tit, listaPrescCards);
        renderPrescricoesAba();
        return card;
    }

    private VBox criarCardSimples(String titulo, String mensagem) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;");
        Label tit = new Label(titulo);
        tit.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label msg = new Label(mensagem);
        msg.setStyle("-fx-text-fill: #64748b;");
        card.getChildren().addAll(tit, msg);
        return card;
    }

    private VBox criarColunaDireitaResumo() {
        VBox col = new VBox(14);
        col.getChildren().addAll(
                criarBlocoResumo("Diagnósticos ativos", boxDiagnosticosAtivos),
                criarBlocoResumo("Prescrições ativas", boxPrescricoesAtivas),
                criarBlocoResumo("Exames pendentes", boxExamesPendentes)
        );
        return col;
    }

    private VBox criarBlocoResumo(String titulo, VBox conteudo) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 18;");
        Label tit = new Label(titulo);
        tit.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        card.getChildren().addAll(tit, conteudo);
        return card;
    }

    private void carregarListaPacientes(String filtro) {
        try {
            todosPacientes = apiService.listarPacientesAtribuidosEnfermeiro();
            aplicarFiltro(filtro);
            if (pacienteSelecionado == null && !todosPacientes.isEmpty()) {
                selecionarPaciente(todosPacientes.get(0));
            }
        } catch (Exception ex) {
            mostrarEstado("Erro ao carregar pacientes: " + ex.getMessage(), true);
        }
    }

    private void aplicarFiltro(String termo) {
        listaPacientesCards.getChildren().clear();
        String f = termo == null ? "" : termo.trim().toLowerCase();
        List<PacienteAtribuido> filtrados = todosPacientes.stream()
                .filter(p -> f.isEmpty()
                        || (p.nome() != null && p.nome().toLowerCase().contains(f))
                        || (p.numeroUtente() != null && p.numeroUtente().toLowerCase().contains(f)))
                .toList();

        lblResultadosTitulo.setText("Resultados (" + filtrados.size() + ")");
        for (PacienteAtribuido item : filtrados) {
            boolean sel = pacienteSelecionado != null && item.id() != null && item.id().equals(pacienteSelecionado.id());
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle(sel
                    ? "-fx-background-color: #f0fdfa; -fx-border-color: #0f766e; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 14;"
                    : "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 14;");

            Label av = new Label(iniciais(item.nome()));
            av.getStyleClass().add("avatar-circle");
            Label nome = new Label(item.nome() != null ? item.nome() : "Utente");
            nome.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
            Label meta = new Label(item.numeroUtente() != null && !item.numeroUtente().isBlank() ? "Utente " + item.numeroUtente() : "Processo clínico");
            meta.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Button btnAbrir = new Button("→ Abrir processo");
            btnAbrir.getStyleClass().add("figma-btn-outline");
            btnAbrir.setOnAction(e -> selecionarPaciente(item));

            row.getChildren().addAll(av, new VBox(1, nome, meta), sp, btnAbrir);
            listaPacientesCards.getChildren().add(row);
        }
    }

    private void selecionarPaciente(PacienteAtribuido p) {
        this.pacienteSelecionado = p;
        String nome = p.nome() != null ? p.nome() : "Paciente";
        lblBreadcrumb.setText("Agenda  >  " + nome);
        lblAvatar.setText(iniciais(nome));
        lblPacienteHeader.setText(nome);
        lblPacienteMeta.setText("Processo n.º " + (p.id() != null ? String.format("%06d", p.id()) : "000000")
                + (p.numeroUtente() != null && !p.numeroUtente().isBlank() ? "  •  Utente " + p.numeroUtente() : ""));

        aplicarFiltro(txtPesquisa.getText());
        carregarDadosClinicosPaciente(p.id());
    }

    private void carregarDadosClinicosPaciente(Long pacienteId) {
        esconderEstado();
        try {
            notasCache = apiService.listarNotasClinicasPaciente(pacienteId);
        } catch (Exception ex) {
            notasCache = List.of();
        }
        try {
            prescricoesCache = apiService.listarPrescricoesPaciente(pacienteId);
        } catch (Exception ex) {
            prescricoesCache = List.of();
        }
        renderNotasAnteriores();
        renderPrescricoesAba();
        renderResumoLateral();
    }

    private void renderNotasAnteriores() {
        listaNotasCards.getChildren().clear();
        if (notasCache.isEmpty()) {
            Label v = new Label("Sem notas anteriores registadas.");
            v.setStyle("-fx-text-fill: #64748b;");
            listaNotasCards.getChildren().add(v);
            return;
        }
        for (NotaClinica n : notasCache) {
            VBox box = new VBox(6);
            box.setStyle("-fx-border-color: transparent transparent #f1f5f9 transparent; -fx-padding: 0 0 12 0;");

            Label av = new Label(iniciais(n.autor()));
            av.getStyleClass().add("avatar-circle");
            Label autor = new Label(n.autor() != null ? n.autor() : "Equipa clínica");
            autor.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
            Label data = new Label(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
            data.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

            Hyperlink linkEditar = new Hyperlink("✎  Editar");
            linkEditar.setOnAction(e -> {
                this.notaEmEdicao = n;
                txtNota.setText(n.texto());
            });

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            HBox top = new HBox(10, av, autor, data, sp, linkEditar);
            top.setAlignment(Pos.CENTER_LEFT);

            Label corpo = new Label(n.texto());
            corpo.setWrapText(true);
            corpo.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 10; -fx-padding: 12 14; -fx-text-fill: #334155;");

            box.getChildren().addAll(top, corpo);
            listaNotasCards.getChildren().add(box);
        }
    }

    private void renderPrescricoesAba() {
        listaPrescCards.getChildren().clear();
        if (prescricoesCache.isEmpty()) {
            Label v = new Label("Sem prescrições registadas para este paciente.");
            v.setStyle("-fx-text-fill: #64748b;");
            listaPrescCards.getChildren().add(v);
            return;
        }
        for (PrescricaoPaciente p : prescricoesCache) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 14;");
            Label t = new Label(p.resumo());
            t.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            Label b = new Label(p.estado() != null ? p.estado() : "ATIVA");
            b.getStyleClass().add("badge-info");
            row.getChildren().addAll(t, sp, b);
            listaPrescCards.getChildren().add(row);
        }
    }

    private void renderResumoLateral() {
        boxDiagnosticosAtivos.getChildren().clear();
        boxPrescricoesAtivas.getChildren().clear();
        boxExamesPendentes.getChildren().clear();

        String cid = txtCid.getText() != null && !txtCid.getText().isBlank() ? txtCid.getText().trim() : "I10";
        Label pillCid = new Label(cid);
        pillCid.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #334155; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 8; -fx-background-radius: 6;");
        boxDiagnosticosAtivos.getChildren().add(new HBox(8, pillCid, new Label("Acompanhamento clínico")));

        if (prescricoesCache.isEmpty()) {
            Label v = new Label("Sem prescrições ativas.");
            v.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12.5px;");
            boxPrescricoesAtivas.getChildren().add(v);
        } else {
            for (PrescricaoPaciente p : prescricoesCache) {
                Label l = new Label("💊  " + p.resumo());
                l.setWrapText(true);
                l.setStyle("-fx-text-fill: #0f172a; -fx-font-size: 12.5px;");
                boxPrescricoesAtivas.getChildren().add(l);
            }
        }

        Label exame = new Label("🧪  Sem exames pendentes");
        exame.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12.5px;");
        boxExamesPendentes.getChildren().add(exame);
    }

    private void guardarOuAtualizarNota() {
        if (pacienteSelecionado == null) {
            mostrarEstado("Selecione primeiro um paciente.", true);
            return;
        }
        String texto = txtNota.getText() != null ? txtNota.getText().trim() : "";
        if (texto.isEmpty()) {
            mostrarEstado("Escreva a nota clínica antes de guardar.", true);
            return;
        }
        try {
            Long medicoId = SessionManager.getInstance().getUserId();
            if (notaEmEdicao != null) {
                apiService.editarNotaClinica(notaEmEdicao.id(), pacienteSelecionado.id(), texto);
                notaEmEdicao = null;
            } else {
                apiService.criarNotaClinica(medicoId, pacienteSelecionado.id(), texto);
            }
            if (txtCid.getText() != null && !txtCid.getText().isBlank()) {
                apiService.criarDiagnostico(medicoId, pacienteSelecionado.id(), txtCid.getText().trim(), "Diagnóstico associado a nota clínica");
            }
            txtNota.clear();
            carregarDadosClinicosPaciente(pacienteSelecionado.id());
            mostrarEstado("Nota clínica guardada.", false);
        } catch (Exception ex) {
            mostrarEstado("Erro ao guardar nota: " + ex.getMessage(), true);
        }
    }

    private void mostrarEstado(String msg, boolean erro) {
        lblEstado.setText(msg);
        lblEstado.setStyle(erro
                ? "-fx-background-color: #fef2f2; -fx-text-fill: #b91c1c; -fx-border-color: #fecaca; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 14; -fx-font-weight: bold;"
                : "-fx-background-color: #dcfce7; -fx-text-fill: #15803d; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 14; -fx-font-weight: bold;");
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