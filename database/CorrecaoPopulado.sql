USE liol;

START TRANSACTION;

UPDATE pessoas SET cpf = '52998224725' WHERE cpf = '11122233344';
UPDATE pessoas SET cpf = '15350946056' WHERE cpf = '22233344455';
UPDATE pessoas SET cpf = '45896321006' WHERE cpf = '33344455566';
UPDATE pessoas SET cpf = '78451236908' WHERE cpf = '44455566677';
UPDATE pessoas SET cpf = '96325874108' WHERE cpf = '55566677788';
UPDATE pessoas SET cpf = '32165498702' WHERE cpf = '66677788899';
UPDATE pessoas SET cpf = '74185296300' WHERE cpf = '77788899900';
UPDATE pessoas SET cpf = '85296374101' WHERE cpf = '88899900011';
UPDATE pessoas SET cpf = '14725836903' WHERE cpf = '99900011122';

UPDATE dependentes SET d_cpf = '36985214709' WHERE d_cpf = '10120230344';

UPDATE funcionarios
SET matricula_func = CONCAT('FUN', LPAD(CAST(SUBSTRING(matricula_func, 4) AS UNSIGNED) + 100, 4, '0'))
WHERE matricula_func REGEXP '^FUN[0-9]{4}$';

UPDATE funcionarios
SET matricula_func = CONCAT('FUN', LPAD(CAST(SUBSTRING(matricula_func, 5) AS UNSIGNED), 4, '0'))
WHERE matricula_func REGEXP '^FUNC[0-9]+$';

SET @max_alu_3 = (
  SELECT COALESCE(MAX(CAST(SUBSTRING(matricula_aluno, 4) AS UNSIGNED)), 0)
  FROM alunos
  WHERE matricula_aluno REGEXP '^ALU[0-9]{3}$'
);

UPDATE alunos
SET matricula_aluno = CONCAT('TMP', LPAD(CAST(SUBSTRING(matricula_aluno, 4) AS UNSIGNED), 4, '0'))
WHERE matricula_aluno REGEXP '^ALU[0-9]{4}$';

UPDATE alunos
SET matricula_aluno = CONCAT('ALU', LPAD(CAST(SUBSTRING(matricula_aluno, 4) AS UNSIGNED), 4, '0'))
WHERE matricula_aluno REGEXP '^ALU[0-9]{3}$';

SET @seq = @max_alu_3;
UPDATE alunos
SET matricula_aluno = CONCAT('ALU', LPAD((@seq := @seq + 1), 4, '0'))
WHERE matricula_aluno LIKE 'TMP%'
ORDER BY matricula_aluno ASC;

COMMIT;