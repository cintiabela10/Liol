package br.com.liol.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class RelatoriosPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	public RelatoriosPanel() {
		setBackground(new Color(0, 0, 0));
		setBounds(10, 10, 680, 483);
		setLayout(null);

		JLabel lblRelatorios = new JLabel("Relatórios");
		lblRelatorios.setHorizontalAlignment(SwingConstants.CENTER);
		lblRelatorios.setForeground(Color.WHITE);
		lblRelatorios.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblRelatorios.setBounds(259, 43, 161, 20);
		add(lblRelatorios);

		JPanel panelResultados = new JPanel();
		panelResultados.setBounds(340, 80, 330, 369);
		panelResultados.setLayout(null);
		add(panelResultados);

		RelatoriosResultadoPanel resultado = new RelatoriosResultadoPanel();
		resultado.setBounds(0, 0, 330, 369);
		panelResultados.add(resultado);

		JPanel panelMenu = new JPanel();
		panelMenu.setBackground(new Color(0, 0, 0));
		panelMenu.setBounds(10, 80, 330, 369);
		panelMenu.setLayout(null);
		add(panelMenu);

		RelatoriosMenuPanel menu = new RelatoriosMenuPanel(resultado);
		menu.setBounds(0, 0, 330, 369);
		panelMenu.add(menu);
	}
}