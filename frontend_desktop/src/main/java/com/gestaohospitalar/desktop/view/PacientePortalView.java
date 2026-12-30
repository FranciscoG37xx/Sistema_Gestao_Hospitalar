package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.ConflitoVagaException;
import com.gestaohospitalar.desktop.service.ClinicoApiService.ConsultaPaciente;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PerfilUtente;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PrescricaoPaciente;
import com.gestaohospitalar.desktop.service.ClinicoApiService.VagaDisponivel;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class PacientePortalView {

    public enum Secao {
        INICIO,
        MARCAR_CONSULTA,
        CONSULTAS,
        PRESCRICOES,
        PROCESSO,
        NOTIFICACOES,
        DADOS_PESSOAIS
    }

    private final ClinicoApiService apiService;
    private final VBox root = new VBox(14);
    private final TabPane tabs = new TabPane();

    private final Label lblResumoInicio = new Label("Resumo do utente");
    private final Label lblProximaConsulta = new Label("Sem consulta marcada.");
    private final ListView<String> listaEspera = new ListView<>();
    private final ListView<ConsultaPaciente> listaConsultas = new ListView<>();
    private final ListView<PrescricaoPaciente> listaPrescricoes = new ListView<>();
    private final ListView<String> listaNotasLeitura = new ListView<>();
    private final ListView<String> listaNotificacoes = new ListView<>();

    private final List<String> esperaLocal = new ArrayList<>();
    private final List<String> notificacoesLocal = new ArrayList<>();

    private final TextArea txtPedidoRenovacao = new TextArea();
    private final Label lblIdentificacao = new Label();
    private final TextField txtMorada = new TextField();
    private final TextField txtCodigoPostal = new TextField();
    private final TextField txtLocalidade = new TextField();
    private final TextField txtTelefone = new TextField();

    private final ComboBox<String> comboEspecialidade = new ComboBox<>(
            FXCollections.observableArrayList("Cardiologia", "Medicina Geral", "Ortopedia")
    );
    private final TextField txtMedicoId = new TextField("1");
    private final DatePicker dpDataConsulta = new DatePicker(LocalDate.now());
    private final ComboBox<VagaDisponivel> comboVagas = new ComboBox<>();
    private final ComboBox<VagaDisponivel> comboVagaRemarcar = new ComboBox<>();
    private final Label lblEstado = new Label();

    private Consumer<Secao> onSecaoAlterada;
    private boolean sincronizandoAba = false;

    public PacientePortalView(ClinicoApiService apiService) {
        this.apiService = apiService;
        root.setPadding(new Insets(18));

        SessionManager session = SessionManager.getInstance();
        String nome = session.getNome() != null ? session.getNome() : "Utente";

        VBox headerCard = new VBox(4);
        headerCard.getStyleClass().add("card");
        headerCard.setPadding(new Insets(14));
        Label lblBemVindo = new Label("Portal do Paciente — " + nome);
        lblBemVindo.getStyleClass().add("page-title");
        Label lblSub = new Label("Marque consultas, acompanhe prescrições, histórico clínico e notificações.");
        lblSub.getStyleClass().add("page-subtitle");
        headerCard.getChildren().addAll(lblBemVindo, lblSub);

        configurarCelulas();
        comboEspecialidade.getSelectionModel().selectFirst();
        atualizarEstadoComboVagas(List.of());

        Tab tabInicio = new Tab("Início", criarPainelInicio());
        Tab tabMarcar = new Tab("Marcar consulta", criarPainelMarcarConsulta());
        Tab tabConsultas = new Tab("As minhas consultas", criarPainelConsultas());
        Tab tabPrescricoes = new Tab("As minhas prescrições", criarPainelPrescricoes());
        Tab tabProcesso = new Tab("Histórico clínico", criarPainelProcesso());
        Tab tabNotificacoes = new Tab("Notificações", criarPainelNotificacoes());
        Tab tabDados = new Tab("Dados pessoais", criarPainelDadosPessoais(nome));

        for (Tab t : new Tab[]{tabInicio, tabMarcar, tabConsultas, tabPrescricoes, tabProcesso, tabNotificacoes, tabDados}) {
            t.setClosable(false);
            tabs.getTabs().add(t);
        }

        tabs.getSelectionModel().selectedIndexProperty().addListener((obs, oldIdx, newIdx) -> {
            if (sincronizandoAba || newIdx == null) {
                return;
            }
            Secao secao = secaoPorIndice(newIdx.intValue());
            lblEstado.setText("");
            if (onSecaoAlterada != null) {
                onSecaoAlterada.accept(secao);
            }
        });

        lblEstado.getStyleClass().add("page-subtitle");
        root.getChildren().addAll(headerCard, tabs, lblEstado);
    }

    public void setOnSecaoAlterada(Consumer<Secao> onSecaoAlterada) {
        this.onSecaoAlterada = onSecaoAlterada;
    }

    public Parent getRoot() {
        return root;
    }

    public void abrirSecao(Secao secao) {
        sincronizandoAba = true;
        try {
            tabs.getSelectionModel().select(indicePorSecao(secao));
        } finally {
            sincronizandoAba = false;
        }
        lblEstado.setText("");
        carregar();
    }

    public void carregar() {
        SessionManager session = SessionManager.getInstance();
        Long utenteId = session.getUserId();
        lblEstado.setText("");

        if (utenteId == null) {
            lblResumoInicio.setText("Identificador de utente indisponível.");
            return;
        }

        List<ConsultaPaciente> consultas = List.of();
        try {
            consultas = apiService.listarConsultasPaciente(utenteId);
            listaConsultas.setItems(FXCollections.observableArrayList(consultas));
            if (consultas.isEmpty()) {
                lblProximaConsulta.setText("Sem consulta marcada.");
            } else {
                ConsultaPaciente c = consultas.get(0);
                lblProximaConsulta.setText("Próxima consulta: " + formatarDataHora(c.dataHora())
                        + (c.medico() != null && !c.medico().isBlank() ? " com " + c.medico() : "")
                        + " [" + c.estado() + "]");
            }
        } catch (Exception ex) {
            listaConsultas.setItems(FXCollections.observableArrayList());
            lblEstado.setText("Consultas: " + ex.getMessage());
        }

        try {
            listaPrescricoes.setItems(FXCollections.observableArrayList(apiService.listarPrescricoesPaciente(utenteId)));
        } catch (Exception ex) {
            listaPrescricoes.setItems(FXCollections.observableArrayList());
        }

        try {
            var notas = apiService.listarNotasClinicasPaciente(utenteId);
            if (notas.isEmpty()) {
                listaNotasLeitura.setItems(FXCollections.observableArrayList("Sem registos clínicos disponíveis."));
            } else {
                listaNotasLeitura.setItems(FXCollections.observableArrayList(
                        notas.stream()
                                .map(n -> "[" + (n.dataHora() != null && !n.dataHora().isBlank() ? formatarDataHora(n.dataHora()) : "Registo")
                                        + "] " + (n.autor() != null ? n.autor() : "Clínico")
                                        + " — " + (n.texto() != null ? n.texto() : ""))
                                .toList()
                ));
            }
        } catch (Exception ex) {
            listaNotasLeitura.setItems(FXCollections.observableArrayList("Histórico clínico indisponível."));
        }

        try {
            PerfilUtente perfil = apiService.obterDadosPaciente(utenteId);
            lblIdentificacao.setText("Utente n.º " + perfil.numeroUtente()
                    + (perfil.email() != null && !perfil.email().isBlank() ? " • " + perfil.email() : ""));
            if (txtMorada.getText().isBlank() && !perfil.morada().isBlank()) txtMorada.setText(perfil.morada());
            if (txtCodigoPostal.getText().isBlank() && !perfil.codigoPostal().isBlank()) txtCodigoPostal.setText(perfil.codigoPostal());
            if (txtLocalidade.getText().isBlank() && !perfil.localidade().isBlank()) txtLocalidade.setText(perfil.localidade());
            if (txtTelefone.getText().isBlank() && !perfil.telefone().isBlank()) txtTelefone.setText(perfil.telefone());
        } catch (Exception ignored) {
            lblIdentificacao.setText("Utente #" + utenteId);
        }

        atualizarListasLocais();
        lblResumoInicio.setText("Tem " + consultas.size() + " consulta(s) marcada(s) e " + esperaLocal.size() + " pedido(s) em lista de espera.");
    }

    private void atualizarEstadoComboVagas(List<VagaDisponivel> vagas) {
        boolean temVagas = vagas != null && !vagas.isEmpty();
        comboVagas.setItems(FXCollections.observableArrayList(temVagas ? vagas : List.of()));
        comboVagaRemarcar.setItems(FXCollections.observableArrayList(temVagas ? vagas : List.of()));
        comboVagaRemarcar.setDisable(!temVagas);
        if (temVagas) {
            comboVagas.getSelectionModel().selectFirst();
            comboVagaRemarcar.getSelectionModel().selectFirst();
        } else {
            comboVagas.getSelectionModel().clearSelection();
            comboVagaRemarcar.getSelectionModel().clearSelection();
        }
    }

    private void atualizarListasLocais() {
        listaEspera.setItems(FXCollections.observableArrayList(
                esperaLocal.isEmpty() ? List.of("Sem pedidos na lista de espera.") : esperaLocal
        ));
        listaNotificacoes.setItems(FXCollections.observableArrayList(
                notificacoesLocal.isEmpty() ? List.of("Sem notificações por ler.") : notificacoesLocal
        ));
    }

    private static int indicePorSecao(Secao secao) {
        return switch (secao) {
            case INICIO -> 0;
            case MARCAR_CONSULTA -> 1;
            case CONSULTAS -> 2;
            case PRESCRICOES -> 3;
            case PROCESSO -> 4;
            case NOTIFICACOES -> 5;
            case DADOS_PESSOAIS -> 6;
        };
    }

    private static Secao secaoPorIndice(int idx) {
        return switch (idx) {
            case 0 -> Secao.INICIO;
            case 1 -> Secao.MARCAR_CONSULTA;
            case 2 -> Secao.CONSULTAS;
            case 3 -> Secao.PRESCRICOES;
            case 4 -> Secao.PROCESSO;
            case 5 -> Secao.NOTIFICACOES;
            case 6 -> Secao.DADOS_PESSOAIS;
            default -> Secao.INICIO;
        };
    }

    private void configurarCelulas() {
        listaConsultas.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(ConsultaPaciente item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String dataFmt = formatarDataHora(item.dataHora());
                    String med = (item.medico() != null && !item.medico().isBlank()) ? "  •  " + item.medico() : "";
                    setText("Consulta #" + item.id() + "  •  " + dataFmt + med + "  [" + item.estado() + "]");
                }
            }
        });

        listaPrescricoes.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(PrescricaoPaciente item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String idTxt = item.id() != null ? "Receita #" + item.id() + "  •  " : "";
                    String valTxt = (item.validade() != null && !item.validade().isBlank())
                            ? "  •  Validade: " + formatarDataHora(item.validade())
                            : "";
                    setText(idTxt + item.resumo() + valTxt + "  [" + item.estado() + "]");
                }
            }
        });

        comboVagas.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(VagaDisponivel item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatarVaga(item));
            }
        });
        comboVagas.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(VagaDisponivel item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Selecione uma vaga" : formatarVaga(item));
            }
        });

        comboVagaRemarcar.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(VagaDisponivel item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatarVaga(item));
            }
        });
        comboVagaRemarcar.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(VagaDisponivel item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Sem vagas carregadas" : formatarVaga(item));
            }
        });
    }

    private static String formatarDataHora(String valor) {
        if (valor == null || valor.isBlank()) {
            return "";
        }
        String fmt = valor.replace('T', ' ');
        return fmt.length() >= 16 ? fmt.substring(0, 16) : fmt;
    }

    private static String formatarVaga(VagaDisponivel v) {
        String inicio = formatarDataHora(v.inicio());
        String fim = formatarDataHora(v.fim());
        return "Vaga #" + v.id() + " • " + inicio + (!fim.isBlank() ? " -> " + fim : "");
    }

    private VBox criarPainelInicio() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        Button btnIrMarcar = new Button("+ Marcar consulta");
        btnIrMarcar.getStyleClass().add("btn-primary");
        btnIrMarcar.setOnAction(e -> {
            abrirSecao(Secao.MARCAR_CONSULTA);
            if (onSecaoAlterada != null) {
                onSecaoAlterada.accept(Secao.MARCAR_CONSULTA);
            }
        });

        Button btnSairEspera = new Button("Sair da lista de espera");
        btnSairEspera.getStyleClass().add("btn-secondary");
        btnSairEspera.setOnAction(e -> {
            int idx = listaEspera.getSelectionModel().getSelectedIndex();
            if (esperaLocal.isEmpty() || idx < 0) {
                lblEstado.setText("Selecione um pedido ativo na lista de espera.");
                return;
            }
            esperaLocal.remove(idx);
            carregar();
            lblEstado.setText("Saiu da lista de espera.");
        });

        listaEspera.setPrefHeight(110);
        box.getChildren().addAll(
                lblResumoInicio,
                lblProximaConsulta,
                btnIrMarcar,
                new Label("Lista de espera"),
                listaEspera,
                btnSairEspera
        );
        return box;
    }

    private VBox criarPainelMarcarConsulta() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0, new Label("Especialidade"), comboEspecialidade);
        grid.addRow(1, new Label("ID do médico"), txtMedicoId);
        grid.addRow(2, new Label("Data"), dpDataConsulta);
        grid.addRow(3, new Label("Vaga disponível"), comboVagas);

        Button btnCarregarVagas = new Button("Carregar vagas");
        btnCarregarVagas.getStyleClass().add("btn-secondary");
        btnCarregarVagas.setOnAction(e -> carregarVagas());

        Button btnConfirmar = new Button("Confirmar marcação");
        btnConfirmar.getStyleClass().add("btn-primary");
        btnConfirmar.setOnAction(e -> confirmarMarcacao());

        Button btnListaEspera = new Button("Entrar na lista de espera");
        btnListaEspera.getStyleClass().add("btn-secondary");
        btnListaEspera.setOnAction(e -> {
            String esp = comboEspecialidade.getValue() != null ? comboEspecialidade.getValue() : "Consulta";
            esperaLocal.add(esp + " • Médico #" + txtMedicoId.getText().trim() + " [ATIVO]");
            notificacoesLocal.add(0, "[Nova] Entrada na lista de espera — " + esp);
            carregar();
            lblEstado.setText("Inscrito na lista de espera para " + esp + ".");
        });

        box.getChildren().addAll(grid, new HBox(10, btnCarregarVagas, btnConfirmar, btnListaEspera));
        return box;
    }

    private void carregarVagas() {
        try {
            Long medicoId = Long.parseLong(txtMedicoId.getText().trim());
            LocalDate data = dpDataConsulta.getValue();
            if (data == null) {
                lblEstado.setText("Escolha uma data.");
                return;
            }
            List<VagaDisponivel> vagas = apiService.listarVagasMedicoData(medicoId, data.format(DateTimeFormatter.ISO_LOCAL_DATE));
            atualizarEstadoComboVagas(vagas);
            lblEstado.setText(vagas.isEmpty() ? "Sem vagas para essa data." : vagas.size() + " vaga(s) carregada(s).");
        } catch (NumberFormatException ex) {
            lblEstado.setText("ID do médico inválido.");
        } catch (Exception ex) {
            lblEstado.setText("Erro ao carregar vagas: " + ex.getMessage());
        }
    }

    private void confirmarMarcacao() {
        VagaDisponivel vaga = comboVagas.getSelectionModel().getSelectedItem();
        Long utenteId = SessionManager.getInstance().getUserId();
        if (vaga == null || vaga.id() == null) {
            lblEstado.setText("Carregue e selecione uma vaga primeiro.");
            return;
        }
        try {
            apiService.marcarConsultaPaciente(vaga.id(), utenteId);
            notificacoesLocal.add(0, "[Nova] Consulta marcada — " + formatarDataHora(vaga.inicio()));
            carregar();
            FeedbackModals.mostrarConsultaMarcada(formatarDataHora(vaga.inicio()));
        } catch (ConflitoVagaException ex) {
            FeedbackModals.mostrarHorarioOcupado(this::carregarVagas);
        } catch (Exception ex) {
            lblEstado.setText("Erro ao marcar: " + ex.getMessage());
        }
    }

    private VBox criarPainelConsultas() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.getStyleClass().add("btn-secondary");
        btnAtualizar.setOnAction(e -> carregar());

        Button btnCancelar = new Button("Cancelar consulta");
        btnCancelar.setOnAction(e -> cancelarSelecionada());

        Button btnRemarcar = new Button("Remarcar");
        btnRemarcar.getStyleClass().add("btn-primary");
        btnRemarcar.setOnAction(e -> remarcarSelecionada());

        box.getChildren().addAll(
                new Label("As minhas consultas"),
                listaConsultas,
                new HBox(10, btnAtualizar, btnCancelar, comboVagaRemarcar, btnRemarcar)
        );
        return box;
    }

    private void cancelarSelecionada() {
        ConsultaPaciente sel = listaConsultas.getSelectionModel().getSelectedItem();
        if (sel == null || sel.id() == null) {
            lblEstado.setText("Selecione uma consulta para cancelar.");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Cancelar a consulta #" + sel.id() + "?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().filter(r -> r == ButtonType.YES).ifPresent(r -> {
            try {
                apiService.cancelarConsultaPaciente(sel.id());
                notificacoesLocal.add(0, "[Nova] Consulta #" + sel.id() + " cancelada.");
                carregar();
                lblEstado.setText("Consulta #" + sel.id() + " cancelada.");
            } catch (Exception ex) {
                lblEstado.setText("Erro ao cancelar: " + ex.getMessage());
            }
        });
    }

    private void remarcarSelecionada() {
        ConsultaPaciente sel = listaConsultas.getSelectionModel().getSelectedItem();
        VagaDisponivel novaVaga = comboVagaRemarcar.getSelectionModel().getSelectedItem();
        if (sel == null || sel.id() == null) {
            lblEstado.setText("Selecione uma consulta para remarcar.");
            return;
        }
        if (novaVaga == null || novaVaga.id() == null) {
            lblEstado.setText("Carregue vagas em 'Marcar consulta' para poder remarcar.");
            return;
        }
        try {
            apiService.remarcarConsultaPaciente(sel.id(), novaVaga.id());
            notificacoesLocal.add(0, "[Nova] Consulta #" + sel.id() + " remarcada para " + formatarDataHora(novaVaga.inicio()));
            carregar();
            lblEstado.setText("Consulta #" + sel.id() + " remarcada para " + formatarDataHora(novaVaga.inicio()) + ".");
        } catch (ConflitoVagaException ex) {
            FeedbackModals.mostrarHorarioOcupado(this::carregarVagas);
        } catch (Exception ex) {
            lblEstado.setText("Erro ao remarcar: " + ex.getMessage());
        }
    }

    private VBox criarPainelPrescricoes() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        txtPedidoRenovacao.setPromptText("Indique o medicamento para pedido de renovação...");
        txtPedidoRenovacao.setPrefRowCount(2);

        Button btnPedir = new Button("Pedir renovação");
        btnPedir.getStyleClass().add("btn-primary");
        btnPedir.setOnAction(e -> {
            String med = txtPedidoRenovacao.getText();
            if (med == null || med.isBlank()) {
                lblEstado.setText("Escreva o medicamento que pretende renovar.");
                return;
            }
            notificacoesLocal.add(0, "[Nova] Pedido de renovação registado — " + med.trim());
            txtPedidoRenovacao.clear();
            atualizarListasLocais();
            lblEstado.setText("Pedido de renovação registado na sessão (endpoint de renovações indisponível no backend).");
        });

        box.getChildren().addAll(new Label("Prescrições"), listaPrescricoes, txtPedidoRenovacao, btnPedir);
        return box;
    }

    private VBox criarPainelProcesso() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        Label aviso = new Label("Modo de consulta apenas — não é possível editar registos clínicos.");
        aviso.getStyleClass().add("badge-warn");
        box.getChildren().addAll(aviso, listaNotasLeitura);
        return box;
    }

    private VBox criarPainelNotificacoes() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        Button btnMarcarLidas = new Button("Marcar todas como lidas");
        btnMarcarLidas.getStyleClass().add("btn-secondary");
        btnMarcarLidas.setOnAction(e -> {
            notificacoesLocal.replaceAll(n -> n.replace("[Nova]", "[Lida]"));
            atualizarListasLocais();
            lblEstado.setText("Todas as notificações foram marcadas como lidas.");
        });

        CheckBox cbEmail = new CheckBox("Receber lembretes e decisões por email");
        cbEmail.setSelected(true);
        box.getChildren().addAll(btnMarcarLidas, listaNotificacoes, cbEmail);
        return box;
    }

    private VBox criarPainelDadosPessoais(String nome) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        Label aviso = new Label("Identificação em modo de leitura; contactos editáveis na sessão.");
        aviso.getStyleClass().add("badge-warn");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0, new Label("Morada"), txtMorada);
        grid.addRow(1, new Label("Código postal"), txtCodigoPostal);
        grid.addRow(2, new Label("Localidade"), txtLocalidade);
        grid.addRow(3, new Label("Telefone"), txtTelefone);

        Button btnGuardar = new Button("Guardar alterações");
        btnGuardar.getStyleClass().add("btn-primary");
        btnGuardar.setOnAction(e -> {
            String tel = txtTelefone.getText() != null ? txtTelefone.getText().trim() : "";
            if (!tel.matches("\\d{9}")) {
                lblEstado.setText("Introduza um número de telefone válido com 9 dígitos.");
                return;
            }
            lblEstado.setText("Contactos validados e guardados na sessão.");
        });

        box.getChildren().addAll(new Label("Utente: " + nome), lblIdentificacao, aviso, grid, btnGuardar);
        return box;
    }
}