package br.com.liol.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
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
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import br.com.liol.data.ExercicioDAO;
import br.com.liol.entities.Exercicio;
import br.com.liol.entities.enums.AreaMuscular;
import br.com.liol.exceptions.PersistenciaException;
import br.com.liol.utils.ColunaTabela;
import br.com.liol.utils.Filtro;
import br.com.liol.utils.Ordenador;
import br.com.liol.utils.Paginacao;
import br.com.liol.utils.Pesquisador;
import br.com.liol.utils.TabelaPaginadaModel;
import javax.swing.JComboBox;
import javax.swing.SwingConstants;

public class TreinosPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTable tableExercicios;
	private List<Exercicio> exercicios;
	private List<Exercicio> exerciciosFiltrados;
	private Paginacao<Exercicio> paginacao;
	private TabelaPaginadaModel<Exercicio> model;
	private int exerciciosPorPagina = 10;
	private JTextField txtBuscar;
	private JSpinner spinnerPagina;
	private boolean ordemCrescente = true;
	private JPopupMenu popupMenuFiltros;

	private JCheckBox checkBoxSuperiorA;
	private JCheckBox checkBoxSuperiorP;
	private JCheckBox checkBoxInferior;
	private JCheckBox checkBoxCorpoInteiro;

	private JTextField txtNomeExercicio;
	private JComboBox<AreaMuscular> comboBoxAreaMuscular;
	private Exercicio exercicioSelecionado;

	public TreinosPanel() {
		setBackground(new Color(0, 0, 0));
		setLayout(null);
		setBounds(10, 10, 680, 483);
		
		JDialog dialogEditar = new JDialog();
		dialogEditar.setModal(true);
		dialogEditar.setTitle("Editar Exercício");
		dialogEditar.setBounds(288, 250, 313, 170);
		dialogEditar.setResizable(false);
		dialogEditar.setForeground(new Color(0, 0, 0));
		dialogEditar.setBackground(new Color(0, 0, 0));
		dialogEditar.getContentPane().setLayout(null);
		dialogEditar.setVisible(false);
		
		ImageIcon logo = new ImageIcon(getClass().getResource("/assets/liol_logo.jpg"));
		dialogEditar.setIconImage(logo.getImage());
		
		
		JPanel painelDialog = new JPanel();
		painelDialog.setBackground(Color.BLACK);
		painelDialog.setLayout(null);
		dialogEditar.setContentPane(painelDialog);
		
		JLabel lblEditarExercicio = new JLabel("Exercício:");
		lblEditarExercicio.setBounds(49, 35, 59, 17);
		lblEditarExercicio.setFont(new Font("Tahoma", Font.ITALIC, 14));
		lblEditarExercicio.setForeground(new Color(124, 77, 255));
		painelDialog.add(lblEditarExercicio);

		txtNomeExercicio = new JTextField();
		txtNomeExercicio.setBorder(new LineBorder(new Color(122, 77, 255), 2));
		txtNomeExercicio.setCaretColor(Color.WHITE);
		txtNomeExercicio.setBounds(118, 31, 172, 23);
		txtNomeExercicio.setFont(new Font("Tahoma", Font.PLAIN, 14));
		txtNomeExercicio.setForeground(new Color(255, 255, 255));
		txtNomeExercicio.setBackground(new Color(0, 0, 0));
		painelDialog.add(txtNomeExercicio);
		txtNomeExercicio.setColumns(10);
		
		JLabel lblAreaMuscular = new JLabel("Área Muscular:");
		lblAreaMuscular.setBounds(10, 60, 98, 17);
		lblAreaMuscular.setForeground(new Color(124, 77, 255));
		lblAreaMuscular.setFont(new Font("Tahoma", Font.ITALIC, 14));
		painelDialog.add(lblAreaMuscular);
		
		comboBoxAreaMuscular = new JComboBox<>(AreaMuscular.values());
		comboBoxAreaMuscular.setForeground(new Color(255, 255, 255));
		comboBoxAreaMuscular.setBackground(new Color(0, 0, 0));
		comboBoxAreaMuscular.setBounds(118, 60, 172, 20);
		comboBoxAreaMuscular.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		comboBoxAreaMuscular.setFocusable(false);
		painelDialog.add(comboBoxAreaMuscular);
		
		JButton btnSalvar = new JButton("Salvar");
		btnSalvar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
			        ExercicioDAO dao = new ExercicioDAO();
			        if (exercicioSelecionado == null) {
			        	exercicioSelecionado = new Exercicio();
			        }
			        exercicioSelecionado.setNomeExercicio(txtNomeExercicio.getText().trim());
			        exercicioSelecionado.setAreaMuscular((AreaMuscular)comboBoxAreaMuscular.getSelectedItem());
			        
			        if (exercicioSelecionado.getIdExercicio() == 0) {
			        	dao.inserir(exercicioSelecionado);
			        	JOptionPane.showMessageDialog(TreinosPanel.this, "Exercício cadastrado com sucesso!");
			        }else {
			        	dao.atualizar(exercicioSelecionado);
			        	JOptionPane.showMessageDialog(TreinosPanel.this, "Exercício atualizado com sucesso!");
			        }
			        atualizarLista();
			        dialogEditar.setVisible(false);
			        exercicioSelecionado = null;
			        txtNomeExercicio.setText("");
			        comboBoxAreaMuscular.setSelectedIndex(0);
			        			        
			    } catch (Exception ex) {
			        JOptionPane.showMessageDialog(TreinosPanel.this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			    }
			}
		});
		btnSalvar.setForeground(new Color(255, 255, 255));
		btnSalvar.setBackground(new Color(124, 77, 255));
		btnSalvar.setFont(new Font("Tahoma", Font.PLAIN, 10));
		btnSalvar.setBounds(44, 87, 84, 20);
		painelDialog.add(btnSalvar);
		
		JButton btnCancelar = new JButton("Cancelar");
		btnCancelar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dialogEditar.setVisible(false);
			}
		});
		btnCancelar.setForeground(Color.WHITE);
		btnCancelar.setFont(new Font("Tahoma", Font.PLAIN, 10));
		btnCancelar.setBackground(new Color(124, 77, 255));
		btnCancelar.setBounds(172, 87, 84, 20);
		painelDialog.add(btnCancelar);
		
		JLabel lblTituloEditar = new JLabel("Editar Exercício");
		lblTituloEditar.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblTituloEditar.setOpaque(true);
		lblTituloEditar.setHorizontalAlignment(SwingConstants.CENTER);
		lblTituloEditar.setForeground(new Color(255, 255, 255));
		lblTituloEditar.setBackground(new Color(124, 77, 255));
		lblTituloEditar.setBounds(0, 0, 300, 25);
		painelDialog.add(lblTituloEditar);

		JLabel lblMenuExercicios = new JLabel("Treinos");
		lblMenuExercicios.setHorizontalAlignment(SwingConstants.CENTER);
		lblMenuExercicios.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblMenuExercicios.setForeground(new Color(255, 255, 255));
		lblMenuExercicios.setBounds(288, 43, 104, 20);
		add(lblMenuExercicios);

		JLabel lblPesquisar = new JLabel("Pesquisar:");
		lblPesquisar.setFont(new Font("Tahoma", Font.ITALIC, 14));
		lblPesquisar.setForeground(new Color(124, 77, 255));
		lblPesquisar.setBounds(10, 73, 75, 30);
		add(lblPesquisar);

		txtBuscar = new JTextField();
		txtBuscar.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		txtBuscar.setCaretColor(Color.WHITE);
		txtBuscar.setToolTipText("Pesquisar Exercicio");
		txtBuscar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		txtBuscar.setForeground(new Color(255, 255, 255));
		txtBuscar.setBackground(new Color(0, 0, 0));
		txtBuscar.setBounds(85, 78, 168, 20);
		txtBuscar.setColumns(10);
		add(txtBuscar);

		txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				filtrarExercicios();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				filtrarExercicios();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				filtrarExercicios();
			}
		});

		JButton btnFiltros = new JButton("Filtros ▼");
		btnFiltros.setBackground(new Color(124, 77, 255));
		btnFiltros.setForeground(new Color(255, 255, 255));
		btnFiltros.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnFiltros.setBounds(344, 77, 104, 22);
		add(btnFiltros);

		btnFiltros.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				popupMenuFiltros.show(btnFiltros, 0, btnFiltros.getHeight());
			}
		});

		popupMenuFiltros = new JPopupMenu();

		JPanel panelFiltros = new JPanel();
		panelFiltros.setForeground(new Color(124, 77, 255));
		panelFiltros.setBackground(new Color(0, 0, 0));
		panelFiltros.setLayout(new BoxLayout(panelFiltros, BoxLayout.Y_AXIS));
		popupMenuFiltros.add(panelFiltros);

		JLabel lblMatricula = new JLabel("Área Muscular:");
		lblMatricula.setBackground(new Color(0, 0, 0));
		lblMatricula.setForeground(new Color(124, 77, 255));
		panelFiltros.add(lblMatricula);

		checkBoxSuperiorA = new JCheckBox("Superior (Anterior)");
		checkBoxSuperiorA.setBackground(new Color(0, 0, 0));
		checkBoxSuperiorA.setForeground(new Color(124, 77, 255));
		panelFiltros.add(checkBoxSuperiorA);

		checkBoxSuperiorP = new JCheckBox("Superior (Posterior)");
		checkBoxSuperiorP.setForeground(new Color(124, 77, 255));
		checkBoxSuperiorP.setBackground(new Color(0, 0, 0));
		panelFiltros.add(checkBoxSuperiorP);

		checkBoxInferior = new JCheckBox("Inferior");
		checkBoxInferior.setForeground(new Color(124, 77, 255));
		checkBoxInferior.setBackground(Color.BLACK);
		panelFiltros.add(checkBoxInferior);

		checkBoxCorpoInteiro = new JCheckBox("Corpo Inteiro");
		checkBoxCorpoInteiro.setForeground(new Color(124, 77, 255));
		checkBoxCorpoInteiro.setBackground(new Color(0, 0, 0));
		panelFiltros.add(checkBoxCorpoInteiro);

		JButton btnAplicarFiltros = new JButton("Aplicar");
		btnAplicarFiltros.setBackground(new Color(0, 0, 0));
		btnAplicarFiltros.setForeground(new Color(124, 77, 255));
		panelFiltros.add(btnAplicarFiltros);

		btnAplicarFiltros.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				aplicarFiltrosSelecionados();
			}
		});

		JButton btnLimparFiltros = new JButton("Limpar Filtros");
		btnLimparFiltros.setBackground(new Color(0, 0, 0));
		btnLimparFiltros.setFont(new Font("Tahoma", Font.ITALIC, 10));
		btnLimparFiltros.setForeground(new Color(124, 77, 255));
		panelFiltros.add(btnLimparFiltros);

		btnLimparFiltros.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				limparFiltros();
			}
		});

		JLabel lblOrdenar = new JLabel("Ordenar:");
		lblOrdenar.setForeground(new Color(124, 77, 255));
		lblOrdenar.setFont(new Font("Tahoma", Font.ITALIC, 14));
		lblOrdenar.setBounds(458, 73, 62, 30);
		add(lblOrdenar);

		JButton btnOrdenar = new JButton("A-Z");
		btnOrdenar.setBorder(new EmptyBorder(0, 0, 0, 0));
		btnOrdenar.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnOrdenar.setBackground(new Color(124, 77, 255));
		btnOrdenar.setForeground(new Color(255, 255, 255));
		btnOrdenar.setBounds(520, 77, 47, 22);
		add(btnOrdenar);

		btnOrdenar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (ordemCrescente) {
					Ordenador.ordenarAZ(exerciciosFiltrados, Exercicio::getNomeExercicio);
					btnOrdenar.setText("A-Z");
				} else {
					Ordenador.ordenarZA(exerciciosFiltrados, Exercicio::getNomeExercicio);
					btnOrdenar.setText("Z-A");
				}
				paginacao.setDados(exerciciosFiltrados);
				paginacao.setPaginaAtual(1);
				spinnerPagina.setValue(1);
				ordemCrescente = !ordemCrescente;
				atualizarTabela();
			}
		});

		JButton btnCadastrar = new JButton("Cadastrar");
		btnCadastrar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				exercicioSelecionado = null;
				dialogEditar.setTitle("Cadastrar Exercício");
			    dialogEditar.setVisible(true);
			    lblTituloEditar.setText("Cadastrar Exercício");
			    txtNomeExercicio.setText("");
			    comboBoxAreaMuscular.setSelectedIndex(0);
			}
		});
		btnCadastrar.setBorder(new EmptyBorder(0, 0, 0, 0));
		btnCadastrar.setForeground(new Color(255, 255, 255));
		btnCadastrar.setBackground(new Color(124, 77, 255));
		btnCadastrar.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnCadastrar.setBounds(577, 78, 93, 21);
		add(btnCadastrar);

		JButton btnEditar = new JButton("Editar");
		btnEditar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int linha = tableExercicios.getSelectedRow();
				if (linha < 0) {
				    JOptionPane.showMessageDialog(TreinosPanel.this,"Selecione um exercício.");
				    return;
				}
				exercicioSelecionado = model.getObjeto(linha);
				lblTituloEditar.setText("Editar Exercício");
				txtNomeExercicio.setText(exercicioSelecionado.getNomeExercicio());
				comboBoxAreaMuscular.setSelectedItem(exercicioSelecionado.getAreaMuscular());
				dialogEditar.setTitle("Editar Exercício");
				dialogEditar.setVisible(true);
			}
		});
		btnEditar.setForeground(new Color(255, 255, 255));
		btnEditar.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnEditar.setBackground(new Color(124, 77, 255));
		btnEditar.setBounds(10, 417, 93, 21);
		add(btnEditar);
		btnEditar.setVisible(false);

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.getViewport().setBackground(new Color(0, 0, 0));
		scrollPane.setOpaque(false);
		scrollPane.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		scrollPane.setBounds(10, 107, 660, 300);
		add(scrollPane);

		JPanel canto = new JPanel();
		canto.setBackground(new Color(124, 77, 255));
		scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);

		tableExercicios = new JTable();
		tableExercicios.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		tableExercicios.setGridColor(new Color(124, 77, 255));
		tableExercicios.setSelectionBackground(new Color(124, 77, 255));
		tableExercicios.setBackground(new Color(0, 0, 0));
		tableExercicios.setForeground(new Color(255, 255, 255));
		tableExercicios.setFont(new Font("Tahoma", Font.PLAIN, 14));
		tableExercicios.setRowHeight(30);
		tableExercicios.getTableHeader().setBorder(null);

		JTableHeader header = tableExercicios.getTableHeader();
		header.setPreferredSize(new Dimension(header.getWidth(), 30));

		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
		headerRenderer.setBackground(new Color(124, 77, 255));
		headerRenderer.setForeground(Color.WHITE);
		headerRenderer.setHorizontalAlignment(JLabel.CENTER);
		headerRenderer.setFont(new Font("Tahoma", Font.BOLD, 14));
		headerRenderer.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(124, 77, 255)));

		for (int i = 0; i < tableExercicios.getColumnCount(); i++) {
			tableExercicios.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
		}
		header.setDefaultRenderer(headerRenderer);
		scrollPane.setViewportView(tableExercicios);

		tableExercicios.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				btnEditar.setVisible(true);
			}
		});
		
		try {
			exercicios = new ExercicioDAO().listarTodos();

		} catch (PersistenciaException e) {
			exercicios = new ArrayList<>();
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
		exerciciosFiltrados = new ArrayList<>(exercicios);
		Ordenador.ordenarAZ(exerciciosFiltrados, Exercicio::getNomeExercicio);
		ordemCrescente = false;
		paginacao = new Paginacao<>(exerciciosFiltrados, exerciciosPorPagina);

		spinnerPagina = new JSpinner(new SpinnerNumberModel(1, 1, paginacao.getTotalPaginas(), 1));
		spinnerPagina.setBorder(null);
		spinnerPagina.setForeground(new Color(0, 0, 0));
		spinnerPagina.setFont(new Font("Tahoma", Font.PLAIN, 14));
		spinnerPagina.setBackground(new Color(0, 0, 0));
		spinnerPagina.setBounds(320, 415, 40, 20);
		add(spinnerPagina);

		JComponent editor = spinnerPagina.getEditor();
		JFormattedTextField txt = ((JSpinner.DefaultEditor) editor).getTextField();
		txt.setBackground(new Color(30, 30, 30));
		txt.setForeground(Color.WHITE);

		spinnerPagina.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				paginacao.setPaginaAtual((Integer) spinnerPagina.getValue());
				atualizarTabela();
			}
		});

		List<ColunaTabela<Exercicio>> colunas = new ArrayList<>();
		colunas.add(new ColunaTabela<>("Exercicio", Exercicio::getNomeExercicio));
		colunas.add(new ColunaTabela<>("Área Muscular", Exercicio::getAreaMuscular));
		model = new TabelaPaginadaModel<>(paginacao.getPagina(), colunas);

		tableExercicios.setModel(model);
		atualizarTabela();
		spinnerPagina.setModel(new SpinnerNumberModel(1, 1, paginacao.getTotalPaginas(), 1));
		
		
	}

	private void aplicarFiltrosSelecionados() {
		List<Exercicio> resultado = new ArrayList<>(exercicios);
		List<AreaMuscular> areaMuscularSelecionada = new ArrayList<>();

		if (checkBoxSuperiorA.isSelected()) {
			areaMuscularSelecionada.add(AreaMuscular.SUPERIOR_ANTERIOR);
		}
		if (checkBoxSuperiorP.isSelected()) {
			areaMuscularSelecionada.add(AreaMuscular.SUPERIOR_POSTERIOR);
		}
		if (checkBoxInferior.isSelected()) {
			areaMuscularSelecionada.add(AreaMuscular.INFERIOR);
		}
		if (checkBoxCorpoInteiro.isSelected()) {
			areaMuscularSelecionada.add(AreaMuscular.CORPO_INTEIRO);
		}

		resultado = Filtro.filtrar(resultado, Exercicio::getAreaMuscular, areaMuscularSelecionada);

		exerciciosFiltrados = resultado;
		Ordenador.ordenarAZ(exerciciosFiltrados, Exercicio::getNomeExercicio);
		paginacao.setDados(exerciciosFiltrados);
		paginacao.setPaginaAtual(1);
		spinnerPagina.setValue(1);
		atualizarTabela();
		popupMenuFiltros.setVisible(false);
	}

	private void limparFiltros() {
		checkBoxSuperiorA.setSelected(false);
		checkBoxSuperiorP.setSelected(false);
		checkBoxInferior.setSelected(false);
		checkBoxCorpoInteiro.setSelected(false);

		aplicarFiltrosSelecionados();
	}

	private void atualizarTabela() {
		if (model == null) {
			return;
		}
		model.setDados(paginacao.getPagina());
		model.fireTableDataChanged();
	}

	private void filtrarExercicios() {
		exerciciosFiltrados = Pesquisador.pesquisar(exercicios, txtBuscar.getText(), Exercicio::getNomeExercicio);
		paginacao.setDados(exerciciosFiltrados);
		paginacao.setPaginaAtual(1);
		spinnerPagina.setValue(1);
		atualizarTabela();
	}
	
	private void atualizarLista() {

	    try {
	        exercicios = new ExercicioDAO().listarTodos();
	        exerciciosFiltrados = new ArrayList<>(exercicios);
	        paginacao = new Paginacao<>(exerciciosFiltrados, exerciciosPorPagina);
	        spinnerPagina.setModel(new SpinnerNumberModel(1, 1, Math.max(1, paginacao.getTotalPaginas()), 1));
	        atualizarTabela();

	    } catch (Exception e) {
	        JOptionPane.showMessageDialog(this, e.getMessage());
	    }
	}
}