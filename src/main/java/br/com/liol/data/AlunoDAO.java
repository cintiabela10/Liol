package br.com.liol.data;

import br.com.liol.entities.Aluno;
import br.com.liol.entities.enums.Objetivo;
import br.com.liol.entities.enums.StatusMatricula;
import br.com.liol.entities.enums.TipoPlano;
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

public class AlunoDAO implements GenericDAO<Aluno, String> {

    private static final String SELECT_BASE =
            "SELECT p.cpf, p.nome_completo, p.data_nasc, p.genero, p.idade, " +
                    "p.logradouro, p.bairro, p.cep, p.email, p.senha_hash, " +
                    "(SELECT c.numero_contato FROM contato c WHERE c.fk_pessoa_cpf = p.cpf LIMIT 1) AS numero_contato, " +
                    "a.matricula_aluno, a.data_inscricao, a.altura, a.peso, " +
                    "a.status_matricula, a.objetivo, a.tipo_plano " +
                    "FROM alunos a " +
                    "INNER JOIN pessoas p ON a.fk_aluno_cpf = p.cpf ";

    @Override
    public void inserir(Aluno aluno) throws PersistenciaException {
        if (aluno == null) {
            throw new PersistenciaException("O aluno não pode ser nulo.");
        }

        String cpfLimpo = normalizarCpf(aluno.getCpf());
        if (cpfLimpo == null || cpfLimpo.length() != 11) {
            throw new PersistenciaException("CPF inválido para persistência do aluno.");
        }

        if (aluno.getMatriculaAluno() == null || aluno.getMatriculaAluno().isBlank()) {
            aluno.setMatriculaAluno(gerarProximaMatricula());
        }
        if (aluno.getDataInscricao() == null) {
            aluno.setDataInscricao(LocalDate.now());
        }
        if (aluno.getMatricula() == null) {
            aluno.setMatricula(StatusMatricula.ATIVA);
        }
        if (aluno.getObjetivo() == null) {
            aluno.setObjetivo(Objetivo.CONDICIONAMENTO);
        }
        if (aluno.getTipoPlano() == null) {
            aluno.setTipoPlano(TipoPlano.MENSAL);
        }

        String sqlPessoa =
                "INSERT INTO pessoas (cpf, nome_completo, data_nasc, genero, idade, logradouro, bairro, cep, email, senha_hash) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE nome_completo = VALUES(nome_completo), data_nasc = VALUES(data_nasc), " +
                        "genero = VALUES(genero), idade = VALUES(idade), logradouro = VALUES(logradouro), " +
                        "bairro = VALUES(bairro), cep = VALUES(cep), email = VALUES(email), " +
                        "senha_hash = COALESCE(VALUES(senha_hash), senha_hash)";

        String sqlAluno =
                "INSERT INTO alunos (matricula_aluno, data_inscricao, altura, peso, status_matricula, objetivo, tipo_plano, fk_aluno_cpf) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoMySQL.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int idade = calcularIdade(aluno);
            char genero = normalizarGenero(aluno.getGenero());

            try (PreparedStatement psPessoa = conn.prepareStatement(sqlPessoa)) {
                psPessoa.setString(1, cpfLimpo);
                psPessoa.setString(2, aluno.getNomeCompleto());
                psPessoa.setDate(3, Date.valueOf(aluno.getDataNasc()));
                psPessoa.setString(4, String.valueOf(genero));
                psPessoa.setInt(5, idade);
                psPessoa.setString(6, valorOuVazio(aluno.getLogradouro()));
                psPessoa.setString(7, valorOuVazio(aluno.getBairro()));
                psPessoa.setString(8, normalizarCep(aluno.getCep()));
                psPessoa.setString(9, textoOuNulo(aluno.getEmail()));
                psPessoa.setString(10, textoOuNulo(aluno.getSenhaHash()));
                psPessoa.executeUpdate();
            }

            salvarContato(conn, cpfLimpo, normalizarTelefone(aluno.getTelefone()));

            try (PreparedStatement psAluno = conn.prepareStatement(sqlAluno)) {
                psAluno.setString(1, aluno.getMatriculaAluno());
                psAluno.setDate(2, Date.valueOf(aluno.getDataInscricao()));
                psAluno.setDouble(3, aluno.getAltura());
                psAluno.setDouble(4, aluno.getPeso());
                psAluno.setString(5, aluno.getMatricula().toString());
                psAluno.setString(6, aluno.getObjetivo().toString());
                psAluno.setString(7, aluno.getTipoPlano().toString());
                psAluno.setString(8, cpfLimpo);
                psAluno.executeUpdate();
            }

            if (autoCommitOriginal) {
                conn.commit();
            }
            aluno.setCpf(cpfLimpo);
            aluno.setIdade(idade);
            aluno.setGenero(genero);
        } catch (SQLException e) {
            rollbackSilencioso(conn, autoCommitOriginal);
            throw new PersistenciaException("Erro ao inserir aluno: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public void atualizar(Aluno aluno) throws PersistenciaException {
        if (aluno == null || aluno.getMatriculaAluno() == null || aluno.getMatriculaAluno().isBlank()) {
            throw new PersistenciaException("Dados inválidos para atualização do aluno.");
        }

        String cpfLimpo = normalizarCpf(aluno.getCpf());
        if (cpfLimpo == null || cpfLimpo.length() != 11) {
            throw new PersistenciaException("CPF inválido para atualização do aluno.");
        }

        String sqlPessoa =
                "UPDATE pessoas SET nome_completo = ?, data_nasc = ?, genero = ?, idade = ?, " +
                        "logradouro = ?, bairro = ?, cep = ?, email = ?, " +
                        "senha_hash = COALESCE(?, senha_hash) WHERE cpf = ?";

        String sqlAluno =
                "UPDATE alunos SET data_inscricao = ?, altura = ?, peso = ?, status_matricula = ?, " +
                        "objetivo = ?, tipo_plano = ?, fk_aluno_cpf = ? WHERE matricula_aluno = ?";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoMySQL.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int idade = calcularIdade(aluno);
            char genero = normalizarGenero(aluno.getGenero());

            try (PreparedStatement psPessoa = conn.prepareStatement(sqlPessoa)) {
                psPessoa.setString(1, aluno.getNomeCompleto());
                psPessoa.setDate(2, Date.valueOf(aluno.getDataNasc()));
                psPessoa.setString(3, String.valueOf(genero));
                psPessoa.setInt(4, idade);
                psPessoa.setString(5, valorOuVazio(aluno.getLogradouro()));
                psPessoa.setString(6, valorOuVazio(aluno.getBairro()));
                psPessoa.setString(7, normalizarCep(aluno.getCep()));
                psPessoa.setString(8, textoOuNulo(aluno.getEmail()));
                psPessoa.setString(9, textoOuNulo(aluno.getSenhaHash()));
                psPessoa.setString(10, cpfLimpo);
                psPessoa.executeUpdate();
            }

            salvarContato(conn, cpfLimpo, normalizarTelefone(aluno.getTelefone()));

            try (PreparedStatement psAluno = conn.prepareStatement(sqlAluno)) {
                psAluno.setDate(1, Date.valueOf(
                        aluno.getDataInscricao() != null ? aluno.getDataInscricao() : LocalDate.now()
                ));
                psAluno.setDouble(2, aluno.getAltura());
                psAluno.setDouble(3, aluno.getPeso());
                psAluno.setString(4, (aluno.getMatricula() != null ? aluno.getMatricula() : StatusMatricula.ATIVA).toString());
                psAluno.setString(5, (aluno.getObjetivo() != null ? aluno.getObjetivo() : Objetivo.CONDICIONAMENTO).toString());
                psAluno.setString(6, (aluno.getTipoPlano() != null ? aluno.getTipoPlano() : TipoPlano.MENSAL).toString());
                psAluno.setString(7, cpfLimpo);
                psAluno.setString(8, aluno.getMatriculaAluno());

                if (psAluno.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum aluno encontrado com a matrícula: " + aluno.getMatriculaAluno());
                }
            }

            if (autoCommitOriginal) {
                conn.commit();
            }
            aluno.setCpf(cpfLimpo);
            aluno.setIdade(idade);
            aluno.setGenero(genero);
        } catch (SQLException e) {
            rollbackSilencioso(conn, autoCommitOriginal);
            throw new PersistenciaException("Erro ao atualizar aluno: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public void excluir(String matriculaAluno) throws PersistenciaException {
        if (matriculaAluno == null || matriculaAluno.isBlank()) {
            throw new PersistenciaException("A matrícula do aluno não pode ser vazia.");
        }

        String sqlBuscarCpf = "SELECT fk_aluno_cpf FROM alunos WHERE matricula_aluno = ?";
        String sqlExcluirAluno = "DELETE FROM alunos WHERE matricula_aluno = ?";
        String sqlVerificarPessoaEmFunc = "SELECT 1 FROM funcionarios WHERE fk_funcionario_cpf = ?";
        String sqlExcluirPessoa = "DELETE FROM pessoas WHERE cpf = ?";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoMySQL.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            String cpf = null;
            try (PreparedStatement psBusca = conn.prepareStatement(sqlBuscarCpf)) {
                psBusca.setString(1, matriculaAluno);
                try (ResultSet rs = psBusca.executeQuery()) {
                    if (rs.next()) {
                        cpf = rs.getString("fk_aluno_cpf");
                    }
                }
            }

            if (cpf == null) {
                throw new PersistenciaException("Nenhum aluno encontrado com a matrícula: " + matriculaAluno);
            }

            try (PreparedStatement psDelAluno = conn.prepareStatement(sqlExcluirAluno)) {
                psDelAluno.setString(1, matriculaAluno);
                psDelAluno.executeUpdate();
            }

            boolean tambemEhFuncionario;
            try (PreparedStatement psCheck = conn.prepareStatement(sqlVerificarPessoaEmFunc)) {
                psCheck.setString(1, cpf);
                try (ResultSet rs = psCheck.executeQuery()) {
                    tambemEhFuncionario = rs.next();
                }
            }

            if (!tambemEhFuncionario) {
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
            throw new PersistenciaException("Erro ao excluir aluno: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public Aluno buscarPorId(String matriculaAluno) throws PersistenciaException {
        if (matriculaAluno == null || matriculaAluno.isBlank()) {
            return null;
        }

        String sql = SELECT_BASE + "WHERE a.matricula_aluno = ? LIMIT 1";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, matriculaAluno.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearAluno(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar aluno por matrícula: " + e.getMessage(), e);
        }
    }

    public Aluno buscarPorCpf(String cpf) throws PersistenciaException {
        String cpfLimpo = normalizarCpf(cpf);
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
                        return mapearAluno(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar aluno por CPF: " + e.getMessage(), e);
        }
    }

    public List<Aluno> buscarPorNome(String termo) throws PersistenciaException {
        String sql = SELECT_BASE +
                "WHERE LOWER(p.nome_completo) LIKE LOWER(?) " +
                "ORDER BY p.nome_completo ASC";
        List<Aluno> lista = new ArrayList<>();
        String filtro = "%" + (termo == null ? "" : termo.trim()) + "%";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, filtro);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearAluno(rs));
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar alunos por nome: " + e.getMessage(), e);
        }
    }

    public List<Aluno> listarPorStatus(StatusMatricula status) throws PersistenciaException {
        if (status == null) {
            return listarTodos();
        }

        String sql = SELECT_BASE +
                "WHERE a.status_matricula = ? " +
                "ORDER BY p.nome_completo ASC";
        List<Aluno> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, status.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearAluno(rs));
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar alunos por status: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Aluno> listarTodos() throws PersistenciaException {
        String sql = SELECT_BASE +
                "ORDER BY p.nome_completo ASC";
        List<Aluno> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAluno(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar todos os alunos: " + e.getMessage(), e);
        }
    }

    public String gerarProximaMatricula() throws PersistenciaException {
        String sql = "SELECT matricula_aluno FROM alunos WHERE matricula_aluno LIKE 'ALU%' ORDER BY matricula_aluno DESC LIMIT 1";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String ultima = rs.getString(1);
                    String digitos = ultima.replaceAll("\\D", "");
                    if (!digitos.isEmpty()) {
                        int proximo = Integer.parseInt(digitos) + 1;
                        return String.format("ALU%04d", proximo);
                    }
                }
            }
            return "ALU0001";
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao gerar matrícula do aluno: " + e.getMessage(), e);
        }
    }

    private Aluno mapearAluno(ResultSet rs) throws SQLException {
        Aluno aluno = new Aluno();
        aluno.setCpf(rs.getString("cpf"));
        aluno.setNomeCompleto(rs.getString("nome_completo"));

        Date dataNasc = rs.getDate("data_nasc");
        if (dataNasc != null) {
            aluno.setDataNasc(dataNasc.toLocalDate());
        }

        String genero = rs.getString("genero");
        if (genero != null && !genero.isEmpty()) {
            aluno.setGenero(genero.charAt(0));
        }

        aluno.setIdade(rs.getInt("idade"));
        aluno.setLogradouro(rs.getString("logradouro"));
        aluno.setBairro(rs.getString("bairro"));
        aluno.setCep(rs.getString("cep"));
        aluno.setEmail(rs.getString("email"));
        aluno.setSenhaHash(rs.getString("senha_hash"));
        aluno.setTelefone(rs.getString("numero_contato"));

        aluno.setMatriculaAluno(rs.getString("matricula_aluno"));
        Date dataInscricao = rs.getDate("data_inscricao");
        if (dataInscricao != null) {
            aluno.setDataInscricao(dataInscricao.toLocalDate());
        }
        aluno.setAltura(rs.getDouble("altura"));
        aluno.setPeso(rs.getDouble("peso"));
        aluno.setMatricula(parseStatusMatricula(rs.getString("status_matricula")));
        aluno.setObjetivo(parseObjetivo(rs.getString("objetivo")));
        aluno.setTipoPlano(parseTipoPlano(rs.getString("tipo_plano")));
        return aluno;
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

    private static StatusMatricula parseStatusMatricula(String valor) {
        if (valor == null) return StatusMatricula.ATIVA;
        for (StatusMatricula s : StatusMatricula.values()) {
            if (s.toString().equalsIgnoreCase(valor) || s.name().equalsIgnoreCase(valor)) {
                return s;
            }
        }
        return StatusMatricula.ATIVA;
    }

    private static Objetivo parseObjetivo(String valor) {
        if (valor == null) return Objetivo.CONDICIONAMENTO;
        for (Objetivo o : Objetivo.values()) {
            if (o.toString().equalsIgnoreCase(valor) || o.name().equalsIgnoreCase(valor)) {
                return o;
            }
        }
        return Objetivo.CONDICIONAMENTO;
    }

    private static TipoPlano parseTipoPlano(String valor) {
        if (valor == null) return TipoPlano.MENSAL;
        for (TipoPlano t : TipoPlano.values()) {
            if (t.toString().equalsIgnoreCase(valor) || t.name().equalsIgnoreCase(valor)) {
                return t;
            }
        }
        return TipoPlano.MENSAL;
    }

    private static String normalizarCpf(String cpf) {
        return ValidadorDocumento.limparNumeros(cpf);
    }

    private static String normalizarCep(String cep) {
        String limpo = ValidadorDocumento.limparNumeros(cep);
        if (limpo == null || limpo.length() != 8) {
            return "00000000";
        }
        return limpo;
    }

    private static String normalizarTelefone(String telefone) {
        String limpo = ValidadorDocumento.limparNumeros(telefone);
        if (limpo == null || (limpo.length() != 10 && limpo.length() != 11)) {
            return null;
        }
        return limpo;
    }

    private static char normalizarGenero(char genero) {
        char upper = Character.toUpperCase(genero);
        return (upper == 'M' || upper == 'F') ? upper : 'M';
    }

    private static int calcularIdade(Aluno aluno) {
        if (aluno.getDataNasc() != null) {
            return Period.between(aluno.getDataNasc(), LocalDate.now()).getYears();
        }
        return aluno.getIdade();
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