package br.com.liol.data;

import br.com.liol.entities.Funcionario;
import br.com.liol.entities.Gerente;
import br.com.liol.entities.Instrutor;
import br.com.liol.entities.Recepcionista;
import br.com.liol.entities.enums.Cargo;
import br.com.liol.entities.enums.StatusFuncionario;
import br.com.liol.exceptions.PersistenciaException;
import br.com.liol.utils.ValidadorDocumento;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioDAO implements GenericDAO<Funcionario, String> {

    private static final String SELECT_BASE =
            "SELECT p.cpf, p.nome_completo, p.data_nasc, p.genero, p.idade, " +
                    "p.logradouro, p.bairro, p.cep, p.email, p.senha_hash, " +
                    "(SELECT c.numero_contato FROM contato c WHERE c.fk_pessoa_cpf = p.cpf LIMIT 1) AS numero_contato, " +
                    "f.matricula_func, f.cargo, f.data_admissao, f.status_matricula_func, " +
                    "f.salario, f.fk_id_setor, f.supervisor_matricula, " +
                    "g.cra, i.cref " +
                    "FROM funcionarios f " +
                    "INNER JOIN pessoas p ON f.fk_funcionario_cpf = p.cpf " +
                    "LEFT JOIN gerentes g ON g.fk_matricula_func = f.matricula_func " +
                    "LEFT JOIN instrutores i ON i.fk_matricula_func = f.matricula_func ";

    @Override
    public void inserir(Funcionario funcionario) throws PersistenciaException {
        if (funcionario == null) {
            throw new PersistenciaException("O funcionário não pode ser nulo.");
        }

        String cpfLimpo = ValidadorDocumento.limparNumeros(funcionario.getCpf());
        if (cpfLimpo == null || cpfLimpo.length() != 11) {
            throw new PersistenciaException("CPF inválido para persistência do funcionário.");
        }

        if (funcionario.getMatriculaFunc() == null || funcionario.getMatriculaFunc().isBlank()) {
            funcionario.setMatriculaFunc(gerarProximaMatricula());
        }
        if (funcionario.getDataAdmissao() == null) {
            funcionario.setDataAdmissao(LocalDate.now());
        }
        if (funcionario.getStatusFuncionario() == null) {
            funcionario.setStatusFuncionario(StatusFuncionario.ATIVO);
        }
        if (funcionario.getIdSetor() <= 0) {
            funcionario.setIdSetor(setorPadraoPorCargo(funcionario.getCargo()));
        }

        String sqlPessoa =
                "INSERT INTO pessoas (cpf, nome_completo, data_nasc, genero, idade, logradouro, bairro, cep, email, senha_hash) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE nome_completo = VALUES(nome_completo), data_nasc = VALUES(data_nasc), " +
                        "genero = VALUES(genero), idade = VALUES(idade), logradouro = VALUES(logradouro), " +
                        "bairro = VALUES(bairro), cep = VALUES(cep), email = VALUES(email), " +
                        "senha_hash = COALESCE(VALUES(senha_hash), senha_hash)";

        String sqlFuncionario =
                "INSERT INTO funcionarios (matricula_func, cargo, data_admissao, status_matricula_func, salario, " +
                        "fk_id_setor, supervisor_matricula, fk_funcionario_cpf) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoMySQL.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int idade = calcularIdade(funcionario);
            char genero = normalizarGenero(funcionario.getGenero());

            try (PreparedStatement psPessoa = conn.prepareStatement(sqlPessoa)) {
                psPessoa.setString(1, cpfLimpo);
                psPessoa.setString(2, funcionario.getNomeCompleto());
                psPessoa.setDate(3, Date.valueOf(funcionario.getDataNasc()));
                psPessoa.setString(4, String.valueOf(genero));
                psPessoa.setInt(5, idade);
                psPessoa.setString(6, valorOuVazio(funcionario.getLogradouro()));
                psPessoa.setString(7, valorOuVazio(funcionario.getBairro()));
                psPessoa.setString(8, normalizarCep(funcionario.getCep()));
                psPessoa.setString(9, textoOuNulo(funcionario.getEmail()));
                psPessoa.setString(10, textoOuNulo(funcionario.getSenhaHash()));
                psPessoa.executeUpdate();
            }

            salvarContato(conn, cpfLimpo, normalizarTelefone(funcionario.getTelefone()));

            try (PreparedStatement psFunc = conn.prepareStatement(sqlFuncionario)) {
                psFunc.setString(1, funcionario.getMatriculaFunc());
                psFunc.setString(2, funcionario.getCargo().toString());
                psFunc.setDate(3, Date.valueOf(funcionario.getDataAdmissao()));
                psFunc.setString(4, funcionario.getStatusFuncionario().toString());
                psFunc.setDouble(5, funcionario.getSalario());
                psFunc.setInt(6, funcionario.getIdSetor());
                psFunc.setString(7, textoOuNulo(funcionario.getSupervisorMatricula()));
                psFunc.setString(8, cpfLimpo);
                psFunc.executeUpdate();
            }

            inserirEspecializacaoCargo(conn, funcionario);

            if (autoCommitOriginal) {
                conn.commit();
            }
            funcionario.setCpf(cpfLimpo);
            funcionario.setIdade(idade);
            funcionario.setGenero(genero);
        } catch (SQLException e) {
            rollbackSilencioso(conn, autoCommitOriginal);
            throw new PersistenciaException("Erro ao inserir funcionário: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public void atualizar(Funcionario funcionario) throws PersistenciaException {
        if (funcionario == null || funcionario.getMatriculaFunc() == null || funcionario.getMatriculaFunc().isBlank()) {
            throw new PersistenciaException("Dados inválidos para atualização do funcionário.");
        }

        String cpfLimpo = ValidadorDocumento.limparNumeros(funcionario.getCpf());
        if (cpfLimpo == null || cpfLimpo.length() != 11) {
            throw new PersistenciaException("CPF inválido para atualização do funcionário.");
        }

        if (funcionario.getIdSetor() <= 0) {
            funcionario.setIdSetor(setorPadraoPorCargo(funcionario.getCargo()));
        }

        String sqlPessoa =
                "UPDATE pessoas SET nome_completo = ?, data_nasc = ?, genero = ?, idade = ?, " +
                        "logradouro = ?, bairro = ?, cep = ?, email = ?, " +
                        "senha_hash = COALESCE(?, senha_hash) WHERE cpf = ?";

        String sqlFuncionario =
                "UPDATE funcionarios SET cargo = ?, data_admissao = ?, status_matricula_func = ?, " +
                        "salario = ?, fk_id_setor = ?, supervisor_matricula = ?, fk_funcionario_cpf = ? " +
                        "WHERE matricula_func = ?";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoMySQL.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int idade = calcularIdade(funcionario);
            char genero = normalizarGenero(funcionario.getGenero());

            try (PreparedStatement psPessoa = conn.prepareStatement(sqlPessoa)) {
                psPessoa.setString(1, funcionario.getNomeCompleto());
                psPessoa.setDate(2, Date.valueOf(funcionario.getDataNasc()));
                psPessoa.setString(3, String.valueOf(genero));
                psPessoa.setInt(4, idade);
                psPessoa.setString(5, valorOuVazio(funcionario.getLogradouro()));
                psPessoa.setString(6, valorOuVazio(funcionario.getBairro()));
                psPessoa.setString(7, normalizarCep(funcionario.getCep()));
                psPessoa.setString(8, textoOuNulo(funcionario.getEmail()));
                psPessoa.setString(9, textoOuNulo(funcionario.getSenhaHash()));
                psPessoa.setString(10, cpfLimpo);
                psPessoa.executeUpdate();
            }

            salvarContato(conn, cpfLimpo, normalizarTelefone(funcionario.getTelefone()));

            try (PreparedStatement psFunc = conn.prepareStatement(sqlFuncionario)) {
                psFunc.setString(1, funcionario.getCargo().toString());
                psFunc.setDate(2, Date.valueOf(funcionario.getDataAdmissao()));
                psFunc.setString(3, funcionario.getStatusFuncionario().toString());
                psFunc.setDouble(4, funcionario.getSalario());
                psFunc.setInt(5, funcionario.getIdSetor());
                psFunc.setString(6, textoOuNulo(funcionario.getSupervisorMatricula()));
                psFunc.setString(7, cpfLimpo);
                psFunc.setString(8, funcionario.getMatriculaFunc());

                if (psFunc.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum funcionário encontrado com a matrícula: " + funcionario.getMatriculaFunc());
                }
            }

            removerEspecializacoesCargo(conn, funcionario.getMatriculaFunc());
            inserirEspecializacaoCargo(conn, funcionario);

            if (autoCommitOriginal) {
                conn.commit();
            }
            funcionario.setCpf(cpfLimpo);
            funcionario.setIdade(idade);
        } catch (SQLException e) {
            rollbackSilencioso(conn, autoCommitOriginal);
            throw new PersistenciaException("Erro ao atualizar funcionário: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public void excluir(String matriculaFunc) throws PersistenciaException {
        if (matriculaFunc == null || matriculaFunc.isBlank()) {
            throw new PersistenciaException("A matrícula do funcionário não pode ser vazia.");
        }

        String sqlBuscarCpf = "SELECT fk_funcionario_cpf FROM funcionarios WHERE matricula_func = ?";
        String sqlExcluirFunc = "DELETE FROM funcionarios WHERE matricula_func = ?";
        String sqlCheckAluno = "SELECT 1 FROM alunos WHERE fk_aluno_cpf = ?";
        String sqlExcluirPessoa = "DELETE FROM pessoas WHERE cpf = ?";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoMySQL.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            String cpf = null;
            try (PreparedStatement psBusca = conn.prepareStatement(sqlBuscarCpf)) {
                psBusca.setString(1, matriculaFunc);
                try (ResultSet rs = psBusca.executeQuery()) {
                    if (rs.next()) {
                        cpf = rs.getString("fk_funcionario_cpf");
                    }
                }
            }

            if (cpf == null) {
                throw new PersistenciaException("Nenhum funcionário encontrado com a matrícula: " + matriculaFunc);
            }

            removerEspecializacoesCargo(conn, matriculaFunc);

            try (PreparedStatement psDelFunc = conn.prepareStatement(sqlExcluirFunc)) {
                psDelFunc.setString(1, matriculaFunc);
                psDelFunc.executeUpdate();
            }

            boolean tambemEhAluno;
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckAluno)) {
                psCheck.setString(1, cpf);
                try (ResultSet rs = psCheck.executeQuery()) {
                    tambemEhAluno = rs.next();
                }
            }

            if (!tambemEhAluno) {
                try (PreparedStatement psDelPessoa = conn.prepareStatement(sqlExcluirPessoa)) {
                    psDelPessoa.setString(1, cpf);
                    psDelPessoa.executeUpdate();
                }
            }

            if (autoCommitOriginal) {
                conn.commit();
            }
        } catch (SQLException e) {
            rollbackSilencioso(conn, autoCommitOriginal);
            throw new PersistenciaException("Erro ao excluir funcionário: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public Funcionario buscarPorId(String matriculaFunc) throws PersistenciaException {
        if (matriculaFunc == null || matriculaFunc.isBlank()) {
            return null;
        }

        String sql = SELECT_BASE + "WHERE f.matricula_func = ? LIMIT 1";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, matriculaFunc.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearFuncionario(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar funcionário por matrícula: " + e.getMessage(), e);
        }
    }

    public Funcionario buscarPorCpf(String cpf) throws PersistenciaException {
        String cpfLimpo = ValidadorDocumento.limparNumeros(cpf);
        if (cpfLimpo == null || cpfLimpo.isEmpty()) {
            return null;
        }

        String sql = SELECT_BASE + "WHERE p.cpf = ? LIMIT 1";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cpfLimpo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearFuncionario(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar funcionário por CPF: " + e.getMessage(), e);
        }
    }

    public Funcionario buscarPorEmail(String email) throws PersistenciaException {
        if (email == null || email.isBlank()) {
            return null;
        }

        String sql = SELECT_BASE + "WHERE LOWER(p.email) = LOWER(?) LIMIT 1";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearFuncionario(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar funcionário por e-mail: " + e.getMessage(), e);
        }
    }

    public void atualizarSenha(String email, String novaSenhaHash) throws PersistenciaException {
        if (email == null || email.isBlank() || novaSenhaHash == null || novaSenhaHash.isBlank()) {
            throw new PersistenciaException("E-mail e nova senha são obrigatórios.");
        }

        String sql = "UPDATE pessoas SET senha_hash = ? WHERE LOWER(email) = LOWER(?)";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, novaSenhaHash);
                ps.setString(2, email.trim());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum usuário encontrado com o e-mail informado.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar senha: " + e.getMessage(), e);
        }
    }
    
    public void atualizarStatus(String matriculaFunc, StatusFuncionario status) throws PersistenciaException {
        String sql = "UPDATE funcionarios " + "SET status_matricula_func = ? " + "WHERE matricula_func = ?";
        
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, status.toString());
                ps.setString(2, matriculaFunc);

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Funcionário não encontrado.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar status do funcionário: "+ e.getMessage(), e);
        }
    }

    @Override
    public List<Funcionario> listarTodos() throws PersistenciaException {
        String sql = SELECT_BASE + "ORDER BY p.nome_completo ASC";
        List<Funcionario> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearFuncionario(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar funcionários: " + e.getMessage(), e);
        }
        return lista;
    }

    public String gerarProximaMatricula() throws PersistenciaException {
        String sql = "SELECT matricula_func FROM funcionarios WHERE matricula_func LIKE 'FUN%' ORDER BY matricula_func DESC LIMIT 1";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String ultima = rs.getString(1);
                    String digitos = ultima.replaceAll("\\D", "");
                    if (!digitos.isEmpty()) {
                        int proximo = Integer.parseInt(digitos) + 1;
                        return String.format("FUN%04d", proximo);
                    }
                }
            }
            return "FUN0001";
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao gerar matrícula do funcionário: " + e.getMessage(), e);
        }
    }

    private void inserirEspecializacaoCargo(Connection conn, Funcionario f) throws SQLException {
        if (f instanceof Instrutor instrutor) {
            String sql = "INSERT INTO instrutores (cref, salario_instrutor, fk_matricula_func, fk_id_setor) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, instrutor.getCref());
                ps.setDouble(2, instrutor.getSalario());
                ps.setString(3, instrutor.getMatriculaFunc());
                ps.setInt(4, instrutor.getIdSetor());
                ps.executeUpdate();
            }
        } else if (f instanceof Gerente gerente) {
            String sql = "INSERT INTO gerentes (cra, salario_gerente, fk_matricula_func, fk_id_setor) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, gerente.getCra());
                ps.setDouble(2, gerente.getSalario());
                ps.setString(3, gerente.getMatriculaFunc());
                ps.setInt(4, gerente.getIdSetor());
                ps.executeUpdate();
            }
        } else {
            String sql = "INSERT INTO administrativo (fk_matricula_func, salario_adm, fk_id_setor) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, f.getMatriculaFunc());
                ps.setDouble(2, f.getSalario());
                ps.setInt(3, f.getIdSetor());
                ps.executeUpdate();
            }
        }
    }

    private void removerEspecializacoesCargo(Connection conn, String matriculaFunc) throws SQLException {
        for (String tabela : new String[]{"instrutores", "gerentes", "administrativo"}) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM " + tabela + " WHERE fk_matricula_func = ?")) {
                ps.setString(1, matriculaFunc);
                ps.executeUpdate();
            }
        }
    }

    private Funcionario mapearFuncionario(ResultSet rs) throws SQLException {
        String cargoStr = rs.getString("cargo");
        Cargo cargo = parseCargo(cargoStr);

        Funcionario funcionario;
        if (cargo == Cargo.GERENTE) {
            Gerente g = new Gerente();
            g.setCra(rs.getInt("cra"));
            funcionario = g;
        } else if (cargo == Cargo.INSTRUTOR) {
            Instrutor i = new Instrutor();
            i.setCref(rs.getInt("cref"));
            funcionario = i;
        } else {
            funcionario = new Recepcionista();
        }

        funcionario.setCpf(rs.getString("cpf"));
        funcionario.setNomeCompleto(rs.getString("nome_completo"));

        Date dataNasc = rs.getDate("data_nasc");
        if (dataNasc != null) {
            funcionario.setDataNasc(dataNasc.toLocalDate());
        }

        String genero = rs.getString("genero");
        if (genero != null && !genero.isEmpty()) {
            funcionario.setGenero(genero.charAt(0));
        }

        funcionario.setIdade(rs.getInt("idade"));
        funcionario.setLogradouro(rs.getString("logradouro"));
        funcionario.setBairro(rs.getString("bairro"));
        funcionario.setCep(rs.getString("cep"));
        funcionario.setEmail(rs.getString("email"));
        funcionario.setSenhaHash(rs.getString("senha_hash"));
        funcionario.setTelefone(rs.getString("numero_contato"));

        funcionario.setMatriculaFunc(rs.getString("matricula_func"));
        Date dataAdmissao = rs.getDate("data_admissao");
        if (dataAdmissao != null) {
            funcionario.setDataAdmissao(dataAdmissao.toLocalDate());
        }
        funcionario.setStatusFuncionario(parseStatusFuncionario(rs.getString("status_matricula_func")));
        funcionario.setSalario(rs.getDouble("salario"));
        funcionario.setIdSetor(rs.getInt("fk_id_setor"));
        funcionario.setSupervisorMatricula(rs.getString("supervisor_matricula"));

        return funcionario;
    }

    private void salvarContato(Connection conn, String cpf, String telefone) throws SQLException {
        if (telefone == null || telefone.isBlank()) {
            return;
        }
        try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM contato WHERE fk_pessoa_cpf = ?")) {
            psDel.setString(1, cpf);
            psDel.executeUpdate();
        }
        try (PreparedStatement psIns = conn.prepareStatement("INSERT INTO contato (numero_contato, fk_pessoa_cpf) VALUES (?, ?)")) {
            psIns.setString(1, telefone.trim());
            psIns.setString(2, cpf);
            psIns.executeUpdate();
        }
    }

    private static int setorPadraoPorCargo(Cargo cargo) {
        if (cargo == null) return 3;
        return switch (cargo) {
            case GERENTE -> 1;
            case INSTRUTOR -> 2;
            case RECEPCIONISTA -> 3;
        };
    }

    private static Cargo parseCargo(String valor) {
        if (valor == null) return Cargo.RECEPCIONISTA;
        for (Cargo c : Cargo.values()) {
            if (c.toString().equalsIgnoreCase(valor) || c.name().equalsIgnoreCase(valor)) {
                return c;
            }
        }
        return Cargo.RECEPCIONISTA;
    }

    private static StatusFuncionario parseStatusFuncionario(String valor) {
        if (valor == null) return StatusFuncionario.ATIVO;
        for (StatusFuncionario s : StatusFuncionario.values()) {
            if (s.toString().equalsIgnoreCase(valor) || s.name().equalsIgnoreCase(valor)) {
                return s;
            }
        }
        return StatusFuncionario.ATIVO;
    }

    private static String normalizarCep(String cep) {
        String limpo = ValidadorDocumento.limparNumeros(cep);
        if (limpo == null || limpo.length() != 8) {
            return "00000000";
        }
        return limpo;
    }

    private static char normalizarGenero(char genero) {
        char upper = Character.toUpperCase(genero);
        return (upper == 'M' || upper == 'F') ? upper : 'M';
    }
    
    private static String normalizarTelefone(String telefone) {
        String limpo = ValidadorDocumento.limparNumeros(telefone);
        if (limpo == null || (limpo.length() != 10 && limpo.length() != 11)) {
            return null;
        }
        return limpo;
    }

    private static int calcularIdade(Funcionario funcionario) {
        if (funcionario.getDataNasc() != null) {
            return Period.between(funcionario.getDataNasc(), LocalDate.now()).getYears();
        }
        return funcionario.getIdade();
    }

    private static String valorOuVazio(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private static String textoOuNulo(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    private static void rollbackSilencioso(Connection conn, boolean autoCommitOriginal) {
        if (conn != null && autoCommitOriginal) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
        }
    }

    private static void restaurarAutoCommit(Connection conn, boolean autoCommitOriginal) {
        if (conn != null && autoCommitOriginal) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {}
        }
    }
}