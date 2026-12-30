package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.BlocoHorario;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.util.List;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class HorarioTrabalhoView {

    private static final List<String> DIAS_API = List.of(
            "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"
    );

    private static final Map<String, String> DIAS_PT = Map.of(
            "MONDAY", "Segunda-feira",
            "TUESDAY", "Terça-feira",
            "WEDNESDAY", "Quarta-feira",
            "THURSDAY", "Quinta-feira",
            "FRIDAY", "Sexta-feira",
            "SATURDAY", "Sábado",
            "SUNDAY", "Domingo"
    );

    private final ClinicoApiService apiService;
    private final VBox root = new VBox(12);
    private final ListView<BlocoHorario> listaBlocos = new ListView<>();
    private final ComboBox<String> comboDia = new ComboBox<>(FXCollections.observableArrayList(DIAS_API));
    private final TextField txtInicio = new TextField("09:00");
    private final TextField txtFim = new TextField("13:00");
    private final TextField txtDuracao = new TextField("30");
    private final Label lblEstado = new Label();

    public HorarioTrabalhoView(ClinicoApiService apiService) {
        this.apiService = apiService;
        root.setPadding(new Insets(18));

        Label titulo = new Label("Horário de Trabalho e Geração de Vagas");
        titulo.getStyleClass().add("page-title");

        comboDia.getSelectionModel().selectFirst();
        comboDia.setConverter(new StringConverter<>() {
            @Override
            public String toString(String diaApi) {
                return formatarDiaPt(diaApi);
            }

            @Override
            public String fromString(String string) {
                return DIAS_PT.entrySet().stream()
                        .filter(e -> e.getValue().equalsIgnoreCase(string))
                        .map(Map.Entry::getKey)
                        .findFirst()
                        .orElse(string);
            }
        });

        listaBlocos.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(BlocoHorario item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String inicio = formatarHora(item.inicio());
                    String fim = formatarHora(item.fim());
                    setText(formatarDiaPt(item.diaSemana()) + "  •  " + inicio + " – " + fim
                            + "  (" + item.duracaoMinutos() + " min/consulta)");
                }
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("Dia da semana"), comboDia, new Label("Duração (min)"), txtDuracao);
        form.addRow(1, new Label("Hora início"), txtInicio, new Label("Hora fim"), txtFim);

        Button btnGuardar = new Button("Guardar bloco e gerar vagas");
        btnGuardar.getStyleClass().add("btn-primary");
        btnGuardar.setOnAction(e -> guardar());

        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.getStyleClass().add("btn-secondary");
        btnAtualizar.setOnAction(e -> carregar());

        root.getChildren().addAll(
                titulo,
                listaBlocos,
                form,
                new HBox(10, btnGuardar, btnAtualizar),
                lblEstado
        );
    }

    public Parent getRoot() {
        return root;
    }

    public void carregar() {
        lblEstado.setText("");
        try {
            Long medicoId = SessionManager.getInstance().getUserId();
            List<BlocoHorario> blocos = apiService.listarHorarios(medicoId);
            listaBlocos.setItems(FXCollections.observableArrayList(blocos));
        } catch (Exception ex) {
            lblEstado.setText("Erro ao carregar horário: " + ex.getMessage());
        }
    }

    private void guardar() {
        lblEstado.setText("");
        try {
            Long medicoId = SessionManager.getInstance().getUserId();
            int duracao = Integer.parseInt(txtDuracao.getText().trim());
            String diaApi = comboDia.getValue() != null ? comboDia.getValue() : "MONDAY";
            String payload = String.format(
                    "{\"diaSemana\":\"%s\",\"horaInicio\":\"%s\",\"horaFim\":\"%s\",\"duracaoConsulta\":%d}",
                    diaApi,
                    txtInicio.getText().trim(),
                    txtFim.getText().trim(),
                    duracao
            );
            apiService.guardarEGerarVagas(medicoId, payload);
            carregar();
            lblEstado.setText("Horário guardado e vagas geradas com sucesso.");
        } catch (NumberFormatException ex) {
            lblEstado.setText("Duração inválida.");
        } catch (Exception ex) {
            lblEstado.setText("Erro ao guardar horário: " + ex.getMessage());
        }
    }

    private static String formatarDiaPt(String diaApi) {
        if (diaApi == null || diaApi.isBlank()) {
            return "—";
        }
        return DIAS_PT.getOrDefault(diaApi.trim().toUpperCase(), diaApi);
    }

    private static String formatarHora(String hora) {
        if (hora == null || hora.isBlank()) {
            return "—";
        }
        String h = hora.trim();
        return h.length() >= 5 ? h.substring(0, 5) : h;
    }
}