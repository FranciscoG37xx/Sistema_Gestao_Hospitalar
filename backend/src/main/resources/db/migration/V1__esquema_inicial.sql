-- =====================================================================
-- Sistema de Gestão Hospitalar - Esquema inicial (Flyway V1)
-- Derivado do diagrama de classes (secção 5.1 do relatório).
-- MySQL 8.0+, InnoDB, utf8mb4.
--
-- Convenções:
--   * tabelas e colunas em snake_case, no singular (nome da classe);
--   * chaves primárias BIGINT AUTO_INCREMENT (Long);
--   * enumerações guardadas como texto (@Enumerated(EnumType.STRING))
--     com CHECK a limitar os valores;
--   * herança de Utilizador mapeada com JOINED (uma tabela por classe);
--   * FK sem ações em cascata (dados clínicos nunca são apagados por
--     arrasto); só as tabelas de ligação e as linhas de prescrição usam
--     ON DELETE CASCADE.
-- =====================================================================

-- ---------------------------------------------------------------------
-- Pacote identidade
-- ---------------------------------------------------------------------
CREATE TABLE utilizador (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nome           VARCHAR(150) NOT NULL,
    email          VARCHAR(190) NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,                  -- hash (ex.: bcrypt), nunca texto simples (RNF01)
    ativo          BOOLEAN      NOT NULL DEFAULT TRUE,
    perfil         VARCHAR(20)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_utilizador_email UNIQUE (email),
    CONSTRAINT ck_utilizador_perfil CHECK (perfil IN ('PACIENTE','MEDICO','ENFERMEIRO','TECNICO_TI'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE paciente (
    id               BIGINT       NOT NULL,
    numero_utente    VARCHAR(20)  NOT NULL,
    data_nascimento  DATE         NOT NULL,
    nif              VARCHAR(9)   NULL,
    telefone         VARCHAR(20)  NULL,                    -- necessário para atualizarContactos() (CU006); não consta nos atributos do diagrama
    -- Morada (value object, @Embedded)
    rua              VARCHAR(150) NULL,
    codigo_postal    VARCHAR(10)  NULL,
    localidade       VARCHAR(80)  NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_paciente_numero_utente UNIQUE (numero_utente),
    CONSTRAINT uq_paciente_nif UNIQUE (nif),
    CONSTRAINT fk_paciente_utilizador FOREIGN KEY (id) REFERENCES utilizador (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE profissional_saude (
    id              BIGINT      NOT NULL,
    numero_cedula   VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_profissional_cedula UNIQUE (numero_cedula),
    CONSTRAINT fk_profissional_utilizador FOREIGN KEY (id) REFERENCES utilizador (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE medico (
    id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_medico_profissional FOREIGN KEY (id) REFERENCES profissional_saude (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE enfermeiro (
    id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_enfermeiro_profissional FOREIGN KEY (id) REFERENCES profissional_saude (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE especialidade (
    id    BIGINT       NOT NULL AUTO_INCREMENT,
    nome  VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_especialidade_nome UNIQUE (nome)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Medico 1..* <-> 1..* Especialidade
CREATE TABLE medico_especialidade (
    medico_id         BIGINT NOT NULL,
    especialidade_id  BIGINT NOT NULL,
    PRIMARY KEY (medico_id, especialidade_id),
    CONSTRAINT fk_medesp_medico        FOREIGN KEY (medico_id)        REFERENCES medico (id)        ON DELETE CASCADE,
    CONSTRAINT fk_medesp_especialidade FOREIGN KEY (especialidade_id) REFERENCES especialidade (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_medesp_especialidade ON medico_especialidade (especialidade_id);

CREATE TABLE sessao (
    token            VARCHAR(64) NOT NULL,
    utilizador_id    BIGINT      NOT NULL,
    inicio           DATETIME(6) NOT NULL,
    ultima_atividade DATETIME(6) NOT NULL,                 -- expira após 15 min sem atividade (RNF06)
    PRIMARY KEY (token),
    CONSTRAINT fk_sessao_utilizador FOREIGN KEY (utilizador_id) REFERENCES utilizador (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_sessao_utilizador ON sessao (utilizador_id);
CREATE INDEX idx_sessao_ultima_atividade ON sessao (ultima_atividade);

-- ---------------------------------------------------------------------
-- Pacote clínico (processo clínico é criado antes das tabelas que o usam)
-- ---------------------------------------------------------------------
CREATE TABLE processo_clinico (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    paciente_id      BIGINT      NOT NULL,
    numero_processo  VARCHAR(20) NOT NULL,
    data_abertura    DATE        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_processo_paciente UNIQUE (paciente_id),          -- um processo por paciente
    CONSTRAINT uq_processo_numero   UNIQUE (numero_processo),
    CONSTRAINT fk_processo_paciente FOREIGN KEY (paciente_id) REFERENCES paciente (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Auditoria de acessos (RGPD, CU007)
CREATE TABLE registo_acesso (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    utilizador_id        BIGINT       NOT NULL,
    processo_clinico_id  BIGINT       NULL,
    data_hora            DATETIME(6)  NOT NULL,
    acao                 VARCHAR(50)  NOT NULL,
    recurso              VARCHAR(200) NOT NULL,
    permitido            BOOLEAN      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_registo_utilizador FOREIGN KEY (utilizador_id)       REFERENCES utilizador (id),
    CONSTRAINT fk_registo_processo   FOREIGN KEY (processo_clinico_id) REFERENCES processo_clinico (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_registo_utilizador_data ON registo_acesso (utilizador_id, data_hora);
CREATE INDEX idx_registo_processo_data   ON registo_acesso (processo_clinico_id, data_hora);

-- Quem pode aceder a que processo (CU007 / PoliticaAcessoProcesso)
CREATE TABLE atribuicao_clinica (
    id                   BIGINT NOT NULL AUTO_INCREMENT,
    profissional_id      BIGINT NOT NULL,
    processo_clinico_id  BIGINT NOT NULL,
    data_inicio          DATE   NOT NULL,
    data_fim             DATE   NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_atribuicao_datas CHECK (data_fim IS NULL OR data_fim >= data_inicio),
    CONSTRAINT fk_atribuicao_profissional FOREIGN KEY (profissional_id)     REFERENCES profissional_saude (id),
    CONSTRAINT fk_atribuicao_processo     FOREIGN KEY (processo_clinico_id) REFERENCES processo_clinico (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_atribuicao_acesso ON atribuicao_clinica (profissional_id, processo_clinico_id, data_inicio);
CREATE INDEX idx_atribuicao_processo ON atribuicao_clinica (processo_clinico_id);

-- ---------------------------------------------------------------------
-- Pacote agendamento
-- ---------------------------------------------------------------------
CREATE TABLE horario_trabalho (
    id                      BIGINT      NOT NULL AUTO_INCREMENT,
    medico_id               BIGINT      NOT NULL,
    dia_semana              VARCHAR(9)  NOT NULL,           -- java.time.DayOfWeek (STRING)
    hora_inicio             TIME        NOT NULL,
    hora_fim                TIME        NOT NULL,
    duracao_consulta_min    INT         NOT NULL,
    ativo                   BOOLEAN     NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT ck_horario_dia CHECK (dia_semana IN ('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY')),
    CONSTRAINT ck_horario_horas CHECK (hora_fim > hora_inicio),
    CONSTRAINT ck_horario_duracao CHECK (duracao_consulta_min > 0),
    CONSTRAINT fk_horario_medico FOREIGN KEY (medico_id) REFERENCES medico (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_horario_medico ON horario_trabalho (medico_id);

CREATE TABLE vaga (
    id                   BIGINT      NOT NULL AUTO_INCREMENT,
    medico_id            BIGINT      NOT NULL,
    horario_trabalho_id  BIGINT      NULL,
    inicio               DATETIME    NOT NULL,
    fim                  DATETIME    NOT NULL,
    estado               VARCHAR(10) NOT NULL DEFAULT 'LIVRE',
    versao               BIGINT      NOT NULL DEFAULT 0,        -- @Version: controlo de concorrência otimista (RNF05)
    PRIMARY KEY (id),
    -- Garante, ao nível da BD, que o mesmo médico nunca tem duas vagas à mesma hora (RNF05)
    CONSTRAINT uq_vaga_medico_inicio UNIQUE (medico_id, inicio),
    CONSTRAINT ck_vaga_estado CHECK (estado IN ('LIVRE','OCUPADA','BLOQUEADA')),
    CONSTRAINT ck_vaga_intervalo CHECK (fim > inicio),
    CONSTRAINT fk_vaga_medico  FOREIGN KEY (medico_id)           REFERENCES medico (id),
    CONSTRAINT fk_vaga_horario FOREIGN KEY (horario_trabalho_id) REFERENCES horario_trabalho (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_vaga_disponibilidade ON vaga (medico_id, estado, inicio);   -- consulta de horários livres
CREATE INDEX idx_vaga_estado_inicio   ON vaga (estado, inicio);              -- lista de espera / limpeza
CREATE INDEX idx_vaga_horario         ON vaga (horario_trabalho_id);

CREATE TABLE consulta (
    id                 BIGINT      NOT NULL AUTO_INCREMENT,
    paciente_id        BIGINT      NOT NULL,
    medico_id          BIGINT      NOT NULL,
    vaga_id            BIGINT      NOT NULL,
    estado             VARCHAR(25) NOT NULL DEFAULT 'AGENDADA',
    criada_em          DATETIME(6) NOT NULL,
    lembrete_enviado   BOOLEAN     NOT NULL DEFAULT FALSE,     -- evita lembretes de 24 h duplicados (CU018)
    -- Coluna calculada: só as consultas não canceladas "ocupam" a vaga.
    -- O índice único garante no máximo uma consulta ativa por vaga e permite
    -- manter as canceladas no histórico. Não precisa de mapeamento no JPA.
    vaga_ocupada_id    BIGINT GENERATED ALWAYS AS (CASE WHEN estado <> 'CANCELADA' THEN vaga_id ELSE NULL END) STORED,
    PRIMARY KEY (id),
    CONSTRAINT uq_consulta_vaga_ativa UNIQUE (vaga_ocupada_id),
    CONSTRAINT ck_consulta_estado CHECK (estado IN ('AGENDADA','PRESENCA_CONFIRMADA','REALIZADA','CANCELADA','FALTOU')),
    CONSTRAINT fk_consulta_paciente FOREIGN KEY (paciente_id) REFERENCES paciente (id),
    CONSTRAINT fk_consulta_medico   FOREIGN KEY (medico_id)   REFERENCES medico (id),
    CONSTRAINT fk_consulta_vaga     FOREIGN KEY (vaga_id)     REFERENCES vaga (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_consulta_paciente ON consulta (paciente_id, estado);          -- «Minhas consultas»
CREATE INDEX idx_consulta_medico   ON consulta (medico_id, estado);
CREATE INDEX idx_consulta_vaga     ON consulta (vaga_id);
CREATE INDEX idx_consulta_lembrete ON consulta (estado, lembrete_enviado);     -- tarefa agendada de 15 em 15 min

CREATE TABLE pedido_lista_espera (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    paciente_id      BIGINT      NOT NULL,
    medico_id        BIGINT      NULL,
    especialidade_id BIGINT      NULL,
    consulta_id      BIGINT      NULL,                         -- consulta criada quando o pedido é atendido (CU015)
    data_pedido      DATETIME(6) NOT NULL,
    data_inicio      DATE        NOT NULL,
    data_fim         DATE        NOT NULL,
    estado           VARCHAR(10) NOT NULL DEFAULT 'ATIVO',
    PRIMARY KEY (id),
    CONSTRAINT uq_pedido_espera_consulta UNIQUE (consulta_id),
    CONSTRAINT ck_pedido_espera_estado CHECK (estado IN ('ATIVO','ATENDIDO','CANCELADO')),
    CONSTRAINT ck_pedido_espera_datas  CHECK (data_fim >= data_inicio),
    CONSTRAINT ck_pedido_espera_alvo   CHECK (medico_id IS NOT NULL OR especialidade_id IS NOT NULL),  -- pelo menos um preenchido
    CONSTRAINT fk_pedido_espera_paciente      FOREIGN KEY (paciente_id)      REFERENCES paciente (id),
    CONSTRAINT fk_pedido_espera_medico        FOREIGN KEY (medico_id)        REFERENCES medico (id),
    CONSTRAINT fk_pedido_espera_especialidade FOREIGN KEY (especialidade_id) REFERENCES especialidade (id),
    CONSTRAINT fk_pedido_espera_consulta      FOREIGN KEY (consulta_id)      REFERENCES consulta (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_pedido_espera_fila ON pedido_lista_espera (estado, data_pedido);
CREATE INDEX idx_pedido_espera_medico ON pedido_lista_espera (medico_id, estado);
CREATE INDEX idx_pedido_espera_especialidade ON pedido_lista_espera (especialidade_id, estado);
CREATE INDEX idx_pedido_espera_paciente ON pedido_lista_espera (paciente_id);

-- ---------------------------------------------------------------------
-- Pacote clínico (continuação)
-- ---------------------------------------------------------------------
CREATE TABLE nota_clinica (
    id                   BIGINT      NOT NULL AUTO_INCREMENT,
    processo_clinico_id  BIGINT      NOT NULL,
    medico_id            BIGINT      NOT NULL,                 -- autor
    consulta_id          BIGINT      NULL,
    texto                TEXT        NOT NULL,
    criada_em            DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_nota_processo FOREIGN KEY (processo_clinico_id) REFERENCES processo_clinico (id),
    CONSTRAINT fk_nota_medico   FOREIGN KEY (medico_id)           REFERENCES medico (id),
    CONSTRAINT fk_nota_consulta FOREIGN KEY (consulta_id)         REFERENCES consulta (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_nota_processo ON nota_clinica (processo_clinico_id, criada_em);
CREATE INDEX idx_nota_medico   ON nota_clinica (medico_id);
CREATE INDEX idx_nota_consulta ON nota_clinica (consulta_id);

-- Cada edição guarda o texto anterior (histórico nunca se perde)
CREATE TABLE revisao_nota (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    nota_clinica_id  BIGINT      NOT NULL,
    texto_anterior   TEXT        NOT NULL,
    alterada_em      DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_revisao_nota FOREIGN KEY (nota_clinica_id) REFERENCES nota_clinica (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_revisao_nota ON revisao_nota (nota_clinica_id, alterada_em);

CREATE TABLE diagnostico (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    processo_clinico_id  BIGINT       NOT NULL,
    medico_id            BIGINT       NOT NULL,
    codigo_cid           VARCHAR(10)  NOT NULL,
    descricao            VARCHAR(255) NOT NULL,
    data                 DATE         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_diagnostico_processo FOREIGN KEY (processo_clinico_id) REFERENCES processo_clinico (id),
    CONSTRAINT fk_diagnostico_medico   FOREIGN KEY (medico_id)           REFERENCES medico (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_diagnostico_processo ON diagnostico (processo_clinico_id, data);
CREATE INDEX idx_diagnostico_medico   ON diagnostico (medico_id);

-- ---------------------------------------------------------------------
-- Pacote prescrição (catálogo de substâncias e medicamentos)
-- ---------------------------------------------------------------------
CREATE TABLE substancia (
    id    BIGINT       NOT NULL AUTO_INCREMENT,
    nome  VARCHAR(150) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_substancia_nome UNIQUE (nome)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE medicamento (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    nome                 VARCHAR(150) NOT NULL,
    dosagem              VARCHAR(50)  NOT NULL,
    dose_max_diaria_mg   INT          NOT NULL,                -- usada pela RegraDoseMaxima
    PRIMARY KEY (id),
    CONSTRAINT uq_medicamento_nome_dosagem UNIQUE (nome, dosagem),
    CONSTRAINT ck_medicamento_dose CHECK (dose_max_diaria_mg > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Medicamento 0..* -> 1..* Substancia («contém»)
CREATE TABLE medicamento_substancia (
    medicamento_id  BIGINT NOT NULL,
    substancia_id   BIGINT NOT NULL,
    PRIMARY KEY (medicamento_id, substancia_id),
    CONSTRAINT fk_medsub_medicamento FOREIGN KEY (medicamento_id) REFERENCES medicamento (id) ON DELETE CASCADE,
    CONSTRAINT fk_medsub_substancia  FOREIGN KEY (substancia_id)  REFERENCES substancia (id)  ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_medsub_substancia ON medicamento_substancia (substancia_id);   -- cruzar com alergias

CREATE TABLE alergia (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    processo_clinico_id  BIGINT       NOT NULL,
    substancia_id        BIGINT       NOT NULL,
    gravidade            VARCHAR(10)  NOT NULL,
    observacoes          VARCHAR(500) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_alergia_processo_substancia UNIQUE (processo_clinico_id, substancia_id),
    CONSTRAINT ck_alergia_gravidade CHECK (gravidade IN ('LEVE','MODERADA','GRAVE')),
    CONSTRAINT fk_alergia_processo   FOREIGN KEY (processo_clinico_id) REFERENCES processo_clinico (id),
    CONSTRAINT fk_alergia_substancia FOREIGN KEY (substancia_id)       REFERENCES substancia (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_alergia_substancia ON alergia (substancia_id);

-- Interações conhecidas entre pares de substâncias (RegraInteracao).
-- A aplicação deve consultar o par nas duas ordens (A,B) e (B,A).
CREATE TABLE interacao (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    substancia_a_id  BIGINT       NOT NULL,
    substancia_b_id  BIGINT       NOT NULL,
    nivel            VARCHAR(12)  NOT NULL,
    descricao        VARCHAR(500) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_interacao_par UNIQUE (substancia_a_id, substancia_b_id),
    CONSTRAINT ck_interacao_distintas CHECK (substancia_a_id <> substancia_b_id),
    CONSTRAINT ck_interacao_nivel CHECK (nivel IN ('INFO','AVISO','BLOQUEANTE')),
    CONSTRAINT fk_interacao_a FOREIGN KEY (substancia_a_id) REFERENCES substancia (id),
    CONSTRAINT fk_interacao_b FOREIGN KEY (substancia_b_id) REFERENCES substancia (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_interacao_b ON interacao (substancia_b_id);

CREATE TABLE prescricao (
    id                   BIGINT      NOT NULL AUTO_INCREMENT,
    processo_clinico_id  BIGINT      NOT NULL,
    medico_id            BIGINT      NOT NULL,
    consulta_id          BIGINT      NOT NULL,
    data_emissao         DATETIME(6) NULL,                     -- preenchida em emitir(); nula enquanto RASCUNHO
    validade             DATE        NULL,
    estado               VARCHAR(12) NOT NULL DEFAULT 'RASCUNHO',
    renovavel            BOOLEAN     NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    CONSTRAINT ck_prescricao_estado CHECK (estado IN ('RASCUNHO','EMITIDA','DISPENSADA','ANULADA')),
    CONSTRAINT fk_prescricao_processo FOREIGN KEY (processo_clinico_id) REFERENCES processo_clinico (id),
    CONSTRAINT fk_prescricao_medico   FOREIGN KEY (medico_id)           REFERENCES medico (id),
    CONSTRAINT fk_prescricao_consulta FOREIGN KEY (consulta_id)         REFERENCES consulta (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_prescricao_processo ON prescricao (processo_clinico_id, data_emissao);   -- «Minhas prescrições»
CREATE INDEX idx_prescricao_medico   ON prescricao (medico_id);
CREATE INDEX idx_prescricao_consulta ON prescricao (consulta_id);

CREATE TABLE linha_prescricao (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    prescricao_id   BIGINT       NOT NULL,
    medicamento_id  BIGINT       NOT NULL,
    dose            VARCHAR(50)  NOT NULL,
    posologia       VARCHAR(150) NOT NULL,
    duracao_dias    INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_linha_duracao CHECK (duracao_dias > 0),
    CONSTRAINT fk_linha_prescricao   FOREIGN KEY (prescricao_id)  REFERENCES prescricao (id)   ON DELETE CASCADE,
    CONSTRAINT fk_linha_medicamento  FOREIGN KEY (medicamento_id) REFERENCES medicamento (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_linha_prescricao  ON linha_prescricao (prescricao_id);
CREATE INDEX idx_linha_medicamento ON linha_prescricao (medicamento_id);

-- Alertas gerados na validação clínica (CU022/CU023)
CREATE TABLE alerta_clinico (
    id                   BIGINT        NOT NULL AUTO_INCREMENT,
    prescricao_id        BIGINT        NOT NULL,
    justificado_por_id   BIGINT        NULL,                   -- médico que justificou (CU023)
    mensagem             VARCHAR(500)  NOT NULL,
    nivel                VARCHAR(12)   NOT NULL,
    regra                VARCHAR(60)   NOT NULL,
    justificacao         VARCHAR(1000) NULL,
    confirmado_em        DATETIME(6)   NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_alerta_nivel CHECK (nivel IN ('INFO','AVISO','BLOQUEANTE')),
    CONSTRAINT fk_alerta_prescricao FOREIGN KEY (prescricao_id)      REFERENCES prescricao (id),
    CONSTRAINT fk_alerta_medico     FOREIGN KEY (justificado_por_id) REFERENCES medico (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_alerta_prescricao ON alerta_clinico (prescricao_id);
CREATE INDEX idx_alerta_medico     ON alerta_clinico (justificado_por_id);

CREATE TABLE pedido_renovacao (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    paciente_id          BIGINT       NOT NULL,
    prescricao_id        BIGINT       NOT NULL,                -- prescrição a renovar
    medico_id            BIGINT       NULL,                    -- quem decidiu
    nova_prescricao_id   BIGINT       NULL,                    -- criada quando o pedido é aprovado
    data_pedido          DATETIME(6)  NOT NULL,
    estado               VARCHAR(10)  NOT NULL DEFAULT 'PENDENTE',
    data_decisao         DATETIME(6)  NULL,
    motivo_recusa        VARCHAR(500) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_renovacao_nova_prescricao UNIQUE (nova_prescricao_id),
    CONSTRAINT ck_renovacao_estado CHECK (estado IN ('PENDENTE','APROVADO','RECUSADO')),
    CONSTRAINT fk_renovacao_paciente   FOREIGN KEY (paciente_id)        REFERENCES paciente (id),
    CONSTRAINT fk_renovacao_prescricao FOREIGN KEY (prescricao_id)      REFERENCES prescricao (id),
    CONSTRAINT fk_renovacao_medico     FOREIGN KEY (medico_id)          REFERENCES medico (id),
    CONSTRAINT fk_renovacao_nova       FOREIGN KEY (nova_prescricao_id) REFERENCES prescricao (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_renovacao_medico_estado ON pedido_renovacao (medico_id, estado);   -- pedidos pendentes do médico
CREATE INDEX idx_renovacao_paciente      ON pedido_renovacao (paciente_id, estado);
CREATE INDEX idx_renovacao_prescricao    ON pedido_renovacao (prescricao_id);

-- ---------------------------------------------------------------------
-- Pacote exames
-- ---------------------------------------------------------------------
CREATE TABLE requisicao_exame (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    processo_clinico_id  BIGINT       NOT NULL,
    consulta_id          BIGINT       NOT NULL,
    medico_id            BIGINT       NOT NULL,
    tipo                 VARCHAR(15)  NOT NULL,
    descricao            VARCHAR(500) NOT NULL,
    data_requisicao      DATETIME(6)  NOT NULL,
    estado               VARCHAR(10)  NOT NULL DEFAULT 'PENDENTE',
    PRIMARY KEY (id),
    CONSTRAINT ck_requisicao_tipo   CHECK (tipo IN ('LABORATORIAL','IMAGEM')),
    CONSTRAINT ck_requisicao_estado CHECK (estado IN ('PENDENTE','EM_CURSO','CONCLUIDA','CANCELADA')),
    CONSTRAINT fk_requisicao_processo FOREIGN KEY (processo_clinico_id) REFERENCES processo_clinico (id),
    CONSTRAINT fk_requisicao_consulta FOREIGN KEY (consulta_id)         REFERENCES consulta (id),
    CONSTRAINT fk_requisicao_medico   FOREIGN KEY (medico_id)           REFERENCES medico (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_requisicao_processo ON requisicao_exame (processo_clinico_id, data_requisicao);
CREATE INDEX idx_requisicao_consulta ON requisicao_exame (consulta_id);
CREATE INDEX idx_requisicao_medico   ON requisicao_exame (medico_id);

CREATE TABLE resultado_exame (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    requisicao_exame_id  BIGINT       NOT NULL,
    data_resultado       DATETIME(6)  NOT NULL,
    relatorio            TEXT         NULL,
    ficheiro_anexo       VARCHAR(255) NULL,                    -- caminho/nome do ficheiro (não o conteúdo)
    PRIMARY KEY (id),
    CONSTRAINT uq_resultado_requisicao UNIQUE (requisicao_exame_id),   -- 1 requisição : 0..1 resultado
    CONSTRAINT fk_resultado_requisicao FOREIGN KEY (requisicao_exame_id) REFERENCES requisicao_exame (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- Pacote documentos
-- (RelatorioHistorico é gerado a pedido em PDF e não precisa de tabela)
-- ---------------------------------------------------------------------
CREATE TABLE atestado (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    consulta_id    BIGINT      NOT NULL,
    data_emissao   DATETIME(6) NOT NULL,
    tipo           VARCHAR(15) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_atestado_consulta UNIQUE (consulta_id),        -- Consulta 1 -> 0..1 Atestado
    CONSTRAINT ck_atestado_tipo CHECK (tipo IN ('PRESENCA','JUSTIFICACAO')),
    CONSTRAINT fk_atestado_consulta FOREIGN KEY (consulta_id) REFERENCES consulta (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- Pacote infraestrutura
-- ---------------------------------------------------------------------
CREATE TABLE copia_seguranca (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    data_hora    DATETIME(6)  NOT NULL,
    localizacao  VARCHAR(255) NOT NULL,
    estado       VARCHAR(10)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_copia_estado CHECK (estado IN ('SUCESSO','FALHOU'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_copia_data ON copia_seguranca (data_hora);

-- ---------------------------------------------------------------------
-- Pacote notificações
-- (os eventos de domínio não são persistidos; só as notificações e as preferências)
-- ---------------------------------------------------------------------
CREATE TABLE notificacao (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    utilizador_id  BIGINT       NOT NULL,
    tipo           VARCHAR(25)  NOT NULL,
    prioridade     VARCHAR(10)  NOT NULL DEFAULT 'NORMAL',
    titulo         VARCHAR(150) NOT NULL,
    mensagem       VARCHAR(500) NOT NULL,
    link           VARCHAR(255) NULL,                           -- ecrã relacionado
    criada_em      DATETIME(6)  NOT NULL,
    lida           BOOLEAN      NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    CONSTRAINT ck_notificacao_tipo CHECK (tipo IN ('LEMBRETE_CONSULTA','VAGA_ATRIBUIDA','RENOVACAO_DECIDIDA')),
    CONSTRAINT ck_notificacao_prioridade CHECK (prioridade IN ('NORMAL','ALTA')),
    CONSTRAINT fk_notificacao_utilizador FOREIGN KEY (utilizador_id) REFERENCES utilizador (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_notificacao_utilizador ON notificacao (utilizador_id, lida, criada_em);   -- contador do sino

CREATE TABLE preferencia_notificacao (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    utilizador_id  BIGINT      NOT NULL,
    tipo           VARCHAR(25) NOT NULL,
    via_app        BOOLEAN     NOT NULL DEFAULT TRUE,
    via_email      BOOLEAN     NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    CONSTRAINT uq_preferencia_utilizador_tipo UNIQUE (utilizador_id, tipo),
    CONSTRAINT ck_preferencia_tipo CHECK (tipo IN ('LEMBRETE_CONSULTA','VAGA_ATRIBUIDA','RENOVACAO_DECIDIDA')),
    CONSTRAINT fk_preferencia_utilizador FOREIGN KEY (utilizador_id) REFERENCES utilizador (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
