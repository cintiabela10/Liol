package br.com.liol.data;

import br.com.liol.entities.Exercicio;
import br.com.liol.entities.ItemTreino;
import br.com.liol.entities.Treino;
import br.com.liol.entities.enums.AreaMuscular;
import br.com.liol.exceptions.PersistenciaException;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TreinoDAO implements GenericDAO<Treino, Integer> {

    private final ExercicioDAO exercicioDAO = new ExercicioDAO();

    private static final String SELECT_TREINO_BASE =
        "SELECT t.id_treino, t.nome_treino, t.objetivo, t.data_inicio, t.data_fim, " +
        "       t.fk_id_lista_exercicios, l.nome_lista " +
        "FROM treino t " +
        "INNER JOIN lista_exercicios l ON t.fk_id_lista_exercicios = l.id_lista_exercicios ";

    @Override
    public void inserir(Treino treino) throws PersistenciaException {
        if (treino == null) {
            throw new PersistenciaException("O treino não pode ser nulo.");
        }

        LocalDate inicio = treino.getDataInicio() != null ? treino.getDataInicio() : LocalDate.now();
        LocalDate fim = treino.getDataFim() != null ? treino.getDataFim() : inicio.plusDays(90);
        treino.setDataInicio(inicio);
        treino.setDataFim(fim);

        String nomeLista = (treino.getNomeLista() != null && !treino.getNomeLista().isBlank())
            ? treino.getNomeLista().trim()
            : "Treino A";

        String sqlLista = "INSERT INTO lista_exercicios (nome_lista, quantidade_max) VALUES (?, ?)";
        String sqlTreino =
            "INSERT INTO treino (nome_treino, objetivo, data_inicio, data_fim, fk_id_lista_exercicios) " +
            "VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoMySQL.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int qtdItens = treino.getItens() != null ? Math.max(15, treino.getItens().size()) : 15;
            int idLista;

            try (PreparedStatement psLista = conn.prepareStatement(sqlLista, Statement.RETURN_GENERATED_KEYS)) {
                psLista.setString(1, nomeLista);
                psLista.setInt(2, qtdItens);
                psLista.executeUpdate();
                try (ResultSet rs = psLista.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new PersistenciaException("Falha ao gerar ID da lista de exercícios.");
                    }
                    idLista = rs.getInt(1);
                }
            }

            treino.setIdListaExercicios(idLista);
            persistirItensTreino(conn, idLista, treino.getItens());

            try (PreparedStatement psTreino = conn.prepareStatement(sqlTreino, Statement.RETURN_GENERATED_KEYS)) {
                psTreino.setString(1, treino.getNomeTreino() != null ? treino.getNomeTreino().trim() : "Ficha de Treino");
                psTreino.setString(2, treino.getObjetivo() != null ? treino.getObjetivo().trim() : "Condicionamento");
                psTreino.setDate(3, Date.valueOf(inicio));
                psTreino.setDate(4, Date.valueOf(fim));
                psTreino.setInt(5, idLista);
                psTreino.executeUpdate();

                try (ResultSet rs = psTreino.getGeneratedKeys()) {
                    if (rs.next()) {
                        treino.setIdTreino(rs.getInt(1));
                    }
                }
            }

            if (autoCommitOriginal) {
                conn.commit();
            }
        } catch (SQLException e) {
            rollbackSilencioso(conn, autoCommitOriginal);
            throw new PersistenciaException("Erro ao inserir treino: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    public void inserirParaAluno(Treino treino, String matriculaAluno, int crefInstrutor) throws PersistenciaException {
        if (matriculaAluno == null || matriculaAluno.isBlank()) {
            throw new PersistenciaException("A matrícula do aluno é obrigatória para vincular o treino.");
        }

        String sqlVinculo =
            "INSERT INTO instrutores_treino_aluno (fk_id_treino, fk_matricula_aluno, fk_cref) VALUES (?, ?, ?)";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoMySQL.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            inserir(treino);

            try (PreparedStatement ps = conn.prepareStatement(sqlVinculo)) {
                ps.setInt(1, treino.getIdTreino());
                ps.setString(2, matriculaAluno.trim());
                ps.setInt(3, crefInstrutor);
                ps.executeUpdate();
            }

            if (autoCommitOriginal) {
                conn.commit();
            }
        } catch (SQLException e) {
            rollbackSilencioso(conn, autoCommitOriginal);
            throw new PersistenciaException("Erro ao vincular treino ao aluno: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public void atualizar(Treino treino) throws PersistenciaException {
        if (treino == null) {
            throw new PersistenciaException("O treino não pode ser nulo.");
        }

        String sqlTreino =
            "UPDATE treino SET nome_treino = ?, objetivo = ?, data_inicio = ?, data_fim = ? WHERE id_treino = ?";
        String sqlLista =
            "UPDATE lista_exercicios SET nome_lista = ? WHERE id_lista_exercicios = ?";
        String sqlLimparItens =
            "DELETE FROM esta_em WHERE fk_id_lista_exercicios = ?";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoMySQL.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int idLista = treino.getIdListaExercicios();
            if (idLista <= 0) {
                Treino existente = buscarPorId(treino.getIdTreino());
                if (existente == null) {
                    throw new PersistenciaException("Nenhum treino encontrado com o ID: " + treino.getIdTreino());
                }
                idLista = existente.getIdListaExercicios();
                treino.setIdListaExercicios(idLista);
            }

            try (PreparedStatement psTreino = conn.prepareStatement(sqlTreino)) {
                psTreino.setString(1, treino.getNomeTreino());
                psTreino.setString(2, treino.getObjetivo());
                psTreino.setDate(3, Date.valueOf(treino.getDataInicio()));
                psTreino.setDate(4, Date.valueOf(treino.getDataFim()));
                psTreino.setInt(5, treino.getIdTreino());

                if (psTreino.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum treino encontrado com o ID: " + treino.getIdTreino());
                }
            }

            if (treino.getNomeLista() != null && !treino.getNomeLista().isBlank()) {
                try (PreparedStatement psLista = conn.prepareStatement(sqlLista)) {
                    psLista.setString(1, treino.getNomeLista().trim());
                    psLista.setInt(2, idLista);
                    psLista.executeUpdate();
                }
            }

            try (PreparedStatement psDel = conn.prepareStatement(sqlLimparItens)) {
                psDel.setInt(1, idLista);
                psDel.executeUpdate();
            }

            persistirItensTreino(conn, idLista, treino.getItens());

            if (autoCommitOriginal) {
                conn.commit();
            }
        } catch (SQLException e) {
            rollbackSilencioso(conn, autoCommitOriginal);
            throw new PersistenciaException("Erro ao atualizar treino: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public void excluir(Integer id) throws PersistenciaException {
        if (id == null) {
            throw new PersistenciaException("O ID do treino não pode ser nulo.");
        }

        Treino treino = buscarPorId(id);
        if (treino == null) {
            throw new PersistenciaException("Nenhum treino encontrado com o ID: " + id);
        }

        String sqlExcluirLista = "DELETE FROM lista_exercicios WHERE id_lista_exercicios = ?";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sqlExcluirLista)) {
                ps.setInt(1, treino.getIdListaExercicios());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir treino: " + e.getMessage(), e);
        }
    }

    @Override
    public Treino buscarPorId(Integer id) throws PersistenciaException {
        if (id == null) {
            return null;
        }

        String sql = SELECT_TREINO_BASE + "WHERE t.id_treino = ?";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Treino treino = mapearTreino(rs);
                        treino.setItens(carregarItensLista(conn, treino.getIdListaExercicios()));
                        return treino;
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar treino por ID: " + e.getMessage(), e);
        }
    }

    public List<Treino> listarPorAluno(String matriculaAluno) throws PersistenciaException {
        if (matriculaAluno == null || matriculaAluno.isBlank()) {
            return List.of();
        }

        String sql =
            SELECT_TREINO_BASE +
            "INNER JOIN instrutores_treino_aluno ita ON ita.fk_id_treino = t.id_treino " +
            "WHERE ita.fk_matricula_aluno = ? " +
            "ORDER BY t.data_inicio DESC, l.nome_lista ASC";
        List<Treino> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, matriculaAluno.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Treino treino = mapearTreino(rs);
                        treino.setItens(carregarItensLista(conn, treino.getIdListaExercicios()));
                        lista.add(treino);
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar treinos do aluno: " + e.getMessage(), e);
        }
    }

    public List<Treino> listarPorInstrutor(int cref) throws PersistenciaException {
        String sql =
            SELECT_TREINO_BASE +
            "INNER JOIN instrutores_treino_aluno ita ON ita.fk_id_treino = t.id_treino " +
            "WHERE ita.fk_cref = ? " +
            "ORDER BY t.data_inicio DESC";
        List<Treino> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, cref);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Treino treino = mapearTreino(rs);
                        treino.setItens(carregarItensLista(conn, treino.getIdListaExercicios()));
                        lista.add(treino);
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar treinos do instrutor: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Treino> listarTodos() throws PersistenciaException {
        String sql = SELECT_TREINO_BASE + "ORDER BY t.data_inicio DESC, t.id_treino DESC";
        List<Treino> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Treino treino = mapearTreino(rs);
                    treino.setItens(carregarItensLista(conn, treino.getIdListaExercicios()));
                    lista.add(treino);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar todos os treinos: " + e.getMessage(), e);
        }
    }

    private void persistirItensTreino(Connection conn, int idLista, List<ItemTreino> itens)
            throws SQLException, PersistenciaException {
        if (itens == null || itens.isEmpty()) {
            return;
        }

        String sqlItem =
            "INSERT INTO esta_em (series, repeticoes, ordem_de_execucao, fk_id_exercicio, fk_id_lista_exercicios) " +
            "VALUES (?, ?, ?, ?, ?)";

        int ordemPadrao = 1;
        for (ItemTreino item : itens) {
            if (item == null || item.getExercicio() == null) {
                continue;
            }

            Exercicio ex = resolverExercicio(item.getExercicio());
            int ordem = item.getOrdemExecucao() > 0 ? item.getOrdemExecucao() : ordemPadrao;
            ordemPadrao++;

            try (PreparedStatement ps = conn.prepareStatement(sqlItem)) {
                ps.setInt(1, item.getSeries());
                ps.setInt(2, item.getRepeticoes());
                ps.setInt(3, ordem);
                ps.setInt(4, ex.getIdExercicio());
                ps.setInt(5, idLista);
                ps.executeUpdate();
            }
        }
    }

    private Exercicio resolverExercicio(Exercicio exercicio) throws PersistenciaException {
        if (exercicio.getIdExercicio() > 0) {
            return exercicio;
        }
        Exercicio existente = exercicioDAO.buscarPorNomeExato(exercicio.getNomeExercicio());
        if (existente != null) {
            exercicio.setIdExercicio(existente.getIdExercicio());
            return existente;
        }
        exercicioDAO.inserir(exercicio);
        return exercicio;
    }

    private List<ItemTreino> carregarItensLista(Connection conn, int idLista) throws SQLException {
        String sql =
            "SELECT ee.series, ee.repeticoes, ee.ordem_de_execucao, " +
            "       e.id_exercicio, e.nome_exercicio, e.area_muscular " +
            "FROM esta_em ee " +
            "INNER JOIN exercicio e ON ee.fk_id_exercicio = e.id_exercicio " +
            "WHERE ee.fk_id_lista_exercicios = ? " +
            "ORDER BY ee.ordem_de_execucao ASC";

        List<ItemTreino> itens = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLista);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Exercicio ex = new Exercicio(
                        rs.getInt("id_exercicio"),
                        rs.getString("nome_exercicio"),
                        AreaMuscular.fromDescricao(rs.getString("area_muscular"))
                    );
                    itens.add(new ItemTreino(
                        ex,
                        rs.getInt("series"),
                        rs.getInt("repeticoes"),
                        rs.getInt("ordem_de_execucao")
                    ));
                }
            }
        }
        return itens;
    }

    private Treino mapearTreino(ResultSet rs) throws SQLException {
        Treino treino = new Treino();
        treino.setIdTreino(rs.getInt("id_treino"));
        treino.setNomeTreino(rs.getString("nome_treino"));
        treino.setObjetivo(rs.getString("objetivo"));

        Date inicio = rs.getDate("data_inicio");
        if (inicio != null) {
            treino.setDataInicio(inicio.toLocalDate());
        }

        Date fim = rs.getDate("data_fim");
        if (fim != null) {
            treino.setDataFim(fim.toLocalDate());
        }

        treino.setIdListaExercicios(rs.getInt("fk_id_lista_exercicios"));
        treino.setNomeLista(rs.getString("nome_lista"));
        return treino;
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
