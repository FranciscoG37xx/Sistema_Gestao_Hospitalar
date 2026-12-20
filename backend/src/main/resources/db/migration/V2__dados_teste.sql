-- =====================================================================
-- Sistema de Gestão Hospitalar - Dados de teste (Flyway V2)
-- ATENÇÃO: dados FICTÍCIOS, só para desenvolvimento e testes.
--          Não colocar em produção. Os dados clínicos (medicamentos,
--          doses e interações) são ilustrativos e não têm valor clínico.
--
-- Palavra-passe de TODOS os utilizadores de teste:  Teste123!
-- (guardada como hash bcrypt, compatível com BCryptPasswordEncoder)
--
-- Requer MySQL 8.0+ (usa expressões de tabela recursivas).
-- =====================================================================

-- ---------------------------------------------------------------------
-- Especialidades
-- ---------------------------------------------------------------------
INSERT INTO especialidade (id, nome) VALUES
 (1,'Medicina Geral e Familiar'),(2,'Cardiologia'),(3,'Dermatologia'),
 (4,'Pediatria'),(5,'Ortopedia'),(6,'Neurologia');

-- ---------------------------------------------------------------------
-- Utilizadores (1-5 médicos, 6-7 enfermeiros, 8-13 pacientes, 14 técnico de TI)
-- ---------------------------------------------------------------------

