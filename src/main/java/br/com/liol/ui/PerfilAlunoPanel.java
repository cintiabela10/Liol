package br.com.liol.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.JComboBox;

import br.com.liol.data.PlanoDAO;
import br.com.liol.entities.Aluno;
import br.com.liol.entities.Plano;
import br.com.liol.entities.enums.Objetivo;
import br.com.liol.entities.enums.StatusMatricula;
import br.com.liol.entities.enums.TipoPlano;
import br.com.liol.business.AlunoBO;
import br.com.liol.exceptions.NegocioException;

public class PerfilAlunoPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private MenuBase menuBase;
	private Aluno aluno;

	private JTextField textFieldNome;
	private JTextField textFieldCPF;
	private JTextField textFieldDataNasc;
	private JTextField textFieldTelefone;
	private JTextField textFieldPeso;
	private JTextField textFieldAltura;
	private JTextField textFieldEmail;
	private JTextField textFieldCep;
	private JTextField textFieldBairro;
	private JTextField textFieldLogradouro;

	private JRadioButton rdbtnAtiva;
	private JRadioButton rdbtnExpirada;
	private JRadioButton rdbtnCancelada;
	private JRadioButton rdbtnHipertrofia;
	private JRadioButton rdbtnEmagrecimento;
	private JRadioButton rdbtnCondicionamento;
	private JRadioButton rdbtnFem;
	private JRadioButton rdbtnMasc;

	private final ButtonGroup grupoMatricula = new ButtonGroup();
	private final ButtonGroup grupoObjetivo = new ButtonGroup();
	private final ButtonGroup grupoGenero = new ButtonGroup();

	private JButton btnEditar;
	private JButton btnSalvar;
	private JButton btnConsultarPlano;
	private JButton btnConsultarTreino;
	
	private JLabel lblTitulo;
	private JLabel lblTreinoCadastro;
	private JLabel lblDadosPessoais;
	private JLabel lblCep;
	private JLabel lblBairro;
	private JLabel lblLogradouro;
	
	private List<Plano> plano;
	private JComboBox<Plano> comboBoxPlano;
	
	private boolean modoCadastro;
	
	public PerfilAlunoPanel(MenuBase menuBase, Aluno alunoRecebido) {
		this.menuBase = menuBase;
		this.aluno = alunoRecebido;
		modoCadastro = (aluno == null);
		
		if (modoCadastro) {
		    this.aluno = new Aluno();
		}
		
		setPreferredSize(new Dimension(960, 540));
		setForeground(new Color(128, 128, 192));
		setBackground(new Color(0, 0, 0));
		setLayout(null);
		
		JLabel lblAlunoTerminado = new JLabel("Este aluno foi terminado. Não é possível editá-lo.");
		lblAlunoTerminado.setHorizontalAlignment(SwingConstants.CENTER);
		lblAlunoTerminado.setFont(new Font("Tahoma", Font.PLAIN, 13));
		lblAlunoTerminado.setForeground(new Color(255, 255, 255));
		lblAlunoTerminado.setBounds(329, 65, 302, 25);
		lblAlunoTerminado.setVisible(false);
		add(lblAlunoTerminado);

		lblTitulo = new JLabel("Perfil do Aluno");
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblTitulo.setForeground(new Color(255, 255, 255));
		lblTitulo.setBounds(390, 43, 179, 20);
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
				menuBase.mostrarPainel(new MenuAlunosPanel(menuBase));
			}
		});

		JLabel lblMatricula = new JLabel("MATRÍCULA");
		lblMatricula.setForeground(new Color(255, 255, 255));
		lblMatricula.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblMatricula.setBounds(713, 111, 112, 18);
		add(lblMatricula);

		rdbtnAtiva = new JRadioButton("Ativa");
		grupoMatricula.add(rdbtnAtiva);
		rdbtnAtiva.setEnabled(false);
		rdbtnAtiva.setFocusable(false);
		rdbtnAtiva.setForeground(new Color(255, 255, 255));
		rdbtnAtiva.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnAtiva.setBackground(Color.BLACK);
		rdbtnAtiva.setBounds(713, 135, 156, 20);
		add(rdbtnAtiva);

		rdbtnExpirada = new JRadioButton("Expirada");
		grupoMatricula.add(rdbtnExpirada);
		rdbtnExpirada.setEnabled(false);
		rdbtnExpirada.setFocusable(false);
		rdbtnExpirada.setForeground(new Color(255, 255, 255));
		rdbtnExpirada.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnExpirada.setBackground(Color.BLACK);
		rdbtnExpirada.setBounds(713, 157, 156, 20);
		add(rdbtnExpirada);

		rdbtnCancelada = new JRadioButton("Cancelada");
		grupoMatricula.add(rdbtnCancelada);
		rdbtnCancelada.setEnabled(false);
		rdbtnCancelada.setFocusable(false);
		
		rdbtnCancelada.setForeground(new Color(255, 255, 255));
		rdbtnCancelada.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnCancelada.setBackground(Color.BLACK);
		rdbtnCancelada.setBounds(713, 179, 156, 20);
		
		add(rdbtnCancelada);

		JLabel lblObjetivo = new JLabel("OBJETIVO");
		lblObjetivo.setForeground(Color.WHITE);
		lblObjetivo.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblObjetivo.setBounds(713, 226, 96, 18);
		add(lblObjetivo);

		rdbtnHipertrofia = new JRadioButton("Hipertrofia");
		rdbtnHipertrofia.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				atualizarTreinoAutomatico();
			}
		});
		grupoObjetivo.add(rdbtnHipertrofia);
		rdbtnHipertrofia.setEnabled(false);
		rdbtnHipertrofia.setFocusable(false);
		rdbtnHipertrofia.setForeground(new Color(255, 255, 255));
		rdbtnHipertrofia.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnHipertrofia.setBackground(Color.BLACK);
		rdbtnHipertrofia.setBounds(713, 255, 156, 20);
		add(rdbtnHipertrofia);

		rdbtnEmagrecimento = new JRadioButton("Emagrecimento");
		rdbtnEmagrecimento.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				atualizarTreinoAutomatico();
			}
		});
		grupoObjetivo.add(rdbtnEmagrecimento);
		rdbtnEmagrecimento.setEnabled(false);
		rdbtnEmagrecimento.setFocusable(false);
		rdbtnEmagrecimento.setForeground(new Color(255, 255, 255));
		rdbtnEmagrecimento.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnEmagrecimento.setBackground(Color.BLACK);
		rdbtnEmagrecimento.setBounds(713, 277, 156, 20);
		add(rdbtnEmagrecimento);

		rdbtnCondicionamento = new JRadioButton("Condicionamento");
		rdbtnCondicionamento.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				atualizarTreinoAutomatico();
			}
		});
		grupoObjetivo.add(rdbtnCondicionamento);
		rdbtnCondicionamento.setEnabled(false);
		rdbtnCondicionamento.setFocusable(false);
		rdbtnCondicionamento.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnCondicionamento.setBackground(Color.BLACK);
		rdbtnCondicionamento.setForeground(new Color(255, 255, 255));
		rdbtnCondicionamento.setBounds(713, 299, 156, 20);
		add(rdbtnCondicionamento);

		btnConsultarPlano = new JButton("Consultar plano");
		btnConsultarPlano.setBorder(null);
		btnConsultarPlano.setBackground(new Color(198, 176, 255));
		btnConsultarPlano.setForeground(new Color(0, 0, 0));
		btnConsultarPlano.setFont(new Font("Tahoma", Font.PLAIN, 16));
		btnConsultarPlano.setBounds(69, 387, 150, 25);
		add(btnConsultarPlano);

		btnConsultarPlano.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				menuBase.mostrarPainelTelaCheia(new PlanoAlunoPanel(menuBase, aluno));
			}
		});

		btnConsultarTreino = new JButton("Consultar treino");
		btnConsultarTreino.setBorderPainted(false);
		btnConsultarTreino.setBackground(new Color(198, 176, 255));
		btnConsultarTreino.setForeground(new Color(0, 0, 0));
		btnConsultarTreino.setFont(new Font("Tahoma", Font.PLAIN, 16));
		btnConsultarTreino.setBounds(229, 387, 150, 25);
		add(btnConsultarTreino);

		btnConsultarTreino.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				menuBase.mostrarPainelTelaCheia(new TreinoAlunoPanel(menuBase, aluno));
			}
		});

		btnEditar = new JButton("Editar");
		btnEditar.setEnabled(true);
		btnEditar.setForeground(new Color(124, 77, 255));
		btnEditar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnEditar.setBounds(170, 439, 91, 21);
		add(btnEditar);

		btnEditar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				alternarModoEdicao(true);
			}
		});

		btnSalvar = new JButton("Salvar");
		btnSalvar.setBackground(new Color(240, 240, 240));
		btnSalvar.setEnabled(false);
		btnSalvar.setForeground(new Color(124, 77, 255));
		btnSalvar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnSalvar.setBounds(432, 439, 91, 21);
		add(btnSalvar);
		
		btnSalvar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					String nome = textFieldNome.getText().trim();
					if (nome.isEmpty()) {
						JOptionPane.showMessageDialog(PerfilAlunoPanel.this, "O nome não pode ficar vazio.");
						return;
					}

					String cpf = textFieldCPF.getText().trim();
					if (cpf.isEmpty()) {
						JOptionPane.showMessageDialog(PerfilAlunoPanel.this, "O CPF não pode ficar vazio.");
						return;
					}
					
					char genero;
					if (rdbtnMasc.isSelected()) {
					    genero = 'M';
					} else if (rdbtnFem.isSelected()) {
					    genero = 'F';
					} else {
					    JOptionPane.showMessageDialog(PerfilAlunoPanel.this, "Selecione um gênero.");
					    return;
					}
					
					LocalDate dataNasc = LocalDate.parse(textFieldDataNasc.getText().trim());
					double peso = Double.parseDouble(textFieldPeso.getText().trim().replace(",", "."));
					double altura = Double.parseDouble(textFieldAltura.getText().trim().replace(",", "."));

					aluno.setNomeCompleto(nome);
					aluno.setCpf(cpf);
					aluno.setDataNasc(dataNasc);
					aluno.setTelefone(textFieldTelefone.getText().trim());
					aluno.setPeso(peso);
					aluno.setAltura(altura);
					aluno.setEmail(textFieldEmail.getText().trim());
					aluno.setCep(textFieldCep.getText().trim());
					aluno.setBairro(textFieldBairro.getText().trim());
					aluno.setLogradouro(textFieldLogradouro.getText().trim());
					aluno.setGenero(genero);

					if (rdbtnAtiva.isSelected()) {
						aluno.setMatricula(StatusMatricula.ATIVA);
					} else if (rdbtnExpirada.isSelected()) {
						aluno.setMatricula(StatusMatricula.EXPIRADA);
					} else if (rdbtnCancelada.isSelected()) {
						aluno.setMatricula(StatusMatricula.CANCELADA);
					}

					if (rdbtnHipertrofia.isSelected()) {
						aluno.setObjetivo(Objetivo.HIPERTROFIA);
					} else if (rdbtnEmagrecimento.isSelected()) {
						aluno.setObjetivo(Objetivo.EMAGRECIMENTO);
					} else if (rdbtnCondicionamento.isSelected()) {
						aluno.setObjetivo(Objetivo.CONDICIONAMENTO);
					}
					
					Plano planoSelecionado = (Plano) comboBoxPlano.getSelectedItem();
					if (planoSelecionado != null) {
					    String nomePlano = planoSelecionado.getNome();
					    switch (nomePlano) {
					        case "Treino Experimental":
					            aluno.setTipoPlano(TipoPlano.EXPERIMENTAL);
					            break;
					        case "Plano Mensal":
					            aluno.setTipoPlano(TipoPlano.MENSAL);
					            break;
					        case "Plano Trimestral":
					            aluno.setTipoPlano(TipoPlano.TRIMESTRAL);
					            break;
					        case "Plano Semestral":
					            aluno.setTipoPlano(TipoPlano.SEMESTRAL);
					            break;
					        case "Plano Anual":
					            aluno.setTipoPlano(TipoPlano.ANUAL);
					            break;
					        default:
					            JOptionPane.showMessageDialog(PerfilAlunoPanel.this, "Plano inválido.");
					            return;
					    }
					}
					
					if (modoCadastro) {
					    AlunoBO alunoBO = new AlunoBO();
					    alunoBO.cadastrar(aluno);
					    JOptionPane.showMessageDialog(PerfilAlunoPanel.this, "Aluno cadastrado com sucesso!");
					    menuBase.mostrarPainel(new MenuAlunosPanel(menuBase));
					    return;
					}
					new AlunoBO().atualizar(aluno);
					alternarModoEdicao(false);
					JOptionPane.showMessageDialog(PerfilAlunoPanel.this, "Perfil atualizado com sucesso!");
				} catch (DateTimeParseException ex) {
					JOptionPane.showMessageDialog(PerfilAlunoPanel.this, "Data inválida. Use o padrão AAAA-MM-DD.");
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(PerfilAlunoPanel.this, "Peso e Altura devem ser números válidos.");
				} catch (NegocioException ex) {
				    JOptionPane.showMessageDialog(PerfilAlunoPanel.this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
				}
			}
		});

		JButton btnTerminar = new JButton("Terminar");
		btnTerminar.setForeground(new Color(124, 77, 255));
		btnTerminar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnTerminar.setBounds(694, 439, 91, 21);
		add(btnTerminar);
		
		btnTerminar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int opcao = JOptionPane.showConfirmDialog(PerfilAlunoPanel.this, 
						"Tem certeza que deseja terminar este aluno?\nEle será desligado da academia e sua matrícula será marcada como CANCELADA.",
						"Confirmar término",
						JOptionPane.YES_NO_OPTION);

				if (opcao == JOptionPane.YES_OPTION) {
					try {
						new AlunoBO().terminar(aluno);
						JOptionPane.showMessageDialog(PerfilAlunoPanel.this,"Aluno terminado.");
						menuBase.mostrarPainel(new MenuAlunosPanel(menuBase));

					} catch (NegocioException ex) {
						JOptionPane.showMessageDialog(PerfilAlunoPanel.this,ex.getMessage(),"Erro",JOptionPane.ERROR_MESSAGE);
					}
				}
			}
		});
		
		
		comboBoxPlano = new JComboBox<>();
		comboBoxPlano.setFont(new Font("Tahoma", Font.BOLD, 14));
		comboBoxPlano.setForeground(new Color(255, 255, 255));
		comboBoxPlano.setBackground(new Color(124, 77, 255));
		comboBoxPlano.setBounds(68, 387, 179, 25);
		
				
		add(comboBoxPlano);
		
		lblTreinoCadastro = new JLabel("Treino Base");
		lblTreinoCadastro.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblTreinoCadastro.setHorizontalAlignment(SwingConstants.CENTER);
		lblTreinoCadastro.setOpaque(true);
		lblTreinoCadastro.setForeground(new Color(255, 255, 255));
		lblTreinoCadastro.setBackground(new Color(124, 77, 255));
		lblTreinoCadastro.setBounds(257, 387, 236, 25);
		add(lblTreinoCadastro);
		
		JPanel panel = new JPanel();
		panel.setBackground(new Color(0, 0, 0));
		panel.setBounds(73, 73, 623, 296);
		add(panel);
		panel.setLayout(null);
		
		JLabel lblAltura = new JLabel("Altura");
		lblAltura.setBounds(20, 226, 44, 17);
		panel.add(lblAltura);
		lblAltura.setForeground(Color.WHITE);
		lblAltura.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		textFieldAltura = new JTextField();
		textFieldAltura.setCaretColor(Color.WHITE);
		textFieldAltura.setBounds(140, 225, 101, 18);
		panel.add(textFieldAltura);
		textFieldAltura.setForeground(new Color(255, 255, 255));
		textFieldAltura.setEditable(false);
		textFieldAltura.setColumns(10);
		textFieldAltura.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldAltura.setBackground(Color.BLACK);
		
		JLabel lblMetros = new JLabel("M");
		lblMetros.setBounds(252, 222, 44, 25);
		panel.add(lblMetros);
		lblMetros.setForeground(Color.WHITE);
		lblMetros.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		JLabel lblKg = new JLabel("Kg");
		lblKg.setBounds(251, 193, 44, 25);
		panel.add(lblKg);
		lblKg.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblKg.setForeground(new Color(255, 255, 255));
		
		textFieldPeso = new JTextField();
		textFieldPeso.setCaretColor(Color.WHITE);
		textFieldPeso.setBounds(140, 196, 101, 18);
		panel.add(textFieldPeso);
		textFieldPeso.setForeground(new Color(255, 255, 255));
		textFieldPeso.setEditable(false);
		textFieldPeso.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldPeso.setBackground(Color.BLACK);
		textFieldPeso.setColumns(10);
		
		JLabel lblPeso = new JLabel("Peso");
		lblPeso.setBounds(20, 197, 44, 17);
		panel.add(lblPeso);
		lblPeso.setForeground(Color.WHITE);
		lblPeso.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		JLabel lblEmail = new JLabel("Email");
		lblEmail.setBounds(20, 168, 44, 17);
		panel.add(lblEmail);
		lblEmail.setForeground(Color.WHITE);
		lblEmail.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		textFieldEmail = new JTextField();
		textFieldEmail.setCaretColor(Color.WHITE);
		textFieldEmail.setBounds(140, 167, 131, 18);
		panel.add(textFieldEmail);
		textFieldEmail.setForeground(new Color(255, 255, 255));
		textFieldEmail.setEditable(false);
		textFieldEmail.setColumns(10);
		textFieldEmail.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldEmail.setBackground(Color.BLACK);
		
		textFieldLogradouro = new JTextField();
		textFieldLogradouro.setCaretColor(Color.WHITE);
		textFieldLogradouro.setBounds(390, 138, 231, 18);
		panel.add(textFieldLogradouro);
		textFieldLogradouro.setForeground(Color.WHITE);
		textFieldLogradouro.setEditable(false);
		textFieldLogradouro.setColumns(10);
		textFieldLogradouro.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldLogradouro.setBackground(Color.BLACK);
		
		lblLogradouro = new JLabel("Logradouro");
		lblLogradouro.setBounds(300, 138, 80, 17);
		panel.add(lblLogradouro);
		lblLogradouro.setForeground(Color.WHITE);
		lblLogradouro.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		textFieldCep = new JTextField();
		textFieldCep.setCaretColor(Color.WHITE);
		textFieldCep.setBounds(390, 80, 80, 18);
		panel.add(textFieldCep);
		textFieldCep.setForeground(Color.WHITE);
		textFieldCep.setEditable(false);
		textFieldCep.setColumns(10);
		textFieldCep.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldCep.setBackground(Color.BLACK);
		
		textFieldBairro = new JTextField();
		textFieldBairro.setCaretColor(Color.WHITE);
		textFieldBairro.setBounds(390, 109, 131, 18);
		panel.add(textFieldBairro);
		textFieldBairro.setForeground(Color.WHITE);
		textFieldBairro.setEditable(false);
		textFieldBairro.setColumns(10);
		textFieldBairro.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldBairro.setBackground(Color.BLACK);
		
		lblBairro = new JLabel("Bairro");
		lblBairro.setBounds(300, 110, 80, 17);
		panel.add(lblBairro);
		lblBairro.setForeground(Color.WHITE);
		lblBairro.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		lblCep = new JLabel("CEP");
		lblCep.setBounds(300, 80, 44, 17);
		panel.add(lblCep);
		lblCep.setForeground(Color.WHITE);
		lblCep.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		JLabel lblEndereco = new JLabel("Endereço Completo:");
		lblEndereco.setBounds(300, 51, 152, 17);
		panel.add(lblEndereco);
		lblEndereco.setForeground(Color.WHITE);
		lblEndereco.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		textFieldNome = new JTextField();
		textFieldNome.setCaretColor(Color.WHITE);
		textFieldNome.setBounds(140, 51, 131, 18);
		panel.add(textFieldNome);
		textFieldNome.setForeground(new Color(255, 255, 255));
		textFieldNome.setEditable(false);
		textFieldNome.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldNome.setBackground(Color.BLACK);
		textFieldNome.setColumns(10);
		
		textFieldCPF = new JTextField();
		textFieldCPF.setCaretColor(Color.WHITE);
		textFieldCPF.setBounds(140, 80, 131, 18);
		panel.add(textFieldCPF);
		textFieldCPF.setForeground(new Color(255, 255, 255));
		textFieldCPF.setEditable(false);
		textFieldCPF.setBackground(Color.BLACK);
		textFieldCPF.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldCPF.setColumns(10);
		
		textFieldDataNasc = new JTextField();
		textFieldDataNasc.setCaretColor(Color.WHITE);
		textFieldDataNasc.setBounds(140, 109, 131, 18);
		panel.add(textFieldDataNasc);
		textFieldDataNasc.setForeground(new Color(255, 255, 255));
		textFieldDataNasc.setEditable(false);
		textFieldDataNasc.setBackground(Color.BLACK);
		textFieldDataNasc.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldDataNasc.setColumns(10);
		
		textFieldTelefone = new JTextField();
		textFieldTelefone.setCaretColor(Color.WHITE);
		textFieldTelefone.setBounds(140, 138, 131, 18);
		panel.add(textFieldTelefone);
		textFieldTelefone.setForeground(new Color(255, 255, 255));
		textFieldTelefone.setEditable(false);
		textFieldTelefone.setColumns(10);
		textFieldTelefone.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldTelefone.setBackground(Color.BLACK);
		
		rdbtnFem = new JRadioButton("F");
		grupoGenero.add(rdbtnFem);
		rdbtnFem.setBackground(new Color(0, 0, 0));
		rdbtnFem.setForeground(new Color(255, 255, 255));
		rdbtnFem.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnFem.setBounds(141, 258, 38, 20);
		panel.add(rdbtnFem);
		
		rdbtnMasc = new JRadioButton("M");
		grupoGenero.add(rdbtnMasc);
		rdbtnMasc.setForeground(Color.WHITE);
		rdbtnMasc.setFont(new Font("Tahoma", Font.PLAIN, 14));
		rdbtnMasc.setBackground(Color.BLACK);
		rdbtnMasc.setBounds(201, 258, 38, 20);
		panel.add(rdbtnMasc);
		
		JLabel lblTelefone = new JLabel("Telefone");
		lblTelefone.setBounds(20, 137, 80, 17);
		panel.add(lblTelefone);
		lblTelefone.setForeground(Color.WHITE);
		lblTelefone.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		JLabel lblDataNasc = new JLabel("Data nascimento");
		lblDataNasc.setBounds(20, 110, 128, 17);
		panel.add(lblDataNasc);
		lblDataNasc.setForeground(Color.WHITE);
		lblDataNasc.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		JLabel lblCPF = new JLabel("CPF");
		lblCPF.setBounds(20, 81, 44, 17);
		panel.add(lblCPF);
		lblCPF.setForeground(Color.WHITE);
		lblCPF.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		JLabel lblNome = new JLabel("Nome");
		lblNome.setBounds(20, 52, 44, 17);
		panel.add(lblNome);
		lblNome.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblNome.setForeground(new Color(255, 255, 255));
		
		JLabel lblGenero = new JLabel("Gênero");
		lblGenero.setForeground(Color.WHITE);
		lblGenero.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblGenero.setBounds(20, 257, 60, 17);
		panel.add(lblGenero);
		
		lblDadosPessoais = new JLabel("DADOS PESSOAIS");
		lblDadosPessoais.setBounds(20, 20, 179, 20);
		panel.add(lblDadosPessoais);
		lblDadosPessoais.setFont(new Font("Tahoma", Font.PLAIN, 14));
		lblDadosPessoais.setForeground(new Color(255, 255, 255));
				lblTreinoCadastro.setVisible(false);
				comboBoxPlano.setVisible(false);
				
		PlanoDAO dao = new PlanoDAO();
		//ComboBox mostrando os planos que temos registrados no sistema pelo PlanoDAO.
		try {
		    for (Plano plano : dao.listarTodos()) {
		        comboBoxPlano.addItem(plano);
		    }
		} catch (Exception e) {
		    JOptionPane.showMessageDialog(this, "Erro ao carregar planos:\n" + e.getMessage());
		}

		if (!eGerenteOuRecepcionista()) {
			btnEditar.setVisible(false);
			btnSalvar.setVisible(false);
			btnTerminar.setVisible(false);
		}

		if (!modoCadastro && aluno != null) {
			textFieldNome.setText(aluno.getNomeCompleto());
			textFieldCPF.setText(aluno.getCpf());

			if (aluno.getDataNasc() != null) {
				textFieldDataNasc.setText(aluno.getDataNasc().toString());
			}
			if (aluno.getTelefone() != null) {
				textFieldTelefone.setText(aluno.getTelefone());
			}
			if (aluno.getEmail() != null) {
				String email = aluno.getEmail();
				textFieldEmail.setText(email);
				textFieldEmail.setToolTipText(email);
			}

			textFieldPeso.setText(String.valueOf(aluno.getPeso()));
			textFieldAltura.setText(String.valueOf(aluno.getAltura()));
			textFieldCep.setText(String.valueOf(aluno.getCep()));
			textFieldBairro.setText(String.valueOf(aluno.getBairro()));
			textFieldLogradouro.setText(String.valueOf(aluno.getLogradouro()));
			
			if (aluno.getGenero() == 'M') {

			    rdbtnMasc.setSelected(true);

			} else if (aluno.getGenero() == 'F') {

			    rdbtnFem.setSelected(true);
			}
			
			if (aluno.getMatricula() != null) {
				switch (aluno.getMatricula()) {
				case ATIVA:
					rdbtnAtiva.setSelected(true);
					break;
				case EXPIRADA:
					rdbtnExpirada.setSelected(true);
					break;
				case CANCELADA:
					rdbtnCancelada.setSelected(true);
					break;
				}
				
				if (aluno.getMatricula() == StatusMatricula.CANCELADA) {
					alternarModoEdicao(false);
					btnEditar.setEnabled(false);
					btnTerminar.setEnabled(false);
					lblAlunoTerminado.setVisible(true);
				}
			}

			if (aluno.getObjetivo() != null) {
				switch (aluno.getObjetivo()) {
				case HIPERTROFIA:
					rdbtnHipertrofia.setSelected(true);
					break;
				case EMAGRECIMENTO:
					rdbtnEmagrecimento.setSelected(true);
					break;
				case CONDICIONAMENTO:
					rdbtnCondicionamento.setSelected(true);
					break;
				}
			}
	
		} 
		
		if (modoCadastro) {
		    alternarModoEdicao(true);
		    btnEditar.setEnabled(false);
		    rdbtnCancelada.setEnabled(false);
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

		textFieldPeso.setEditable(liberar);
		textFieldPeso.setBackground(corFundo);

		textFieldAltura.setEditable(liberar);
		textFieldAltura.setBackground(corFundo);

		textFieldEmail.setEditable(liberar);
		textFieldEmail.setBackground(corFundo);
		
		textFieldCep.setEditable(liberar);
		textFieldCep.setBackground(corFundo);
		
		textFieldBairro.setEditable(liberar);
		textFieldBairro.setBackground(corFundo);
		
		textFieldLogradouro.setEditable(liberar);
		textFieldLogradouro.setBackground(corFundo);

		rdbtnAtiva.setEnabled(liberar);
		rdbtnExpirada.setEnabled(liberar);

		rdbtnHipertrofia.setEnabled(liberar);
		rdbtnEmagrecimento.setEnabled(liberar);
		rdbtnCondicionamento.setEnabled(liberar);
		
		rdbtnMasc.setEnabled(liberar);
		rdbtnFem.setEnabled(liberar);

		btnSalvar.setEnabled(liberar);
		btnEditar.setEnabled(!liberar);
	}

	private boolean eGerenteOuRecepcionista() {
		return (menuBase instanceof MenuGerentePanel) || (menuBase instanceof MenuRecepcionistaPanel);
	}
	
	private void configurarModoTela() {
	    if (modoCadastro) {
	        lblTitulo.setText("Cadastrar Aluno");
	        btnConsultarPlano.setVisible(false);
	        btnConsultarTreino.setVisible(false);
	        comboBoxPlano.setVisible(true);
	        lblTreinoCadastro.setVisible(true);

	    } else {
	        lblTitulo.setText("Perfil do Aluno");
	        btnConsultarPlano.setVisible(true);
	        btnConsultarTreino.setVisible(true);
	        comboBoxPlano.setVisible(false);
	        lblTreinoCadastro.setVisible(false);
	    }
	}
	
	private void atualizarTreinoAutomatico() {
	    Objetivo objetivo = null;
	    
	    if (rdbtnHipertrofia.isSelected()) {
	        objetivo = Objetivo.HIPERTROFIA;

	    } else if (rdbtnEmagrecimento.isSelected()) {
	        objetivo = Objetivo.EMAGRECIMENTO;

	    } else if (rdbtnCondicionamento.isSelected()) {
	        objetivo = Objetivo.CONDICIONAMENTO;
	    }

	    if (objetivo != null) {
	        lblTreinoCadastro.setText("Treino Base - " + objetivo.toString());
	    }
	}
}