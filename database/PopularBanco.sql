USE liol;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE instrutores_treino_aluno;
TRUNCATE TABLE treino;
TRUNCATE TABLE esta_em;
TRUNCATE TABLE lista_exercicios;
TRUNCATE TABLE exercicio;
TRUNCATE TABLE orienta;
TRUNCATE TABLE registra;
TRUNCATE TABLE pagamento;
TRUNCATE TABLE registro_ponto;
TRUNCATE TABLE administrativo;
TRUNCATE TABLE gerentes;
TRUNCATE TABLE instrutores;
TRUNCATE TABLE plano_saude;
TRUNCATE TABLE dependentes;
TRUNCATE TABLE funcionarios;
TRUNCATE TABLE setores;
TRUNCATE TABLE assinatura;
TRUNCATE TABLE plano;
TRUNCATE TABLE alunos;
TRUNCATE TABLE contato;
TRUNCATE TABLE pessoas;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO setores (id_setor, numero_setor, nome_setor, fk_matricula_func) VALUES
  (1, 1, 'Gerência',                 NULL),
  (2, 2, 'Musculação e Treinamento', NULL),
  (3, 3, 'Recepção e Administrativo', NULL);

INSERT INTO plano (id_plano, nome_plano, valor_fixo, desconto_base, duracao_dias, descricao) VALUES
  (1, 'Treino Experimental', 0.00,   0,   1, 'Treino experimental gratuito para potenciais novos alunos.'),
  (2, 'Plano Mensal',        60.00,  0,  30, 'Plano com pagamento mensal. Ideal para quem não quer se comprometer todos os meses.'),
  (3, 'Plano Trimestral',   180.00,  5,  90, 'Plano trimestral, com pagamentos de 3 em 3 meses e pequeno desconto. Ideal para um comprometimento leve.'),
  (4, 'Plano Semestral',    360.00, 10, 180, 'Plano com pagamento de 6 em 6 meses. Ideal para quem se garante por pelo menos metade do ano.'),
  (5, 'Plano Anual',        720.00, 15, 360, 'Plano com pagamento anual, pague só 1 vez e tenha acesso à academia com o maior desconto pelo ano todo!');

INSERT INTO pessoas (cpf, nome_completo, data_nasc, genero, idade, logradouro, bairro, cep, email, senha_hash) VALUES

  ('52998224725', 'Carlos Eduardo Mendes',  '1988-04-12', 'M', 38, 'Av. Boa Viagem, 1200',     'Boa Viagem',    '51011000', 'gerente@liol.com',         '123456'),
  ('15350946056', 'Mariana Souza Silva',    '1996-09-23', 'F', 30, 'Rua da Aurora, 450',       'Santo Amaro',   '50050000', 'recepcao@liol.com',        '123456'),
  ('45896321006', 'Rafael Costa Lima',      '1993-02-15', 'M', 33, 'Av. Gov. Carlos de Lima',  'Bairro Novo',   '53030000', 'instrutor@liol.com',       '123456'),
  ('78451236908', 'Bruno Alves Rocha',      '1991-11-08', 'M', 35, 'Rua Dr. José Augusto, 88', 'Casa Caiada',   '53130000', 'ferias@liol.com',          '123456'),

  ('96325874108', 'Lucas Pereira Santos',   '2000-06-19', 'M', 26, 'Rua das Ninfas, 210',      'Soledade',      '50070050', 'lucas.aluno@email.com',    NULL),
  ('32165498702', 'Fernanda Oliveira',      '1998-03-30', 'F', 28, 'Av. Conselheiro Aguiar',   'Pina',          '51011030', 'fernanda.aluna@email.com', NULL),
  ('74185296300', 'João Pedro Vasconcelos', '2002-08-14', 'M', 24, 'Rua Joaquim Nabuco, 512',  'Graças',        '52011000', 'joao.aluno@email.com',     NULL),
  ('85296374101', 'Camila Rodrigues Alves', '1995-12-03', 'F', 31, 'Rua do Futuro, 890',       'Aflitos',       '52050010', 'camila.aluna@email.com',   NULL),
  ('14725836903', 'Mateus Henrique Dias',   '2004-01-25', 'M', 22, 'Av. Getúlio Vargas, 340',  'Bairro Novo',   '53030010', 'mateus.aluno@email.com',   NULL);

