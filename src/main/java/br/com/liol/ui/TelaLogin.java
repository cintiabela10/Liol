package br.com.liol.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import br.com.liol.business.LoginBO;
import br.com.liol.business.SessaoUsuario;
import br.com.liol.entities.enums.Cargo;
import br.com.liol.exceptions.NegocioException;
import javax.swing.border.TitledBorder;
import javax.swing.border.EtchedBorder;
import javax.swing.border.BevelBorder;

public class TelaLogin extends JFrame {

	private static final long serialVersionUID = 1L;
	private final JPanel contentPane;
	private final JTextField textFieldEmail;
	private final JPasswordField passwordField;
	private final LoginBO loginBO = new LoginBO();

	public TelaLogin() {
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 960, 540);
		setLocationRelativeTo(null);

		contentPane = new JPanel();
		contentPane.setForeground(new Color(255, 255, 255));
		contentPane.setBackground(new Color(0, 0, 0));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(null);
		setContentPane(contentPane);

		JLabel lblLogo = new JLabel();
		lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
		lblLogo.setBounds(429, 112, 88, 83);

		URL logoUrl = getClass().getResource("/assets/liol_logo.jpg");
		if (logoUrl != null) {
			ImageIcon logo = new ImageIcon(logoUrl);
			setIconImage(logo.getImage());
			Image logoResized = logo.getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);
			lblLogo.setIcon(new ImageIcon(logoResized));
		}
		contentPane.add(lblLogo);

		JLabel lblLIOL = new JLabel("LIOL");
		lblLIOL.setHorizontalAlignment(SwingConstants.CENTER);
		lblLIOL.setFont(new Font("Tahoma", Font.PLAIN, 48));
		lblLIOL.setForeground(new Color(124, 77, 255));
		lblLIOL.setBounds(419, 11, 105, 102);
		contentPane.add(lblLIOL);

		JLabel lblLegenda = new JLabel("Seu gestor de academia");
		lblLegenda.setHorizontalAlignment(SwingConstants.CENTER);
		lblLegenda.setFont(new Font("Tahoma", Font.PLAIN, 15));
		lblLegenda.setForeground(new Color(255, 255, 255));
		lblLegenda.setBounds(347, 84, 252, 35);
		contentPane.add(lblLegenda);

		JLabel lblEmail = new JLabel("E-mail");
		lblEmail.setHorizontalAlignment(SwingConstants.CENTER);
		lblEmail.setForeground(Color.WHITE);
		lblEmail.setFont(new Font("Tahoma", Font.PLAIN, 18));
		lblEmail.setBounds(277, 202, 88, 35);
		contentPane.add(lblEmail);

		textFieldEmail = new JTextField();
		textFieldEmail.setCaretColor(new Color(255, 255, 255));
		textFieldEmail.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldEmail.setHorizontalAlignment(SwingConstants.CENTER);
		textFieldEmail.setForeground(new Color(255, 255, 255));
		textFieldEmail.setBackground(new Color(0, 0, 0));
		textFieldEmail.setBounds(375, 205, 193, 35);
		textFieldEmail.setColumns(10);
		contentPane.add(textFieldEmail);

		JLabel lblSenha = new JLabel("Senha");
		lblSenha.setHorizontalAlignment(SwingConstants.CENTER);
		lblSenha.setForeground(Color.WHITE);
		lblSenha.setFont(new Font("Tahoma", Font.PLAIN, 18));
		lblSenha.setBounds(277, 262, 88, 35);
		contentPane.add(lblSenha);

		passwordField = new JPasswordField();
		passwordField.setHorizontalAlignment(SwingConstants.CENTER);
		passwordField.setCaretColor(new Color(255, 255, 255));
		passwordField.setForeground(new Color(255, 255, 255));
		passwordField.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		passwordField.setBackground(new Color(0, 0, 0));
		passwordField.setBounds(375, 266, 193, 33);
		contentPane.add(passwordField);

		JLabel lblRecuperacaoSenha = new JLabel("<html><u>Esqueceu a senha?</u></html>");
		lblRecuperacaoSenha.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		lblRecuperacaoSenha.setHorizontalAlignment(SwingConstants.CENTER);
		lblRecuperacaoSenha.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblRecuperacaoSenha.setForeground(new Color(124, 77, 255));
		lblRecuperacaoSenha.setBounds(408, 298, 127, 25);
		contentPane.add(lblRecuperacaoSenha);

		lblRecuperacaoSenha.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				abrirRecuperarSenha();
			}
		});

		JButton btnEntrar = new JButton("Entrar");
		btnEntrar.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnEntrar.setForeground(new Color(124, 77, 255));
		btnEntrar.setBackground(new Color(255, 255, 255));
		btnEntrar.setBounds(403, 340, 140, 40);
		contentPane.add(btnEntrar);
		getRootPane().setDefaultButton(btnEntrar);
		
		JButton btnSair = new JButton("Sair");
		btnSair.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnSair.setForeground(new Color(124, 77, 255));
		btnSair.setBackground(new Color(245, 245, 245));
		btnSair.setBounds(420, 414, 105, 25);
		contentPane.add(btnSair);
		
		btnSair.addActionListener(new ActionListener() {
		    @Override
		    public void actionPerformed(ActionEvent e) {
		        System.exit(0);
		    }
		});

		btnEntrar.addActionListener(e -> autenticarUsuario());
	}

	private void autenticarUsuario() {
		String email = textFieldEmail.getText();
		String senha = new String(passwordField.getPassword());

		try {
			loginBO.logar(email, senha);
			Cargo cargo = SessaoUsuario.getCargoLogado();

			if (cargo == Cargo.GERENTE) {
				new MenuGerentePanel().setVisible(true);
			} else if (cargo == Cargo.RECEPCIONISTA) {
				new MenuRecepcionistaPanel().setVisible(true);
			} else if (cargo == Cargo.INSTRUTOR) {
				new MenuInstrutorPanel().setVisible(true);
			}

			dispose();
		} catch (NegocioException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Acesso negado", JOptionPane.ERROR_MESSAGE);
		}
	}

	public void abrirRecuperarSenha() {
		RecuperarSenhaPanel painelRec = new RecuperarSenhaPanel(this);
		setContentPane(painelRec);
		revalidate();
		repaint();
	}

	public void voltarParaLogin() {
		setContentPane(contentPane);
		revalidate();
		repaint();
	}
}