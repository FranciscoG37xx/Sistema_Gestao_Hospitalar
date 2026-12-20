-- =====================================================================
-- Testes da base de dados (correr numa base com V1 + V2 aplicados).
-- Correr cada teste em separado (phpMyAdmin > SQL) e anotar o resultado.
-- Os testes de inserção terminam com ROLLBACK para não alterar os dados.
-- =====================================================================

-- TST001 - Duas consultas na mesma vaga (RNF05, US14)
-- Esperado: o 2.º INSERT FALHA (Duplicate entry ... uq_consulta_vaga_ativa)
START TRANSACTION;
INSERT INTO vaga (medico_id, inicio, fim) VALUES (1, '2027-03-01 09:00:00', '2027-03-01 09:30:00');
SET @v = LAST_INSERT_ID();
INSERT INTO consulta (paciente_id, medico_id, vaga_id, criada_em) VALUES (8, 1, @v, NOW());
INSERT INTO consulta (paciente_id, medico_id, vaga_id, criada_em) VALUES (9, 1, @v, NOW());   -- deve falhar
ROLLBACK;

-- TST002 - Duas vagas do mesmo médico à mesma hora (RNF05)
-- Esperado: o 2.º INSERT FALHA (Duplicate entry ... uq_vaga_medico_inicio)
START TRANSACTION;
INSERT INTO vaga (medico_id, inicio, fim) VALUES (1, '2027-03-01 10:00:00', '2027-03-01 10:30:00');
INSERT INTO vaga (medico_id, inicio, fim) VALUES (1, '2027-03-01 10:00:00', '2027-03-01 10:30:00');  -- deve falhar
ROLLBACK;

-- TST003 - Cancelar liberta a vaga (US04)
-- Esperado: depois de CANCELADA, uma nova consulta na mesma vaga É aceite
START TRANSACTION;
INSERT INTO vaga (medico_id, inicio, fim) VALUES (1, '2027-03-01 11:00:00', '2027-03-01 11:30:00');
SET @v = LAST_INSERT_ID();
INSERT INTO consulta (paciente_id, medico_id, vaga_id, criada_em) VALUES (8, 1, @v, NOW());
SET @c = LAST_INSERT_ID();
UPDATE consulta SET estado = 'CANCELADA' WHERE id = @c;
INSERT INTO consulta (paciente_id, medico_id, vaga_id, criada_em) VALUES (9, 1, @v, NOW());   -- deve funcionar
SELECT id, paciente_id, estado FROM consulta WHERE vaga_id = @v;
ROLLBACK;

-- TST004 - Palavras-passe só em hash (RNF01)
-- Esperado: 0 linhas
SELECT id, email FROM utilizador WHERE password_hash NOT LIKE '$2a$%' AND password_hash NOT LIKE '$2b$%';

-- TST005 - Valores inválidos são recusados (CHECK; MySQL 8.0.16+)
-- Esperado: FALHA (Check constraint 'ck_consulta_estado' is violated)
START TRANSACTION;
UPDATE consulta SET estado = 'INVALIDO' WHERE id = 3;   -- deve falhar
ROLLBACK;

-- TST006 - Integridade referencial: não se apaga um médico com vagas
-- Esperado: FALHA (Cannot delete or update a parent row: foreign key constraint fails)
START TRANSACTION;
DELETE FROM medico WHERE id = 1;   -- deve falhar
ROLLBACK;

-- TST007 - Contagens para comparar antes e depois do restauro (CU012)
-- Esperado: iguais na base original e na base restaurada
SELECT (SELECT COUNT(*) FROM utilizador) AS utilizadores,
       (SELECT COUNT(*) FROM vaga)       AS vagas,
       (SELECT COUNT(*) FROM consulta)   AS consultas,
       (SELECT COUNT(*) FROM prescricao) AS prescricoes,
       (SELECT COUNT(*) FROM alergia)    AS alergias;
