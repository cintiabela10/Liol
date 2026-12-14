USE liol;

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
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
TRUNCATE TABLE funcionarios;
TRUNCATE TABLE setores;
TRUNCATE TABLE assinatura;
TRUNCATE TABLE plano;
TRUNCATE TABLE alunos;
TRUNCATE TABLE contato;
TRUNCATE TABLE pessoas;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;





LOCK TABLES `administrativo` WRITE;
/*!40000 ALTER TABLE `administrativo` DISABLE KEYS */;
INSERT INTO `administrativo` (`fk_matricula_func`, `salario_adm`, `fk_id_setor`) VALUES ('FUN0002',1542.00,3);
/*!40000 ALTER TABLE `administrativo` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `alunos` WRITE;
/*!40000 ALTER TABLE `alunos` DISABLE KEYS */;
INSERT INTO `alunos` (`matricula_aluno`, `data_inscricao`, `altura`, `peso`, `status_matricula`, `objetivo`, `tipo_plano`, `fk_aluno_cpf`) VALUES ('ALU0001','2026-01-15',1.78,82.50,'Ativa','Hipertrofia','Anual','09809752474');
INSERT INTO `alunos` (`matricula_aluno`, `data_inscricao`, `altura`, `peso`, `status_matricula`, `objetivo`, `tipo_plano`, `fk_aluno_cpf`) VALUES ('ALU0002','2026-10-05',1.65,68.00,'Ativa','Emagrecimento','Mensal','08536452994');
INSERT INTO `alunos` (`matricula_aluno`, `data_inscricao`, `altura`, `peso`, `status_matricula`, `objetivo`, `tipo_plano`, `fk_aluno_cpf`) VALUES ('ALU0003','2026-11-20',1.82,76.40,'Ativa','Condicionamento','Trimestral','82041042435');
INSERT INTO `alunos` (`matricula_aluno`, `data_inscricao`, `altura`, `peso`, `status_matricula`, `objetivo`, `tipo_plano`, `fk_aluno_cpf`) VALUES ('ALU0004','2026-08-01',1.60,61.20,'Expirada','Emagrecimento','Mensal','48726084376');
INSERT INTO `alunos` (`matricula_aluno`, `data_inscricao`, `altura`, `peso`, `status_matricula`, `objetivo`, `tipo_plano`, `fk_aluno_cpf`) VALUES ('ALU0005','2026-12-07',1.74,71.00,'Ativa','Hipertrofia','Experimental','92520412224');
/*!40000 ALTER TABLE `alunos` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `assinatura` WRITE;
/*!40000 ALTER TABLE `assinatura` DISABLE KEYS */;
INSERT INTO `assinatura` (`id_assinatura`, `data_vencimento`, `valor_final`, `data_inicio_assinatura`, `fk_id_plano`, `fk_matricula_aluno`) VALUES (1,'2027-01-10',612.00,'2026-01-15',5,'ALU0001');
INSERT INTO `assinatura` (`id_assinatura`, `data_vencimento`, `valor_final`, `data_inicio_assinatura`, `fk_id_plano`, `fk_matricula_aluno`) VALUES (2,'2026-12-05',60.00,'2026-11-05',2,'ALU0002');
INSERT INTO `assinatura` (`id_assinatura`, `data_vencimento`, `valor_final`, `data_inicio_assinatura`, `fk_id_plano`, `fk_matricula_aluno`) VALUES (3,'2027-02-18',171.00,'2026-11-20',3,'ALU0003');
INSERT INTO `assinatura` (`id_assinatura`, `data_vencimento`, `valor_final`, `data_inicio_assinatura`, `fk_id_plano`, `fk_matricula_aluno`) VALUES (4,'2026-09-01',60.00,'2026-08-01',2,'ALU0004');
INSERT INTO `assinatura` (`id_assinatura`, `data_vencimento`, `valor_final`, `data_inicio_assinatura`, `fk_id_plano`, `fk_matricula_aluno`) VALUES (5,'2026-12-08',0.00,'2026-12-07',1,'ALU0005');
/*!40000 ALTER TABLE `assinatura` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `contato` WRITE;
/*!40000 ALTER TABLE `contato` DISABLE KEYS */;
INSERT INTO `contato` (`numero_contato`, `fk_pessoa_cpf`) VALUES ('81988880009','92520412224');
INSERT INTO `contato` (`numero_contato`, `fk_pessoa_cpf`) VALUES ('81999990002','60486703118');
INSERT INTO `contato` (`numero_contato`, `fk_pessoa_cpf`) VALUES ('81988880006','08536452994');
INSERT INTO `contato` (`numero_contato`, `fk_pessoa_cpf`) VALUES ('81999990003','46939609938');
INSERT INTO `contato` (`numero_contato`, `fk_pessoa_cpf`) VALUES ('81988880001','28533332130');
INSERT INTO `contato` (`numero_contato`, `fk_pessoa_cpf`) VALUES ('81999990001','28533332130');
INSERT INTO `contato` (`numero_contato`, `fk_pessoa_cpf`) VALUES ('81988880007','82041042435');
INSERT INTO `contato` (`numero_contato`, `fk_pessoa_cpf`) VALUES ('81999990004','56650123439');
INSERT INTO `contato` (`numero_contato`, `fk_pessoa_cpf`) VALUES ('81988880008','48726084376');
INSERT INTO `contato` (`numero_contato`, `fk_pessoa_cpf`) VALUES ('81988880005','09809752474');
/*!40000 ALTER TABLE `contato` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `esta_em` WRITE;
/*!40000 ALTER TABLE `esta_em` DISABLE KEYS */;
INSERT INTO `esta_em` (`id_esta_em`, `series`, `repeticoes`, `ordem_de_execucao`, `fk_id_exercicio`, `fk_id_lista_exercicios`) VALUES (1,4,10,1,1,1);
INSERT INTO `esta_em` (`id_esta_em`, `series`, `repeticoes`, `ordem_de_execucao`, `fk_id_exercicio`, `fk_id_lista_exercicios`) VALUES (2,4,12,2,3,1);
INSERT INTO `esta_em` (`id_esta_em`, `series`, `repeticoes`, `ordem_de_execucao`, `fk_id_exercicio`, `fk_id_lista_exercicios`) VALUES (3,3,12,3,5,1);
INSERT INTO `esta_em` (`id_esta_em`, `series`, `repeticoes`, `ordem_de_execucao`, `fk_id_exercicio`, `fk_id_lista_exercicios`) VALUES (4,3,15,4,6,1);
INSERT INTO `esta_em` (`id_esta_em`, `series`, `repeticoes`, `ordem_de_execucao`, `fk_id_exercicio`, `fk_id_lista_exercicios`) VALUES (5,3,12,5,7,1);
INSERT INTO `esta_em` (`id_esta_em`, `series`, `repeticoes`, `ordem_de_execucao`, `fk_id_exercicio`, `fk_id_lista_exercicios`) VALUES (6,4,10,1,8,2);
INSERT INTO `esta_em` (`id_esta_em`, `series`, `repeticoes`, `ordem_de_execucao`, `fk_id_exercicio`, `fk_id_lista_exercicios`) VALUES (7,4,12,2,9,2);
INSERT INTO `esta_em` (`id_esta_em`, `series`, `repeticoes`, `ordem_de_execucao`, `fk_id_exercicio`, `fk_id_lista_exercicios`) VALUES (8,1,20,1,10,3);
INSERT INTO `esta_em` (`id_esta_em`, `series`, `repeticoes`, `ordem_de_execucao`, `fk_id_exercicio`, `fk_id_lista_exercicios`) VALUES (9,3,15,2,2,3);
INSERT INTO `esta_em` (`id_esta_em`, `series`, `repeticoes`, `ordem_de_execucao`, `fk_id_exercicio`, `fk_id_lista_exercicios`) VALUES (10,3,15,3,4,3);
INSERT INTO `esta_em` (`id_esta_em`, `series`, `repeticoes`, `ordem_de_execucao`, `fk_id_exercicio`, `fk_id_lista_exercicios`) VALUES (11,3,15,4,9,3);
/*!40000 ALTER TABLE `esta_em` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `exercicio` WRITE;
/*!40000 ALTER TABLE `exercicio` DISABLE KEYS */;
INSERT INTO `exercicio` (`id_exercicio`, `nome_exercicio`, `area_muscular`) VALUES (1,'Supino Reto com Barra','Superior (Anterior)');
INSERT INTO `exercicio` (`id_exercicio`, `nome_exercicio`, `area_muscular`) VALUES (2,'Crucifixo Inclinado','Superior (Anterior)');
INSERT INTO `exercicio` (`id_exercicio`, `nome_exercicio`, `area_muscular`) VALUES (3,'Puxada Frontal Aberta','Superior (Posterior)');
INSERT INTO `exercicio` (`id_exercicio`, `nome_exercicio`, `area_muscular`) VALUES (4,'Remada Curvada','Superior (Posterior)');
INSERT INTO `exercicio` (`id_exercicio`, `nome_exercicio`, `area_muscular`) VALUES (5,'Desenvolvimento com Halteres','Superior (Anterior)');
INSERT INTO `exercicio` (`id_exercicio`, `nome_exercicio`, `area_muscular`) VALUES (6,'Tríceps Corda na Polia','Superior (Anterior)');
INSERT INTO `exercicio` (`id_exercicio`, `nome_exercicio`, `area_muscular`) VALUES (7,'Rosca Direta com Barra','Superior (Anterior)');
INSERT INTO `exercicio` (`id_exercicio`, `nome_exercicio`, `area_muscular`) VALUES (8,'Agachamento Livre','Inferior');
INSERT INTO `exercicio` (`id_exercicio`, `nome_exercicio`, `area_muscular`) VALUES (9,'Leg Press 45°','Inferior');
INSERT INTO `exercicio` (`id_exercicio`, `nome_exercicio`, `area_muscular`) VALUES (10,'Esteira Ergométrica','Corpo Inteiro');
/*!40000 ALTER TABLE `exercicio` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `funcionarios` WRITE;
/*!40000 ALTER TABLE `funcionarios` DISABLE KEYS */;
INSERT INTO `funcionarios` (`matricula_func`, `cargo`, `data_admissao`, `status_matricula_func`, `salario`, `fk_id_setor`, `supervisor_matricula`, `fk_funcionario_cpf`) VALUES ('FUN0001','Gerente','2024-02-10','Ativo',5000.00,1,NULL,'28533332130');
INSERT INTO `funcionarios` (`matricula_func`, `cargo`, `data_admissao`, `status_matricula_func`, `salario`, `fk_id_setor`, `supervisor_matricula`, `fk_funcionario_cpf`) VALUES ('FUN0002','Recepcionista','2024-06-15','Ativo',1542.00,3,'FUN0001','60486703118');
INSERT INTO `funcionarios` (`matricula_func`, `cargo`, `data_admissao`, `status_matricula_func`, `salario`, `fk_id_setor`, `supervisor_matricula`, `fk_funcionario_cpf`) VALUES ('FUN0003','Instrutor','2024-08-01','Ativo',2000.00,2,'FUN0001','46939609938');
INSERT INTO `funcionarios` (`matricula_func`, `cargo`, `data_admissao`, `status_matricula_func`, `salario`, `fk_id_setor`, `supervisor_matricula`, `fk_funcionario_cpf`) VALUES ('FUN0004','Instrutor','2024-03-20','Ferias',2000.00,2,'FUN0001','56650123439');
/*!40000 ALTER TABLE `funcionarios` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `gerentes` WRITE;
/*!40000 ALTER TABLE `gerentes` DISABLE KEYS */;
INSERT INTO `gerentes` (`cra`, `salario_gerente`, `fk_matricula_func`, `fk_id_setor`) VALUES (14520,5000.00,'FUN0001',1);
/*!40000 ALTER TABLE `gerentes` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `instrutores` WRITE;
/*!40000 ALTER TABLE `instrutores` DISABLE KEYS */;
INSERT INTO `instrutores` (`cref`, `salario_instrutor`, `fk_matricula_func`, `fk_id_setor`) VALUES (18942,2000.00,'FUN0003',2);
INSERT INTO `instrutores` (`cref`, `salario_instrutor`, `fk_matricula_func`, `fk_id_setor`) VALUES (19300,2000.00,'FUN0004',2);
/*!40000 ALTER TABLE `instrutores` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `instrutores_treino_aluno` WRITE;
/*!40000 ALTER TABLE `instrutores_treino_aluno` DISABLE KEYS */;
INSERT INTO `instrutores_treino_aluno` (`id_instrutor_treino_aluno`, `fk_id_treino`, `fk_matricula_aluno`, `fk_cref`) VALUES (1,1,'ALU0001',18942);
INSERT INTO `instrutores_treino_aluno` (`id_instrutor_treino_aluno`, `fk_id_treino`, `fk_matricula_aluno`, `fk_cref`) VALUES (2,2,'ALU0001',18942);
INSERT INTO `instrutores_treino_aluno` (`id_instrutor_treino_aluno`, `fk_id_treino`, `fk_matricula_aluno`, `fk_cref`) VALUES (3,3,'ALU0002',18942);
INSERT INTO `instrutores_treino_aluno` (`id_instrutor_treino_aluno`, `fk_id_treino`, `fk_matricula_aluno`, `fk_cref`) VALUES (4,3,'ALU0003',18942);
/*!40000 ALTER TABLE `instrutores_treino_aluno` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `lista_exercicios` WRITE;
/*!40000 ALTER TABLE `lista_exercicios` DISABLE KEYS */;
INSERT INTO `lista_exercicios` (`id_lista_exercicios`, `nome_lista`, `quantidade_max`) VALUES (1,'Ficha A - Superiores Hipertrofia',15);
INSERT INTO `lista_exercicios` (`id_lista_exercicios`, `nome_lista`, `quantidade_max`) VALUES (2,'Ficha B - Inferiores Hipertrofia',15);
INSERT INTO `lista_exercicios` (`id_lista_exercicios`, `nome_lista`, `quantidade_max`) VALUES (3,'Ficha C - Adaptação Full Body',12);
/*!40000 ALTER TABLE `lista_exercicios` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `orienta` WRITE;
/*!40000 ALTER TABLE `orienta` DISABLE KEYS */;
INSERT INTO `orienta` (`id_orienta`, `fk_cref`, `fk_matricula_aluno`) VALUES (1,18942,'ALU0001');
INSERT INTO `orienta` (`id_orienta`, `fk_cref`, `fk_matricula_aluno`) VALUES (2,18942,'ALU0002');
INSERT INTO `orienta` (`id_orienta`, `fk_cref`, `fk_matricula_aluno`) VALUES (3,18942,'ALU0003');
/*!40000 ALTER TABLE `orienta` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `pagamento` WRITE;
/*!40000 ALTER TABLE `pagamento` DISABLE KEYS */;
INSERT INTO `pagamento` (`id_pagamento`, `status_pagamento`, `fk_matricula_aluno`) VALUES (1,'PAGO','ALU0001');
INSERT INTO `pagamento` (`id_pagamento`, `status_pagamento`, `fk_matricula_aluno`) VALUES (2,'PAGO','ALU0002');
INSERT INTO `pagamento` (`id_pagamento`, `status_pagamento`, `fk_matricula_aluno`) VALUES (3,'ATRASADO','ALU0002');
INSERT INTO `pagamento` (`id_pagamento`, `status_pagamento`, `fk_matricula_aluno`) VALUES (4,'PAGO','ALU0003');
INSERT INTO `pagamento` (`id_pagamento`, `status_pagamento`, `fk_matricula_aluno`) VALUES (5,'CANCELADO','ALU0004');
INSERT INTO `pagamento` (`id_pagamento`, `status_pagamento`, `fk_matricula_aluno`) VALUES (6,'PENDENTE','ALU0005');
/*!40000 ALTER TABLE `pagamento` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `pessoas` WRITE;
/*!40000 ALTER TABLE `pessoas` DISABLE KEYS */;
INSERT INTO `pessoas` (`cpf`, `nome_completo`, `data_nasc`, `genero`, `idade`, `logradouro`, `bairro`, `cep`, `email`, `senha_hash`) VALUES ('92520412224','Mateus Henrique Dias','2004-01-25','M',22,'Av. Getúlio Vargas, 340','Bairro Novo','53030010','mateus.aluno@email.com',NULL);
INSERT INTO `pessoas` (`cpf`, `nome_completo`, `data_nasc`, `genero`, `idade`, `logradouro`, `bairro`, `cep`, `email`, `senha_hash`) VALUES ('60486703118','Mariana Souza Silva','1996-09-23','F',30,'Rua da Aurora, 450','Santo Amaro','50050000','recepcao@liol.com','$2a$10$RC9VkF/fACGuUmL9j9uVjewn.46SzXO4GArQN7PgdY5gAXIo1PmUq');
INSERT INTO `pessoas` (`cpf`, `nome_completo`, `data_nasc`, `genero`, `idade`, `logradouro`, `bairro`, `cep`, `email`, `senha_hash`) VALUES ('08536452994','Fernanda Oliveira','1998-03-30','F',28,'Av. Conselheiro Aguiar','Pina','51011030','fernanda.aluna@email.com',NULL);
INSERT INTO `pessoas` (`cpf`, `nome_completo`, `data_nasc`, `genero`, `idade`, `logradouro`, `bairro`, `cep`, `email`, `senha_hash`) VALUES ('46939609938','Rafael Costa Lima','1993-02-15','M',33,'Av. Gov. Carlos de Lima','Bairro Novo','53030000','instrutor@liol.com','$2a$10$6WVsBE5cKCR6RqUM/R8xpuip9Y6zvkL9hWfh2B3Kjta0va1.cKmU.');
INSERT INTO `pessoas` (`cpf`, `nome_completo`, `data_nasc`, `genero`, `idade`, `logradouro`, `bairro`, `cep`, `email`, `senha_hash`) VALUES ('28533332130','Carlos Eduardo Mendes','1988-04-12','M',38,'Av. Boa Viagem, 1200','Boa Viagem','51011000','gerente@liol.com','$2a$10$8nNz66mcPVMrPurECbsUt.cUwFtdRv4xOZIqn38S1RjdSi9Ne6n2q');
INSERT INTO `pessoas` (`cpf`, `nome_completo`, `data_nasc`, `genero`, `idade`, `logradouro`, `bairro`, `cep`, `email`, `senha_hash`) VALUES ('82041042435','João Pedro Vasconcelos','2002-08-14','M',24,'Rua Joaquim Nabuco, 512','Graças','52011000','joao.aluno@email.com',NULL);
INSERT INTO `pessoas` (`cpf`, `nome_completo`, `data_nasc`, `genero`, `idade`, `logradouro`, `bairro`, `cep`, `email`, `senha_hash`) VALUES ('56650123439','Bruno Alves Rocha','1991-11-08','M',35,'Rua Dr. José Augusto, 88','Casa Caiada','53130000','ferias@liol.com','$2a$10$3KdMX77EjitxgjQTPq6L4un2AfN/leM/zzDsgAI4UhBOblKg3arX6');
INSERT INTO `pessoas` (`cpf`, `nome_completo`, `data_nasc`, `genero`, `idade`, `logradouro`, `bairro`, `cep`, `email`, `senha_hash`) VALUES ('48726084376','Camila Rodrigues Alves','1995-12-03','F',31,'Rua do Futuro, 890','Aflitos','52050010','camila.aluna@email.com',NULL);
INSERT INTO `pessoas` (`cpf`, `nome_completo`, `data_nasc`, `genero`, `idade`, `logradouro`, `bairro`, `cep`, `email`, `senha_hash`) VALUES ('09809752474','Lucas Pereira Santos','2000-06-19','M',26,'Rua das Ninfas, 210','Soledade','50070050','lucas.aluno@email.com',NULL);
/*!40000 ALTER TABLE `pessoas` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `plano` WRITE;
/*!40000 ALTER TABLE `plano` DISABLE KEYS */;
INSERT INTO `plano` (`id_plano`, `nome_plano`, `desconto_base`, `duracao_dias`, `valor_fixo`, `descricao`) VALUES (1,'Treino Experimental',0,1,0.00,'Treino experimental gratuito para potenciais novos alunos.');
INSERT INTO `plano` (`id_plano`, `nome_plano`, `desconto_base`, `duracao_dias`, `valor_fixo`, `descricao`) VALUES (2,'Plano Mensal',0,30,60.00,'Plano com pagamento mensal. Ideal para quem não quer se comprometer todos os meses.');
INSERT INTO `plano` (`id_plano`, `nome_plano`, `desconto_base`, `duracao_dias`, `valor_fixo`, `descricao`) VALUES (3,'Plano Trimestral',5,90,180.00,'Plano trimestral, com pagamentos de 3 em 3 meses e pequeno desconto. Ideal para um comprometimento leve.');
INSERT INTO `plano` (`id_plano`, `nome_plano`, `desconto_base`, `duracao_dias`, `valor_fixo`, `descricao`) VALUES (4,'Plano Semestral',10,180,360.00,'Plano com pagamento de 6 em 6 meses. Ideal para quem se garante por pelo menos metade do ano.');
INSERT INTO `plano` (`id_plano`, `nome_plano`, `desconto_base`, `duracao_dias`, `valor_fixo`, `descricao`) VALUES (5,'Plano Anual',15,360,720.00,'Plano com pagamento anual, pague só 1 vez e tenha acesso à academia com o maior desconto pelo ano todo!');
/*!40000 ALTER TABLE `plano` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `registra` WRITE;
/*!40000 ALTER TABLE `registra` DISABLE KEYS */;
INSERT INTO `registra` (`id_registra`, `valor_pago`, `data_pagamento`, `forma_pagamento`, `fk_id_pagamento`, `fk_adm_cpf`) VALUES (1,612.00,'2026-01-15','Cartão de Crédito',1,'60486703118');
INSERT INTO `registra` (`id_registra`, `valor_pago`, `data_pagamento`, `forma_pagamento`, `fk_id_pagamento`, `fk_adm_cpf`) VALUES (2,60.00,'2026-10-05','PIX',2,'60486703118');
INSERT INTO `registra` (`id_registra`, `valor_pago`, `data_pagamento`, `forma_pagamento`, `fk_id_pagamento`, `fk_adm_cpf`) VALUES (3,171.00,'2026-11-20','PIX',4,'28533332130');
/*!40000 ALTER TABLE `registra` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `registro_ponto` WRITE;
/*!40000 ALTER TABLE `registro_ponto` DISABLE KEYS */;
INSERT INTO `registro_ponto` (`id_ponto`, `fk_matricula_func`, `data_registro`, `hora_entrada`, `hora_intervalo`, `hora_retorno`, `hora_saida`) VALUES (1,'FUN0002','2026-12-13','08:00:00','12:00:00','13:00:00','17:00:00');
INSERT INTO `registro_ponto` (`id_ponto`, `fk_matricula_func`, `data_registro`, `hora_entrada`, `hora_intervalo`, `hora_retorno`, `hora_saida`) VALUES (2,'FUN0003','2026-12-13','07:30:00','11:30:00','12:30:00',NULL);
INSERT INTO `registro_ponto` (`id_ponto`, `fk_matricula_func`, `data_registro`, `hora_entrada`, `hora_intervalo`, `hora_retorno`, `hora_saida`) VALUES (3,'FUN0001','2026-12-13','09:00:00',NULL,NULL,NULL);
/*!40000 ALTER TABLE `registro_ponto` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `setores` WRITE;
/*!40000 ALTER TABLE `setores` DISABLE KEYS */;
INSERT INTO `setores` (`id_setor`, `numero_setor`, `nome_setor`, `fk_matricula_func`) VALUES (1,1,'Gerência','FUN0001');
INSERT INTO `setores` (`id_setor`, `numero_setor`, `nome_setor`, `fk_matricula_func`) VALUES (2,2,'Musculação e Treinamento','FUN0003');
INSERT INTO `setores` (`id_setor`, `numero_setor`, `nome_setor`, `fk_matricula_func`) VALUES (3,3,'Recepção e Administrativo','FUN0002');
/*!40000 ALTER TABLE `setores` ENABLE KEYS */;
UNLOCK TABLES;





LOCK TABLES `treino` WRITE;
/*!40000 ALTER TABLE `treino` DISABLE KEYS */;
INSERT INTO `treino` (`id_treino`, `nome_treino`, `objetivo`, `data_inicio`, `data_fim`, `fk_id_lista_exercicios`) VALUES (1,'Treino A - Peito, Costas e Braços','Hipertrofia','2026-12-13','2027-02-11',1);
INSERT INTO `treino` (`id_treino`, `nome_treino`, `objetivo`, `data_inicio`, `data_fim`, `fk_id_lista_exercicios`) VALUES (2,'Treino B - Pernas Completo','Hipertrofia','2026-12-13','2027-02-11',2);
INSERT INTO `treino` (`id_treino`, `nome_treino`, `objetivo`, `data_inicio`, `data_fim`, `fk_id_lista_exercicios`) VALUES (3,'Treino Adaptação Geral','Condicionamento','2026-12-13','2027-01-27',3);
/*!40000 ALTER TABLE `treino` ENABLE KEYS */;
UNLOCK TABLES;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;