INSERT INTO utilizador (id, nome, email, password_hash, ativo, perfil) VALUES
 (1,'Dr. Miguel Antunes','miguel.antunes@hospital.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'MEDICO'),
 (2,'Dra. Sofia Carvalho','sofia.carvalho@hospital.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'MEDICO'),
 (3,'Dr. Ricardo Pinto','ricardo.pinto@hospital.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'MEDICO'),
 (4,'Dra. Inês Marques','ines.marques@hospital.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'MEDICO'),
 (5,'Dr. Tiago Ferreira','tiago.ferreira@hospital.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'MEDICO'),
 (6,'Marta Sousa','marta.sousa@hospital.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'ENFERMEIRO'),
 (7,'João Ribeiro','joao.ribeiro@hospital.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'ENFERMEIRO'),
 (8,'Ana Costa','ana.costa@paciente.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'PACIENTE'),
 (9,'Bruno Almeida','bruno.almeida@paciente.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'PACIENTE'),
 (10,'Carla Mendes','carla.mendes@paciente.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'PACIENTE'),
 (11,'Duarte Lopes','duarte.lopes@paciente.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'PACIENTE'),
 (12,'Eva Martins','eva.martins@paciente.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'PACIENTE'),
 (13,'Filipe Rocha','filipe.rocha@paciente.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'PACIENTE'),
 (14,'Rui Técnico','rui.tecnico@hospital.teste','$2a$10$Ia.grny2t8kldyWhfQ5.luahuxx0zB0S8I9OoY4B.jHbipmKwh3Qm',TRUE,'TECNICO_TI');

INSERT INTO profissional_saude (id, numero_cedula) VALUES
 (1,'C-10001'),
 (2,'C-10002'),
 (3,'C-10003'),
 (4,'C-10004'),
 (5,'C-10005'),
 (6,'C-10006'),
 (7,'C-10007');

INSERT INTO medico (id) VALUES (1),(2),(3),(4),(5);
INSERT INTO enfermeiro (id) VALUES (6),(7);

INSERT INTO medico_especialidade (medico_id, especialidade_id) VALUES (1,1),(2,2),(3,3),(4,4),(4,1),(5,5);

INSERT INTO paciente (id, numero_utente, data_nascimento, nif, telefone, rua, codigo_postal, localidade) VALUES
 (8,'100000001','1985-03-12','200000001','911111111','Rua das Flores 10','3800-001','Aveiro'),
 (9,'100000002','1972-07-30','200000002','922222222','Av. Lourenço Peixinho 55','3800-164','Aveiro'),
 (10,'100000003','1990-11-05','200000003','933333333','Rua do Carmo 8','3810-123','Aveiro'),
 (11,'100000004','2016-02-18','200000004','944444444','Rua Direita 21','3830-100','Ílhavo'),
 (12,'100000005','1998-09-09','200000005','955555555','Rua da Praia 3','3830-200','Gafanha da Nazaré'),
 (13,'100000006','1960-01-25','200000006','966666666','Largo da Igreja 1','3840-250','Vagos');

-- ---------------------------------------------------------------------
-- Horários de trabalho (dia_semana = java.time.DayOfWeek)
-- ---------------------------------------------------------------------
INSERT INTO horario_trabalho (medico_id, dia_semana, hora_inicio, hora_fim, duracao_consulta_min, ativo) VALUES
 (1,'MONDAY','09:00:00','12:30:00',30,TRUE),
 (1,'MONDAY','14:00:00','17:30:00',30,TRUE),
 (1,'TUESDAY','09:00:00','12:30:00',30,TRUE),
 (1,'TUESDAY','14:00:00','17:30:00',30,TRUE),
 (1,'WEDNESDAY','09:00:00','12:30:00',30,TRUE),
 (1,'WEDNESDAY','14:00:00','17:30:00',30,TRUE),
 (1,'THURSDAY','09:00:00','12:30:00',30,TRUE),
 (1,'THURSDAY','14:00:00','17:30:00',30,TRUE),
 (1,'FRIDAY','09:00:00','12:30:00',30,TRUE),
 (1,'FRIDAY','14:00:00','17:30:00',30,TRUE),
 (2,'MONDAY','09:00:00','13:00:00',30,TRUE),
 (2,'WEDNESDAY','09:00:00','13:00:00',30,TRUE),
 (2,'FRIDAY','09:00:00','13:00:00',30,TRUE),
 (2,'TUESDAY','14:00:00','18:00:00',30,TRUE),
 (2,'THURSDAY','14:00:00','18:00:00',30,TRUE),
 (3,'MONDAY','10:00:00','13:00:00',20,TRUE),
 (3,'TUESDAY','10:00:00','13:00:00',20,TRUE),
 (3,'WEDNESDAY','10:00:00','13:00:00',20,TRUE),
 (3,'THURSDAY','10:00:00','13:00:00',20,TRUE),
 (4,'MONDAY','09:00:00','13:00:00',30,TRUE),
 (4,'TUESDAY','09:00:00','13:00:00',30,TRUE),
 (4,'WEDNESDAY','09:00:00','13:00:00',30,TRUE),
 (4,'THURSDAY','09:00:00','13:00:00',30,TRUE),
 (4,'FRIDAY','09:00:00','13:00:00',30,TRUE),
 (5,'TUESDAY','09:00:00','12:00:00',30,TRUE),
 (5,'TUESDAY','14:00:00','16:00:00',30,TRUE),
 (5,'THURSDAY','09:00:00','12:00:00',30,TRUE),
 (5,'THURSDAY','14:00:00','16:00:00',30,TRUE),
 (5,'FRIDAY','09:00:00','12:00:00',30,TRUE),
 (5,'FRIDAY','14:00:00','16:00:00',30,TRUE);

-- ---------------------------------------------------------------------
-- Vagas
-- 1) três vagas passadas (para consultas já realizadas);
-- 2) vagas futuras geradas a partir dos horários, de 14/12/2026 a 26/02/2027.
-- ---------------------------------------------------------------------
INSERT INTO vaga (id, medico_id, horario_trabalho_id, inicio, fim, estado) VALUES
 (1,1,NULL,'2026-11-24 09:30:00','2026-11-24 10:00:00','OCUPADA'),
 (2,2,NULL,'2026-12-01 15:00:00','2026-12-01 15:30:00','OCUPADA'),
 (3,1,NULL,'2026-11-26 11:00:00','2026-11-26 11:30:00','LIVRE');

INSERT INTO vaga (medico_id, horario_trabalho_id, inicio, fim, estado)
WITH RECURSIVE dias (d) AS (
    SELECT DATE('2026-12-14')
    UNION ALL
    SELECT d + INTERVAL 1 DAY FROM dias WHERE d < DATE('2027-02-26')
), n (i) AS (
    SELECT 0
    UNION ALL
    SELECT i + 1 FROM n WHERE i < 24
)
SELECT h.medico_id,
       h.id,
       TIMESTAMP(dias.d, h.hora_inicio) + INTERVAL (n.i * h.duracao_consulta_min) MINUTE,
       TIMESTAMP(dias.d, h.hora_inicio) + INTERVAL ((n.i + 1) * h.duracao_consulta_min) MINUTE,
       'LIVRE'
FROM dias
JOIN horario_trabalho h
  ON h.ativo = TRUE
 AND ELT(WEEKDAY(dias.d) + 1,'MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY') = h.dia_semana
JOIN n
  ON TIME_TO_SEC(h.hora_inicio) + (n.i + 1) * h.duracao_consulta_min * 60 <= TIME_TO_SEC(h.hora_fim);

-- Feriados sem consultas
DELETE FROM vaga WHERE DATE(inicio) IN ('2026-12-25','2027-01-01');

-- Ausência do Dr. Ricardo Pinto (médico 3): vagas bloqueadas de 21 a 24/12
UPDATE vaga SET estado = 'BLOQUEADA'
 WHERE medico_id = 3 AND inicio >= '2026-12-21 00:00:00' AND inicio < '2026-12-25 00:00:00';

-- ---------------------------------------------------------------------
-- Catálogo: substâncias, medicamentos, interações (valores ilustrativos)
-- ---------------------------------------------------------------------
INSERT INTO substancia (id, nome) VALUES
 (1,'Paracetamol'),(2,'Ibuprofeno'),(3,'Ácido acetilsalicílico'),(4,'Amoxicilina'),
 (5,'Ácido clavulânico'),(6,'Varfarina'),(7,'Omeprazol'),(8,'Metformina'),
 (9,'Atorvastatina'),(10,'Loratadina'),(11,'Sertralina'),(12,'Tramadol');

INSERT INTO medicamento (id, nome, dosagem, dose_max_diaria_mg) VALUES
 (1,'Paracetamol','500 mg',4000),
 (2,'Paracetamol','1 g',4000),
 (3,'Ibuprofeno','400 mg',2400),
 (4,'Ácido acetilsalicílico (AAS)','100 mg',300),
 (5,'Amoxicilina','500 mg',3000),
 (6,'Amoxicilina + Ácido clavulânico','875/125 mg',3000),
 (7,'Varfarina','5 mg',10),
 (8,'Omeprazol','20 mg',40),
 (9,'Metformina','850 mg',3000),
 (10,'Atorvastatina','20 mg',80),
 (11,'Loratadina','10 mg',10),
 (12,'Sertralina','50 mg',200),
 (13,'Tramadol','50 mg',400);

INSERT INTO medicamento_substancia (medicamento_id, substancia_id) VALUES
 (1,1),(2,1),(3,2),(4,3),(5,4),(6,4),(6,5),(7,6),(8,7),(9,8),(10,9),(11,10),(12,11),(13,12);

-- substancia_a_id < substancia_b_id (a aplicação deve consultar o par nas duas ordens)
INSERT INTO interacao (substancia_a_id, substancia_b_id, nivel, descricao) VALUES
 (1,6,'AVISO','Uso regular de paracetamol pode aumentar o efeito da varfarina (monitorizar INR).'),
 (2,3,'AVISO','AINE em conjunto: maior risco gastrointestinal; o ibuprofeno pode reduzir o efeito cardioprotetor do AAS.'),
 (2,6,'BLOQUEANTE','Risco aumentado de hemorragia com varfarina e ibuprofeno.'),
 (3,6,'BLOQUEANTE','Risco aumentado de hemorragia com varfarina e ácido acetilsalicílico.'),
 (11,12,'BLOQUEANTE','Risco de síndrome serotoninérgica com sertralina e tramadol.');

-- ---------------------------------------------------------------------
-- Processos clínicos, atribuições (CU007) e alergias
-- ---------------------------------------------------------------------
INSERT INTO processo_clinico (id, paciente_id, numero_processo, data_abertura) VALUES
 (1,8,'PC-2026-0001','2024-05-10'),(2,9,'PC-2026-0002','2023-09-21'),
 (3,10,'PC-2026-0003','2025-01-14'),(4,11,'PC-2026-0004','2025-06-02'),
 (5,12,'PC-2026-0005','2026-02-17'),(6,13,'PC-2026-0006','2022-11-30');

-- Processos 5 e 6 testam o acesso negado (sem atribuição / atribuição terminada)
INSERT INTO atribuicao_clinica (profissional_id, processo_clinico_id, data_inicio, data_fim) VALUES
 (1,1,'2024-05-10',NULL),(1,2,'2023-09-21',NULL),(1,3,'2025-01-14',NULL),
 (2,1,'2025-02-01',NULL),(2,2,'2023-09-21',NULL),
 (4,4,'2025-06-02',NULL),
 (5,6,'2022-11-30','2026-10-31'),
 (6,1,'2024-05-10',NULL),(6,2,'2023-09-21',NULL),(6,3,'2025-01-14',NULL),
 (7,4,'2025-06-02',NULL),(7,5,'2026-02-17',NULL);

-- Casos de teste do alerta de alergias (CU009 / CU022)
INSERT INTO alergia (processo_clinico_id, substancia_id, gravidade, observacoes) VALUES
 (1,4,'GRAVE','Reação grave a penicilinas (dado fictício).'),
 (2,2,'MODERADA','Gastrite com anti-inflamatórios (dado fictício).'),
 (3,3,'LEVE','Urticária com ácido acetilsalicílico (dado fictício).');

-- ---------------------------------------------------------------------
-- Cenário de demonstração: consultas, notas, prescrições, exames...
-- ---------------------------------------------------------------------
INSERT INTO consulta (id, paciente_id, medico_id, vaga_id, estado, criada_em, lembrete_enviado) VALUES
 (1,8,1,1,'REALIZADA','2026-11-10 10:00:00',TRUE),
 (2,9,2,2,'REALIZADA','2026-11-15 09:30:00',TRUE),
 (7,8,1,3,'CANCELADA','2026-11-12 08:45:00',FALSE);

-- Consultas futuras: a vaga é escolhida por médico + início
INSERT INTO consulta (id, paciente_id, medico_id, vaga_id, estado, criada_em, lembrete_enviado)
SELECT 3, 8, 2, v.id, 'AGENDADA', '2026-12-05 09:00:00', FALSE FROM vaga v WHERE v.medico_id = 2 AND v.inicio = '2026-12-16 09:30:00';
INSERT INTO consulta (id, paciente_id, medico_id, vaga_id, estado, criada_em, lembrete_enviado)
SELECT 4, 10, 1, v.id, 'AGENDADA', '2026-12-05 11:20:00', FALSE FROM vaga v WHERE v.medico_id = 1 AND v.inicio = '2026-12-15 10:00:00';
INSERT INTO consulta (id, paciente_id, medico_id, vaga_id, estado, criada_em, lembrete_enviado)
SELECT 5, 11, 4, v.id, 'AGENDADA', '2026-12-06 18:10:00', FALSE FROM vaga v WHERE v.medico_id = 4 AND v.inicio = '2026-12-14 09:00:00';
INSERT INTO consulta (id, paciente_id, medico_id, vaga_id, estado, criada_em, lembrete_enviado)
SELECT 6, 9, 1, v.id, 'CANCELADA', '2026-12-04 15:00:00', FALSE FROM vaga v WHERE v.medico_id = 1 AND v.inicio = '2026-12-14 14:00:00';

-- As vagas das consultas não canceladas ficam ocupadas (as canceladas, 6 e 7, mantêm a vaga livre)
UPDATE vaga v JOIN consulta c ON c.vaga_id = v.id
   SET v.estado = 'OCUPADA'
 WHERE c.estado IN ('AGENDADA','PRESENCA_CONFIRMADA','REALIZADA');

-- Lista de espera (CU014/CU015)
INSERT INTO pedido_lista_espera (paciente_id, medico_id, especialidade_id, consulta_id, data_pedido, data_inicio, data_fim, estado) VALUES
 (10,2,NULL,NULL,'2026-12-06 10:00:00','2026-12-14','2026-12-31','ATIVO'),
 (11,NULL,3,NULL,'2026-12-06 10:05:00','2026-12-14','2027-01-15','ATIVO');

-- Notas, diagnósticos e uma edição de nota (RevisaoNota)
INSERT INTO nota_clinica (id, processo_clinico_id, medico_id, consulta_id, texto, criada_em) VALUES
 (1,1,1,1,'Tosse persistente há duas semanas, sem febre. Auscultação com roncos dispersos. Aconselhado repouso e hidratação.','2026-11-24 10:05:00'),
 (2,2,2,2,'Tensão arterial elevada em duas medições. Pedidas análises e iniciada terapêutica.','2026-12-01 15:10:00');
INSERT INTO revisao_nota (nota_clinica_id, texto_anterior, alterada_em) VALUES
 (2,'Tensão arterial elevada. Pedidas análises.','2026-12-01 15:25:00');
INSERT INTO diagnostico (processo_clinico_id, medico_id, codigo_cid, descricao, data) VALUES
 (1,1,'J20.9','Bronquite aguda, não especificada','2026-11-24'),
 (2,2,'I10','Hipertensão essencial (primária)','2026-12-01');

-- Prescrições emitidas e pedido de renovação pendente (CU009, CU016, CU017)
INSERT INTO prescricao (id, processo_clinico_id, medico_id, consulta_id, data_emissao, validade, estado, renovavel) VALUES
 (1,1,1,1,'2026-11-24 10:10:00','2027-05-24','EMITIDA',FALSE),
 (2,2,2,2,'2026-12-01 15:20:00','2027-06-01','EMITIDA',TRUE);
INSERT INTO linha_prescricao (prescricao_id, medicamento_id, dose, posologia, duracao_dias) VALUES
 (1,2,'1 g','1 comprimido de 8 em 8 horas, se tiver dor ou febre',5),
 (1,11,'10 mg','1 comprimido por dia',10),
 (2,10,'20 mg','1 comprimido ao deitar',90),
 (2,4,'100 mg','1 comprimido ao pequeno-almoço',90);
INSERT INTO pedido_renovacao (paciente_id, prescricao_id, medico_id, nova_prescricao_id, data_pedido, estado, data_decisao, motivo_recusa) VALUES
 (9,2,NULL,NULL,'2026-12-07 09:00:00','PENDENTE',NULL,NULL);

-- Exame com resultado e atestado
INSERT INTO requisicao_exame (id, processo_clinico_id, consulta_id, medico_id, tipo, descricao, data_requisicao, estado) VALUES
 (1,2,2,2,'LABORATORIAL','Perfil lipídico e glicemia em jejum','2026-12-01 15:22:00','CONCLUIDA');
INSERT INTO resultado_exame (requisicao_exame_id, data_resultado, relatorio, ficheiro_anexo) VALUES
 (1,'2026-12-03 11:00:00','Colesterol total ligeiramente elevado; glicemia normal.',NULL);
INSERT INTO atestado (consulta_id, data_emissao, tipo) VALUES
 (1,'2026-11-24 10:30:00','PRESENCA');

-- ---------------------------------------------------------------------
-- Notificações, preferências, auditoria e backups
-- ---------------------------------------------------------------------
INSERT INTO notificacao (utilizador_id, tipo, prioridade, titulo, mensagem, link, criada_em, lida) VALUES
 (8,'LEMBRETE_CONSULTA','ALTA','Consulta amanhã','Tem uma consulta de Cardiologia amanhã às 09:30.','/consultas/3','2026-12-15 09:30:00',FALSE),
 (9,'RENOVACAO_DECIDIDA','NORMAL','Pedido de renovação em análise','O seu pedido de renovação aguarda decisão médica.','/prescricoes/2','2026-12-07 09:01:00',TRUE);

INSERT INTO preferencia_notificacao (utilizador_id, tipo, via_app, via_email)
SELECT u.id, t.tipo, TRUE, (u.perfil = 'PACIENTE')
FROM utilizador u
JOIN (SELECT 'LEMBRETE_CONSULTA' AS tipo UNION ALL SELECT 'VAGA_ATRIBUIDA' UNION ALL SELECT 'RENOVACAO_DECIDIDA') t
WHERE u.perfil IN ('PACIENTE','MEDICO');

INSERT INTO registo_acesso (utilizador_id, processo_clinico_id, data_hora, acao, recurso, permitido) VALUES
 (1,1,'2026-11-24 10:00:00','CONSULTAR','/processos/1',TRUE),
 (5,1,'2026-12-02 08:50:00','CONSULTAR','/processos/1',FALSE);

INSERT INTO copia_seguranca (data_hora, localizacao, estado) VALUES
 ('2026-12-07 02:00:00','/backups/hospital_2026-12-07.sql','SUCESSO'),
 ('2026-12-08 02:00:00','/backups/hospital_2026-12-08.sql','FALHOU');
