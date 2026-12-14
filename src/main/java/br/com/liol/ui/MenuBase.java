package br.com.liol.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import br.com.liol.business.SessaoUsuario;
import br.com.liol.entities.enums.Cargo;

import br.com.liol.business.LoginBO;

public class MenuBase extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JPanel panelConteudo;
	private JPanel panelMenu;
	protected JButton btnHome;
	protected JButton btnAlunos;
	protected JButton btnFuncionarios;
	protected JButton btnTreinos;
	protected JButton btnPlanos;
	protected JButton btnRelatorios;
	protected JButton btnPonto;

	public MenuBase() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 960, 540);

		ImageIcon logo = new ImageIcon(getClass().getResource("/assets/liol_logo.jpg"));
		setIconImage(logo.getImage());

		contentPane = new JPanel();
		contentPane.setBackground(new Color(0, 0, 0));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(null);
		setContentPane(contentPane);

		panelConteudo = new JPanel();
		panelConteudo.setBackground(new Color(0, 0, 0));
		panelConteudo.setBounds(10, 10, 680, 483);
		panelConteudo.setLayout(null);
		contentPane.add(panelConteudo);

		panelMenu = new JPanel();
		panelMenu.setBackground(new Color(124, 77, 255));
		panelMenu.setBounds(725, 0, 185, 503);
		panelMenu.setLayout(null);
		contentPane.add(panelMenu);

		btnHome = new JButton("Home");
		btnHome.setBounds(28, 41, 128, 25);
		btnHome.setForeground(new Color(124, 77, 255));
		btnHome.setFont(new Font("Tahoma", Font.PLAIN, 14));
		panelMenu.add(btnHome);
		btnHome.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				mostrarPainel(new HomePanel());
			}
		});

		btnAlunos = new JButton("Alunos");
		btnAlunos.setBounds(28, 107, 128, 25);
		btnAlunos.setForeground(new Color(124, 77, 255));
		btnAlunos.setFont(new Font("Tahoma", Font.PLAIN, 14));
		panelMenu.add(btnAlunos);
		btnAlunos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				mostrarPainel(new MenuAlunosPanel(MenuBase.this));
			}
		});

		btnFuncionarios = new JButton("Funcionários");
		btnFuncionarios.setBounds(28, 173, 128, 25);
		btnFuncionarios.setForeground(new Color(124, 77, 255));
		btnFuncionarios.setFont(new Font("Tahoma", Font.PLAIN, 14));
		panelMenu.add(btnFuncionarios);
		btnFuncionarios.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				mostrarPainel(new MenuFuncionariosPanel(MenuBase.this));
			}
		});

		btnTreinos = new JButton("Treinos");
		btnTreinos.setBounds(28, 239, 128, 25);
		btnTreinos.setForeground(new Color(124, 77, 255));
		btnTreinos.setFont(new Font("Tahoma", Font.PLAIN, 14));
		panelMenu.add(btnTreinos);
		btnTreinos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				mostrarPainel(new TreinosPanel());
			}
		});

		btnPlanos = new JButton("Planos");
		btnPlanos.setBounds(28, 305, 128, 25);
		btnPlanos.setForeground(new Color(124, 77, 255));
		btnPlanos.setFont(new Font("Tahoma", Font.PLAIN, 14));
		panelMenu.add(btnPlanos);
		btnPlanos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				mostrarPainel(new PlanosPanel());
			}
		});

		btnRelatorios = new JButton("Relatórios");
		btnRelatorios.setBounds(28, 371, 128, 25);
		btnRelatorios.setForeground(new Color(124, 77, 255));
		btnRelatorios.setFont(new Font("Tahoma", Font.PLAIN, 14));
		panelMenu.add(btnRelatorios);
		btnRelatorios.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				mostrarPainel(new RelatoriosPanel());
			}
		});

		btnPonto = new JButton("Ponto");
		btnPonto.setBounds(28, 437, 128, 25);
		btnPonto.setForeground(new Color(124, 77, 255));
		btnPonto.setFont(new Font("Tahoma", Font.PLAIN, 14));
		panelMenu.add(btnPonto);
		btnPonto.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (SessaoUsuario.estaLogado() && SessaoUsuario.getFuncionario() != null
						&& SessaoUsuario.getFuncionario().getCargo() == Cargo.GERENTE) {
					mostrarPainel(new PontoPanel(MenuBase.this));
				} else {
					mostrarPainelTelaCheia(new MeusPontosPanel(MenuBase.this, null));
				}
			}
		});

		mostrarPainel(new HomePanel());
	}

	protected void organizarBotoes() {
		JButton[] botoes = { btnHome, btnAlunos, btnFuncionarios, btnTreinos, btnPlanos, btnRelatorios, btnPonto };
		int y = 41;
		int espacamento = 66;

		for (JButton botao : botoes) {
			if (botao != null && botao.isVisible()) {
				botao.setBounds(28, y, 128, 25);
				y += espacamento;
			}
		}
	}

	public void mostrarPainel(JPanel painel) {
		panelMenu.setVisible(true);
		panelConteudo.removeAll();
		panelConteudo.setBounds(10, 10, 680, 483);
		painel.setBounds(0, 0, 680, 483);
		panelConteudo.add(painel);
		panelConteudo.revalidate();
		panelConteudo.repaint();
	}

	public void mostrarPainelTelaCheia(JPanel painel) {
		panelMenu.setVisible(false);
		panelConteudo.removeAll();
		panelConteudo.setBounds(10, 10, 910, 483);
		painel.setBounds(0, 0, 910, 483);
		panelConteudo.add(painel);
		panelConteudo.revalidate();
		panelConteudo.repaint();
	}

	public void logout() {
		new LoginBO().deslogar();
		TelaLogin telaLogin = new TelaLogin();
		telaLogin.setVisible(true);
		this.dispose();
	}
}