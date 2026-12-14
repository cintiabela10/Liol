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
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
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

import br.com.liol.business.FuncionarioBO;
import br.com.liol.entities.Funcionario;
import br.com.liol.entities.enums.Cargo;
import br.com.liol.entities.enums.StatusFuncionario;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.utils.ColunaTabela;
import br.com.liol.utils.Filtro;
import br.com.liol.utils.Ordenador;
import br.com.liol.utils.Paginacao;
import br.com.liol.utils.Pesquisador;
import br.com.liol.utils.TabelaPaginadaModel;

public class MenuFuncionariosPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private MenuBase menuBase;
	private JTable tableFuncionarios;
	private List<Funcionario> funcionarios;
	private List<Funcionario> funcionariosFiltrados;
	private Paginacao<Funcionario> paginacao;
	private TabelaPaginadaModel<Funcionario> model;
	private int funcionariosPorPagina = 10;
	private JTextField txtBuscar;
	private JSpinner spinnerPagina;
	private boolean ordemCrescente = true;
	private JPopupMenu popupMenuFiltros;

	private JCheckBox checkBoxAtivo;
	private JCheckBox checkBoxFerias;
	private JCheckBox checkBoxLicenca;
	private JCheckBox checkBoxInstrutor;
	private JCheckBox checkBoxRecepcionista;
	private JCheckBox checkBoxGerente;

	public MenuFuncionariosPanel(MenuBase menuBase) {
		this.menuBase = menuBase;
		setBackground(new Color(0, 0, 0));
		setLayout(null);
		setBounds(10, 10, 680, 483);

		JLabel lblMenuFuncionarios = new JLabel("Menu Funcionários");
		lblMenuFuncionarios.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblMenuFuncionarios.setForeground(new Color(255, 255, 255));
		lblMenuFuncionarios.setBounds(260, 43, 159, 20);
		add(lblMenuFuncionarios);

		JLabel lblPesquisar = new JLabel("Pesquisar:");
		lblPesquisar.setFont(new Font("Tahoma", Font.ITALIC, 14));
		lblPesquisar.setForeground(new Color(124, 77, 255));
		lblPesquisar.setBounds(10, 73, 75, 30);
		add(lblPesquisar);

		txtBuscar = new JTextField();
		txtBuscar.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		txtBuscar.setCaretColor(Color.WHITE);
		txtBuscar.setToolTipText("Pesquisar Funcionário (Nome ou CPF)");
		txtBuscar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		txtBuscar.setForeground(new Color(255, 255, 255));
		txtBuscar.setBackground(new Color(0, 0, 0));
		txtBuscar.setBounds(85, 78, 168, 20);
		txtBuscar.setColumns(10);
		add(txtBuscar);

		txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				filtrarFuncionarios();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				filtrarFuncionarios();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				filtrarFuncionarios();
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

		JLabel lblStatus = new JLabel("Status:");
		lblStatus.setBackground(new Color(0, 0, 0));
		lblStatus.setForeground(new Color(124, 77, 255));
		panelFiltros.add(lblStatus);

		checkBoxAtivo = new JCheckBox("Ativo");
		checkBoxAtivo.setBackground(new Color(0, 0, 0));
		checkBoxAtivo.setForeground(new Color(124, 77, 255));
		panelFiltros.add(checkBoxAtivo);

		checkBoxFerias = new JCheckBox("Férias");
		checkBoxFerias.setForeground(new Color(124, 77, 255));
		checkBoxFerias.setBackground(new Color(0, 0, 0));
		panelFiltros.add(checkBoxFerias);

		checkBoxLicenca = new JCheckBox("Licença");
		checkBoxLicenca.setForeground(new Color(124, 77, 255));
		checkBoxLicenca.setBackground(Color.BLACK);
		panelFiltros.add(checkBoxLicenca);

		JLabel lblCargo = new JLabel("Cargo:");
		lblCargo.setBackground(new Color(0, 0, 0));
		lblCargo.setForeground(new Color(124, 77, 255));
		panelFiltros.add(lblCargo);

		checkBoxInstrutor = new JCheckBox("Instrutor");
		checkBoxInstrutor.setForeground(new Color(124, 77, 255));
		checkBoxInstrutor.setBackground(new Color(0, 0, 0));
		panelFiltros.add(checkBoxInstrutor);

		checkBoxRecepcionista = new JCheckBox("Recepcionista");
		checkBoxRecepcionista.setForeground(new Color(124, 77, 255));
		checkBoxRecepcionista.setBackground(Color.BLACK);
		panelFiltros.add(checkBoxRecepcionista);

		checkBoxGerente = new JCheckBox("Gerente");
		checkBoxGerente.setForeground(new Color(124, 77, 255));
		checkBoxGerente.setBackground(Color.BLACK);
		panelFiltros.add(checkBoxGerente);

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
					Ordenador.ordenarAZ(funcionariosFiltrados, Funcionario::getNomeCompleto);
					btnOrdenar.setText("A-Z");
				} else {
					Ordenador.ordenarZA(funcionariosFiltrados, Funcionario::getNomeCompleto);
					btnOrdenar.setText("Z-A");
				}
				paginacao.setDados(funcionariosFiltrados);
				paginacao.setPaginaAtual(1);
				spinnerPagina.setValue(1);
				ordemCrescente = !ordemCrescente;
				atualizarTabela();
			}
		});

		JButton btnCadastrar = new JButton("Cadastrar");
		btnCadastrar.setBorder(new EmptyBorder(0, 0, 0, 0));
		btnCadastrar.setForeground(new Color(255, 255, 255));
		btnCadastrar.setBackground(new Color(124, 77, 255));
		btnCadastrar.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnCadastrar.setBounds(577, 78, 93, 21);
		add(btnCadastrar);

		btnCadastrar.addActionListener(e -> menuBase.mostrarPainelTelaCheia(new PerfilFuncionarioPanel(menuBase, null)));

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.getViewport().setBackground(new Color(0, 0, 0));
		scrollPane.setOpaque(false);
		scrollPane.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		scrollPane.setBounds(10, 107, 660, 300);
		add(scrollPane);

		JPanel canto = new JPanel();
		canto.setBackground(new Color(124, 77, 255));
		scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);

		tableFuncionarios = new JTable();
		tableFuncionarios.setToolTipText("Clique no nome do funcionário para ver seu perfil.");
		tableFuncionarios.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		tableFuncionarios.setGridColor(new Color(124, 77, 255));
		tableFuncionarios.setSelectionBackground(new Color(124, 77, 255));
		tableFuncionarios.setBackground(new Color(0, 0, 0));
		tableFuncionarios.setForeground(new Color(255, 255, 255));
		tableFuncionarios.setFont(new Font("Tahoma", Font.PLAIN, 14));
		tableFuncionarios.setRowHeight(30);
		tableFuncionarios.getTableHeader().setBorder(null);

		JTableHeader header = tableFuncionarios.getTableHeader();
		header.setPreferredSize(new Dimension(header.getWidth(), 30));

		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
		headerRenderer.setBackground(new Color(124, 77, 255));
		headerRenderer.setForeground(Color.WHITE);
		headerRenderer.setHorizontalAlignment(JLabel.CENTER);
		headerRenderer.setFont(new Font("Tahoma", Font.BOLD, 14));
		headerRenderer.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(124, 77, 255)));

		for (int i = 0; i < tableFuncionarios.getColumnCount(); i++) {
			tableFuncionarios.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
		}
		header.setDefaultRenderer(headerRenderer);
		scrollPane.setViewportView(tableFuncionarios);

		tableFuncionarios.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int linha = tableFuncionarios.getSelectedRow();
				if (linha >= 0) {
					Funcionario funcionario = model.getObjeto(linha);
					menuBase.mostrarPainelTelaCheia(new PerfilFuncionarioPanel(menuBase, funcionario));
				}
			}
		});

		try {
			funcionarios = new FuncionarioBO().listarTodos();
		} catch (NegocioException e) {
			funcionarios = new ArrayList<>();
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
		funcionariosFiltrados = new ArrayList<>(funcionarios);
		Ordenador.ordenarAZ(funcionariosFiltrados, Funcionario::getNomeCompleto);
		ordemCrescente = false;
		paginacao = new Paginacao<>(funcionariosFiltrados, funcionariosPorPagina);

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

		List<ColunaTabela<Funcionario>> colunas = new ArrayList<>();
		colunas.add(new ColunaTabela<>("Nome Completo", Funcionario::getNomeCompleto));
		colunas.add(new ColunaTabela<>("CPF", Funcionario::getCpf));
		colunas.add(new ColunaTabela<>("Cargo", Funcionario::getCargo));
		colunas.add(new ColunaTabela<>("Status", Funcionario::getStatusFuncionario));
		model = new TabelaPaginadaModel<>(paginacao.getPagina(), colunas);

		tableFuncionarios.setModel(model);
		atualizarTabela();
		spinnerPagina.setModel(new SpinnerNumberModel(1, 1, paginacao.getTotalPaginas(), 1));
	}

	private void aplicarFiltrosSelecionados() {
		List<Funcionario> resultado = new ArrayList<>(funcionarios);
		List<StatusFuncionario> statusSelecionados = new ArrayList<>();

		if (checkBoxAtivo.isSelected()) {
			statusSelecionados.add(StatusFuncionario.ATIVO);
		}
		if (checkBoxFerias.isSelected()) {
			statusSelecionados.add(StatusFuncionario.FERIAS);
		}
		if (checkBoxLicenca.isSelected()) {
			statusSelecionados.add(StatusFuncionario.LICENCA);
		}

		resultado = Filtro.filtrar(resultado, Funcionario::getStatusFuncionario, statusSelecionados);

		List<Cargo> cargosSelecionados = new ArrayList<>();

		if (checkBoxInstrutor.isSelected()) {
			cargosSelecionados.add(Cargo.INSTRUTOR);
		}
		if (checkBoxRecepcionista.isSelected()) {
			cargosSelecionados.add(Cargo.RECEPCIONISTA);
		}
		if (checkBoxGerente.isSelected()) {
			cargosSelecionados.add(Cargo.GERENTE);
		}

		resultado = Filtro.filtrar(resultado, Funcionario::getCargo, cargosSelecionados);
		funcionariosFiltrados = resultado;
		Ordenador.ordenarAZ(funcionariosFiltrados, Funcionario::getNomeCompleto);
		paginacao.setDados(funcionariosFiltrados);
		paginacao.setPaginaAtual(1);
		spinnerPagina.setValue(1);
		atualizarTabela();
		popupMenuFiltros.setVisible(false);
	}

	private void limparFiltros() {
		checkBoxAtivo.setSelected(false);
		checkBoxFerias.setSelected(false);
		checkBoxLicenca.setSelected(false);
		checkBoxInstrutor.setSelected(false);
		checkBoxRecepcionista.setSelected(false);
		checkBoxGerente.setSelected(false);

		aplicarFiltrosSelecionados();
	}

	private void atualizarTabela() {
		if (model == null) {
			return;
		}
		model.setDados(paginacao.getPagina());
		model.fireTableDataChanged();
	}

	private void filtrarFuncionarios() {
		funcionariosFiltrados = Pesquisador.pesquisar(funcionarios, txtBuscar.getText(), Funcionario::getNomeCompleto, funcionario -> funcionario.getCpf().replace(".", "").replace("-", ""));
		paginacao.setDados(funcionariosFiltrados);
		paginacao.setPaginaAtual(1);
		spinnerPagina.setValue(1);
		atualizarTabela();
	}
}