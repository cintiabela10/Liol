package br.com.liol.data;

import br.com.liol.entities.Assinatura;
import br.com.liol.entities.Plano;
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

public class AssinaturaDAO implements GenericDAO<Assinatura, Integer> {

    private static final String SELECT_BASE =
        "SELECT a.id_assinatura, a.data_inicio_assinatura, a.data_vencimento, a.valor_final, " +
        "       a.fk_matricula_aluno, " +
        "       p.id_plano, p.nome_plano, p.desconto_base, p.duracao_dias, p.valor_fixo, p.descricao " +
        "FROM assinatura a " +
        "INNER JOIN plano p ON a.fk_id_plano = p.id_plano ";

    @Override
    public void inserir(Assinatura assinatura) throws PersistenciaException {
        if (assinatura == null || assinatura.getPlano() == null) {
            throw new PersistenciaException("Assinatura e plano são obrigatórios.");
        }
        if (assinatura.getMatriculaAluno() == null || assinatura.getMatriculaAluno().isBlank()) {
            throw new PersistenciaException("A matrícula do aluno é obrigatória na assinatura.");
        }

        LocalDate inicio = assinatura.getDataInicio() != null ? assinatura.getDataInicio() : LocalDate.now();
        LocalDate vencimento = assinatura.getDataVencimento() != null
            ? assinatura.getDataVencimento()
            : inicio.plusDays(Math.max(1, assinatura.getPlano().getDuracaoDias()));

        assinatura.setDataInicio(inicio);
        assinatura.setDataVencimento(vencimento);

        String sql = "INSERT INTO assinatura (data_inicio_assinatura, data_vencimento, valor_final, fk_id_plano, fk_matricula_aluno) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, Date.valueOf(inicio));
                ps.setDate(2, Date.valueOf(vencimento));
                ps.setDouble(3, assinatura.getValorFinal());
                ps.setInt(4, assinatura.getPlano().getId());
                ps.setString(5, assinatura.getMatriculaAluno().trim());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        assinatura.setIdAssinatura(rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir assinatura: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Assinatura assinatura) throws PersistenciaException {
        if (assinatura == null || assinatura.getPlano() == null) {
            throw new PersistenciaException("Assinatura e plano são obrigatórios para atualização.");
        }

        String sql = "UPDATE assinatura SET data_inicio_assinatura = ?, data_vencimento = ?, " +
                     "valor_final = ?, fk_id_plano = ?, fk_matricula_aluno = ? " +
                     "WHERE id_assinatura = ?";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(assinatura.getDataInicio()));
                ps.setDate(2, Date.valueOf(assinatura.getDataVencimento()));
                ps.setDouble(3, assinatura.getValorFinal());
                ps.setInt(4, assinatura.getPlano().getId());
                ps.setString(5, assinatura.getMatriculaAluno().trim());
                ps.setInt(6, assinatura.getIdAssinatura());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhuma assinatura encontrada com o ID: " + assinatura.getIdAssinatura());
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar assinatura: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(Integer id) throws PersistenciaException {
        if (id == null) {
            throw new PersistenciaException("O ID da assinatura não pode ser nulo.");
        }

        String sql = "DELETE FROM assinatura WHERE id_assinatura = ?";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhuma assinatura encontrada com o ID: " + id);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir assinatura: " + e.getMessage(), e);
        }
    }

    @Override
    public Assinatura buscarPorId(Integer id) throws PersistenciaException {
        if (id == null) {
            return null;
        }

        String sql = SELECT_BASE + "WHERE a.id_assinatura = ?";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearAssinatura(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar assinatura por ID: " + e.getMessage(), e);
        }
    }

    public Assinatura buscarMaisRecentePorAluno(String matriculaAluno) throws PersistenciaException {
        if (matriculaAluno == null || matriculaAluno.isBlank()) {
            return null;
        }

        String sql = SELECT_BASE + "WHERE a.fk_matricula_aluno = ? ORDER BY a.data_vencimento DESC, a.id_assinatura DESC LIMIT 1";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, matriculaAluno.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearAssinatura(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar assinatura mais recente do aluno: " + e.getMessage(), e);
        }
    }

    public List<Assinatura> listarPorAluno(String matriculaAluno) throws PersistenciaException {
        if (matriculaAluno == null || matriculaAluno.isBlank()) {
            return List.of();
        }

        String sql = SELECT_BASE + "WHERE a.fk_matricula_aluno = ? ORDER BY a.data_inicio_assinatura DESC";
        List<Assinatura> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, matriculaAluno.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearAssinatura(rs));
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar assinaturas do aluno: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Assinatura> listarTodos() throws PersistenciaException {
        String sql = SELECT_BASE + "ORDER BY a.data_vencimento DESC";
        List<Assinatura> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAssinatura(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar todas as assinaturas: " + e.getMessage(), e);
        }
    }

    private Assinatura mapearAssinatura(ResultSet rs) throws SQLException {
        Assinatura assinatura = new Assinatura();
        assinatura.setIdAssinatura(rs.getInt("id_assinatura"));

        Date inicio = rs.getDate("data_inicio_assinatura");
        if (inicio != null) {
            assinatura.setDataInicio(inicio.toLocalDate());
        }

        Date vencimento = rs.getDate("data_vencimento");
        if (vencimento != null) {
            assinatura.setDataVencimento(vencimento.toLocalDate());
        }

        assinatura.setValorFinal(rs.getDouble("valor_final"));
        assinatura.setMatriculaAluno(rs.getString("fk_matricula_aluno"));

        Plano plano = PlanoDAO.mapearPlano(rs);
        assinatura.setPlano(plano);
        return assinatura;
    }
}
