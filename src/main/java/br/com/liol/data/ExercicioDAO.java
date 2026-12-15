package br.com.liol.data;

import br.com.liol.entities.Exercicio;
import br.com.liol.entities.enums.AreaMuscular;
import br.com.liol.exceptions.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ExercicioDAO implements GenericDAO<Exercicio, Integer> {

    @Override
    public void inserir(Exercicio exercicio) throws PersistenciaException {
        if (exercicio == null || exercicio.getNomeExercicio() == null || exercicio.getNomeExercicio().isBlank()) {
            throw new PersistenciaException("O nome do exercício é obrigatório.");
        }
        
        Exercicio existente = buscarPorNomeExato(exercicio.getNomeExercicio());

        if (existente != null) {
            throw new PersistenciaException("Já existe um exercício com este nome.");
        }

        String sql = "INSERT INTO exercicio (nome_exercicio, area_muscular) VALUES (?, ?)";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, exercicio.getNomeExercicio().trim());
                ps.setString(2, exercicio.getAreaMuscular() != null ? exercicio.getAreaMuscular().toString() : AreaMuscular.CORPO_INTEIRO.toString());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        exercicio.setIdExercicio(rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir exercício: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Exercicio exercicio) throws PersistenciaException {
        if (exercicio == null) {
            throw new PersistenciaException("O exercício não pode ser nulo.");
        }
        
        Exercicio existente = buscarPorNomeExato(exercicio.getNomeExercicio());
        if (existente != null &&existente.getIdExercicio() != exercicio.getIdExercicio()) {
            throw new PersistenciaException("Já existe um exercício com este nome.");
        }

        String sql = "UPDATE exercicio SET nome_exercicio = ?, area_muscular = ? WHERE id_exercicio = ?";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, exercicio.getNomeExercicio().trim());
                ps.setString(2, exercicio.getAreaMuscular() != null ? exercicio.getAreaMuscular().toString() : AreaMuscular.CORPO_INTEIRO.toString());
                ps.setInt(3, exercicio.getIdExercicio());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum exercício encontrado com o ID: " + exercicio.getIdExercicio());
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar exercício: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(Integer id) throws PersistenciaException {
        if (id == null) {
            throw new PersistenciaException("O ID do exercício não pode ser nulo.");
        }

        String sql = "DELETE FROM exercicio WHERE id_exercicio = ?";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum exercício encontrado com o ID: " + id);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir exercício: " + e.getMessage(), e);
        }
    }

    @Override
    public Exercicio buscarPorId(Integer id) throws PersistenciaException {
        if (id == null) {
            return null;
        }

        String sql = "SELECT id_exercicio, nome_exercicio, area_muscular FROM exercicio WHERE id_exercicio = ?";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearExercicio(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar exercício por ID: " + e.getMessage(), e);
        }
    }

    public Exercicio buscarPorNomeExato(String nome) throws PersistenciaException {
        if (nome == null || nome.isBlank()) {
            return null;
        }

        String sql = "SELECT id_exercicio, nome_exercicio, area_muscular " +
                "FROM exercicio WHERE LOWER(nome_exercicio) = LOWER(?) LIMIT 1";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nome.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearExercicio(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar exercício por nome: " + e.getMessage(), e);
        }
    }

    public List<Exercicio> listarPorAreaMuscular(AreaMuscular areaMuscular) throws PersistenciaException {
        if (areaMuscular == null) {
            return listarTodos();
        }

        String sql = "SELECT id_exercicio, nome_exercicio, area_muscular " +
                "FROM exercicio WHERE area_muscular = ? ORDER BY nome_exercicio ASC";
        List<Exercicio> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, areaMuscular.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearExercicio(rs));
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar exercícios por área muscular: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Exercicio> listarTodos() throws PersistenciaException {
        String sql = "SELECT id_exercicio, nome_exercicio, area_muscular FROM exercicio ORDER BY area_muscular, nome_exercicio ASC";
        List<Exercicio> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearExercicio(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar exercícios: " + e.getMessage(), e);
        }
    }

    private Exercicio mapearExercicio(ResultSet rs) throws SQLException {
        return new Exercicio(
                rs.getInt("id_exercicio"),
                rs.getString("nome_exercicio"),
                AreaMuscular.fromDescricao(rs.getString("area_muscular"))
        );
    }
}