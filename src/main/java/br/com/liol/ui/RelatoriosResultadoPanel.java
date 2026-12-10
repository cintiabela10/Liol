package br.com.liol.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

public class RelatoriosResultadoPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JScrollPane scrollPane;
	private JPanel painelConteudo;

	public RelatoriosResultadoPanel() {
		setBackground(Color.BLACK);
		setLayout(null);

		scrollPane = new JScrollPane();
		scrollPane.setBounds(10, 10, 310, 370);
		add(scrollPane);

		painelConteudo = new JPanel();
		painelConteudo.setBackground(Color.BLACK);
		scrollPane.setViewportView(painelConteudo);

		limpar();
	}

	public void limpar() {
		painelConteudo.removeAll();
		painelConteudo.repaint();
		painelConteudo.revalidate();
	}

	public void mostrarFaturamentoMensal() {
		painelConteudo.removeAll();
		painelConteudo.setLayout(null);

		adicionarTitulo("Faturamento Mensal");

		adicionarLinha("Raichu", "Pago", "R$ 60,00", 60);
		adicionarLinha("Vaporeon", "Pago", "R$ 180,00", 120);
		adicionarLinha("Pichu", "Pago", "R$ 720,00", 180);
		adicionarLinha("Charizard", "Pago", "R$ 720,00", 240);

		JLabel lblTotal = new JLabel("Total:");
		lblTotal.setForeground(Color.WHITE);
		lblTotal.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblTotal.setBounds(15, 280, 100, 20);
		painelConteudo.add(lblTotal);

		JLabel lblValor = new JLabel("R$ 72.000,00");
		lblValor.setForeground(Color.WHITE);
		lblValor.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblValor.setBounds(180, 280, 120, 20);
		painelConteudo.add(lblValor);

		painelConteudo.setPreferredSize(new Dimension(290, 320));
		painelConteudo.repaint();
		painelConteudo.revalidate();
	}

	public void mostrarMesesAnteriores() {
		painelConteudo.removeAll();
		painelConteudo.setLayout(null);

		adicionarTitulo("Meses Anteriores");

		adicionarLinha("01/2026", "Total", "R$ 72.000,00", 60);
		adicionarLinha("02/2026", "Total", "R$ 90.000,00", 120);
		adicionarLinha("03/2026", "Total", "R$ 90.000,00", 180);
		adicionarLinha("04/2026", "Total", "R$ 80.000,00", 240);

		painelConteudo.repaint();
		painelConteudo.revalidate();
	}

	public void mostrarInadimplencia() {
		painelConteudo.removeAll();
		painelConteudo.setLayout(null);

		adicionarTitulo("Alunos Inadimplentes");

		adicionarLinha("Jolteon", "Atrasado", "01/2026", 60);
		adicionarLinha("Pikachu", "Atrasado", "01/2026", 120);
		adicionarLinha("Eevee", "Atrasado", "01/2026", 180);

		painelConteudo.repaint();
		painelConteudo.revalidate();
	}

	public void mostrarHistoricoAluno() {
		painelConteudo.removeAll();
		painelConteudo.setLayout(null);

		adicionarTitulo("Histórico Financeiro");

		adicionarLinha("01/2026", "Pago", "R$ 180,00", 60);
		adicionarLinha("04/2026", "Pago", "R$ 180,00", 120);
		adicionarLinha("07/2026", "Pago", "R$ 180,00", 180);

		painelConteudo.repaint();
		painelConteudo.revalidate();
	}

	public void mostrarFaturamentoTotal() {
		painelConteudo.removeAll();
		painelConteudo.setLayout(null);

		adicionarTitulo("Faturamento Total");

		JLabel lblReceita = new JLabel("Receita:");
		lblReceita.setForeground(Color.WHITE);
		lblReceita.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblReceita.setBounds(20, 60, 100, 20);
		painelConteudo.add(lblReceita);

		JLabel lblReceitaNum = new JLabel("R$ 50.000.000,00");
		lblReceitaNum.setForeground(Color.WHITE);
		lblReceitaNum.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblReceitaNum.setBounds(120, 60, 180, 20);
		painelConteudo.add(lblReceitaNum);

		JLabel lblDespesas = new JLabel("Despesas:");
		lblDespesas.setForeground(Color.WHITE);
		lblDespesas.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblDespesas.setBounds(20, 120, 100, 20);
		painelConteudo.add(lblDespesas);

		JLabel lblDespesasNum = new JLabel("R$ 10.000.000,00");
		lblDespesasNum.setForeground(Color.WHITE);
		lblDespesasNum.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblDespesasNum.setBounds(120, 120, 180, 20);
		painelConteudo.add(lblDespesasNum);

		JLabel lblTotal = new JLabel("Lucro total:");
		lblTotal.setForeground(Color.WHITE);
		lblTotal.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblTotal.setBounds(20, 180, 100, 20);
		painelConteudo.add(lblTotal);

		JLabel lblTotalNum = new JLabel("R$ 40.000.000,00");
		lblTotalNum.setForeground(Color.WHITE);
		lblTotalNum.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblTotalNum.setBounds(120, 180, 180, 20);
		painelConteudo.add(lblTotalNum);

		painelConteudo.repaint();
		painelConteudo.revalidate();
	}

	private void adicionarTitulo(String texto) {
		JLabel titulo = new JLabel(texto);
		titulo.setForeground(new Color(124, 77, 255));
		titulo.setHorizontalAlignment(SwingConstants.CENTER);
		titulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		titulo.setBounds(40, 10, 220, 25);
		painelConteudo.add(titulo);
	}

	private void adicionarLinha(String nome, String status, String valor, int y) {
		JLabel lblNome = new JLabel(nome);
		lblNome.setOpaque(true);
		lblNome.setBackground(new Color(70, 70, 70));
		lblNome.setForeground(Color.WHITE);
		lblNome.setFont(new Font("Tahoma", Font.BOLD, 10));
		lblNome.setHorizontalAlignment(SwingConstants.CENTER);
		lblNome.setBounds(10, y, 130, 35);
		painelConteudo.add(lblNome);

		JLabel lblStatus = new JLabel(status);
		lblStatus.setForeground(Color.WHITE);
		lblStatus.setFont(new Font("Tahoma", Font.BOLD, 10));
		lblStatus.setBounds(150, y + 7, 60, 20);
		painelConteudo.add(lblStatus);

		JLabel lblValor = new JLabel(valor);
		lblValor.setForeground(Color.WHITE);
		lblValor.setFont(new Font("Tahoma", Font.BOLD, 10));
		lblValor.setBounds(230, y + 7, 100, 20);
		painelConteudo.add(lblValor);
	}
}