INSERT INTO contato (numero_contato, fk_pessoa_cpf) VALUES
  ('81999990001', '52998224725'),
  ('81988880001', '52998224725'),
  ('81999990002', '15350946056'),
  ('81999990003', '45896321006'),
  ('81999990004', '78451236908'),
  ('81988880005', '96325874108'),
  ('81988880006', '32165498702'),
  ('81988880007', '74185296300'),
  ('81988880008', '85296374101'),
  ('81988880009', '14725836903');

INSERT INTO funcionarios (matricula_func, cargo, data_admissao, status_matricula_func, salario, numero_dependentes, desconto_plano_saude, fk_id_setor, supervisor_matricula, fk_funcionario_cpf) VALUES
  ('FUN0001', 'Gerente',       '2024-02-10', 'Ativo',  5000.00, 1, 150.00, 1, NULL,      '52998224725'),
  ('FUN0002', 'Recepcionista', '2024-06-15', 'Ativo',  1542.00, 0,   0.00, 3, 'FUN0001', '15350946056'),
  ('FUN0003', 'Instrutor',     '2024-08-01', 'Ativo',  2000.00, 0, 150.00, 2, 'FUN0001', '45896321006'),
  ('FUN0004', 'Instrutor',     '2024-03-20', 'Ferias', 2000.00, 0, 150.00, 2, 'FUN0001', '78451236908');

UPDATE setores SET fk_matricula_func = 'FUN0001' WHERE id_setor = 1;
UPDATE setores SET fk_matricula_func = 'FUN0003' WHERE id_setor = 2;
UPDATE setores SET fk_matricula_func = 'FUN0002' WHERE id_setor = 3;

INSERT INTO gerentes (cra, salario_gerente, fk_matricula_func, fk_id_setor) VALUES
  (14520, 5000.00, 'FUN0001', 1);

INSERT INTO administrativo (fk_matricula_func, salario_adm, fk_id_setor) VALUES
  ('FUN0002', 1542.00, 3);

INSERT INTO instrutores (cref, salario_instrutor, fk_matricula_func, fk_id_setor) VALUES
  (18942, 2000.00, 'FUN0003', 2),
  (19300, 2000.00, 'FUN0004', 2);

INSERT INTO dependentes (d_cpf, nome_completo, fk_funcionario_cpf) VALUES
  ('36985214709', 'Arthur Mendes Neto', '52998224725');

INSERT INTO plano_saude (id_plano_saude, valor_total_dependentes, fk_dependente_d_cpf) VALUES
  (1, 150.00, '36985214709');

INSERT INTO alunos (matricula_aluno, data_inscricao, altura, peso, status_matricula, objetivo, tipo_plano, fk_aluno_cpf) VALUES
  ('ALU0001', '2026-01-15', 1.78, 82.50, 'Ativa',    'Hipertrofia',     'Anual',        '96325874108'),
  ('ALU0002', '2026-10-05', 1.65, 68.00, 'Ativa',    'Emagrecimento',   'Mensal',       '32165498702'),
  ('ALU0003', '2026-11-20', 1.82, 76.40, 'Ativa',    'Condicionamento', 'Trimestral',   '74185296300'),
  ('ALU0004', '2026-08-01', 1.60, 61.20, 'Expirada', 'Emagrecimento',   'Mensal',       '85296374101'),
  ('ALU0005', '2026-12-07', 1.74, 71.00, 'Ativa',    'Hipertrofia',     'Experimental', '14725836903');

INSERT INTO assinatura (id_assinatura, data_vencimento, valor_final, data_inicio_assinatura, fk_id_plano, fk_matricula_aluno) VALUES
  (1, '2027-01-10', 612.00, '2026-01-15', 5, 'ALU0001'),
  (2, '2026-12-05',  60.00, '2026-11-05', 2, 'ALU0002'),
  (3, '2027-02-18', 171.00, '2026-11-20', 3, 'ALU0003'),
  (4, '2026-09-01',  60.00, '2026-08-01', 2, 'ALU0004'),
  (5, '2026-12-08',   0.00, '2026-12-07', 1, 'ALU0005');

