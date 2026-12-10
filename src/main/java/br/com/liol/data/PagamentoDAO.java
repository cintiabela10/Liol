package br.com.liol.data;

import br.com.liol.entities.Pagamento;
import br.com.liol.entities.enums.StatusPagamento;
import br.com.liol.exceptions.PersistenciaException;
import br.com.liol.utils.ValidadorDocumento;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PagamentoDAO implements GenericDAO<Pagamento, Integer> {

    private static final String SELECT_BASE =
        "SELECT p.id_pagamento, p.status_pagamento, p.fk_matricula_aluno, " +
        "       r.valor_pago, r.data_pagamento, r.forma_pagamento, r.fk_adm_cpf " +
        "FROM pagamento p " +
        "LEFT JOIN registra r ON r.fk_id_pagamento = p.id_pagamento ";

    @Override
    public void inserir(Pagamento pagamento) throws PersistenciaException {
        if (pagamento == null || pagamento.getMatriculaAluno() == null || pagamento.getMatriculaAluno().isBlank()) {
            throw new PersistenciaException("Pagamento e matrícula do aluno são obrigatórios.");
        }

        if (pagamento.getStatusPagamento() == null) {
            pagamento.setStatusPagamento(StatusPagamento.PENDENTE);
        }
        if (pagamento.getDataPagamento() == null) {
            pagamento.setDataPagamento(LocalDate.now());
        }
        if (pagamento.getFormaPagamento() == null || pagamento.getFormaPagamento().isBlank()) {
            pagamento.setFormaPagamento("Não informada");
        }

        String sqlPagamento = "INSERT INTO pagamento (status_pagamento, fk_matricula_aluno) VALUES (?, ?)";
        String sqlRegistra =
            "INSERT INTO registra (valor_pago, data_pagamento, forma_pagamento, fk_id_pagamento, fk_adm_cpf) " +
            "VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoMySQL.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement psPag = conn.prepareStatement(sqlPagamento, Statement.RETURN_GENERATED_KEYS)) {
                psPag.setString(1, pagamento.getStatusPagamento().name());
                psPag.setString(2, pagamento.getMatriculaAluno().trim());
                psPag.executeUpdate();

                try (ResultSet rs = psPag.getGeneratedKeys()) {
                    if (rs.next()) {
                        pagamento.setIdPagamento(rs.getInt(1));
                    }
                }
            }

            try (PreparedStatement psReg = conn.prepareStatement(sqlRegistra)) {
                psReg.setDouble(1, pagamento.getValorPago());
                psReg.setDate(2, Date.valueOf(pagamento.getDataPagamento()));
                psReg.setString(3, pagamento.getFormaPagamento().trim());
                psReg.setInt(4, pagamento.getIdPagamento());

                String cpfResp = ValidadorDocumento.limparNumeros(pagamento.getCpfResponsavel());
                psReg.setString(5, (cpfResp == null || cpfResp.length() != 11) ? null : cpfResp);
                psReg.executeUpdate();
            }

            if (autoCommitOriginal) {
                conn.commit();
            }
        } catch (SQLException e) {
            rollbackSilencioso(conn, autoCommitOriginal);
            throw new PersistenciaException("Erro ao inserir pagamento: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public void atualizar(Pagamento pagamento) throws PersistenciaException {
        if (pagamento == null) {
            throw new PersistenciaException("O pagamento não pode ser nulo.");
        }

        String sqlPagamento = "UPDATE pagamento SET status_pagamento = ?, fk_matricula_aluno = ? WHERE id_pagamento = ?";
        String sqlRegistra =
            "INSERT INTO registra (valor_pago, data_pagamento, forma_pagamento, fk_id_pagamento, fk_adm_cpf) " +
            "VALUES (?, ?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE valor_pago = VALUES(valor_pago), data_pagamento = VALUES(data_pagamento), " +
            "forma_pagamento = VALUES(forma_pagamento), fk_adm_cpf = VALUES(fk_adm_cpf)";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoMySQL.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement psPag = conn.prepareStatement(sqlPagamento)) {
                psPag.setString(1, (pagamento.getStatusPagamento() != null ? pagamento.getStatusPagamento() : StatusPagamento.PENDENTE).name());
                psPag.setString(2, pagamento.getMatriculaAluno().trim());
                psPag.setInt(3, pagamento.getIdPagamento());

                if (psPag.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum pagamento encontrado com o ID: " + pagamento.getIdPagamento());
                }
            }

            try (PreparedStatement psReg = conn.prepareStatement(sqlRegistra)) {
                psReg.setDouble(1, pagamento.getValorPago());
                psReg.setDate(2, Date.valueOf(
                    pagamento.getDataPagamento() != null ? pagamento.getDataPagamento() : LocalDate.now()
                ));
                psReg.setString(3, pagamento.getFormaPagamento() != null ? pagamento.getFormaPagamento().trim() : "Não informada");
                psReg.setInt(4, pagamento.getIdPagamento());

                String cpfResp = ValidadorDocumento.limparNumeros(pagamento.getCpfResponsavel());
                psReg.setString(5, (cpfResp == null || cpfResp.length() != 11) ? null : cpfResp);
                psReg.executeUpdate();
            }

            if (autoCommitOriginal) {
                conn.commit();
            }
        } catch (SQLException e) {
            rollbackSilencioso(conn, autoCommitOriginal);
            throw new PersistenciaException("Erro ao atualizar pagamento: " + e.getMessage(), e);
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public void excluir(Integer id) throws PersistenciaException {
        if (id == null) {
            throw new PersistenciaException("O ID do pagamento não pode ser nulo.");
        }

        String sql = "DELETE FROM pagamento WHERE id_pagamento = ?";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Nenhum pagamento encontrado com o ID: " + id);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir pagamento: " + e.getMessage(), e);
        }
    }

    @Override
    public Pagamento buscarPorId(Integer id) throws PersistenciaException {
        if (id == null) {
            return null;
        }

        String sql = SELECT_BASE + "WHERE p.id_pagamento = ?";
        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearPagamento(rs);
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar pagamento por ID: " + e.getMessage(), e);
        }
    }

    public List<Pagamento> listarPorAluno(String matriculaAluno) throws PersistenciaException {
        if (matriculaAluno == null || matriculaAluno.isBlank()) {
            return List.of();
        }

        String sql = SELECT_BASE + "WHERE p.fk_matricula_aluno = ? ORDER BY r.data_pagamento DESC, p.id_pagamento DESC";
        List<Pagamento> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, matriculaAluno.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearPagamento(rs));
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar pagamentos do aluno: " + e.getMessage(), e);
        }
    }

    public List<Pagamento> listarPorStatus(StatusPagamento status) throws PersistenciaException {
        if (status == null) {
            return listarTodos();
        }

        String sql = SELECT_BASE + "WHERE p.status_pagamento = ? ORDER BY r.data_pagamento DESC, p.id_pagamento DESC";
        List<Pagamento> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, status.name());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearPagamento(rs));
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar pagamentos por status: " + e.getMessage(), e);
        }
    }

    public double calcularFaturamentoMensal(int ano, int mes) throws PersistenciaException {
        String sql =
            "SELECT COALESCE(SUM(r.valor_pago), 0) " +
            "FROM pagamento p " +
            "INNER JOIN registra r ON r.fk_id_pagamento = p.id_pagamento " +
            "WHERE p.status_pagamento = 'PAGO' AND YEAR(r.data_pagamento) = ? AND MONTH(r.data_pagamento) = ?";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, ano);
                ps.setInt(2, mes);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getDouble(1);
                    }
                }
            }
            return 0.0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao calcular faturamento mensal: " + e.getMessage(), e);
        }
    }

    public double calcularFaturamentoTotal() throws PersistenciaException {
        String sql =
            "SELECT COALESCE(SUM(r.valor_pago), 0) " +
            "FROM pagamento p " +
            "INNER JOIN registra r ON r.fk_id_pagamento = p.id_pagamento " +
            "WHERE p.status_pagamento = 'PAGO'";

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
            return 0.0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao calcular faturamento total: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pagamento> listarTodos() throws PersistenciaException {
        String sql = SELECT_BASE + "ORDER BY r.data_pagamento DESC, p.id_pagamento DESC";
        List<Pagamento> lista = new ArrayList<>();

        try {
            Connection conn = ConexaoMySQL.getConexao();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPagamento(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar pagamentos: " + e.getMessage(), e);
        }
    }

    private Pagamento mapearPagamento(ResultSet rs) throws SQLException {
        Pagamento pagamento = new Pagamento();
        pagamento.setIdPagamento(rs.getInt("id_pagamento"));
        pagamento.setStatusPagamento(parseStatusPagamento(rs.getString("status_pagamento")));
        pagamento.setMatriculaAluno(rs.getString("fk_matricula_aluno"));
        pagamento.setValorPago(rs.getDouble("valor_pago"));

        Date dataPag = rs.getDate("data_pagamento");
        if (dataPag != null) {
            pagamento.setDataPagamento(dataPag.toLocalDate());
        }

        pagamento.setFormaPagamento(rs.getString("forma_pagamento"));
        pagamento.setCpfResponsavel(rs.getString("fk_adm_cpf"));
        return pagamento;
    }

    private static StatusPagamento parseStatusPagamento(String valor) {
        if (valor == null) return StatusPagamento.PENDENTE;
        for (StatusPagamento s : StatusPagamento.values()) {
            if (s.name().equalsIgnoreCase(valor) || s.toString().equalsIgnoreCase(valor)) {
                return s;
            }
        }
        return StatusPagamento.PENDENTE;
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
