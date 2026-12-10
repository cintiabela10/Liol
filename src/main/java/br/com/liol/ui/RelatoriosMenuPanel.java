package br.com.liol.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.border.LineBorder;

public class RelatoriosMenuPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private RelatoriosResultadoPanel resultado;
	private JTextField textFieldNome;
	private JTextField textFieldCpf;
	private JLabel lblNome;
	private JLabel lblCpf;
	private JButton btnBuscar;
	private final ButtonGroup buttonGroupTipoRelatorio = new ButtonGroup();

	public RelatoriosMenuPanel(RelatoriosResultadoPanel resultado) {
		this.resultado = resultado;
		setBackground(new Color(0, 0, 0));
		setLayout(null);
		setBounds(0, 0, 330, 390);

		JRadioButton rdbtnConsultarFaturamentoMensal = new JRadioButton("Consultar faturamento mensal");
		buttonGroupTipoRelatorio.add(rdbtnConsultarFaturamentoMensal);
		rdbtnConsultarFaturamentoMensal.setForeground(Color.WHITE);
		rdbtnConsultarFaturamentoMensal.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnConsultarFaturamentoMensal.setBackground(Color.BLACK);
		rdbtnConsultarFaturamentoMensal.setBounds(10, 6, 253, 21);
		add(rdbtnConsultarFaturamentoMensal);

		rdbtnConsultarFaturamentoMensal.addActionListener(e -> {
			resultado.mostrarFaturamentoMensal();
			alternarCamposBuscaAluno(false);
		});

		JRadioButton rdbtnConsultarMesesAnteriores = new JRadioButton("Consultar meses anteriores");
		buttonGroupTipoRelatorio.add(rdbtnConsultarMesesAnteriores);
		rdbtnConsultarMesesAnteriores.setForeground(Color.WHITE);
		rdbtnConsultarMesesAnteriores.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnConsultarMesesAnteriores.setBackground(Color.BLACK);
		rdbtnConsultarMesesAnteriores.setBounds(10, 41, 253, 21);
		add(rdbtnConsultarMesesAnteriores);

		rdbtnConsultarMesesAnteriores.addActionListener(e -> {
			resultado.mostrarMesesAnteriores();
			alternarCamposBuscaAluno(false);
		});

		JRadioButton rdbtnConsultarInadimplencia = new JRadioButton("Consultar inadimplência");
		buttonGroupTipoRelatorio.add(rdbtnConsultarInadimplencia);
		rdbtnConsultarInadimplencia.setForeground(Color.WHITE);
		rdbtnConsultarInadimplencia.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnConsultarInadimplencia.setBackground(Color.BLACK);
		rdbtnConsultarInadimplencia.setBounds(10, 76, 253, 21);
		add(rdbtnConsultarInadimplencia);

		rdbtnConsultarInadimplencia.addActionListener(e -> {
			resultado.mostrarInadimplencia();
			alternarCamposBuscaAluno(false);
		});

		JRadioButton rdbtnConsultarHistoricoFinanceiroAluno = new JRadioButton("Consultar histórico financeiro do aluno");
		buttonGroupTipoRelatorio.add(rdbtnConsultarHistoricoFinanceiroAluno);
		rdbtnConsultarHistoricoFinanceiroAluno.setForeground(Color.WHITE);
		rdbtnConsultarHistoricoFinanceiroAluno.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnConsultarHistoricoFinanceiroAluno.setBackground(Color.BLACK);
		rdbtnConsultarHistoricoFinanceiroAluno.setBounds(10, 111, 284, 21);
		add(rdbtnConsultarHistoricoFinanceiroAluno);

		rdbtnConsultarHistoricoFinanceiroAluno.addActionListener(e -> {
			resultado.limpar();
			alternarCamposBuscaAluno(true);
		});

		JRadioButton rdbtnConsultarFaturamentoTotal = new JRadioButton("Consultar faturamento total");
		buttonGroupTipoRelatorio.add(rdbtnConsultarFaturamentoTotal);
		rdbtnConsultarFaturamentoTotal.setForeground(Color.WHITE);
		rdbtnConsultarFaturamentoTotal.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnConsultarFaturamentoTotal.setBackground(Color.BLACK);
		rdbtnConsultarFaturamentoTotal.setBounds(10, 146, 253, 21);
		add(rdbtnConsultarFaturamentoTotal);

		rdbtnConsultarFaturamentoTotal.addActionListener(e -> {
			resultado.mostrarFaturamentoTotal();
			alternarCamposBuscaAluno(false);
		});

		JRadioButton rdbtLimparSelecao = new JRadioButton("Limpar seleção");
		buttonGroupTipoRelatorio.add(rdbtLimparSelecao);
		rdbtLimparSelecao.setForeground(Color.WHITE);
		rdbtLimparSelecao.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtLimparSelecao.setBackground(Color.BLACK);
		rdbtLimparSelecao.setBounds(10, 181, 253, 21);
		add(rdbtLimparSelecao);

		rdbtLimparSelecao.addActionListener(e -> {
			buttonGroupTipoRelatorio.clearSelection();
			resultado.limpar();
			alternarCamposBuscaAluno(false);
		});

		textFieldNome = new JTextField();
		textFieldNome.setForeground(new Color(255, 255, 255));
		textFieldNome.setVisible(false);
		textFieldNome.setEnabled(false);
		textFieldNome.setDisabledTextColor(new Color(255, 255, 255));
		textFieldNome.setFont(new Font("Tahoma", Font.PLAIN, 10));
		textFieldNome.setColumns(10);
		textFieldNome.setCaretColor(new Color(255, 255, 255));
		textFieldNome.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldNome.setBackground(new Color(0, 0, 0));
		textFieldNome.setBounds(10, 221, 96, 18);
		add(textFieldNome);

		lblNome = new JLabel("Nome");
		lblNome.setVisible(false);
		lblNome.setForeground(Color.WHITE);
		lblNome.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblNome.setBounds(116, 223, 44, 16);
		add(lblNome);

		textFieldCpf = new JTextField();
		textFieldCpf.setForeground(new Color(255, 255, 255));
		textFieldCpf.setEnabled(false);
		textFieldCpf.setVisible(false);
		textFieldCpf.setDisabledTextColor(new Color(255, 255, 255));
		textFieldCpf.setFont(new Font("Tahoma", Font.PLAIN, 10));
		textFieldCpf.setColumns(10);
		textFieldCpf.setCaretColor(new Color(255, 255, 255));
		textFieldCpf.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldCpf.setBackground(new Color(0, 0, 0));
		textFieldCpf.setBounds(10, 249, 96, 18);
		add(textFieldCpf);

		lblCpf = new JLabel("CPF");
		lblCpf.setVisible(false);
		lblCpf.setForeground(Color.WHITE);
		lblCpf.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblCpf.setBounds(116, 251, 44, 16);
		add(lblCpf);

		btnBuscar = new JButton("Buscar aluno");
		btnBuscar.setEnabled(false);
		btnBuscar.setVisible(false);
		btnBuscar.setFont(new Font("Tahoma", Font.PLAIN, 12));
		btnBuscar.setBorder(null);
		btnBuscar.setBackground(new Color(198, 176, 255));
		btnBuscar.setBounds(10, 277, 150, 21);
		add(btnBuscar);

		btnBuscar.addActionListener(e -> {
			String nome = textFieldNome.getText();
			String cpf = textFieldCpf.getText();

			if (!nome.isBlank() && !cpf.isBlank()) {
				resultado.mostrarHistoricoAluno();
			} else {
				JOptionPane.showMessageDialog(RelatoriosMenuPanel.this, "Usuário não encontrado!");
			}
		});

		JButton btnImprimir = new JButton("Imprimir");
		btnImprimir.setForeground(new Color(124, 77, 255));
		btnImprimir.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnImprimir.setEnabled(true);
		btnImprimir.setBounds(39, 335, 91, 21);
		add(btnImprimir);
	}

	private void alternarCamposBuscaAluno(boolean visivel) {
		textFieldNome.setVisible(visivel);
		textFieldNome.setEnabled(visivel);
		textFieldNome.setText("");

		textFieldCpf.setVisible(visivel);
		textFieldCpf.setEnabled(visivel);
		textFieldCpf.setText("");

		lblNome.setVisible(visivel);
		lblCpf.setVisible(visivel);

		btnBuscar.setVisible(visivel);
		btnBuscar.setEnabled(visivel);
	}
}