package br.com.liol.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.print.PrinterException;

import java.text.MessageFormat;
import java.text.NumberFormat;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import br.com.liol.business.RelatorioBO;
import br.com.liol.business.RelatorioBO.PeriodoRelatorio;
import br.com.liol.business.RelatorioBO.ResultadoBalanco;
import br.com.liol.entities.BalancoMensal;
import br.com.liol.entities.ItemPagamentoRelatorio;
import br.com.liol.entities.enums.StatusPagamento;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.utils.ColunaTabela;
import br.com.liol.utils.Filtro;
import br.com.liol.utils.Ordenador;
import br.com.liol.utils.Paginacao;
import br.com.liol.utils.Pesquisador;
import br.com.liol.utils.TabelaPaginadaModel;

public class RelatoriosPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final Color ROXO = new Color(124, 77, 255);
	private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter FMT_MES = DateTimeFormatter.ofPattern("MM/yyyy");
	private static final NumberFormat FMT_MOEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

	private final RelatorioBO relatorioBO = new RelatorioBO();

	private JButton btnAbaPagamentos;
	private JButton btnAbaFinanceiro;
	private JPanel panelPagamentos;
	private JPanel panelFinanceiro;

	private JTable tablePagamentos;
	private List<ItemPagamentoRelatorio> todosPagamentos;
	private List<ItemPagamentoRelatorio> pagamentosFiltrados;
	private Paginacao<ItemPagamentoRelatorio> paginacaoPagamentos;
	private TabelaPaginadaModel<ItemPagamentoRelatorio> modelPagamentos;
	private JTextField txtBuscar;
	private JSpinner spinnerPagina;
	private boolean ordenarPorNome = false;
	private JPopupMenu popupFiltros;

	private JCheckBox chkInadimplentesMes;
	private JCheckBox chkPago;
	private JCheckBox chkPendente;
	private JCheckBox chkAtrasado;
	private JCheckBox chkCancelado;

	private JComboBox<PeriodoRelatorio> comboPeriodo;
	private JComboBox<String> comboMesEspecifico;
	private JLabel lblReceitaValor;
	private JLabel lblGastosValor;
	private JLabel lblSaldoValor;
	private JTable tableFinanceiro;
	private TabelaPaginadaModel<BalancoMensal> modelFinanceiro;

	public RelatoriosPanel() {
		setBackground(Color.BLACK);
		setLayout(null);
		setBounds(10, 10, 680, 483);

		JLabel lblTitulo = new JLabel("Menu Relatórios");
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblTitulo.setForeground(Color.WHITE);
		lblTitulo.setBounds(250, 15, 180, 22);
		add(lblTitulo);

		btnAbaPagamentos = new JButton("Pagamentos e Inadimplência");
		btnAbaPagamentos.setFont(new Font("Tahoma", Font.BOLD, 12));
		btnAbaPagamentos.setFocusPainted(false);
		btnAbaPagamentos.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnAbaPagamentos.setBounds(10, 45, 325, 26);
		add(btnAbaPagamentos);

		btnAbaFinanceiro = new JButton("Balanço Financeiro");
		btnAbaFinanceiro.setFont(new Font("Tahoma", Font.BOLD, 12));
		btnAbaFinanceiro.setFocusPainted(false);
		btnAbaFinanceiro.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnAbaFinanceiro.setBounds(345, 45, 325, 26);
		add(btnAbaFinanceiro);

		montarPainelPagamentos();
		montarPainelFinanceiro();

		btnAbaPagamentos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				alternarAba(true);
			}
		});

		btnAbaFinanceiro.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				alternarAba(false);
			}
		});

		alternarAba(true);
	}

	private void alternarAba(boolean exibirPagamentos) {
		panelPagamentos.setVisible(exibirPagamentos);
		panelFinanceiro.setVisible(!exibirPagamentos);

		if (exibirPagamentos) {
			btnAbaPagamentos.setBackground(ROXO);
			btnAbaPagamentos.setForeground(Color.WHITE);
			btnAbaPagamentos.setBorder(new LineBorder(ROXO, 2));

			btnAbaFinanceiro.setBackground(Color.BLACK);
			btnAbaFinanceiro.setForeground(ROXO);
			btnAbaFinanceiro.setBorder(new LineBorder(ROXO, 2));
		} else {
			btnAbaPagamentos.setBackground(Color.BLACK);
			btnAbaPagamentos.setForeground(ROXO);
			btnAbaPagamentos.setBorder(new LineBorder(ROXO, 2));

			btnAbaFinanceiro.setBackground(ROXO);
			btnAbaFinanceiro.setForeground(Color.WHITE);
			btnAbaFinanceiro.setBorder(new LineBorder(ROXO, 2));
		}
	}

	private void montarPainelPagamentos() {
		panelPagamentos = new JPanel();
		panelPagamentos.setBackground(Color.BLACK);
		panelPagamentos.setLayout(null);
		panelPagamentos.setBounds(0, 75, 680, 408);
		add(panelPagamentos);

		JLabel lblPesquisar = new JLabel("Pesquisar:");
		lblPesquisar.setFont(new Font("Tahoma", Font.ITALIC, 14));
		lblPesquisar.setForeground(ROXO);
		lblPesquisar.setBounds(10, 5, 75, 26);
		panelPagamentos.add(lblPesquisar);

		txtBuscar = new JTextField();
		txtBuscar.setBorder(new LineBorder(ROXO));
		txtBuscar.setCaretColor(Color.LIGHT_GRAY);
		txtBuscar.setToolTipText("Pesquisar histórico por Nome ou CPF do aluno");
		txtBuscar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		txtBuscar.setForeground(Color.WHITE);
		txtBuscar.setBackground(Color.BLACK);
		txtBuscar.setBounds(85, 8, 220, 22);
		panelPagamentos.add(txtBuscar);

		txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				aplicarFiltrosEPesquisa();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				aplicarFiltrosEPesquisa();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				aplicarFiltrosEPesquisa();
			}
		});

		JButton btnFiltros = new JButton("Filtros ▼");
		btnFiltros.setBackground(ROXO);
		btnFiltros.setForeground(Color.WHITE);
		btnFiltros.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnFiltros.setBounds(375, 8, 104, 22);
		panelPagamentos.add(btnFiltros);

		configurarPopupFiltros(btnFiltros);

		JLabel lblOrdenar = new JLabel("Ordenar:");
		lblOrdenar.setForeground(ROXO);
		lblOrdenar.setFont(new Font("Tahoma", Font.ITALIC, 14));
		lblOrdenar.setBounds(495, 5, 62, 26);
		panelPagamentos.add(lblOrdenar);

		JButton btnOrdenar = new JButton("Recentes");
		btnOrdenar.setBorder(new EmptyBorder(0, 0, 0, 0));
		btnOrdenar.setFont(new Font("Tahoma", Font.BOLD, 13));
		btnOrdenar.setBackground(ROXO);
		btnOrdenar.setForeground(Color.WHITE);
		btnOrdenar.setBounds(560, 8, 110, 22);
		panelPagamentos.add(btnOrdenar);

		btnOrdenar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ordenarPorNome = !ordenarPorNome;
				if (ordenarPorNome) {
					Ordenador.ordenarAZ(pagamentosFiltrados, ItemPagamentoRelatorio::getNomeAluno);
					btnOrdenar.setText("A-Z");
				} else {
					relatorioBO.ordenarPorMaisRecentes(pagamentosFiltrados);
					btnOrdenar.setText("Recentes");
				}
				paginacaoPagamentos.setDados(pagamentosFiltrados);
				paginacaoPagamentos.setPaginaAtual(1);
				atualizarSpinnerETabela();
			}
		});

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.getViewport().setBackground(Color.BLACK);
		scrollPane.setOpaque(false);
		scrollPane.setBorder(new LineBorder(ROXO, 2));
		scrollPane.setBounds(10, 38, 660, 310);
		panelPagamentos.add(scrollPane);

		JPanel canto = new JPanel();
		canto.setBackground(ROXO);
		scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);

		tablePagamentos = criarTabelaEstilizada();
		scrollPane.setViewportView(tablePagamentos);

		try {
			todosPagamentos = relatorioBO.listarTodosPagamentos();
		} catch (NegocioException e) {
			todosPagamentos = new ArrayList<>();
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}

		pagamentosFiltrados = new ArrayList<>(todosPagamentos);
		paginacaoPagamentos = new Paginacao<>(pagamentosFiltrados, 10);

		spinnerPagina = new JSpinner(new SpinnerNumberModel(1, 1, Math.max(1, paginacaoPagamentos.getTotalPaginas()), 1));
		spinnerPagina.setBorder(null);
		spinnerPagina.setFont(new Font("Tahoma", Font.PLAIN, 14));
		spinnerPagina.setBounds(320, 358, 45, 22);
		panelPagamentos.add(spinnerPagina);
		
		JButton btnImprimirPag = new JButton("Imprimir / PDF");
		btnImprimirPag.setBorder(new EmptyBorder(0, 0, 0, 0));
		btnImprimirPag.setFont(new Font("Tahoma", Font.BOLD, 12));
		btnImprimirPag.setBackground(ROXO);
		btnImprimirPag.setForeground(Color.WHITE);
		btnImprimirPag.setBounds(550, 358, 120, 22);
		panelPagamentos.add(btnImprimirPag);

		btnImprimirPag.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String titulo = "Relatório de Pagamentos";
				if (chkInadimplentesMes.isSelected()) {
					titulo = "Relatório de Inadimplência do Mês";
				}
				if (!txtBuscar.getText().trim().isEmpty()) {
					titulo = "Histórico Financeiro - " + txtBuscar.getText().trim();
				}
				imprimirTabela(tablePagamentos, titulo);
			}
		});

		JComponent editor = spinnerPagina.getEditor();
		JFormattedTextField txt = ((JSpinner.DefaultEditor) editor).getTextField();
		txt.setBackground(new Color(30, 30, 30));
		txt.setForeground(Color.WHITE);

		spinnerPagina.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				paginacaoPagamentos.setPaginaAtual((Integer) spinnerPagina.getValue());
				atualizarTabelaPagamentos();
			}
		});

		List<ColunaTabela<ItemPagamentoRelatorio>> colunas = new ArrayList<>();
		colunas.add(new ColunaTabela<>("Aluno", ItemPagamentoRelatorio::getNomeAluno));
		colunas.add(new ColunaTabela<>("CPF", ItemPagamentoRelatorio::getCpfAluno));
		colunas.add(new ColunaTabela<>("Data", p -> {
			if (p.getDataPagamento() != null) {
				return p.getDataPagamento().format(FMT_DATA);
			}
			return "-";
		}));
		colunas.add(new ColunaTabela<>("Valor", p -> FMT_MOEDA.format(p.getValorPago())));
		colunas.add(new ColunaTabela<>("Forma", ItemPagamentoRelatorio::getFormaPagamento));
		colunas.add(new ColunaTabela<>("Status", ItemPagamentoRelatorio::getStatusPagamento));

		modelPagamentos = new TabelaPaginadaModel<>(paginacaoPagamentos.getPagina(), colunas);
		tablePagamentos.setModel(modelPagamentos);
		atualizarSpinnerETabela();
	}

	private void configurarPopupFiltros(JButton btnFiltros) {
		popupFiltros = new JPopupMenu();
		JPanel panelFiltros = new JPanel();
		panelFiltros.setBackground(Color.BLACK);
		panelFiltros.setLayout(new BoxLayout(panelFiltros, BoxLayout.Y_AXIS));
		popupFiltros.add(panelFiltros);

		JLabel lblAtalho = new JLabel("Atalho:");
		lblAtalho.setForeground(ROXO);
		panelFiltros.add(lblAtalho);

		chkInadimplentesMes = criarCheckBoxFiltro("Inadimplentes do mês");
		panelFiltros.add(chkInadimplentesMes);

		JLabel lblStatus = new JLabel("Status do Pagamento:");
		lblStatus.setForeground(ROXO);
		panelFiltros.add(lblStatus);

		chkPago = criarCheckBoxFiltro("Pago");
		chkPendente = criarCheckBoxFiltro("Pendente");
		chkAtrasado = criarCheckBoxFiltro("Atrasado");
		chkCancelado = criarCheckBoxFiltro("Cancelado");

		panelFiltros.add(chkPago);
		panelFiltros.add(chkPendente);
		panelFiltros.add(chkAtrasado);
		panelFiltros.add(chkCancelado);

		JButton btnAplicar = new JButton("Aplicar");
		btnAplicar.setBackground(Color.BLACK);
		btnAplicar.setForeground(ROXO);
		btnAplicar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				aplicarFiltrosEPesquisa();
				popupFiltros.setVisible(false);
			}
		});
		panelFiltros.add(btnAplicar);

		JButton btnLimpar = new JButton("Limpar Filtros");
		btnLimpar.setBackground(Color.BLACK);
		btnLimpar.setFont(new Font("Tahoma", Font.ITALIC, 10));
		btnLimpar.setForeground(ROXO);
		btnLimpar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				chkInadimplentesMes.setSelected(false);
				chkPago.setSelected(false);
				chkPendente.setSelected(false);
				chkAtrasado.setSelected(false);
				chkCancelado.setSelected(false);
				aplicarFiltrosEPesquisa();
				popupFiltros.setVisible(false);
			}
		});
		panelFiltros.add(btnLimpar);

		btnFiltros.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				popupFiltros.show(btnFiltros, 0, btnFiltros.getHeight());
			}
		});
	}

	private JCheckBox criarCheckBoxFiltro(String texto) {
		JCheckBox chk = new JCheckBox(texto);
		chk.setBackground(Color.BLACK);
		chk.setForeground(ROXO);
		return chk;
	}

	private void aplicarFiltrosEPesquisa() {
		List<ItemPagamentoRelatorio> base;
		if (chkInadimplentesMes.isSelected()) {
			base = relatorioBO.filtrarInadimplentesDoMes(todosPagamentos);
		} else {
			base = new ArrayList<>(todosPagamentos);
		}

		List<StatusPagamento> statusSelecionados = new ArrayList<>();
		if (chkPago.isSelected()) {
			statusSelecionados.add(StatusPagamento.PAGO);
		}
		if (chkPendente.isSelected()) {
			statusSelecionados.add(StatusPagamento.PENDENTE);
		}
		if (chkAtrasado.isSelected()) {
			statusSelecionados.add(StatusPagamento.ATRASADO);
		}
		if (chkCancelado.isSelected()) {
			statusSelecionados.add(StatusPagamento.CANCELADO);
		}

		base = Filtro.filtrar(base, ItemPagamentoRelatorio::getStatusPagamento, statusSelecionados);

		pagamentosFiltrados = Pesquisador.pesquisar(
			base,
			txtBuscar.getText(),
			ItemPagamentoRelatorio::getNomeAluno,
			ItemPagamentoRelatorio::getCpfLimpo
		);

		if (ordenarPorNome) {
			Ordenador.ordenarAZ(pagamentosFiltrados, ItemPagamentoRelatorio::getNomeAluno);
		} else {
			relatorioBO.ordenarPorMaisRecentes(pagamentosFiltrados);
		}

		paginacaoPagamentos.setDados(pagamentosFiltrados);
		paginacaoPagamentos.setPaginaAtual(1);
		atualizarSpinnerETabela();
	}

	private void atualizarSpinnerETabela() {
		int totalPaginas = Math.max(1, paginacaoPagamentos.getTotalPaginas());
		spinnerPagina.setModel(new SpinnerNumberModel(1, 1, totalPaginas, 1));
		JComponent editor = spinnerPagina.getEditor();
		JFormattedTextField txt = ((JSpinner.DefaultEditor) editor).getTextField();
		txt.setBackground(new Color(30, 30, 30));
		txt.setForeground(Color.WHITE);
		atualizarTabelaPagamentos();
	}

	private void atualizarTabelaPagamentos() {
		if (modelPagamentos == null) {
			return;
		}
		modelPagamentos.setDados(paginacaoPagamentos.getPagina());
		modelPagamentos.fireTableDataChanged();
	}

	private void montarPainelFinanceiro() {
		panelFinanceiro = new JPanel();
		panelFinanceiro.setBackground(Color.BLACK);
		panelFinanceiro.setLayout(null);
		panelFinanceiro.setBounds(0, 75, 680, 408);
		add(panelFinanceiro);

		JLabel lblPeriodo = new JLabel("Período:");
		lblPeriodo.setFont(new Font("Tahoma", Font.ITALIC, 14));
		lblPeriodo.setForeground(ROXO);
		lblPeriodo.setBounds(10, 6, 65, 24);
		panelFinanceiro.add(lblPeriodo);

		comboPeriodo = new JComboBox<>(PeriodoRelatorio.values());
		comboPeriodo.setBackground(Color.BLACK);
		comboPeriodo.setForeground(Color.WHITE);
		comboPeriodo.setBorder(new LineBorder(ROXO));
		comboPeriodo.setFont(new Font("Tahoma", Font.PLAIN, 13));
		comboPeriodo.setBounds(75, 6, 220, 24);
		panelFinanceiro.add(comboPeriodo);

		comboMesEspecifico = new JComboBox<>();
		comboMesEspecifico.setBackground(Color.BLACK);
		comboMesEspecifico.setForeground(Color.WHITE);
		comboMesEspecifico.setBorder(new LineBorder(ROXO));
		comboMesEspecifico.setFont(new Font("Tahoma", Font.PLAIN, 13));
		comboMesEspecifico.setBounds(305, 6, 110, 24);
		comboMesEspecifico.setVisible(false);
		
		JButton btnImprimirFin = new JButton("Imprimir / PDF");
		btnImprimirFin.setBorder(new EmptyBorder(0, 0, 0, 0));
		btnImprimirFin.setFont(new Font("Tahoma", Font.BOLD, 12));
		btnImprimirFin.setBackground(ROXO);
		btnImprimirFin.setForeground(Color.WHITE);
		btnImprimirFin.setBounds(550, 6, 120, 24);
		panelFinanceiro.add(btnImprimirFin);

		btnImprimirFin.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String titulo = "Balanço Financeiro (" + comboPeriodo.getSelectedItem() + ")";
				String resumo = "Receita: " + lblReceitaValor.getText()
						+ " | Gastos: " + lblGastosValor.getText()
						+ " | Saldo: " + lblSaldoValor.getText();
				imprimirTabelaComResumo(tableFinanceiro, titulo, resumo);
			}
		});

		YearMonth ym = YearMonth.now();
		for (int i = 0; i < 24; i++) {
			comboMesEspecifico.addItem(ym.minusMonths(i).format(FMT_MES));
		}
		panelFinanceiro.add(comboMesEspecifico);

		lblReceitaValor = criarCardResumo(panelFinanceiro, "Receita Total", 10);
		lblGastosValor = criarCardResumo(panelFinanceiro, "Gastos (Folha)", 235);
		lblSaldoValor = criarCardResumo(panelFinanceiro, "Saldo Líquido", 460);

		JScrollPane scrollFinanceiro = new JScrollPane();
		scrollFinanceiro.getViewport().setBackground(Color.BLACK);
		scrollFinanceiro.setOpaque(false);
		scrollFinanceiro.setBorder(new LineBorder(ROXO, 2));
		scrollFinanceiro.setBounds(10, 115, 660, 265);
		panelFinanceiro.add(scrollFinanceiro);

		JPanel canto = new JPanel();
		canto.setBackground(ROXO);
		scrollFinanceiro.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);

		tableFinanceiro = criarTabelaEstilizada();
		scrollFinanceiro.setViewportView(tableFinanceiro);

		List<ColunaTabela<BalancoMensal>> colunasFin = new ArrayList<>();
		colunasFin.add(new ColunaTabela<>("Competência", b -> b.getCompetencia().format(FMT_MES)));
		colunasFin.add(new ColunaTabela<>("Pagamentos", BalancoMensal::getQuantidadePagamentos));
		colunasFin.add(new ColunaTabela<>("Receita", b -> FMT_MOEDA.format(b.getReceita())));
		colunasFin.add(new ColunaTabela<>("Gastos", b -> FMT_MOEDA.format(b.getGastos())));
		colunasFin.add(new ColunaTabela<>("Saldo", b -> FMT_MOEDA.format(b.getSaldo())));

		modelFinanceiro = new TabelaPaginadaModel<>(new ArrayList<>(), colunasFin);
		tableFinanceiro.setModel(modelFinanceiro);

		comboPeriodo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				boolean isMesEspecifico = (comboPeriodo.getSelectedItem() == PeriodoRelatorio.MES_ESPECIFICO);
				comboMesEspecifico.setVisible(isMesEspecifico);
				carregarBalancoFinanceiro();
			}
		});

		comboMesEspecifico.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				carregarBalancoFinanceiro();
			}
		});

		carregarBalancoFinanceiro();
	}

	private JLabel criarCardResumo(JPanel parent, String titulo, int x) {
		JPanel card = new JPanel();
		card.setBackground(Color.BLACK);
		card.setBorder(new LineBorder(ROXO, 2));
		card.setLayout(null);
		card.setBounds(x, 40, 210, 62);
		parent.add(card);

		JLabel lblTituloCard = new JLabel(titulo);
		lblTituloCard.setHorizontalAlignment(SwingConstants.CENTER);
		lblTituloCard.setForeground(ROXO);
		lblTituloCard.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblTituloCard.setBounds(5, 8, 200, 18);
		card.add(lblTituloCard);

		JLabel lblValor = new JLabel("R$ 0,00");
		lblValor.setHorizontalAlignment(SwingConstants.CENTER);
		lblValor.setForeground(Color.WHITE);
		lblValor.setFont(new Font("Tahoma", Font.BOLD, 15));
		lblValor.setBounds(5, 30, 200, 24);
		card.add(lblValor);

		return lblValor;
	}

	private void carregarBalancoFinanceiro() {
		PeriodoRelatorio periodo = (PeriodoRelatorio) comboPeriodo.getSelectedItem();
		if (periodo == null) {
			periodo = PeriodoRelatorio.MENSAL;
		}

		YearMonth mesEscolhido = YearMonth.now();
		if (periodo == PeriodoRelatorio.MES_ESPECIFICO && comboMesEspecifico.getSelectedItem() != null) {
			mesEscolhido = YearMonth.parse((String) comboMesEspecifico.getSelectedItem(), FMT_MES);
		}

		try {
			ResultadoBalanco resultado = relatorioBO.gerarBalanco(periodo, mesEscolhido);
			lblReceitaValor.setText(FMT_MOEDA.format(resultado.getReceitaTotal()));
			lblGastosValor.setText(FMT_MOEDA.format(resultado.getGastosTotais()));
			lblSaldoValor.setText(FMT_MOEDA.format(resultado.getSaldoTotal()));

			if (resultado.getSaldoTotal() >= 0) {
				lblSaldoValor.setForeground(new Color(102, 255, 153));
			} else {
				lblSaldoValor.setForeground(new Color(255, 102, 102));
			}

			modelFinanceiro.setDados(resultado.getLinhasMensais());
			modelFinanceiro.fireTableDataChanged();
		} catch (NegocioException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private JTable criarTabelaEstilizada() {
		JTable table = new JTable();
		table.setBorder(new LineBorder(ROXO, 2));
		table.setGridColor(ROXO);
		table.setSelectionBackground(ROXO);
		table.setBackground(Color.BLACK);
		table.setForeground(Color.WHITE);
		table.setFont(new Font("Tahoma", Font.PLAIN, 13));
		table.setRowHeight(28);
		table.getTableHeader().setBorder(null);

		JTableHeader header = table.getTableHeader();
		header.setPreferredSize(new Dimension(header.getWidth(), 30));

		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
		headerRenderer.setBackground(ROXO);
		headerRenderer.setForeground(Color.WHITE);
		headerRenderer.setHorizontalAlignment(JLabel.CENTER);
		headerRenderer.setFont(new Font("Tahoma", Font.BOLD, 13));
		headerRenderer.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, ROXO));

		header.setDefaultRenderer(headerRenderer);
		return table;
	}
	private void imprimirTabela(JTable tabela, String titulo) {
		imprimirTabelaComResumo(tabela, titulo, "LIOL Academia - Página {0}");
	}

	private void imprimirTabelaComResumo(JTable tabela, String titulo, String rodapeTexto) {
		try {
			MessageFormat cabecalho = new MessageFormat(titulo);
			MessageFormat rodape = new MessageFormat(rodapeTexto);

			boolean imprimiu = tabela.print(JTable.PrintMode.FIT_WIDTH, cabecalho, rodape);
			if (imprimiu) {
				JOptionPane.showMessageDialog(this, "Relatório gerado com sucesso!");
			}
		} catch (PrinterException ex) {
			JOptionPane.showMessageDialog(this, "Erro ao imprimir relatório: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
}