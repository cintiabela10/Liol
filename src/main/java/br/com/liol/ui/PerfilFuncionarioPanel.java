package br.com.liol.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.JPasswordField;

import br.com.liol.business.AlunoBO;
import br.com.liol.business.FuncionarioBO;
import br.com.liol.business.SessaoUsuario;
import br.com.liol.entities.Funcionario;
import br.com.liol.entities.Gerente;
import br.com.liol.entities.Instrutor;
import br.com.liol.entities.Recepcionista;
import br.com.liol.entities.enums.StatusFuncionario;
import br.com.liol.entities.enums.StatusMatricula;
import br.com.liol.exceptions.NegocioException;

public class PerfilFuncionarioPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private MenuBase menuBase;
	private Funcionario funcionario;

	private JTextField textFieldNome;
	private JTextField textFieldCPF;
	private JTextField textFieldDataNasc;
	private JTextField textFieldTelefone;
	private JTextField textFieldAdmissao;
	private JTextField textFieldSalario;
	private JTextField textFieldEmail;
	private JTextField textFieldCra;
	private JTextField textFieldCref;
	private JTextField textFieldCep;
	private JTextField textFieldBairro;
	private JTextField textFieldLogradouro;

	private JLabel lblCREF;
	private JLabel lblCRA;

	private JRadioButton rdbtnAtivo;
	private JRadioButton rdbtnLicenca;
	private JRadioButton rdbtnFerias;
	private JRadioButton rdbtnGerente;
	private JRadioButton rdbtnInstrutor;
	private JRadioButton rdbtnRecepcionista;
	private JRadioButton rdbtnMasc;
	private JRadioButton rdbtnFem;

	private final ButtonGroup btnGroupCargo = new ButtonGroup();
	private final ButtonGroup btnGroupStatus = new ButtonGroup();
	private final ButtonGroup buttonGroupGenero = new ButtonGroup();

	private JButton btnSalvar;
	private JButton btnEditar;
	private JButton btnTerminar;
	
	private boolean modoCadastro;
	private JLabel lblSalarioPreset;
	private JLabel lblTitulo;
	private JLabel lblDadosPessoais;
	private JLabel lblCadastroSenha;
	private JLabel lblSenha;
	private JLabel lblConfirmarSenha;
	private JPasswordField passwordFieldSenha;
	private JPasswordField passwordFieldConfirmarSenha;
	
	public PerfilFuncionarioPanel(MenuBase menuBase, Funcionario funcionarioRecebido) {
		this.menuBase = menuBase;
		this.funcionario = funcionarioRecebido;
		modoCadastro = (funcionario == null);
		
		if (modoCadastro) {
			this.funcionario = null;
		}
		
		setPreferredSize(new Dimension(960, 540));
		setForeground(new Color(128, 128, 192));
		setBackground(new Color(0, 0, 0));
		setLayout(null);

		lblTitulo = new JLabel("Perfil funcionário");
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblTitulo.setForeground(new Color(255, 255, 255));
		lblTitulo.setBounds(308, 43, 343, 20);
		add(lblTitulo);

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
				menuBase.mostrarPainel(new MenuFuncionariosPanel(menuBase));
			}
		});
		
		JLabel lblFuncionarioTerminado = new JLabel("Este funcionário foi terminado. Não é possível editá-lo.");
		lblFuncionarioTerminado.setHorizontalAlignment(SwingConstants.CENTER);
		lblFuncionarioTerminado.setFont(new Font("Tahoma", Font.PLAIN, 13));
		lblFuncionarioTerminado.setForeground(new Color(255, 255, 255));
		lblFuncionarioTerminado.setBounds(312, 65, 336, 25);
		lblFuncionarioTerminado.setVisible(false);
		add(lblFuncionarioTerminado);
		
		JPanel panel = new JPanel();
		panel.setBackground(new Color(0, 0, 0));
		panel.setBounds(73, 73, 623, 296);
		add(panel);
		panel.setLayout(null);
		
		lblSalarioPreset = new JLabel("Salário");
		lblSalarioPreset.setBounds(140, 224, 131, 19);
		lblSalarioPreset.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblSalarioPreset.setHorizontalAlignment(SwingConstants.CENTER);
		lblSalarioPreset.setOpaque(true);
		lblSalarioPreset.setForeground(new Color(255, 255, 255));
		lblSalarioPreset.setBackground(new Color(124, 77, 255));
		panel.add(lblSalarioPreset);
		
		lblDadosPessoais = new JLabel("DADOS PESSOAIS");
		lblDadosPessoais.setBounds(20, 20, 179, 20);
		lblDadosPessoais.setForeground(Color.WHITE);
		lblDadosPessoais.setFont(new Font("Tahoma", Font.PLAIN, 14));
		panel.add(lblDadosPessoais);

		JLabel lblNome = new JLabel("Nome");
		lblNome.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblNome.setForeground(new Color(255, 255, 255));
		lblNome.setBounds(20, 52, 44, 17);
		panel.add(lblNome);

		textFieldNome = new JTextField();
		textFieldNome.setCaretColor(new Color(255, 255, 255));
		textFieldNome.setEditable(false);
		textFieldNome.setForeground(new Color(255, 255, 255));
		textFieldNome.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldNome.setBackground(new Color(0, 0, 0));
		textFieldNome.setBounds(140, 51, 131, 18);
		textFieldNome.setColumns(10);
		panel.add(textFieldNome);

		JLabel lblCPF = new JLabel("CPF");
		lblCPF.setForeground(Color.WHITE);
		lblCPF.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblCPF.setBounds(20, 81, 44, 17);
		panel.add(lblCPF);

		textFieldCPF = new JTextField();
		textFieldCPF.setCaretColor(new Color(255, 255, 255));
		textFieldCPF.setEditable(false);
		textFieldCPF.setForeground(new Color(255, 255, 255));
		textFieldCPF.setBackground(Color.BLACK);
		textFieldCPF.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldCPF.setBounds(140, 80, 131, 18);
		textFieldCPF.setColumns(10);
		panel.add(textFieldCPF);

		JLabel lblDataNasc = new JLabel("Data nascimento");
		lblDataNasc.setForeground(Color.WHITE);
		lblDataNasc.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblDataNasc.setBounds(20, 110, 128, 17);
		panel.add(lblDataNasc);

		textFieldDataNasc = new JTextField();
		textFieldDataNasc.setCaretColor(new Color(255, 255, 255));
		textFieldDataNasc.setEditable(false);
		textFieldDataNasc.setForeground(new Color(255, 255, 255));
		textFieldDataNasc.setBackground(Color.BLACK);
		textFieldDataNasc.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldDataNasc.setBounds(140, 109, 131, 18);
		textFieldDataNasc.setColumns(10);
		panel.add(textFieldDataNasc);

		JLabel lblTelefone = new JLabel("Telefone");
		lblTelefone.setForeground(Color.WHITE);
		lblTelefone.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblTelefone.setBounds(20, 139, 80, 17);
		panel.add(lblTelefone);

		textFieldTelefone = new JTextField();
		textFieldTelefone.setCaretColor(new Color(255, 255, 255));
		textFieldTelefone.setEditable(false);
		textFieldTelefone.setForeground(new Color(255, 255, 255));
		textFieldTelefone.setColumns(10);
		textFieldTelefone.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldTelefone.setBackground(Color.BLACK);
		textFieldTelefone.setBounds(140, 138, 131, 18);
		panel.add(textFieldTelefone);

		JLabel lblAdmissao = new JLabel("Data de admissão");
		lblAdmissao.setForeground(Color.WHITE);
		lblAdmissao.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblAdmissao.setBounds(20, 197, 128, 17);
		panel.add(lblAdmissao);

		textFieldAdmissao = new JTextField();
		textFieldAdmissao.setCaretColor(new Color(255, 255, 255));
		textFieldAdmissao.setEditable(false);
		textFieldAdmissao.setForeground(new Color(255, 255, 255));
		textFieldAdmissao.setColumns(10);
		textFieldAdmissao.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldAdmissao.setBackground(Color.BLACK);
		textFieldAdmissao.setBounds(140, 196, 131, 18);
		panel.add(textFieldAdmissao);

		JLabel lblSalario = new JLabel("Salário");
		lblSalario.setForeground(Color.WHITE);
		lblSalario.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblSalario.setBounds(20, 226, 44, 17);
		panel.add(lblSalario);

		textFieldSalario = new JTextField();
		textFieldSalario.setCaretColor(new Color(255, 255, 255));
		textFieldSalario.setEditable(false);
		textFieldSalario.setForeground(new Color(255, 255, 255));
		textFieldSalario.setColumns(10);
		textFieldSalario.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldSalario.setBackground(Color.BLACK);
		textFieldSalario.setBounds(140, 225, 131, 18);
		panel.add(textFieldSalario);

		JLabel lblEmail = new JLabel("Email");
		lblEmail.setForeground(Color.WHITE);
		lblEmail.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblEmail.setBounds(20, 167, 44, 17);
		panel.add(lblEmail);

		textFieldEmail = new JTextField();
		textFieldEmail.setCaretColor(new Color(255, 255, 255));
		textFieldEmail.setEditable(false);
		textFieldEmail.setForeground(new Color(255, 255, 255));
		textFieldEmail.setColumns(10);
		textFieldEmail.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldEmail.setBackground(Color.BLACK);
		textFieldEmail.setBounds(140, 166, 131, 18);
		panel.add(textFieldEmail);
		
		JLabel lblEndereco = new JLabel("Endereço Completo:");
		lblEndereco.setForeground(Color.WHITE);
		lblEndereco.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblEndereco.setBounds(300, 51, 152, 17);
		panel.add(lblEndereco);
		
		JLabel lblCep = new JLabel("CEP");
		lblCep.setForeground(Color.WHITE);
		lblCep.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblCep.setBounds(300, 81, 44, 17);
		panel.add(lblCep);
		
		textFieldCep = new JTextField();
		textFieldCep.setCaretColor(Color.WHITE);
		textFieldCep.setForeground(Color.WHITE);
		textFieldCep.setEditable(false);
		textFieldCep.setColumns(10);
		textFieldCep.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldCep.setBackground(Color.BLACK);
		textFieldCep.setBounds(390, 80, 80, 18);
		panel.add(textFieldCep);
		
		textFieldBairro = new JTextField();
		textFieldBairro.setCaretColor(Color.WHITE);
		textFieldBairro.setForeground(Color.WHITE);
		textFieldBairro.setEditable(false);
		textFieldBairro.setColumns(10);
		textFieldBairro.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldBairro.setBackground(Color.BLACK);
		textFieldBairro.setBounds(390, 109, 131, 18);
		panel.add(textFieldBairro);
		
		JLabel lblBairro = new JLabel("Bairro");
		lblBairro.setForeground(Color.WHITE);
		lblBairro.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblBairro.setBounds(300, 111, 80, 17);
		panel.add(lblBairro);
		
		JLabel lblLogradouro = new JLabel("Logradouro");
		lblLogradouro.setForeground(Color.WHITE);
		lblLogradouro.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblLogradouro.setBounds(300, 139, 80, 17);
		panel.add(lblLogradouro);
		
		textFieldLogradouro = new JTextField();
		textFieldLogradouro.setCaretColor(Color.WHITE);
		textFieldLogradouro.setForeground(Color.WHITE);
		textFieldLogradouro.setEditable(false);
		textFieldLogradouro.setColumns(10);
		textFieldLogradouro.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldLogradouro.setBackground(Color.BLACK);
		textFieldLogradouro.setBounds(390, 138, 231, 18);
		panel.add(textFieldLogradouro);
		
		JLabel lblGenero = new JLabel("Gênero");
		lblGenero.setForeground(Color.WHITE);
		lblGenero.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblGenero.setBounds(20, 257, 60, 17);
		panel.add(lblGenero);
		
		rdbtnFem = new JRadioButton("F");
		buttonGroupGenero.add(rdbtnFem);
		rdbtnFem.setForeground(Color.WHITE);
		rdbtnFem.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnFem.setBackground(Color.BLACK);
		rdbtnFem.setBounds(141, 258, 38, 20);
		panel.add(rdbtnFem);
		
		rdbtnMasc = new JRadioButton("M");
		buttonGroupGenero.add(rdbtnMasc);
		rdbtnMasc.setForeground(Color.WHITE);
		rdbtnMasc.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnMasc.setBackground(Color.BLACK);
		rdbtnMasc.setBounds(201, 258, 38, 20);
		panel.add(rdbtnMasc);
		
		lblCadastroSenha = new JLabel("Cadastro de senha:");
		lblCadastroSenha.setForeground(Color.WHITE);
		lblCadastroSenha.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblCadastroSenha.setBounds(300, 196, 152, 17);
		panel.add(lblCadastroSenha);
		
		lblSenha = new JLabel("Senha");
		lblSenha.setForeground(Color.WHITE);
		lblSenha.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblSenha.setBounds(300, 226, 44, 17);
		panel.add(lblSenha);
		
		lblConfirmarSenha = new JLabel("Confirmação");
		lblConfirmarSenha.setForeground(Color.WHITE);
		lblConfirmarSenha.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblConfirmarSenha.setBounds(300, 257, 98, 17);
		panel.add(lblConfirmarSenha);
		
		passwordFieldSenha = new JPasswordField();
		passwordFieldSenha.setCaretColor(new Color(255, 255, 255));
		passwordFieldSenha.setForeground(new Color(255, 255, 255));
		passwordFieldSenha.setDisabledTextColor(new Color(255, 255, 255));
		passwordFieldSenha.setBorder(new LineBorder(new Color(128, 0, 255), 2, true));
		passwordFieldSenha.setBackground(new Color(0, 0, 0));
		passwordFieldSenha.setBounds(390, 225, 131, 18);
		panel.add(passwordFieldSenha);
		
		passwordFieldConfirmarSenha = new JPasswordField();
		passwordFieldConfirmarSenha.setForeground(new Color(255, 255, 255));
		passwordFieldConfirmarSenha.setCaretColor(new Color(255, 255, 255));
		passwordFieldConfirmarSenha.setDisabledTextColor(new Color(255, 255, 255));
		passwordFieldConfirmarSenha.setBorder(new LineBorder(new Color(128, 0, 255), 2, true));
		passwordFieldConfirmarSenha.setBackground(Color.BLACK);
		passwordFieldConfirmarSenha.setBounds(390, 258, 131, 18);
		panel.add(passwordFieldConfirmarSenha);

		rdbtnAtivo = new JRadioButton("Ativo");
		rdbtnAtivo.setEnabled(false);
		btnGroupStatus.add(rdbtnAtivo);
		rdbtnAtivo.setForeground(Color.WHITE);
		rdbtnAtivo.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnAtivo.setBackground(Color.BLACK);
		rdbtnAtivo.setBounds(713, 135, 156, 20);
		add(rdbtnAtivo);

		rdbtnFerias = new JRadioButton("Férias");
		rdbtnFerias.setEnabled(false);
		btnGroupStatus.add(rdbtnFerias);
		rdbtnFerias.setForeground(Color.WHITE);
		rdbtnFerias.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnFerias.setBackground(Color.BLACK);
		rdbtnFerias.setBounds(713, 157, 156, 20);
		add(rdbtnFerias);

		rdbtnLicenca = new JRadioButton("Licença");
		rdbtnLicenca.setEnabled(false);
		btnGroupStatus.add(rdbtnLicenca);
		rdbtnLicenca.setForeground(Color.WHITE);
		rdbtnLicenca.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnLicenca.setBackground(Color.BLACK);
		rdbtnLicenca.setBounds(713, 179, 156, 20);
		add(rdbtnLicenca);

		JLabel lblCargo = new JLabel("CARGO");
		lblCargo.setForeground(Color.WHITE);
		lblCargo.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblCargo.setBounds(713, 241, 96, 18);
		add(lblCargo);

		rdbtnRecepcionista = new JRadioButton("Recepcionista");
		rdbtnRecepcionista.setEnabled(false);
		btnGroupCargo.add(rdbtnRecepcionista);
		rdbtnRecepcionista.setForeground(Color.WHITE);
		rdbtnRecepcionista.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnRecepcionista.setBackground(Color.BLACK);
		rdbtnRecepcionista.setBounds(713, 266, 156, 20);
		add(rdbtnRecepcionista);

		rdbtnRecepcionista.addActionListener(e -> {
			if (modoCadastro) {
				atualizarSalarioAutomatico();
			}
			textFieldCra.setVisible(false);
			textFieldCra.setEnabled(false);
			textFieldCref.setVisible(false);
			textFieldCref.setEnabled(false);
			lblCREF.setVisible(false);
			lblCRA.setVisible(false);
		});

		rdbtnInstrutor = new JRadioButton("Instrutor");
		rdbtnInstrutor.setEnabled(false);
		btnGroupCargo.add(rdbtnInstrutor);
		rdbtnInstrutor.setForeground(Color.WHITE);
		rdbtnInstrutor.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnInstrutor.setBackground(Color.BLACK);
		rdbtnInstrutor.setBounds(713, 288, 91, 20);
		add(rdbtnInstrutor);

		rdbtnInstrutor.addActionListener(e -> {
			if (modoCadastro) {
				atualizarSalarioAutomatico();
			}
			textFieldCref.setVisible(true);
			textFieldCref.setEnabled(true);
			textFieldCra.setVisible(false);
			textFieldCra.setEnabled(false);
			lblCREF.setVisible(true);
			lblCRA.setVisible(false);
		});

		textFieldCref = new JTextField();
		textFieldCref.setCaretColor(Color.WHITE);
		textFieldCref.setEditable(false);
		textFieldCref.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldCref.setDisabledTextColor(Color.WHITE);
		textFieldCref.setBackground(Color.BLACK);
		textFieldCref.setVisible(false);
		textFieldCref.setEnabled(false);
		textFieldCref.setFont(new Font("Tahoma", Font.PLAIN, 10));
		textFieldCref.setForeground(new Color(255, 255, 255));
		textFieldCref.setColumns(10);
		textFieldCref.setBounds(803, 292, 64, 18);
		add(textFieldCref);

		lblCREF = new JLabel("CREF");
		lblCREF.setVisible(false);
		lblCREF.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblCREF.setForeground(new Color(255, 255, 255));
		lblCREF.setBounds(870, 294, 44, 12);
		add(lblCREF);

		rdbtnGerente = new JRadioButton("Gerente");
		rdbtnGerente.setEnabled(false);
		btnGroupCargo.add(rdbtnGerente);
		rdbtnGerente.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnGerente.setBackground(Color.BLACK);
		rdbtnGerente.setForeground(Color.WHITE);
		rdbtnGerente.setBounds(713, 310, 91, 20);
		add(rdbtnGerente);

		rdbtnGerente.addActionListener(e -> {
			if (modoCadastro) {
				atualizarSalarioAutomatico();
			}
			textFieldCra.setVisible(true);
			textFieldCra.setEnabled(true);
			textFieldCref.setVisible(false);
			textFieldCref.setEnabled(false);
			lblCRA.setVisible(true);
			lblCREF.setVisible(false);
		});

		textFieldCra = new JTextField();
		textFieldCra.setCaretColor(Color.WHITE);
		textFieldCra.setEditable(false);
		textFieldCra.setDisabledTextColor(Color.WHITE);
		textFieldCra.setBackground(Color.BLACK);
		textFieldCra.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		textFieldCra.setVisible(false);
		textFieldCra.setEnabled(false);
		textFieldCra.setFont(new Font("Tahoma", Font.PLAIN, 10));
		textFieldCra.setForeground(new Color(255, 255, 255));
		textFieldCra.setColumns(10);
		textFieldCra.setBounds(803, 314, 64, 18);
		add(textFieldCra);

		lblCRA = new JLabel("CRA");
		lblCRA.setVisible(false);
		lblCRA.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblCRA.setForeground(Color.WHITE);
		lblCRA.setBounds(870, 316, 44, 12);
		add(lblCRA);

		btnEditar = new JButton("Editar");
		btnEditar.setEnabled(true);
		btnEditar.setForeground(new Color(124, 77, 255));
		btnEditar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnEditar.setBounds(277, 422, 91, 21);
		add(btnEditar);

		btnEditar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				alternarModoEdicao(true);
			}
		});
		
		btnTerminar = new JButton("Terminar");
		btnTerminar.setForeground(new Color(124, 77, 255));
		btnTerminar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnTerminar.setBounds(591, 422, 91, 21);
		add(btnTerminar);
		
		Funcionario funcionarioLogado = SessaoUsuario.getFuncionario();
		
		if (funcionarioLogado.getMatriculaFunc().equals(funcionario.getMatriculaFunc())) {
		    btnTerminar.setEnabled(false);
		}
		
		btnTerminar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int opcao = JOptionPane.showConfirmDialog(PerfilFuncionarioPanel.this, 
						"Tem certeza que deseja terminar este funcionário?\nEle será desligado da academia e seu status será marcado como TERMINADO.",
						"Confirmar término",
						JOptionPane.YES_NO_OPTION);

				if (opcao == JOptionPane.YES_OPTION) {
					try {
						new FuncionarioBO().terminar(funcionario);
						JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this,"Funcionário terminado.");
						menuBase.mostrarPainel(new MenuFuncionariosPanel(menuBase));

					} catch (NegocioException ex) {
						JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this,ex.getMessage(),"Erro",JOptionPane.ERROR_MESSAGE);
					}
				}
			}
		});

		btnSalvar = new JButton("Salvar");
		btnSalvar.setEnabled(false);
		btnSalvar.setForeground(new Color(124, 77, 255));
		btnSalvar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnSalvar.setBounds(434, 422, 91, 21);
		add(btnSalvar);
		
		if (!eGerente()) {
			btnEditar.setVisible(false);
			btnSalvar.setVisible(false);
			btnTerminar.setVisible(false);
		}

		btnSalvar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					String nome = textFieldNome.getText().trim();
					if (nome.isEmpty()) {
						JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this, "O nome não pode ficar vazio.");
						return;
					}

					String cpf = textFieldCPF.getText().trim();
					if (cpf.isEmpty()) {
						JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this, "O CPF não pode ficar vazio.");
						return;
					}
					
					if (modoCadastro) {
						String senha = new String(passwordFieldSenha.getPassword());        
						String confirmarSenha = new String(passwordFieldConfirmarSenha.getPassword());
						if (senha.isBlank()) {
							JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this,"A senha não pode ficar vazia.");
						    return;
						}
						if (!senha.equals(confirmarSenha)) {
						    JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this,"As senhas não são iguais.");
						    return;
						}
					}
					
					char genero;
					if (rdbtnMasc.isSelected()) {
					    genero = 'M';
					} else if (rdbtnFem.isSelected()) {
					    genero = 'F';
					} else {
					    JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this, "Selecione um gênero.");
					    return;
					}

					LocalDate dataNasc = LocalDate.parse(textFieldDataNasc.getText().trim());
					LocalDate dataAdmissao = LocalDate.parse(textFieldAdmissao.getText().trim());
					Double salario = Double.parseDouble(textFieldSalario.getText().trim().replace(",", "."));
					
					if (modoCadastro) {
					    if (rdbtnGerente.isSelected()) {
					        funcionario = new Gerente();
					    } else if (rdbtnInstrutor.isSelected()) {
					        funcionario = new Instrutor();
					    } else if (rdbtnRecepcionista.isSelected()) {
					        funcionario = new Recepcionista();
					    } else {
					        JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this,"Selecione um cargo.");
					        return;
					    }
					}

					funcionario.setNomeCompleto(nome);
					funcionario.setCpf(cpf);
					funcionario.setDataNasc(dataNasc);
					funcionario.setTelefone(textFieldTelefone.getText().trim());
					funcionario.setDataAdmissao(dataAdmissao);
					funcionario.setSalario(salario);
					funcionario.setEmail(textFieldEmail.getText().trim());
					funcionario.setCep(textFieldCep.getText().trim());
					funcionario.setBairro(textFieldBairro.getText().trim());
					funcionario.setLogradouro(textFieldLogradouro.getText().trim());
					if (modoCadastro) {
						String senha = new String(passwordFieldSenha.getPassword());
					    funcionario.setSenhaHash(senha);
					}
					funcionario.setGenero(genero);
					

					if (rdbtnAtivo.isSelected()) {
						funcionario.setStatusFuncionario(StatusFuncionario.ATIVO);
					} else if (rdbtnLicenca.isSelected()) {
						funcionario.setStatusFuncionario(StatusFuncionario.LICENCA);
					} else if (rdbtnFerias.isSelected()) {
						funcionario.setStatusFuncionario(StatusFuncionario.FERIAS);
					}
					
					if (funcionario instanceof Gerente) {
					    Gerente gerente = (Gerente) funcionario;
					    String craTexto = textFieldCra.getText().trim();
					    
					    if (craTexto.isEmpty()) {
					    	JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this,"O CRA não pode ficar vazio.");
					        return;
					    }
					    gerente.setCra(Integer.parseInt(textFieldCra.getText().trim()));
					}
					
					if (funcionario instanceof Instrutor) {
					    Instrutor instrutor = (Instrutor) funcionario;
					    String crefTexto = textFieldCref.getText().trim();
					    
					    if (crefTexto.isEmpty()) {
					    	JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this,"O CREF não pode ficar vazio.");
					        return;
					    }
					    instrutor.setCref(Integer.parseInt(textFieldCref.getText().trim()));
					}
					
					switch (funcionario.getCargo()) {
					case GERENTE:
						rdbtnGerente.setSelected(true);
						Gerente gerente = (Gerente) funcionario;
						textFieldCra.setText(String.valueOf(gerente.getCra()));
						textFieldCra.setVisible(true);
						lblCRA.setVisible(true);
						break;
					case INSTRUTOR:
						rdbtnInstrutor.setSelected(true);
						Instrutor instrutor = (Instrutor) funcionario;
						textFieldCref.setText(String.valueOf(instrutor.getCref()));
						textFieldCref.setVisible(true);
						lblCREF.setVisible(true);
						break;
					case RECEPCIONISTA:
						rdbtnRecepcionista.setSelected(true);
						break;
					}
					
					if (modoCadastro) {
					    FuncionarioBO funcionarioBO = new FuncionarioBO();
					    funcionarioBO.cadastrar(funcionario);
					    JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this, "Funcionário cadastrado com sucesso!");
					    menuBase.mostrarPainel(new MenuFuncionariosPanel(menuBase));
					    return;
					}
					new FuncionarioBO().atualizar(funcionario);
					alternarModoEdicao(false);
					JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this, "Perfil atualizado com sucesso!");
				} catch (DateTimeParseException ex) {
					JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this, "Data(s) inválida(s). Use o padrão AAAA-MM-DD.");
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this, "Salário deve ser um número válido.");
				} catch (NegocioException ex) {
				    JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
				}
			}
		});

		JLabel lblStatus = new JLabel("STATUS");
		lblStatus.setBounds(713, 111, 112, 18);
		add(lblStatus);
		lblStatus.setForeground(new Color(255, 255, 255));
		lblStatus.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		JRadioButton rdbtnTerminado = new JRadioButton("Terminado");
		rdbtnTerminado.setForeground(Color.WHITE);
		rdbtnTerminado.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnTerminado.setEnabled(false);
		rdbtnTerminado.setBackground(Color.BLACK);
		rdbtnTerminado.setBounds(713, 201, 156, 20);
		add(rdbtnTerminado);
		
		if (!modoCadastro && funcionario != null) {
			textFieldNome.setText(funcionario.getNomeCompleto());
			textFieldCPF.setText(funcionario.getCpf());

			if (funcionario.getDataNasc() != null) {
				textFieldDataNasc.setText(funcionario.getDataNasc().toString());
			}
			if (funcionario.getTelefone() != null) {
				textFieldTelefone.setText(funcionario.getTelefone());
			}
			if (funcionario.getEmail() != null) {
				String email = funcionario.getEmail();
				textFieldEmail.setText(email);
				textFieldEmail.setToolTipText(email);
			}
			if (funcionario.getDataAdmissao() != null) {
				textFieldAdmissao.setText(funcionario.getDataAdmissao().toString());
			}

			textFieldSalario.setText(String.valueOf(funcionario.getSalario()));
			textFieldCep.setText(String.valueOf(funcionario.getCep()));
			textFieldBairro.setText(String.valueOf(funcionario.getBairro()));
			textFieldLogradouro.setText(String.valueOf(funcionario.getLogradouro()));
			
			if (funcionario.getGenero() == 'M') {

			    rdbtnMasc.setSelected(true);

			} else if (funcionario.getGenero() == 'F') {

			    rdbtnFem.setSelected(true);
			}
			
			
			if (funcionario.getStatusFuncionario() != null) {
				switch (funcionario.getStatusFuncionario()) {
				case ATIVO:
					rdbtnAtivo.setSelected(true);
					break;
				case LICENCA:
					rdbtnLicenca.setSelected(true);
					break;
				case FERIAS:
					rdbtnFerias.setSelected(true);
					break;
				case INATIVO:
					rdbtnTerminado.setSelected(true);
					break;
				}
				
				if (funcionario.getStatusFuncionario() == StatusFuncionario.INATIVO) {
					lblFuncionarioTerminado.setVisible(true);
					alternarModoEdicao(false);
					btnEditar.setEnabled(false);
					btnTerminar.setEnabled(false);
				}
			}

			if (funcionario.getCargo() != null) {
			    switch (funcionario.getCargo()) {
			    case GERENTE:
			        rdbtnGerente.setSelected(true);
			        if (funcionario instanceof Gerente) {
			            Gerente gerente = (Gerente) funcionario;
			            textFieldCra.setText(String.valueOf(gerente.getCra()));
			            textFieldCra.setVisible(true);
			            lblCRA.setVisible(true);
			        }
			        break;
			        
			    case INSTRUTOR:
			        rdbtnInstrutor.setSelected(true);
			        if (funcionario instanceof Instrutor) {
			            Instrutor instrutor = (Instrutor) funcionario;
			            textFieldCref.setText(String.valueOf(instrutor.getCref()));
			            textFieldCref.setVisible(true);
			            lblCREF.setVisible(true);
			        }
			        break;

			    case RECEPCIONISTA:
			        rdbtnRecepcionista.setSelected(true);
			        break;
			    }
			}
	
		} 
	
		if (modoCadastro) {
		    alternarModoEdicao(true);
		    btnEditar.setEnabled(false);
		}
		
		configurarModoTela();
		
	}

	private void alternarModoEdicao(boolean liberar) {
		Color corFundo = liberar ? new Color(35, 35, 35) : Color.BLACK;

		textFieldNome.setEditable(liberar);
		textFieldNome.setBackground(corFundo);

		textFieldCPF.setEditable(liberar);
		textFieldCPF.setBackground(corFundo);

		textFieldDataNasc.setEditable(liberar);
		textFieldDataNasc.setBackground(corFundo);

		textFieldTelefone.setEditable(liberar);
		textFieldTelefone.setBackground(corFundo);

		textFieldCep.setEditable(liberar);
		textFieldCep.setBackground(corFundo);
		
		textFieldBairro.setEditable(liberar);
		textFieldBairro.setBackground(corFundo);
		
		textFieldLogradouro.setEditable(liberar);
		textFieldLogradouro.setBackground(corFundo);

		textFieldAdmissao.setEditable(liberar);
		textFieldAdmissao.setBackground(corFundo);

		textFieldSalario.setEditable(liberar);
		textFieldSalario.setBackground(corFundo);

		textFieldEmail.setEditable(liberar);
		textFieldEmail.setBackground(corFundo);
		
		rdbtnMasc.setEnabled(liberar);
		rdbtnFem.setEnabled(liberar);

		rdbtnAtivo.setEnabled(liberar);
		rdbtnLicenca.setEnabled(liberar);
		rdbtnFerias.setEnabled(liberar);

		rdbtnGerente.setEnabled(liberar);
		textFieldCra.setEditable(liberar);
		textFieldCra.setBackground(corFundo);

		rdbtnInstrutor.setEnabled(liberar);
		textFieldCref.setEditable(liberar);
		textFieldCref.setBackground(corFundo);

		rdbtnRecepcionista.setEnabled(liberar);

		btnSalvar.setEnabled(liberar);
		btnEditar.setEnabled(!liberar);
	}

	private boolean eGerente() {
		return (menuBase instanceof MenuGerentePanel);
	}
	
	private void configurarModoTela() {
	    if (modoCadastro) {
	        lblTitulo.setText("Cadastrar Funcionário");
	        textFieldSalario.setVisible(false);
	        textFieldSalario.setEditable(false);
	        lblSalarioPreset.setVisible(true);
	        lblCadastroSenha.setVisible(true);
	        lblSenha.setVisible(true);
	        lblConfirmarSenha.setVisible(true);
	        passwordFieldSenha.setVisible(true);
	        passwordFieldSenha.setEditable(true);
	        passwordFieldSenha.setBackground(new Color(25, 25, 25));
	        passwordFieldConfirmarSenha.setVisible(true);
	        passwordFieldConfirmarSenha.setEditable(true);
	        passwordFieldConfirmarSenha.setBackground(new Color(25, 25, 25));
	        

	    } else {
	        lblTitulo.setText("Perfil do Funcionário");
	        textFieldSalario.setVisible(true);
	        lblSalarioPreset.setVisible(false);
	        lblCadastroSenha.setVisible(false);
	        lblSenha.setVisible(false);
	        lblConfirmarSenha.setVisible(false);
	        passwordFieldSenha.setVisible(false);
	        passwordFieldSenha.setEditable(false);
	        passwordFieldConfirmarSenha.setVisible(false);
	        passwordFieldConfirmarSenha.setEditable(false);
	    }
	}
	
	private void atualizarSalarioAutomatico() {
	    if (rdbtnGerente.isSelected()) {
	    	lblSalarioPreset.setText("R$ 5000.00");
	    	textFieldSalario.setText("5000.00");

	    } else if (rdbtnInstrutor.isSelected()) {
	    	lblSalarioPreset.setText("R$ 2000.00");
	    	textFieldSalario.setText("2000.00");

	    } else if (rdbtnRecepcionista.isSelected()) {
	    	lblSalarioPreset.setText("R$ 1542.00");
	    	textFieldSalario.setText("1542.00");
	    }
	}
}