package br.com.liol.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;

import br.com.liol.entities.Aluno;
import br.com.liol.entities.enums.StatusMatricula;
import br.com.liol.entities.enums.TipoPlano;

public class PlanoAlunoPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private MenuBase menuBase;
	private Aluno aluno;
	private JRadioButton rdbtnMensal;
	private JRadioButton rdbtnTrimestral;
	private JRadioButton rdbtnSemestral;
	private JRadioButton rdbtnAnual;
	private JLabel lblValorAtual;
	private JLabel lblVencimento;
	private JButton btnEditar;
	private JButton btnSalvar;
	private JButton btnRenovar;
	private JButton btnCancelar;
	private JPanel painelListaPagamentos;
	private LocalDate dataVencimento;
	private int proximaPosY = 265;

	public PlanoAlunoPanel(MenuBase menuBase, Aluno aluno) {
		this.menuBase = menuBase;
		this.aluno = aluno;
		setBackground(new Color(0, 0, 0));
		setLayout(null);
		setBounds(0, 0, 960, 540);

		JButton btnVoltar = new JButton("←");
		btnVoltar.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		btnVoltar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnVoltar.setFont(new Font("Tahoma", Font.BOLD, 18));
		btnVoltar.setForeground(new Color(124, 77, 255));
		btnVoltar.setBackground(new Color(255, 255, 255));
		btnVoltar.setFocusPainted(false);
		btnVoltar.setBounds(30, 25, 55, 38);
		add(btnVoltar);

		btnVoltar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				menuBase.mostrarPainel(new PerfilAlunoPanel(menuBase, aluno));
			}
		});

		JLabel lblTitulo = new JLabel("Plano do aluno");
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitulo.setForeground(new Color(255, 255, 255));
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblTitulo.setBounds(399, 43, 161, 20);
		add(lblTitulo);

		JLabel lblTipoPlano = new JLabel("Tipo do plano");
		lblTipoPlano.setForeground(Color.WHITE);
		lblTipoPlano.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblTipoPlano.setBounds(115, 100, 150, 25);
		add(lblTipoPlano);

		ButtonGroup grupoPlanos = new ButtonGroup();

		rdbtnMensal = new JRadioButton("Mensal");
		rdbtnMensal.setEnabled(false);
		rdbtnMensal.setBackground(Color.BLACK);
		rdbtnMensal.setForeground(Color.WHITE);
		rdbtnMensal.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnMensal.setFocusPainted(false);
		rdbtnMensal.setBounds(175, 138, 130, 28);
		grupoPlanos.add(rdbtnMensal);
		add(rdbtnMensal);

		rdbtnTrimestral = new JRadioButton("Trimestral");
		rdbtnTrimestral.setEnabled(false);
		rdbtnTrimestral.setBackground(Color.BLACK);
		rdbtnTrimestral.setForeground(Color.WHITE);
		rdbtnTrimestral.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnTrimestral.setFocusPainted(false);
		rdbtnTrimestral.setBounds(175, 173, 130, 28);
		grupoPlanos.add(rdbtnTrimestral);
		add(rdbtnTrimestral);

		rdbtnSemestral = new JRadioButton("Semestral");
		rdbtnSemestral.setEnabled(false);
		rdbtnSemestral.setBackground(Color.BLACK);
		rdbtnSemestral.setForeground(Color.WHITE);
		rdbtnSemestral.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnSemestral.setFocusPainted(false);
		rdbtnSemestral.setBounds(175, 208, 130, 28);
		grupoPlanos.add(rdbtnSemestral);
		add(rdbtnSemestral);

		rdbtnAnual = new JRadioButton("Anual");
		rdbtnAnual.setEnabled(false);
		rdbtnAnual.setSelected(true);
		rdbtnAnual.setBackground(Color.BLACK);
		rdbtnAnual.setForeground(Color.WHITE);
		rdbtnAnual.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnAnual.setFocusPainted(false);
		rdbtnAnual.setBounds(175, 243, 130, 28);
		grupoPlanos.add(rdbtnAnual);
		add(rdbtnAnual);

		lblValorAtual = new JLabel("Valor atual: R$720,00");
		lblValorAtual.setOpaque(true);
		lblValorAtual.setBackground(new Color(149, 117, 255));
		lblValorAtual.setForeground(Color.WHITE);
		lblValorAtual.setHorizontalAlignment(SwingConstants.CENTER);
		lblValorAtual.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblValorAtual.setBounds(115, 295, 210, 32);
		add(lblValorAtual);

		lblVencimento = new JLabel("Vencimento: 01/2027");
		lblVencimento.setOpaque(true);
		lblVencimento.setBackground(new Color(149, 117, 255));
		lblVencimento.setForeground(Color.WHITE);
		lblVencimento.setHorizontalAlignment(SwingConstants.CENTER);
		lblVencimento.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblVencimento.setBounds(115, 340, 210, 32);
		add(lblVencimento);

		JLabel lblUltimosPagamentos = new JLabel("Últimos pagamentos:");
		lblUltimosPagamentos.setForeground(Color.WHITE);
		lblUltimosPagamentos.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblUltimosPagamentos.setBounds(415, 100, 200, 25);
		add(lblUltimosPagamentos);

		painelListaPagamentos = new JPanel();
		painelListaPagamentos.setBackground(Color.BLACK);
		painelListaPagamentos.setLayout(null);
		painelListaPagamentos.setPreferredSize(new Dimension(420, 260));

		adicionarLinhaPagamento(painelListaPagamentos, 15, "01/2025", "Trimestral", "Pago", "R$ 180,00");
		adicionarLinhaPagamento(painelListaPagamentos, 65, "04/2025", "Trimestral", "Pago", "R$ 180,00");
		adicionarLinhaPagamento(painelListaPagamentos, 115, "07/2025", "Trimestral", "Pago", "R$ 180,00");
		adicionarLinhaPagamento(painelListaPagamentos, 165, "01/2026", "Anual", "Pago", "R$ 720,00");
		adicionarLinhaPagamento(painelListaPagamentos, 215, "01/2027", "Anual", "Pendente", "R$ 720,00");

		JScrollPane scrollPagamentos = new JScrollPane(painelListaPagamentos);
		scrollPagamentos.setBounds(415, 138, 450, 235);
		scrollPagamentos.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		scrollPagamentos.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		scrollPagamentos.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPagamentos.getViewport().setBackground(Color.BLACK);
		add(scrollPagamentos);

		btnEditar = new JButton("Editar");
		btnEditar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnEditar.setForeground(new Color(124, 77, 255));
		btnEditar.setBackground(new Color(240, 240, 240));
		btnEditar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnEditar.setBounds(282, 435, 91, 21);
		add(btnEditar);

		btnEditar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				alternarModoEdicao(true);
			}
		});

		btnSalvar = new JButton("Salvar");
		btnSalvar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnSalvar.setForeground(Color.WHITE);
		btnSalvar.setBackground(new Color(125, 77, 255));
		btnSalvar.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		btnSalvar.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnSalvar.setFocusPainted(false);
		btnSalvar.setBounds(282, 435, 91, 21);
		btnSalvar.setVisible(false);
		add(btnSalvar);

		btnSalvar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				salvarAlteracaoPlano();
			}
		});

		btnRenovar = new JButton("Renovar");
		btnRenovar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnRenovar.setForeground(new Color(124, 77, 255));
		btnRenovar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnRenovar.setEnabled(true);
		btnRenovar.setBounds(434, 435, 91, 21);
		add(btnRenovar);

		btnRenovar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				renovarPlano();
			}
		});

		btnCancelar = new JButton("Cancelar");
		btnCancelar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnCancelar.setForeground(new Color(124, 77, 255));
		btnCancelar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnCancelar.setEnabled(true);
		btnCancelar.setBounds(586, 435, 91, 21);
		add(btnCancelar);

		btnCancelar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cancelarPlano();
			}
		});

		carregarDadosPlano();

		if (!eGerenteOuRecepcionista()) {
			btnEditar.setVisible(false);
			btnSalvar.setVisible(false);
			btnRenovar.setVisible(false);
			btnCancelar.setVisible(false);
		}
	}

	private void adicionarLinhaPagamento(JPanel container, int posY, String data, String plano, String status, String valor) {
		JPanel linha = new JPanel();
		linha.setLayout(null);
		linha.setBackground(Color.BLACK);
		linha.setBounds(0, posY, 425, 32);

		JLabel lblData = new JLabel(data);
		lblData.setOpaque(true);
		lblData.setBackground(new Color(149, 117, 255));
		lblData.setForeground(Color.WHITE);
		lblData.setHorizontalAlignment(SwingConstants.CENTER);
		lblData.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblData.setBounds(10, 0, 85, 28);
		linha.add(lblData);

		JLabel lblPlano = new JLabel(plano);
		lblPlano.setHorizontalAlignment(SwingConstants.CENTER);
		lblPlano.setForeground(Color.WHITE);
		lblPlano.setFont(new Font("Tahoma", Font.PLAIN, 15));
		lblPlano.setBounds(100, 0, 90, 28);
		linha.add(lblPlano);

		JLabel lblStatus = new JLabel(status);
		lblStatus.setHorizontalAlignment(SwingConstants.CENTER);
		lblStatus.setForeground(Color.WHITE);
		lblStatus.setFont(new Font("Tahoma", Font.PLAIN, 15));
		lblStatus.setBounds(195, 0, 75, 28);
		linha.add(lblStatus);

		JLabel lblValor = new JLabel(valor);
		lblValor.setHorizontalAlignment(SwingConstants.RIGHT);
		lblValor.setForeground(Color.WHITE);
		lblValor.setFont(new Font("Tahoma", Font.PLAIN, 15));
		lblValor.setBounds(275, 0, 95, 28);
		linha.add(lblValor);

		if (eGerenteOuRecepcionista()) {
			JButton btnRemover = new JButton("X");
			btnRemover.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			btnRemover.setForeground(Color.WHITE);
			btnRemover.setBackground(new Color(180, 50, 50));
			btnRemover.setFont(new Font("Tahoma", Font.BOLD, 12));
			btnRemover.setBorder(new LineBorder(new Color(180, 50, 50), 1));
			btnRemover.setFocusPainted(false);
			btnRemover.setBounds(382, 2, 32, 24);
			linha.add(btnRemover);

			btnRemover.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					int opcao = JOptionPane.showConfirmDialog(PlanoAlunoPanel.this, "Deseja remover o registro de " + data + " (" + plano + ") do histórico?", "Remover Pagamento", JOptionPane.YES_NO_OPTION);
					if (opcao == JOptionPane.YES_OPTION) {
						container.remove(linha);
						reorganizarLinhasPagamento();
					}
				}
			});
		}

		container.add(linha);
	}

	private void reorganizarLinhasPagamento() {
		int y = 15;
		for (Component comp : painelListaPagamentos.getComponents()) {
			comp.setBounds(0, y, 425, 32);
			y += 50;
		}
		proximaPosY = y;
		painelListaPagamentos.setPreferredSize(new Dimension(420, proximaPosY + 15));
		painelListaPagamentos.revalidate();
		painelListaPagamentos.repaint();
	}

	private void alternarModoEdicao(boolean editando) {
		rdbtnMensal.setEnabled(editando);
		rdbtnTrimestral.setEnabled(editando);
		rdbtnSemestral.setEnabled(editando);
		rdbtnAnual.setEnabled(editando);

		btnEditar.setVisible(!editando);
		btnSalvar.setVisible(editando);
		btnRenovar.setEnabled(!editando && podeRenovar());
		btnCancelar.setEnabled(!editando);
	}

	private void carregarDadosPlano() {
		if (aluno == null) {
			aluno = new Aluno();
		}

		TipoPlano planoAtual = aluno.getTipoPlano();
		if (planoAtual == null) {
			planoAtual = TipoPlano.ANUAL;
			aluno.setTipoPlano(planoAtual);
		}

		switch (planoAtual) {
		case MENSAL:
			rdbtnMensal.setSelected(true);
			break;
		case TRIMESTRAL:
			rdbtnTrimestral.setSelected(true);
			break;
		case SEMESTRAL:
			rdbtnSemestral.setSelected(true);
			break;
		case ANUAL:
			rdbtnAnual.setSelected(true);
			break;
		}

		if (aluno.getDataInscricao() != null) {
			dataVencimento = aluno.getDataInscricao().plusMonths(getMesesPlano(planoAtual));
		} else {
			dataVencimento = LocalDate.of(2027, 1, 1);
		}

		atualizarEtiquetasPlano(planoAtual);

		if (aluno.getMatricula() == StatusMatricula.CANCELADA) {
			lblVencimento.setText("Status: Cancelado");
			lblVencimento.setBackground(new Color(180, 50, 50));
			btnEditar.setEnabled(false);
			btnRenovar.setEnabled(false);
			btnCancelar.setEnabled(false);
		} else {
			btnRenovar.setEnabled(podeRenovar());
		}
	}

	private void salvarAlteracaoPlano() {
		TipoPlano novoPlano = getPlanoSelecionado();

		if (novoPlano == aluno.getTipoPlano()) {
			alternarModoEdicao(false);
			return;
		}

		String nomePlano = getNomePlano(novoPlano);
		String valorFormatado = String.format("R$ %.2f", getValorPlano(novoPlano));

		int opcao = JOptionPane.showConfirmDialog(this, "Confirmar alteração para o plano " + nomePlano + " (" + valorFormatado + ")?", "Confirmar Alteração", JOptionPane.YES_NO_OPTION);

		if (opcao != JOptionPane.YES_OPTION) {
			selecionarRadioPlano(aluno.getTipoPlano());
			alternarModoEdicao(false);
			return;
		}

		aluno.setTipoPlano(novoPlano);
		aluno.setDataInscricao(LocalDate.now());
		aluno.setMatricula(StatusMatricula.ATIVA);

		dataVencimento = LocalDate.now().plusMonths(getMesesPlano(novoPlano));
		atualizarEtiquetasPlano(novoPlano);
		registrarPagamentoNoHistorico(novoPlano);

		alternarModoEdicao(false);
		JOptionPane.showMessageDialog(this, "Plano atualizado para " + nomePlano + " com sucesso!");
	}

	private void selecionarRadioPlano(TipoPlano plano) {
		switch (plano) {
		case MENSAL:
			rdbtnMensal.setSelected(true);
			break;
		case TRIMESTRAL:
			rdbtnTrimestral.setSelected(true);
			break;
		case SEMESTRAL:
			rdbtnSemestral.setSelected(true);
			break;
		default:
			rdbtnAnual.setSelected(true);
			break;
		}
	}

	private void renovarPlano() {
		TipoPlano planoAtual = getPlanoSelecionado();
		int meses = getMesesPlano(planoAtual);

		LocalDate baseRenovacao = dataVencimento.isAfter(LocalDate.now()) ? dataVencimento : LocalDate.now();
		LocalDate novoVencimento = baseRenovacao.plusMonths(meses);

		String dataFormatada = novoVencimento.format(DateTimeFormatter.ofPattern("MM/yyyy"));
		String valorFormatado = String.format("R$ %.2f", getValorPlano(planoAtual));

		int opcao = JOptionPane.showConfirmDialog(this, "Confirmar renovação do plano " + planoAtual.name() + " (" + valorFormatado + ")?\nNovo vencimento: " + dataFormatada, "Renovar Plano", JOptionPane.YES_NO_OPTION);

		if (opcao == JOptionPane.YES_OPTION) {
			dataVencimento = novoVencimento;
			aluno.setMatricula(StatusMatricula.ATIVA);
			atualizarEtiquetasPlano(planoAtual);
			registrarPagamentoNoHistorico(planoAtual);

			btnRenovar.setEnabled(podeRenovar());
			JOptionPane.showMessageDialog(this, "Plano renovado com sucesso até " + dataFormatada + "!");
		}
	}

	private void cancelarPlano() {
		int opcao = JOptionPane.showConfirmDialog(this, "Tem certeza que deseja cancelar o plano deste aluno?\nA matrícula será marcada como CANCELADA.", "Cancelar Plano", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		if (opcao == JOptionPane.YES_OPTION) {
			aluno.setMatricula(StatusMatricula.CANCELADA);
			lblVencimento.setText("Status: Cancelado");
			lblVencimento.setBackground(new Color(180, 50, 50));

			btnEditar.setEnabled(false);
			btnRenovar.setEnabled(false);
			btnCancelar.setEnabled(false);

			JOptionPane.showMessageDialog(this, "Plano cancelado com sucesso.");
		}
	}

	private boolean podeRenovar() {
		if (aluno.getMatricula() == StatusMatricula.CANCELADA || dataVencimento == null) {
			return false;
		}
		long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), dataVencimento);
		return diasRestantes <= 30;
	}

	private void atualizarEtiquetasPlano(TipoPlano plano) {
		lblValorAtual.setText(String.format("Valor atual: R$ %.2f", getValorPlano(plano)));
		lblVencimento.setBackground(new Color(149, 117, 255));
		lblVencimento.setText("Vencimento: " + dataVencimento.format(DateTimeFormatter.ofPattern("MM/yyyy")));
	}

	private void registrarPagamentoNoHistorico(TipoPlano plano) {
		String dataHoje = LocalDate.now().format(DateTimeFormatter.ofPattern("MM/yyyy"));
		String nomePlano = getNomePlano(plano);
		String valor = String.format("R$ %.2f", getValorPlano(plano));

		adicionarLinhaPagamento(painelListaPagamentos, proximaPosY, dataHoje, nomePlano, "Pago", valor);
		proximaPosY += 50;
		painelListaPagamentos.setPreferredSize(new Dimension(420, proximaPosY + 15));
		painelListaPagamentos.revalidate();
		painelListaPagamentos.repaint();
	}

	private TipoPlano getPlanoSelecionado() {
		if (rdbtnMensal.isSelected()) return TipoPlano.MENSAL;
		if (rdbtnTrimestral.isSelected()) return TipoPlano.TRIMESTRAL;
		if (rdbtnSemestral.isSelected()) return TipoPlano.SEMESTRAL;
		return TipoPlano.ANUAL;
	}

	private int getMesesPlano(TipoPlano plano) {
		switch (plano) {
		case MENSAL: return 1;
		case TRIMESTRAL: return 3;
		case SEMESTRAL: return 6;
		default: return 12;
		}
	}

	private double getValorPlano(TipoPlano plano) {
		switch (plano) {
		case MENSAL: return 60.00;
		case TRIMESTRAL: return 180.00;
		case SEMESTRAL: return 360.00;
		default: return 720.00;
		}
	}

	private boolean eGerenteOuRecepcionista() {
		return (menuBase instanceof MenuGerentePanel) || (menuBase instanceof MenuRecepcionistaPanel);
	}

	private String getNomePlano(TipoPlano plano) {
		switch (plano) {
		case MENSAL:
			return "Mensal";
		case TRIMESTRAL:
			return "Trimestral";
		case SEMESTRAL:
			return "Semestral";
		default:
			return "Anual";
		}
	}
}