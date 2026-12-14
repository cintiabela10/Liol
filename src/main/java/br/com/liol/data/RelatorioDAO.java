package br.com.liol.data;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import br.com.liol.entities.ItemPagamentoRelatorio;
import br.com.liol.entities.enums.StatusPagamento;
import br.com.liol.exceptions.PersistenciaException;

public class RelatorioDAO {

	public List<ItemPagamentoRelatorio> listarPagamentosDetalhados() throws PersistenciaException {
		String sql =
			"SELECT p.id_pagamento, p.status_pagamento, p.fk_matricula_aluno, " +
			"       r.valor_pago, r.data_pagamento, r.forma_pagamento, " +
			"       pe.nome_completo, pe.cpf " +
			"FROM pagamento p " +
			"LEFT JOIN registra r ON r.fk_id_pagamento = p.id_pagamento " +
			"LEFT JOIN alunos a ON p.fk_matricula_aluno = a.matricula_aluno " +
			"LEFT JOIN pessoas pe ON a.fk_aluno_cpf = pe.cpf " +
			"ORDER BY r.data_pagamento DESC, p.id_pagamento DESC";

		List<ItemPagamentoRelatorio> lista = new ArrayList<>();

		try {
			Connection conn = ConexaoMySQL.getConexao();
			try (PreparedStatement ps = conn.prepareStatement(sql);
				 ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					ItemPagamentoRelatorio item = new ItemPagamentoRelatorio();
					item.setIdPagamento(rs.getInt("id_pagamento"));
					item.setStatusPagamento(parseStatus(rs.getString("status_pagamento")));
					item.setMatriculaAluno(rs.getString("fk_matricula_aluno"));
					item.setValorPago(rs.getDouble("valor_pago"));

					Date dataPag = rs.getDate("data_pagamento");
					if (dataPag != null) {
						item.setDataPagamento(dataPag.toLocalDate());
					}

					item.setFormaPagamento(rs.getString("forma_pagamento"));
					item.setNomeAluno(rs.getString("nome_completo"));
					item.setCpfAluno(rs.getString("cpf"));
					lista.add(item);
				}
			}
			return lista;
		} catch (SQLException e) {
			throw new PersistenciaException("Erro ao carregar relatório de pagamentos: " + e.getMessage(), e);
		}
	}

	public double calcularFolhaMensalAtiva() throws PersistenciaException {
		String sql = "SELECT COALESCE(SUM(salario), 0) FROM funcionarios WHERE UPPER(status_matricula_func) = 'ATIVO'";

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
			throw new PersistenciaException("Erro ao calcular folha salarial: " + e.getMessage(), e);
		}
	}

	private StatusPagamento parseStatus(String valor) {
		if (valor == null) {
			return StatusPagamento.PENDENTE;
		}
		for (StatusPagamento s : StatusPagamento.values()) {
			if (s.name().equalsIgnoreCase(valor) || s.toString().equalsIgnoreCase(valor)) {
				return s;
			}
		}
		return StatusPagamento.PENDENTE;
	}
}