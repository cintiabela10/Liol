package br.com.liol.business;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import br.com.liol.data.RelatorioDAO;
import br.com.liol.entities.BalancoMensal;
import br.com.liol.entities.ItemPagamentoRelatorio;
import br.com.liol.entities.enums.StatusPagamento;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.exceptions.PersistenciaException;

public class RelatorioBO {

	public enum PeriodoRelatorio {
		MENSAL("Mensal (Mês atual)"),
		SEMESTRAL("Semestral (Últimos 6 meses)"),
		ANUAL("Anual (Últimos 12 meses)"),
		LIFETIME("Todo o período (Lifetime)"),
		MES_ESPECIFICO("Mês específico");

		private final String descricao;

		PeriodoRelatorio(String descricao) {
			this.descricao = descricao;
		}

		@Override
		public String toString() {
			return descricao;
		}
	}

	public static class ResultadoBalanco {
		private final List<BalancoMensal> linhasMensais;
		private final double receitaTotal;
		private final double gastosTotais;

		public ResultadoBalanco(List<BalancoMensal> linhasMensais, double receitaTotal, double gastosTotais) {
			this.linhasMensais = linhasMensais;
			this.receitaTotal = receitaTotal;
			this.gastosTotais = gastosTotais;
		}

		public List<BalancoMensal> getLinhasMensais() {
			return linhasMensais;
		}

		public double getReceitaTotal() {
			return receitaTotal;
		}

		public double getGastosTotais() {
			return gastosTotais;
		}

		public double getSaldoTotal() {
			return receitaTotal - gastosTotais;
		}
	}

	private final RelatorioDAO relatorioDAO = new RelatorioDAO();

	public List<ItemPagamentoRelatorio> listarTodosPagamentos() throws NegocioException {
		try {
			return relatorioDAO.listarPagamentosDetalhados();
		} catch (PersistenciaException e) {
			throw new NegocioException(e.getMessage());
		}
	}

	public List<ItemPagamentoRelatorio> filtrarInadimplentesDoMes(List<ItemPagamentoRelatorio> todos) {
		YearMonth mesAtual = YearMonth.now();
		List<ItemPagamentoRelatorio> resultado = new ArrayList<>();

		for (ItemPagamentoRelatorio p : todos) {
			boolean statusInadimplente = (p.getStatusPagamento() == StatusPagamento.ATRASADO
					|| p.getStatusPagamento() == StatusPagamento.PENDENTE);

			boolean doMesAtual = (p.getDataPagamento() == null
					|| YearMonth.from(p.getDataPagamento()).equals(mesAtual));

			if (statusInadimplente && doMesAtual) {
				resultado.add(p);
			}
		}

		return resultado;
	}

	public void ordenarPorMaisRecentes(List<ItemPagamentoRelatorio> lista) {
		lista.sort(new Comparator<ItemPagamentoRelatorio>() {
			@Override
			public int compare(ItemPagamentoRelatorio p1, ItemPagamentoRelatorio p2) {
				if (p1.getDataPagamento() == null && p2.getDataPagamento() == null) {
					return 0;
				}
				if (p1.getDataPagamento() == null) {
					return 1;
				}
				if (p2.getDataPagamento() == null) {
					return -1;
				}
				return p2.getDataPagamento().compareTo(p1.getDataPagamento());
			}
		});
	}

	public ResultadoBalanco gerarBalanco(PeriodoRelatorio periodo, YearMonth mesEspecifico) throws NegocioException {
		try {
			List<ItemPagamentoRelatorio> todos = relatorioDAO.listarPagamentosDetalhados();
			double gastoMensalFolha = relatorioDAO.calcularFolhaMensalAtiva();

			YearMonth atual = YearMonth.now();
			YearMonth inicio = atual;
			YearMonth fim = atual;

			switch (periodo) {
				case MENSAL:
					inicio = atual;
					break;
				case SEMESTRAL:
					inicio = atual.minusMonths(5);
					break;
				case ANUAL:
					inicio = atual.minusMonths(11);
					break;
				case MES_ESPECIFICO:
					if (mesEspecifico != null) {
						inicio = mesEspecifico;
					} else {
						inicio = atual;
					}
					fim = inicio;
					break;
				case LIFETIME:
					inicio = buscarMesMaisAntigo(todos, atual);
					break;
				default:
					inicio = atual;
					break;
			}

			Map<YearMonth, List<ItemPagamentoRelatorio>> pagosPorMes = new TreeMap<>(Comparator.reverseOrder());

			YearMonth cursor = inicio;
			while (!cursor.isAfter(fim)) {
				pagosPorMes.put(cursor, new ArrayList<>());
				cursor = cursor.plusMonths(1);
			}

			for (ItemPagamentoRelatorio item : todos) {
				LocalDate data = item.getDataPagamento();
				if (data != null && item.getStatusPagamento() == StatusPagamento.PAGO) {
					YearMonth ym = YearMonth.from(data);
					if (!ym.isBefore(inicio) && !ym.isAfter(fim)) {
						if (!pagosPorMes.containsKey(ym)) {
							pagosPorMes.put(ym, new ArrayList<>());
						}
						pagosPorMes.get(ym).add(item);
					}
				}
			}

			List<BalancoMensal> linhas = new ArrayList<>();
			double receitaTotal = 0.0;
			double gastosTotais = 0.0;

			for (Map.Entry<YearMonth, List<ItemPagamentoRelatorio>> entry : pagosPorMes.entrySet()) {
				List<ItemPagamentoRelatorio> pagosNoMes = entry.getValue();

				double receitaMes = 0.0;
				for (ItemPagamentoRelatorio pag : pagosNoMes) {
					receitaMes += pag.getValorPago();
				}

				double gastoMes = gastoMensalFolha;
				linhas.add(new BalancoMensal(entry.getKey(), pagosNoMes.size(), receitaMes, gastoMes));

				receitaTotal += receitaMes;
				gastosTotais += gastoMes;
			}

			return new ResultadoBalanco(linhas, receitaTotal, gastosTotais);
		} catch (PersistenciaException e) {
			throw new NegocioException(e.getMessage());
		}
	}

	private YearMonth buscarMesMaisAntigo(List<ItemPagamentoRelatorio> todos, YearMonth padrao) {
		YearMonth maisAntigo = padrao;
		for (ItemPagamentoRelatorio item : todos) {
			if (item.getDataPagamento() != null) {
				YearMonth ym = YearMonth.from(item.getDataPagamento());
				if (ym.isBefore(maisAntigo)) {
					maisAntigo = ym;
				}
			}
		}
		return maisAntigo;
	}
}