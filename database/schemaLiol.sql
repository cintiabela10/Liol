DROP DATABASE IF EXISTS liol;

CREATE DATABASE liol
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE liol;

CREATE TABLE pessoas (
  cpf            CHAR(11)      PRIMARY KEY,
  nome_completo  VARCHAR(100)  NOT NULL,
  data_nasc      DATE          NOT NULL,
  genero         CHAR(1)       NOT NULL DEFAULT 'M',
  idade          INT           NOT NULL,
  logradouro     VARCHAR(100)  NOT NULL DEFAULT '',
  bairro         VARCHAR(50)   NOT NULL DEFAULT '',
  cep            CHAR(8)       NOT NULL DEFAULT '00000000',
  email          VARCHAR(100)  UNIQUE,
  senha_hash     VARCHAR(255),
  CONSTRAINT chk_genero CHECK (genero IN ('M', 'F'))
);

CREATE TABLE contato (
  numero_contato VARCHAR(20)   NOT NULL,
  fk_pessoa_cpf  CHAR(11)      NOT NULL,
  PRIMARY KEY (numero_contato, fk_pessoa_cpf),
  FOREIGN KEY (fk_pessoa_cpf) REFERENCES pessoas(cpf)
    ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE alunos (
  matricula_aluno  VARCHAR(10)                             PRIMARY KEY,
  data_inscricao   DATE                                    NOT NULL,
  altura           DECIMAL(3,2)                            NOT NULL,
  peso             DECIMAL(5,2)                            NOT NULL,
  status_matricula ENUM('Ativa','Expirada','Cancelada')    NOT NULL DEFAULT 'Ativa',
  objetivo         VARCHAR(40)                             NOT NULL,
  tipo_plano       VARCHAR(20)                             NOT NULL DEFAULT 'Mensal',
  fk_aluno_cpf     CHAR(11)                                NOT NULL UNIQUE,
  FOREIGN KEY (fk_aluno_cpf) REFERENCES pessoas(cpf)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT chk_objetivo   CHECK (objetivo IN ('Emagrecimento','Hipertrofia','Condicionamento')),
  CONSTRAINT chk_tipo_plano CHECK (tipo_plano IN ('Experimental','Mensal','Trimestral','Semestral','Anual'))
);

CREATE TABLE plano (
  id_plano       INT           PRIMARY KEY AUTO_INCREMENT,
  nome_plano     VARCHAR(40)   NOT NULL,
  desconto_base  INT           NOT NULL DEFAULT 0,
  duracao_dias   INT           NOT NULL,
  valor_fixo     DECIMAL(10,2) NOT NULL,
  descricao      TEXT
) AUTO_INCREMENT = 1;

CREATE TABLE assinatura (
  id_assinatura          INT           PRIMARY KEY AUTO_INCREMENT,
  data_vencimento        DATE          NOT NULL,
  valor_final            DECIMAL(10,2) NOT NULL,
  data_inicio_assinatura DATE          NOT NULL,
  fk_id_plano            INT           NOT NULL,
  fk_matricula_aluno     VARCHAR(10)   NOT NULL,
  FOREIGN KEY (fk_id_plano)        REFERENCES plano(id_plano)
    ON UPDATE CASCADE,
  FOREIGN KEY (fk_matricula_aluno) REFERENCES alunos(matricula_aluno)
    ON DELETE CASCADE ON UPDATE CASCADE
) AUTO_INCREMENT = 1;


CREATE TABLE setores (
  id_setor          INT          PRIMARY KEY AUTO_INCREMENT,
  numero_setor      INT          NOT NULL UNIQUE,
  nome_setor        VARCHAR(50)  NOT NULL,
  fk_matricula_func VARCHAR(10)  UNIQUE
) AUTO_INCREMENT = 1;

CREATE TABLE funcionarios (
  matricula_func        VARCHAR(10)                         PRIMARY KEY,
  cargo                 ENUM('Instrutor','Recepcionista','Gerente') NOT NULL,
  data_admissao         DATE                                NOT NULL,
  status_matricula_func ENUM('Ativo','Ferias','Licenca')    NOT NULL DEFAULT 'Ativo',
  salario               DECIMAL(10,2)                       NOT NULL DEFAULT 1542.00,
  fk_id_setor           INT                                 NOT NULL DEFAULT 1,
  supervisor_matricula  VARCHAR(10),
  fk_funcionario_cpf    CHAR(11)                            NOT NULL UNIQUE,
  FOREIGN KEY (fk_id_setor)          REFERENCES setores(id_setor)
    ON UPDATE CASCADE,
  FOREIGN KEY (supervisor_matricula) REFERENCES funcionarios(matricula_func)
    ON DELETE SET NULL ON UPDATE CASCADE,
  FOREIGN KEY (fk_funcionario_cpf)   REFERENCES pessoas(cpf)
    ON DELETE CASCADE ON UPDATE CASCADE
);

ALTER TABLE setores
  ADD CONSTRAINT fk_setor_responsavel
  FOREIGN KEY (fk_matricula_func) REFERENCES funcionarios(matricula_func)
    ON DELETE SET NULL ON UPDATE CASCADE;

CREATE TABLE plano_saude (
  id_plano_saude          INT           PRIMARY KEY AUTO_INCREMENT,
  valor_total_dependentes DECIMAL(10,2),
  fk_dependente_d_cpf     CHAR(11)      NOT NULL,
  FOREIGN KEY (fk_dependente_d_cpf) REFERENCES dependentes(d_cpf)
    ON DELETE CASCADE ON UPDATE CASCADE
) AUTO_INCREMENT = 1;

CREATE TABLE instrutores (
  cref              INT           PRIMARY KEY,
  salario_instrutor DECIMAL(10,2) NOT NULL DEFAULT 2000.00,
  fk_matricula_func VARCHAR(10)   NOT NULL UNIQUE,
  fk_id_setor       INT           NOT NULL DEFAULT 2,
  FOREIGN KEY (fk_id_setor)       REFERENCES setores(id_setor)
    ON UPDATE CASCADE,
  FOREIGN KEY (fk_matricula_func) REFERENCES funcionarios(matricula_func)
    ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE gerentes (
  cra               INT           PRIMARY KEY,
  salario_gerente   DECIMAL(10,2) NOT NULL DEFAULT 5000.00,
  fk_matricula_func VARCHAR(10)   NOT NULL UNIQUE,
  fk_id_setor       INT           NOT NULL DEFAULT 1,
  FOREIGN KEY (fk_id_setor)       REFERENCES setores(id_setor)
    ON UPDATE CASCADE,
  FOREIGN KEY (fk_matricula_func) REFERENCES funcionarios(matricula_func)
    ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE administrativo (
  fk_matricula_func  VARCHAR(10)   PRIMARY KEY,
  salario_adm        DECIMAL(10,2) NOT NULL DEFAULT 1542.00,
  fk_id_setor        INT           NOT NULL DEFAULT 3,
  FOREIGN KEY (fk_matricula_func) REFERENCES funcionarios(matricula_func)
    ON DELETE CASCADE ON UPDATE CASCADE,
  FOREIGN KEY (fk_id_setor)       REFERENCES setores(id_setor)
    ON UPDATE CASCADE
);

CREATE TABLE registro_ponto (
  id_ponto          INT         PRIMARY KEY AUTO_INCREMENT,
  fk_matricula_func VARCHAR(10) NOT NULL,
  data_registro     DATE        NOT NULL,
  hora_entrada      TIME,
  hora_intervalo    TIME,
  hora_retorno      TIME,
  hora_saida        TIME,
  UNIQUE KEY uk_ponto_func_data (fk_matricula_func, data_registro),
  FOREIGN KEY (fk_matricula_func) REFERENCES funcionarios(matricula_func)
    ON DELETE CASCADE ON UPDATE CASCADE
) AUTO_INCREMENT = 1;

CREATE TABLE pagamento (
  id_pagamento       INT         PRIMARY KEY AUTO_INCREMENT,
  status_pagamento   VARCHAR(15) NOT NULL,
  fk_matricula_aluno VARCHAR(10) NOT NULL,
  FOREIGN KEY (fk_matricula_aluno) REFERENCES alunos(matricula_aluno)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT chk_status_pagamento
    CHECK (status_pagamento IN ('PAGO','PENDENTE','ATRASADO','CANCELADO'))
) AUTO_INCREMENT = 1;

CREATE TABLE registra (
  id_registra      INT           PRIMARY KEY AUTO_INCREMENT,
  valor_pago       DECIMAL(10,2) NOT NULL,
  data_pagamento   DATE          NOT NULL,
  forma_pagamento  VARCHAR(30)   NOT NULL,
  fk_id_pagamento  INT           NOT NULL UNIQUE,
  fk_adm_cpf       CHAR(11),
  FOREIGN KEY (fk_id_pagamento) REFERENCES pagamento(id_pagamento)
    ON DELETE CASCADE ON UPDATE CASCADE,
  FOREIGN KEY (fk_adm_cpf) REFERENCES pessoas(cpf)
    ON DELETE SET NULL ON UPDATE CASCADE
) AUTO_INCREMENT = 1;

CREATE TABLE orienta (
  id_orienta         INT         PRIMARY KEY AUTO_INCREMENT,
  fk_cref            INT         NOT NULL,
  fk_matricula_aluno VARCHAR(10) NOT NULL,
  FOREIGN KEY (fk_cref)            REFERENCES instrutores(cref)
    ON DELETE CASCADE ON UPDATE CASCADE,
  FOREIGN KEY (fk_matricula_aluno) REFERENCES alunos(matricula_aluno)
    ON DELETE CASCADE ON UPDATE CASCADE
) AUTO_INCREMENT = 1;

CREATE TABLE exercicio (
  id_exercicio   INT         PRIMARY KEY AUTO_INCREMENT,
  nome_exercicio VARCHAR(80) NOT NULL,
  area_muscular  ENUM(
                   'Inferior',
                   'Superior (Posterior)',
                   'Superior (Anterior)',
                   'Corpo Inteiro'
                 ) NOT NULL DEFAULT 'Corpo Inteiro'
) AUTO_INCREMENT = 1;

CREATE TABLE lista_exercicios (
  id_lista_exercicios INT         PRIMARY KEY AUTO_INCREMENT,
  nome_lista          VARCHAR(40) NOT NULL,
  quantidade_max      INT         NOT NULL DEFAULT 15
) AUTO_INCREMENT = 1;

CREATE TABLE esta_em (
  id_esta_em             INT PRIMARY KEY AUTO_INCREMENT,
  series                 INT NOT NULL,
  repeticoes             INT NOT NULL,
  ordem_de_execucao      INT NOT NULL,
  fk_id_exercicio        INT NOT NULL,
  fk_id_lista_exercicios INT NOT NULL,
  FOREIGN KEY (fk_id_exercicio)        REFERENCES exercicio(id_exercicio)
    ON UPDATE CASCADE,
  FOREIGN KEY (fk_id_lista_exercicios) REFERENCES lista_exercicios(id_lista_exercicios)
    ON DELETE CASCADE ON UPDATE CASCADE
) AUTO_INCREMENT = 1;

CREATE TABLE treino (
  id_treino              INT         PRIMARY KEY AUTO_INCREMENT,
  nome_treino            VARCHAR(80) NOT NULL,
  objetivo               VARCHAR(40) NOT NULL,
  data_inicio            DATE        NOT NULL,
  data_fim               DATE        NOT NULL,
  fk_id_lista_exercicios INT         NOT NULL,
  FOREIGN KEY (fk_id_lista_exercicios) REFERENCES lista_exercicios(id_lista_exercicios)
    ON DELETE CASCADE ON UPDATE CASCADE
) AUTO_INCREMENT = 1;

CREATE TABLE instrutores_treino_aluno (
  id_instrutor_treino_aluno INT         PRIMARY KEY AUTO_INCREMENT,
  fk_id_treino              INT         NOT NULL,
  fk_matricula_aluno        VARCHAR(10) NOT NULL,
  fk_cref                   INT         NOT NULL,
  FOREIGN KEY (fk_id_treino)       REFERENCES treino(id_treino)
    ON DELETE CASCADE ON UPDATE CASCADE,
  FOREIGN KEY (fk_matricula_aluno) REFERENCES alunos(matricula_aluno)
    ON DELETE CASCADE ON UPDATE CASCADE,
  FOREIGN KEY (fk_cref)            REFERENCES instrutores(cref)
    ON UPDATE CASCADE
) AUTO_INCREMENT = 1;


DELIMITER $$
CREATE TRIGGER tg_validar_datas_treino
BEFORE INSERT ON treino
FOR EACH ROW
BEGIN
  IF NEW.data_fim < NEW.data_inicio THEN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'Erro: A data de término do treino não pode ser anterior à data de início!';
  END IF;
END$$

CREATE TRIGGER tg_validar_datas_treino_update
BEFORE UPDATE ON treino
FOR EACH ROW
BEGIN
  IF NEW.data_fim < NEW.data_inicio THEN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'Erro: A data de término do treino não pode ser anterior à data de início!';
  END IF;
END$$

CREATE PROCEDURE proc_atualizar_matriculas_vencidas()
BEGIN
  UPDATE alunos a
  INNER JOIN assinatura ass ON a.matricula_aluno = ass.fk_matricula_aluno
  SET a.status_matricula = 'Expirada'
  WHERE ass.data_vencimento < CURDATE()
    AND a.status_matricula = 'Ativa';
END$$
DELIMITER ;


INSERT INTO setores (numero_setor, nome_setor) VALUES
  (1, 'Gerência'),
  (2, 'Musculação e Treinamento'),
  (3, 'Recepção e Administrativo');

INSERT INTO plano (nome_plano, valor_fixo, desconto_base, duracao_dias, descricao) VALUES
  ('Treino Experimental', 0.00,   0,   1, 'Treino experimental gratuito para potenciais novos alunos.'),
  ('Plano Mensal',        60.00,  0,  30, 'Plano com pagamento mensal. Ideal para quem não quer se comprometer todos os meses.'),
  ('Plano Trimestral',   180.00,  5,  90, 'Plano trimestral, com pagamentos de 3 em 3 meses e pequeno desconto. Ideal para um comprometimento leve.'),
  ('Plano Semestral',    360.00, 10, 180, 'Plano com pagamento de 6 em 6 meses. Ideal para quem se garante por pelo menos metade do ano.'),
  ('Plano Anual',        720.00, 15, 360, 'Plano com pagamento anual, pague só 1 vez e tenha acesso à academia com o maior desconto pelo ano todo!');