INSERT INTO pagamento (id_pagamento, status_pagamento, fk_matricula_aluno) VALUES
  (1, 'PAGO',      'ALU0001'),
  (2, 'PAGO',      'ALU0002'),
  (3, 'ATRASADO',  'ALU0002'),
  (4, 'PAGO',      'ALU0003'),
  (5, 'CANCELADO', 'ALU0004'),
  (6, 'PENDENTE',  'ALU0005');

INSERT INTO registra (id_registra, valor_pago, data_pagamento, forma_pagamento, fk_id_pagamento, fk_adm_cpf) VALUES
  (1, 612.00, '2026-01-15', 'Cartão de Crédito', 1, '15350946056'),
  (2,  60.00, '2026-10-05', 'PIX',               2, '15350946056'),
  (3, 171.00, '2026-11-20', 'PIX',               4, '52998224725');

INSERT INTO orienta (id_orienta, fk_cref, fk_matricula_aluno) VALUES
  (1, 18942, 'ALU0001'),
  (2, 18942, 'ALU0002'),
  (3, 18942, 'ALU0003');

INSERT INTO exercicio (id_exercicio, nome_exercicio, area_muscular) VALUES
  (1,  'Supino Reto com Barra',      'Superior (Anterior)'),
  (2,  'Crucifixo Inclinado',        'Superior (Anterior)'),
  (3,  'Puxada Frontal Aberta',      'Superior (Posterior)'),
  (4,  'Remada Curvada',             'Superior (Posterior)'),
  (5,  'Desenvolvimento com Halteres', 'Superior (Anterior)'),
  (6,  'Tríceps Corda na Polia',     'Superior (Anterior)'),
  (7,  'Rosca Direta com Barra',     'Superior (Anterior)'),
  (8,  'Agachamento Livre',          'Inferior'),
  (9,  'Leg Press 45°',              'Inferior'),
  (10, 'Esteira Ergométrica',        'Corpo Inteiro');

INSERT INTO lista_exercicios (id_lista_exercicios, nome_lista, quantidade_max) VALUES
  (1, 'Ficha A - Superiores Hipertrofia', 15),
  (2, 'Ficha B - Inferiores Hipertrofia', 15),
  (3, 'Ficha C - Adaptação Full Body',    12);

INSERT INTO esta_em (id_esta_em, series, repeticoes, ordem_de_execucao, fk_id_exercicio, fk_id_lista_exercicios) VALUES

  (1, 4, 10, 1, 1, 1),
  (2, 4, 12, 2, 3, 1),
  (3, 3, 12, 3, 5, 1),
  (4, 3, 15, 4, 6, 1),
  (5, 3, 12, 5, 7, 1),

  (6, 4, 10, 1, 8, 2),
  (7, 4, 12, 2, 9, 2),

  (8,  1, 20, 1, 10, 3),
  (9,  3, 15, 2, 2,  3),
  (10, 3, 15, 3, 4,  3),
  (11, 3, 15, 4, 9,  3);

INSERT INTO treino (id_treino, nome_treino, objetivo, data_inicio, data_fim, fk_id_lista_exercicios) VALUES
  (1, 'Treino A - Peito, Costas e Braços', 'Hipertrofia',     CURDATE(), DATE_ADD(CURDATE(), INTERVAL 60 DAY), 1),
  (2, 'Treino B - Pernas Completo',        'Hipertrofia',     CURDATE(), DATE_ADD(CURDATE(), INTERVAL 60 DAY), 2),
  (3, 'Treino Adaptação Geral',            'Condicionamento', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 45 DAY), 3);

INSERT INTO instrutores_treino_aluno (id_instrutor_treino_aluno, fk_id_treino, fk_matricula_aluno, fk_cref) VALUES
  (1, 1, 'ALU0001', 18942),
  (2, 2, 'ALU0001', 18942),
  (3, 3, 'ALU0002', 18942),
  (4, 3, 'ALU0003', 18942);

INSERT INTO registro_ponto (id_ponto, fk_matricula_func, data_registro, hora_entrada, hora_intervalo, hora_retorno, hora_saida) VALUES
  (1, 'FUN0002', CURDATE(), '08:00:00', '12:00:00', '13:00:00', '17:00:00'), -- Expediente completo
  (2, 'FUN0003', CURDATE(), '07:30:00', '11:30:00', '12:30:00', NULL),       -- Em turno (falta registrar saída)
  (3, 'FUN0001', CURDATE(), '09:00:00', NULL,       NULL,       NULL);       -- Apenas entrada registrada