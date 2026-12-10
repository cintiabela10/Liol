package br.com.liol.data;

import br.com.liol.entities.RegistroPonto;
import br.com.liol.exceptions.PersistenciaException;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class RegistroPontoDAO implements GenericDAO<RegistroPonto, Integer> {

    private static final String SELECT_BASE =
        "SELECT id_ponto, fk_matricula_func, data_registro, " +
        "       hora_entrada, hora_intervalo, hora_retorno, hora_saida " +
        "FROM registro_ponto ";

    @Override
    public void inserir(RegistroPonto ponto) throws PersistenciaException {
        if (ponto == null || ponto.getMatriculaFunc() == null || ponto.getMatriculaFunc().isBlank()) {
            throw new PersistenciaException("Registro de ponto e matrícula do funcionário são obrigatórios.");
        }

        LocalDate data = ponto.getDataRegistro() != null ? ponto.getDataRegistro() : LocalDate.now();
        ponto.setDataRegistro(data);

        String sql =
            "INSERT INTO registro_ponto (fk_matricula_func, data_registro, hora_entrada, hora_intervalo, hora_retorno, hora_saida) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, ponto.getMatriculaFunc().trim());
                ps.setDate(2, Date.valueOf(data));
                definirTempoOuNulo(ps, 3, ponto.getHoraEntrada());
                definirTempoOuNulo(ps, 4, ponto.getHoraIntervalo());
                definirTempoOuNulo(ps, 5, ponto.getHoraRetorno());
                definirTempoOuNulo(ps, 6, ponto.getHoraSaida());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        ponto.setIdPonto(rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir registro de ponto: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(RegistroPonto ponto) throws PersistenciaException {
        if (ponto == null) {
            throw new PersistenciaException("O registro de ponto não pode ser nulo.");
        }

        String sql =
            "UPDATE registro_ponto SET fk_matricula_func = ?, data_registro = ?, " +
            "hora_entrada = ?, hora_intervalo = ?, hora_retorno = ?, hora_saida = ? " +
            "WHERE id_ponto = ?";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, ponto.getMatriculaFunc().trim());
                ps.setDate(2, Date.valueOf(ponto.getDataRegistro()));
                definirTempoOuNulo(ps, 3, ponto.getHoraEntrada());
                definirTempoOuNulo(ps, 4, ponto.getHoraIntervalo());
                definirTempoOuNulo(ps, 5, ponto.getHoraRetorno());
                definirTempoOuNulo(ps, 6, ponto.getHoraSaida());
                ps.setInt(7, ponto.getIdPonto());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum registro de ponto encontrado com o ID: " + ponto.getIdPonto());
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar registro de ponto: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(Integer id) throws PersistenciaException {
        if (id == null) {
            throw new PersistenciaException("O ID do registro de ponto não pode ser nulo.");
        }

        String sql = "DELETE FROM registro_ponto WHERE id_ponto = ?";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum registro de ponto encontrado com o ID: " + id);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir registro de ponto: " + e.getMessage(), e);
        }
    }

    @Override
    public RegistroPonto buscarPorId(Integer id) throws PersistenciaException {
        if (id == null) {
            return null;
        }

        String sql = SELECT_BASE + "WHERE id_ponto = ?";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearRegistroPonto(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar registro de ponto por ID: " + e.getMessage(), e);
        }
    }

    public RegistroPonto buscarPorFuncionarioEData(String matriculaFunc, LocalDate data) throws PersistenciaException {
        if (matriculaFunc == null || matriculaFunc.isBlank() || data == null) {
            return null;
        }

        String sql = SELECT_BASE + "WHERE fk_matricula_func = ? AND data_registro = ?";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, matriculaFunc.trim());
                ps.setDate(2, Date.valueOf(data));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearRegistroPonto(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar ponto do funcionário na data: " + e.getMessage(), e);
        }
    }

    public List<RegistroPonto> listarPorFuncionario(String matriculaFunc) throws PersistenciaException {
        if (matriculaFunc == null || matriculaFunc.isBlank()) {
            return List.of();
        }

        String sql = SELECT_BASE + "WHERE fk_matricula_func = ? ORDER BY data_registro DESC";
        List<RegistroPonto> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, matriculaFunc.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearRegistroPonto(rs));
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar pontos do funcionário: " + e.getMessage(), e);
        }
    }

    public List<RegistroPonto> listarPorPeriodo(String matriculaFunc, LocalDate inicio, LocalDate fim) throws PersistenciaException {
        if (matriculaFunc == null || matriculaFunc.isBlank() || inicio == null || fim == null) {
            return List.of();
        }

        String sql = SELECT_BASE +
                     "WHERE fk_matricula_func = ? AND data_registro BETWEEN ? AND ? " +
                     "ORDER BY data_registro DESC";
        List<RegistroPonto> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, matriculaFunc.trim());
                ps.setDate(2, Date.valueOf(inicio));
                ps.setDate(3, Date.valueOf(fim));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearRegistroPonto(rs));
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar pontos por período: " + e.getMessage(), e);
        }
    }

    @Override
    public List<RegistroPonto> listarTodos() throws PersistenciaException {
        String sql = SELECT_BASE + "ORDER BY data_registro DESC, fk_matricula_func ASC";
        List<RegistroPonto> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearRegistroPonto(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar todos os registros de ponto: " + e.getMessage(), e);
        }
    }

    private RegistroPonto mapearRegistroPonto(ResultSet rs) throws SQLException {
        RegistroPonto ponto = new RegistroPonto();
        ponto.setIdPonto(rs.getInt("id_ponto"));
        ponto.setMatriculaFunc(rs.getString("fk_matricula_func"));

        Date data = rs.getDate("data_registro");
        if (data != null) {
            ponto.setDataRegistro(data.toLocalDate());
        }

        Time entrada = rs.getTime("hora_entrada");
        if (entrada != null) {
            ponto.setHoraEntrada(entrada.toLocalTime());
        }

        Time intervalo = rs.getTime("hora_intervalo");
        if (intervalo != null) {
            ponto.setHoraIntervalo(intervalo.toLocalTime());
        }

        Time retorno = rs.getTime("hora_retorno");
        if (retorno != null) {
            ponto.setHoraRetorno(retorno.toLocalTime());
        }

        Time saida = rs.getTime("hora_saida");
        if (saida != null) {
            ponto.setHoraSaida(saida.toLocalTime());
        }

        return ponto;
    }

    private static void definirTempoOuNulo(PreparedStatement ps, int index, LocalTime tempo) throws SQLException {
        if (tempo == null) {
            ps.setNull(index, Types.TIME);
        } else {
            ps.setTime(index, Time.valueOf(tempo));
        }
    }
}
