package com.gestaohospitalar.desktop.controller;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.AcessoNegadoException;
import com.gestaohospitalar.desktop.service.ClinicoApiService.Diagnostico;
import com.gestaohospitalar.desktop.service.ClinicoApiService.NotaClinica;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PacienteAtribuido;
import com.gestaohospitalar.desktop.service.ClinicoApiService.SessaoExpiradaException;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import javafx.application.Platform;

public class PacientesEnfermeiroController {

    private final ClinicoApiService apiService;
    private final Runnable onSessaoExpirada;

    public PacientesEnfermeiroController(ClinicoApiService apiService, Runnable onSessaoExpirada) {
        this.apiService = apiService;
        this.onSessaoExpirada = onSessaoExpirada;
    }

    public void carregarPacientes(
            Runnable onInicio,
            Runnable onFim,
            Consumer<List<PacienteAtribuido>> onSucesso,
            Consumer<String> onAcessoNegado,
            Consumer<String> onErro
    ) {
        if (onInicio != null) {
            onInicio.run();
        }

        CompletableFuture.runAsync(() -> {
            try {
                List<PacienteAtribuido> pacientes = apiService.listarPacientesAtribuidosEnfermeiro();
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onSucesso != null) {
                        onSucesso.accept(pacientes);
                    }
                });
            } catch (SessaoExpiradaException ex) {
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onSessaoExpirada != null) {
                        onSessaoExpirada.run();
                    }
                });
            } catch (AcessoNegadoException ex) {
                String msg = ex.getMessage() != null ? ex.getMessage() : "Acesso negado.";
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onAcessoNegado != null) {
                        onAcessoNegado.accept(msg);
                    }
                });
            } catch (Exception ex) {
                String msg = (ex.getMessage() != null && !ex.getMessage().isBlank())
                        ? ex.getMessage()
                        : "Erro ao carregar pacientes.";
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onErro != null) {
                        onErro.accept(msg);
                    }
                });
            }
        });
    }

    public void carregarNotasPaciente(
            Long pacienteId,
            Runnable onInicio,
            Runnable onFim,
            Consumer<List<NotaClinica>> onSucesso,
            Consumer<String> onErro
    ) {
        if (onInicio != null) {
            onInicio.run();
        }

        CompletableFuture.runAsync(() -> {
            try {
                List<NotaClinica> notas = apiService.listarNotasClinicasPaciente(pacienteId);
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onSucesso != null) {
                        onSucesso.accept(notas);
                    }
                });
            } catch (SessaoExpiradaException ex) {
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onSessaoExpirada != null) {
                        onSessaoExpirada.run();
                    }
                });
            } catch (Exception ex) {
                String msg = (ex.getMessage() != null && !ex.getMessage().isBlank())
                        ? ex.getMessage()
                        : "Erro ao carregar notas clínicas.";
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onErro != null) {
                        onErro.accept(msg);
                    }
                });
            }
        });
    }

    public void criarNotaClinica(
            Long medicoId,
            Long pacienteId,
            String texto,
            Runnable onInicio,
            Runnable onFim,
            Consumer<NotaClinica> onSucesso,
            Consumer<String> onErro
    ) {
        if (onInicio != null) {
            onInicio.run();
        }

        CompletableFuture.runAsync(() -> {
            try {
                NotaClinica criada = apiService.criarNotaClinica(medicoId, pacienteId, texto);
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onSucesso != null) {
                        onSucesso.accept(criada);
                    }
                });
            } catch (SessaoExpiradaException ex) {
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onSessaoExpirada != null) {
                        onSessaoExpirada.run();
                    }
                });
            } catch (Exception ex) {
                String msg = (ex.getMessage() != null && !ex.getMessage().isBlank())
                        ? ex.getMessage()
                        : "Erro ao guardar nota clínica.";
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onErro != null) {
                        onErro.accept(msg);
                    }
                });
            }
        });
    }

    public void editarNotaClinica(
            Long notaId,
            Long pacienteId,
            String texto,
            Runnable onInicio,
            Runnable onFim,
            Consumer<NotaClinica> onSucesso,
            Consumer<String> onErro
    ) {
        if (onInicio != null) {
            onInicio.run();
        }

        CompletableFuture.runAsync(() -> {
            try {
                NotaClinica editada = apiService.editarNotaClinica(notaId, pacienteId, texto);
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onSucesso != null) {
                        onSucesso.accept(editada);
                    }
                });
            } catch (SessaoExpiradaException ex) {
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onSessaoExpirada != null) {
                        onSessaoExpirada.run();
                    }
                });
            } catch (Exception ex) {
                String msg = (ex.getMessage() != null && !ex.getMessage().isBlank())
                        ? ex.getMessage()
                        : "Erro ao atualizar nota clínica.";
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onErro != null) {
                        onErro.accept(msg);
                    }
                });
            }
        });
    }

    public void criarDiagnostico(
            Long medicoId,
            Long pacienteId,
            String codigoCID,
            String descricao,
            Runnable onInicio,
            Runnable onFim,
            Consumer<Diagnostico> onSucesso,
            Consumer<String> onErro
    ) {
        if (onInicio != null) {
            onInicio.run();
        }

        CompletableFuture.runAsync(() -> {
            try {
                Diagnostico criado = apiService.criarDiagnostico(medicoId, pacienteId, codigoCID, descricao);
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onSucesso != null) {
                        onSucesso.accept(criado);
                    }
                });
            } catch (SessaoExpiradaException ex) {
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onSessaoExpirada != null) {
                        onSessaoExpirada.run();
                    }
                });
            } catch (Exception ex) {
                String msg = (ex.getMessage() != null && !ex.getMessage().isBlank())
                        ? ex.getMessage()
                        : "Erro ao registar diagnóstico.";
                Platform.runLater(() -> {
                    if (onFim != null) {
                        onFim.run();
                    }
                    if (onErro != null) {
                        onErro.accept(msg);
                    }
                });
            }
        });
    }

    public void logout() {
        SessionManager.getInstance().expirarSessao();
        if (onSessaoExpirada != null) {
            onSessaoExpirada.run();
        }
    }
}