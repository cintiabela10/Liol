package br.com.liol.ui;

import java.awt.Color;
import java.awt.Cursor;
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

import br.com.liol.entities.Funcionario;
import br.com.liol.entities.Gerente;
import br.com.liol.entities.Instrutor;
import br.com.liol.entities.enums.StatusFuncionario;

public class PerfilFuncionarioPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private MenuBase menuBase;
	private Funcionario funcionario;

	private JTextField textFieldNome;
	private JTextField textFieldCPF;
	private JTextField textFieldDataNasc;
	private JTextField textFieldTelefone;
	private JTextField textFieldEndereco;
	private JTextField textFieldAdmissao;
	private JTextField textFieldSalario;
	private JTextField textFieldEmail;
	private JTextField textFieldCra;
	private JTextField textFieldCref;

	private JLabel lblCREF;
	private JLabel lblCRA;

	private JRadioButton rdbtnAtivo;
	private JRadioButton rdbtnLicenca;
	private JRadioButton rdbtnFerias;
	private JRadioButton rdbtnGerente;
	private JRadioButton rdbtnInstrutor;
	private JRadioButton rdbtnRecepcionista;

	private final ButtonGroup btnGroupCargo = new ButtonGroup();
	private final ButtonGroup btnGroupStatus = new ButtonGroup();

	private JButton btnSalvar;
	private JButton btnEditar;

	public PerfilFuncionarioPanel(MenuBase menuBase, Funcionario funcionario) {
		this.menuBase = menuBase;
		this.funcionario = funcionario;
		setForeground(new Color(128, 128, 192));
		setBackground(new Color(0, 0, 0));
		setLayout(null);

		JLabel lblTitulo = new JLabel("Perfil funcionário");
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblTitulo.setForeground(new Color(255, 255, 255));
		lblTitulo.setBounds(265, 43, 150, 20);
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

		JLabel lblNome = new JLabel("Nome");
		lblNome.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblNome.setForeground(new Color(255, 255, 255));
		lblNome.setBounds(58, 102, 44, 17);
		add(lblNome);

		textFieldNome = new JTextField();
		textFieldNome.setEditable(false);
		textFieldNome.setForeground(new Color(255, 255, 255));
		textFieldNome.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldNome.setBackground(new Color(0, 0, 0));
		textFieldNome.setBounds(178, 102, 131, 18);
		textFieldNome.setColumns(10);
		add(textFieldNome);

		JLabel lblCPF = new JLabel("CPF");
		lblCPF.setForeground(Color.WHITE);
		lblCPF.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblCPF.setBounds(58, 129, 44, 17);
		add(lblCPF);

		textFieldCPF = new JTextField();
		textFieldCPF.setEditable(false);
		textFieldCPF.setForeground(new Color(255, 255, 255));
		textFieldCPF.setBackground(Color.BLACK);
		textFieldCPF.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldCPF.setBounds(178, 130, 131, 18);
		textFieldCPF.setColumns(10);
		add(textFieldCPF);

		JLabel lblDataNasc = new JLabel("Data nascimento");
		lblDataNasc.setForeground(Color.WHITE);
		lblDataNasc.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblDataNasc.setBounds(58, 157, 128, 17);
		add(lblDataNasc);

		textFieldDataNasc = new JTextField();
		textFieldDataNasc.setEditable(false);
		textFieldDataNasc.setForeground(new Color(255, 255, 255));
		textFieldDataNasc.setBackground(Color.BLACK);
		textFieldDataNasc.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldDataNasc.setBounds(178, 158, 131, 18);
		textFieldDataNasc.setColumns(10);
		add(textFieldDataNasc);

		JLabel lblTelefone = new JLabel("Telefone");
		lblTelefone.setForeground(Color.WHITE);
		lblTelefone.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblTelefone.setBounds(58, 185, 80, 17);
		add(lblTelefone);

		textFieldTelefone = new JTextField();
		textFieldTelefone.setEditable(false);
		textFieldTelefone.setForeground(new Color(255, 255, 255));
		textFieldTelefone.setColumns(10);
		textFieldTelefone.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldTelefone.setBackground(Color.BLACK);
		textFieldTelefone.setBounds(178, 184, 131, 18);
		add(textFieldTelefone);

		JLabel lblEndereco = new JLabel("Endereço");
		lblEndereco.setForeground(Color.WHITE);
		lblEndereco.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblEndereco.setBounds(58, 212, 128, 17);
		add(lblEndereco);

		textFieldEndereco = new JTextField();
		textFieldEndereco.setEditable(false);
		textFieldEndereco.setForeground(new Color(255, 255, 255));
		textFieldEndereco.setColumns(10);
		textFieldEndereco.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldEndereco.setBackground(Color.BLACK);
		textFieldEndereco.setBounds(178, 213, 131, 18);
		add(textFieldEndereco);

		JLabel lblAdmissao = new JLabel("Admissão");
		lblAdmissao.setForeground(Color.WHITE);
		lblAdmissao.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblAdmissao.setBounds(58, 242, 80, 17);
		add(lblAdmissao);

		textFieldAdmissao = new JTextField();
		textFieldAdmissao.setEditable(false);
		textFieldAdmissao.setForeground(new Color(255, 255, 255));
		textFieldAdmissao.setColumns(10);
		textFieldAdmissao.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldAdmissao.setBackground(Color.BLACK);
		textFieldAdmissao.setBounds(178, 241, 131, 18);
		add(textFieldAdmissao);

		JLabel lblSalario = new JLabel("Salário");
		lblSalario.setForeground(Color.WHITE);
		lblSalario.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblSalario.setBounds(58, 269, 44, 17);
		add(lblSalario);

		textFieldSalario = new JTextField();
		textFieldSalario.setEditable(false);
		textFieldSalario.setForeground(new Color(255, 255, 255));
		textFieldSalario.setColumns(10);
		textFieldSalario.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldSalario.setBackground(Color.BLACK);
		textFieldSalario.setBounds(178, 270, 131, 18);
		add(textFieldSalario);

		JLabel lblEmail = new JLabel("Email");
		lblEmail.setForeground(Color.WHITE);
		lblEmail.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblEmail.setBounds(58, 296, 44, 17);
		add(lblEmail);

		textFieldEmail = new JTextField();
		textFieldEmail.setEditable(false);
		textFieldEmail.setForeground(new Color(255, 255, 255));
		textFieldEmail.setColumns(10);
		textFieldEmail.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldEmail.setBackground(Color.BLACK);
		textFieldEmail.setBounds(178, 297, 131, 18);
		add(textFieldEmail);

		JLabel lblStatus = new JLabel("STATUS");
		lblStatus.setForeground(new Color(255, 255, 255));
		lblStatus.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblStatus.setBounds(430, 99, 112, 18);
		add(lblStatus);

		rdbtnAtivo = new JRadioButton("Ativo");
		rdbtnAtivo.setEnabled(false);
		btnGroupStatus.add(rdbtnAtivo);
		rdbtnAtivo.setForeground(Color.WHITE);
		rdbtnAtivo.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnAtivo.setBackground(Color.BLACK);
		rdbtnAtivo.setBounds(430, 126, 156, 20);
		add(rdbtnAtivo);

		rdbtnFerias = new JRadioButton("Férias");
		rdbtnFerias.setEnabled(false);
		btnGroupStatus.add(rdbtnFerias);
		rdbtnFerias.setForeground(Color.WHITE);
		rdbtnFerias.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnFerias.setBackground(Color.BLACK);
		rdbtnFerias.setBounds(430, 148, 156, 20);
		add(rdbtnFerias);

		rdbtnLicenca = new JRadioButton("Licença");
		rdbtnLicenca.setEnabled(false);
		btnGroupStatus.add(rdbtnLicenca);
		rdbtnLicenca.setForeground(Color.WHITE);
		rdbtnLicenca.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnLicenca.setBackground(Color.BLACK);
		rdbtnLicenca.setBounds(430, 170, 156, 20);
		add(rdbtnLicenca);

		JLabel lblCargo = new JLabel("CARGO");
		lblCargo.setForeground(Color.WHITE);
		lblCargo.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblCargo.setBounds(430, 217, 96, 18);
		add(lblCargo);

		rdbtnRecepcionista = new JRadioButton("Recepcionista");
		rdbtnRecepcionista.setEnabled(false);
		btnGroupCargo.add(rdbtnRecepcionista);
		rdbtnRecepcionista.setForeground(Color.WHITE);
		rdbtnRecepcionista.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnRecepcionista.setBackground(Color.BLACK);
		rdbtnRecepcionista.setBounds(430, 246, 156, 20);
		add(rdbtnRecepcionista);

		rdbtnRecepcionista.addActionListener(e -> {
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
		rdbtnInstrutor.setBounds(430, 268, 91, 20);
		add(rdbtnInstrutor);

		rdbtnInstrutor.addActionListener(e -> {
			textFieldCref.setVisible(true);
			textFieldCref.setEnabled(true);
			textFieldCra.setVisible(false);
			textFieldCra.setEnabled(false);
			lblCREF.setVisible(true);
			lblCRA.setVisible(false);
		});

		textFieldCref = new JTextField();
		textFieldCref.setEditable(false);
		textFieldCref.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldCref.setDisabledTextColor(Color.WHITE);
		textFieldCref.setBackground(Color.BLACK);
		textFieldCref.setVisible(false);
		textFieldCref.setEnabled(false);
		textFieldCref.setFont(new Font("Tahoma", Font.PLAIN, 10));
		textFieldCref.setForeground(new Color(255, 255, 255));
		textFieldCref.setColumns(10);
		textFieldCref.setBounds(543, 270, 64, 18);
		add(textFieldCref);

		lblCREF = new JLabel("CREF");
		lblCREF.setVisible(false);
		lblCREF.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblCREF.setForeground(new Color(255, 255, 255));
		lblCREF.setBounds(613, 273, 44, 12);
		add(lblCREF);

		rdbtnGerente = new JRadioButton("Gerente");
		rdbtnGerente.setEnabled(false);
		btnGroupCargo.add(rdbtnGerente);
		rdbtnGerente.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnGerente.setBackground(Color.BLACK);
		rdbtnGerente.setForeground(Color.WHITE);
		rdbtnGerente.setBounds(430, 290, 91, 20);
		add(rdbtnGerente);

		rdbtnGerente.addActionListener(e -> {
			textFieldCra.setVisible(true);
			textFieldCra.setEnabled(true);
			textFieldCref.setVisible(false);
			textFieldCref.setEnabled(false);
			lblCRA.setVisible(true);
			lblCREF.setVisible(false);
		});

		textFieldCra = new JTextField();
		textFieldCra.setEditable(false);
		textFieldCra.setDisabledTextColor(Color.WHITE);
		textFieldCra.setBackground(Color.BLACK);
		textFieldCra.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		textFieldCra.setVisible(false);
		textFieldCra.setEnabled(false);
		textFieldCra.setFont(new Font("Tahoma", Font.PLAIN, 10));
		textFieldCra.setForeground(new Color(255, 255, 255));
		textFieldCra.setColumns(10);
		textFieldCra.setBounds(543, 293, 64, 18);
		add(textFieldCra);

		lblCRA = new JLabel("CRA");
		lblCRA.setVisible(false);
		lblCRA.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblCRA.setForeground(Color.WHITE);
		lblCRA.setBounds(613, 296, 44, 12);
		add(lblCRA);

		btnEditar = new JButton("Editar");
		btnEditar.setEnabled(true);
		btnEditar.setForeground(new Color(124, 77, 255));
		btnEditar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnEditar.setBounds(132, 422, 91, 21);
		add(btnEditar);

		btnEditar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				alternarModoEdicao(true);
			}
		});

		btnSalvar = new JButton("Salvar");
		btnSalvar.setEnabled(false);
		btnSalvar.setForeground(new Color(124, 77, 255));
		btnSalvar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnSalvar.setBounds(289, 422, 91, 21);
		add(btnSalvar);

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

					LocalDate dataNasc = LocalDate.parse(textFieldDataNasc.getText().trim());
					LocalDate dataAdmissao = LocalDate.parse(textFieldAdmissao.getText().trim());
					Double salario = Double.parseDouble(textFieldSalario.getText().trim());

					funcionario.setNomeCompleto(nome);
					funcionario.setCpf(cpf);
					funcionario.setDataNasc(dataNasc);
					funcionario.setTelefone(textFieldTelefone.getText().trim());
					//funcionario.setEndereco(textFieldEndereco.getText().trim()); //O método não existe. precisa criar na classe Pessoa
					funcionario.setDataAdmissao(dataAdmissao);
					funcionario.setSalario(salario);
					funcionario.setEmail(textFieldEmail.getText().trim());

					if (rdbtnAtivo.isSelected()) {
						funcionario.setStatusFuncionario(StatusFuncionario.ATIVO);
					} else if (rdbtnLicenca.isSelected()) {
						funcionario.setStatusFuncionario(StatusFuncionario.LICENCA);
					} else if (rdbtnFerias.isSelected()) {
						funcionario.setStatusFuncionario(StatusFuncionario.FERIAS);
					}

					alternarModoEdicao(false);
					JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this, "Perfil atualizado com sucesso!");
				} catch (DateTimeParseException ex) {
					JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this, "Data(s) inválida(s). Use o padrão AAAA-MM-DD.");
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(PerfilFuncionarioPanel.this, "Salário deve ser um número válido.");
				}
			}
		});

		JButton btnExcluir = new JButton("Excluir");
		btnExcluir.setForeground(new Color(124, 77, 255));
		btnExcluir.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnExcluir.setBounds(446, 422, 91, 21);
		add(btnExcluir);

		if (!eGerente()) {
			btnEditar.setVisible(false);
			btnSalvar.setVisible(false);
			btnExcluir.setVisible(false);
		}

		if (funcionario != null) {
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

			String endereco = "";
			if (funcionario.getLogradouro() != null) {
				endereco += funcionario.getLogradouro();
			}
			if (funcionario.getBairro() != null) {
				endereco += " - " + funcionario.getBairro();
			}
			if (funcionario.getCep() != null) {
				endereco += ", " + funcionario.getCep();
			}
			textFieldEndereco.setText(endereco);
			textFieldEndereco.setToolTipText(endereco);
			textFieldEndereco.setCaretPosition(0);

			if (funcionario.getDataAdmissao() != null) {
				textFieldAdmissao.setText(funcionario.getDataAdmissao().toString());
			}
			textFieldSalario.setText(String.valueOf(funcionario.getSalario()));

			switch (funcionario.getStatusFuncionario()) {
			case ATIVO:
				rdbtnAtivo.setSelected(true);
				break;
			case FERIAS:
				rdbtnFerias.setSelected(true);
				break;
			case LICENCA:
				rdbtnLicenca.setSelected(true);
				break;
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
		} else {
			alternarModoEdicao(true);
			btnEditar.setEnabled(false);
		}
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

		textFieldEndereco.setEditable(liberar);
		textFieldEndereco.setBackground(corFundo);

		textFieldAdmissao.setEditable(liberar);
		textFieldAdmissao.setBackground(corFundo);

		textFieldSalario.setEditable(liberar);
		textFieldSalario.setBackground(corFundo);

		textFieldEmail.setEditable(liberar);
		textFieldEmail.setBackground(corFundo);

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
}