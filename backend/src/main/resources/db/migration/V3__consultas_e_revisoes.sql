-- Keep existing V1/V2 installations compatible with fields already persisted by the application.
ALTER TABLE consulta
    ADD COLUMN especialidade_id BIGINT NULL,
    ADD CONSTRAINT fk_consulta_especialidade
        FOREIGN KEY (especialidade_id) REFERENCES especialidade (id);

CREATE INDEX idx_consulta_especialidade ON consulta (especialidade_id);

ALTER TABLE revisao_nota
    ADD COLUMN medico_id BIGINT NULL,
    ADD CONSTRAINT fk_revisao_nota_medico
        FOREIGN KEY (medico_id) REFERENCES medico (id);

CREATE INDEX idx_revisao_nota_medico ON revisao_nota (medico_id);