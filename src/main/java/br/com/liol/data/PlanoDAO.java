package br.com.liol.data;

import br.com.liol.entities.Plano;
import br.com.liol.exceptions.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlanoDAO implements GenericDAO<Plano, Integer> {

    @Override
    public void inserir(Plano plano) throws PersistenciaException {
        if (plano == null) {
            throw new PersistenciaException("O plano não pode ser nulo.");
        }

        String sql = "INSERT INTO plano (nome_plano, desconto_base, duracao_dias, valor_fixo, descricao) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, plano.getNome());
                ps.setInt(2, plano.getDesconto());
                ps.setInt(3, plano.getDuracaoDias());
                ps.setDouble(4, plano.getValor());
                ps.setString(5, plano.getDescricao());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        plano.setId(rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir plano: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Plano plano) throws PersistenciaException {
        if (plano == null) {
            throw new PersistenciaException("O plano não pode ser nulo.");
        }

        String sql = "UPDATE plano SET nome_plano = ?, desconto_base = ?, duracao_dias = ?, " +
                     "valor_fixo = ?, descricao = ? WHERE id_plano = ?";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, plano.getNome());
                ps.setInt(2, plano.getDesconto());
                ps.setInt(3, plano.getDuracaoDias());
                ps.setDouble(4, plano.getValor());
                ps.setString(5, plano.getDescricao());
                ps.setInt(6, plano.getId());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum plano encontrado com o ID: " + plano.getId());
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar plano: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(Integer id) throws PersistenciaException {
        if (id == null) {
            throw new PersistenciaException("O ID do plano não pode ser nulo.");
        }

        String sql = "DELETE FROM plano WHERE id_plano = ?";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum plano encontrado para exclusão com o ID: " + id);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir plano: " + e.getMessage(), e);
        }
    }

    @Override
    public Plano buscarPorId(Integer id) throws PersistenciaException {
        if (id == null) {
            return null;
        }

        String sql = "SELECT id_plano, nome_plano, desconto_base, duracao_dias, valor_fixo, descricao " +
                     "FROM plano WHERE id_plano = ?";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearPlano(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar plano por ID: " + e.getMessage(), e);
        }
    }

    public Plano buscarPorNome(String nome) throws PersistenciaException {
        if (nome == null || nome.isBlank()) {
            return null;
        }

        String sql = "SELECT id_plano, nome_plano, desconto_base, duracao_dias, valor_fixo, descricao " +
                     "FROM plano WHERE LOWER(nome_plano) LIKE LOWER(?) LIMIT 1";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, "%" + nome.trim() + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearPlano(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar plano por nome: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Plano> listarTodos() throws PersistenciaException {
        String sql = "SELECT id_plano, nome_plano, desconto_base, duracao_dias, valor_fixo, descricao " +
                     "FROM plano ORDER BY duracao_dias ASC";
        List<Plano> planos = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    planos.add(mapearPlano(rs));
                }
            }
            return planos;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar planos: " + e.getMessage(), e);
        }
    }

    static Plano mapearPlano(ResultSet rs) throws SQLException {
        return new Plano(
            rs.getInt("id_plano"),
            rs.getString("nome_plano"),
            rs.getDouble("valor_fixo"),
            rs.getInt("desconto_base"),
            rs.getInt("duracao_dias"),
            rs.getString("descricao")
        );
    }
}
