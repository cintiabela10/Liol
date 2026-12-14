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

import br.com.liol.business.AlunoBO;
import br.com.liol.entities.Aluno;
import br.com.liol.entities.enums.Objetivo;
import br.com.liol.entities.enums.StatusMatricula;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.utils.ColunaTabela;
import br.com.liol.utils.Filtro;
import br.com.liol.utils.Ordenador;
import br.com.liol.utils.Paginacao;
import br.com.liol.utils.Pesquisador;
import br.com.liol.utils.TabelaPaginadaModel;

public class MenuAlunosPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private MenuBase menuBase;
	private JTable tableAlunos;
	private List<Aluno> alunos;
	private List<Aluno> alunosFiltrados;
	private Paginacao<Aluno> paginacao;
	private TabelaPaginadaModel<Aluno> model;
	private int alunosPorPagina = 10;
	private JTextField txtBuscar;
	private JSpinner spinnerPagina;
	private boolean ordemCrescente = true;
	private JPopupMenu popupMenuFiltros;

	private JCheckBox checkBoxAtiva;
	private JCheckBox checkBoxExpirada;
	private JCheckBox checkBoxCancelada;
	private JCheckBox checkBoxHipertrofia;
	private JCheckBox checkBoxEmagrecimento;
	private JCheckBox checkBoxCondicionamento;

	public MenuAlunosPanel(MenuBase menuBase) {
		this.menuBase = menuBase;
		setBackground(new Color(0, 0, 0));
		setLayout(null);
		setBounds(10, 10, 680, 483);

		JLabel lblMenuAlunos = new JLabel("Menu Alunos");
		lblMenuAlunos.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblMenuAlunos.setForeground(new Color(255, 255, 255));
		lblMenuAlunos.setBounds(288, 37, 104, 20);
		add(lblMenuAlunos);

		JLabel lblPesquisar = new JLabel("Pesquisar:");
		lblPesquisar.setFont(new Font("Tahoma", Font.ITALIC, 14));
		lblPesquisar.setForeground(new Color(124, 77, 255));
		lblPesquisar.setBounds(10, 73, 75, 30);
		add(lblPesquisar);

		txtBuscar = new JTextField();
		txtBuscar.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		txtBuscar.setCaretColor(Color.WHITE);
		txtBuscar.setToolTipText("Pesquisar Aluno (Nome ou CPF)");
		txtBuscar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		txtBuscar.setForeground(new Color(255, 255, 255));
		txtBuscar.setBackground(new Color(0, 0, 0));
		txtBuscar.setBounds(85, 78, 168, 20);
		txtBuscar.setColumns(10);
		add(txtBuscar);

		txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				filtrarAlunos();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				filtrarAlunos();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				filtrarAlunos();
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

		JLabel lblMatricula = new JLabel("Matrícula:");
		lblMatricula.setBackground(new Color(0, 0, 0));
		lblMatricula.setForeground(new Color(124, 77, 255));
		panelFiltros.add(lblMatricula);

		checkBoxAtiva = new JCheckBox("Ativa");
		checkBoxAtiva.setBackground(new Color(0, 0, 0));
		checkBoxAtiva.setForeground(new Color(124, 77, 255));
		panelFiltros.add(checkBoxAtiva);

		checkBoxExpirada = new JCheckBox("Expirada");
		checkBoxExpirada.setForeground(new Color(124, 77, 255));
		checkBoxExpirada.setBackground(new Color(0, 0, 0));
		panelFiltros.add(checkBoxExpirada);

		checkBoxCancelada = new JCheckBox("Cancelada");
		checkBoxCancelada.setForeground(new Color(124, 77, 255));
		checkBoxCancelada.setBackground(Color.BLACK);
		panelFiltros.add(checkBoxCancelada);

		JLabel lblObjetivo = new JLabel("Objetivo:");
		lblObjetivo.setBackground(new Color(0, 0, 0));
		lblObjetivo.setForeground(new Color(124, 77, 255));
		panelFiltros.add(lblObjetivo);

		checkBoxHipertrofia = new JCheckBox("Hipertrofia");
		checkBoxHipertrofia.setForeground(new Color(124, 77, 255));
		checkBoxHipertrofia.setBackground(new Color(0, 0, 0));
		panelFiltros.add(checkBoxHipertrofia);

		checkBoxEmagrecimento = new JCheckBox("Emagrecimento");
		checkBoxEmagrecimento.setForeground(new Color(124, 77, 255));
		checkBoxEmagrecimento.setBackground(Color.BLACK);
		panelFiltros.add(checkBoxEmagrecimento);

		checkBoxCondicionamento = new JCheckBox("Condicionamento");
		checkBoxCondicionamento.setForeground(new Color(124, 77, 255));
		checkBoxCondicionamento.setBackground(Color.BLACK);
		panelFiltros.add(checkBoxCondicionamento);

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
					Ordenador.ordenarAZ(alunosFiltrados, Aluno::getNomeCompleto);
					btnOrdenar.setText("A-Z");
				} else {
					Ordenador.ordenarZA(alunosFiltrados, Aluno::getNomeCompleto);
					btnOrdenar.setText("Z-A");
				}
				paginacao.setDados(alunosFiltrados);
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

		btnCadastrar.addActionListener(e -> menuBase.mostrarPainelTelaCheia(new PerfilAlunoPanel(menuBase, null)));

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.getViewport().setBackground(new Color(0, 0, 0));
		scrollPane.setOpaque(false);
		scrollPane.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		scrollPane.setBounds(10, 107, 660, 300);
		add(scrollPane);

		JPanel canto = new JPanel();
		canto.setBackground(new Color(124, 77, 255));
		scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);

		tableAlunos = new JTable();
		tableAlunos.setToolTipText("Clique no nome do aluno para ver seu perfil.");
		tableAlunos.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		tableAlunos.setGridColor(new Color(124, 77, 255));
		tableAlunos.setSelectionBackground(new Color(124, 77, 255));
		tableAlunos.setBackground(new Color(0, 0, 0));
		tableAlunos.setForeground(new Color(255, 255, 255));
		tableAlunos.setFont(new Font("Tahoma", Font.PLAIN, 14));
		tableAlunos.setRowHeight(30);
		tableAlunos.getTableHeader().setBorder(null);

		JTableHeader header = tableAlunos.getTableHeader();
		header.setPreferredSize(new Dimension(header.getWidth(), 30));

		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
		headerRenderer.setBackground(new Color(124, 77, 255));
		headerRenderer.setForeground(Color.WHITE);
		headerRenderer.setHorizontalAlignment(JLabel.CENTER);
		headerRenderer.setFont(new Font("Tahoma", Font.BOLD, 14));
		headerRenderer.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(124, 77, 255)));

		for (int i = 0; i < tableAlunos.getColumnCount(); i++) {
			tableAlunos.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
		}
		header.setDefaultRenderer(headerRenderer);
		scrollPane.setViewportView(tableAlunos);

		tableAlunos.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int linha = tableAlunos.getSelectedRow();
				if (linha >= 0) {
					Aluno aluno = model.getObjeto(linha);
					menuBase.mostrarPainelTelaCheia(new PerfilAlunoPanel(menuBase, aluno));
				}
			}
		});

		try {
			alunos = new AlunoBO().listarTodos();
		} catch (NegocioException e) {
			alunos = new ArrayList<>();
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
		alunosFiltrados = new ArrayList<>(alunos);
		Ordenador.ordenarAZ(alunosFiltrados, Aluno::getNomeCompleto);
		ordemCrescente = false;
		paginacao = new Paginacao<>(alunosFiltrados, alunosPorPagina);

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

		List<ColunaTabela<Aluno>> colunas = new ArrayList<>();
		colunas.add(new ColunaTabela<>("Nome Completo", Aluno::getNomeCompleto));
		colunas.add(new ColunaTabela<>("CPF", Aluno::getCpf));
		colunas.add(new ColunaTabela<>("Status de Matrícula", Aluno::getMatricula));
		colunas.add(new ColunaTabela<>("Objetivo", Aluno::getObjetivo));
		model = new TabelaPaginadaModel<>(paginacao.getPagina(), colunas);

		tableAlunos.setModel(model);
		atualizarTabela();
		spinnerPagina.setModel(new SpinnerNumberModel(1, 1, paginacao.getTotalPaginas(), 1));
	}

	private void aplicarFiltrosSelecionados() {
		List<Aluno> resultado = new ArrayList<>(alunos);
		List<StatusMatricula> matriculasSelecionadas = new ArrayList<>();

		if (checkBoxAtiva.isSelected()) {
			matriculasSelecionadas.add(StatusMatricula.ATIVA);
		}
		if (checkBoxExpirada.isSelected()) {
			matriculasSelecionadas.add(StatusMatricula.EXPIRADA);
		}
		if (checkBoxCancelada.isSelected()) {
			matriculasSelecionadas.add(StatusMatricula.CANCELADA);
		}

		resultado = Filtro.filtrar(resultado, Aluno::getMatricula, matriculasSelecionadas);

		List<Objetivo> objetivosSelecionados = new ArrayList<>();

		if (checkBoxHipertrofia.isSelected()) {
			objetivosSelecionados.add(Objetivo.HIPERTROFIA);
		}
		if (checkBoxEmagrecimento.isSelected()) {
			objetivosSelecionados.add(Objetivo.EMAGRECIMENTO);
		}
		if (checkBoxCondicionamento.isSelected()) {
			objetivosSelecionados.add(Objetivo.CONDICIONAMENTO);
		}

		resultado = Filtro.filtrar(resultado, Aluno::getObjetivo, objetivosSelecionados);
		alunosFiltrados = resultado;
		Ordenador.ordenarAZ(alunosFiltrados, Aluno::getNomeCompleto);
		paginacao.setDados(alunosFiltrados);
		paginacao.setPaginaAtual(1);
		spinnerPagina.setValue(1);
		atualizarTabela();
		popupMenuFiltros.setVisible(false);
	}

	private void limparFiltros() {
		checkBoxAtiva.setSelected(false);
		checkBoxExpirada.setSelected(false);
		checkBoxCancelada.setSelected(false);
		checkBoxHipertrofia.setSelected(false);
		checkBoxEmagrecimento.setSelected(false);
		checkBoxCondicionamento.setSelected(false);

		aplicarFiltrosSelecionados();
	}

	private void atualizarTabela() {
		if (model == null) {
			return;
		}
		model.setDados(paginacao.getPagina());
		model.fireTableDataChanged();
	}

	private void filtrarAlunos() {
		alunosFiltrados = Pesquisador.pesquisar(alunos, txtBuscar.getText(), Aluno::getNomeCompleto, aluno -> aluno.getCpf().replace(".", "").replace("-", ""));
		paginacao.setDados(alunosFiltrados);
		paginacao.setPaginaAtual(1);
		spinnerPagina.setValue(1);
		atualizarTabela();
	}
}