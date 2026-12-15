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
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import br.com.liol.entities.RegistroPonto;
import javax.swing.JOptionPane;

import br.com.liol.business.SessaoUsuario;
import br.com.liol.data.RegistroPontoDAO;
import br.com.liol.exceptions.PersistenciaException;
import br.com.liol.utils.ColunaTabela;
import br.com.liol.utils.Paginacao;
import br.com.liol.utils.Pesquisador;
import br.com.liol.utils.TabelaPaginadaModel;

public class PontoPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private MenuBase menuBase;
	private JTable tableRegistroPontos;
	private List<RegistroPonto> registroPontos;
	private List<RegistroPonto> registroPontosFiltrados;
	private Paginacao<RegistroPonto> paginacao;
	private TabelaPaginadaModel<RegistroPonto> model;
	private int registroPontosPorPagina = 10;
	private JTextField txtBuscar;
	private JSpinner spinnerPagina;
	private boolean ordemCrescente = true;
	private JButton btnOrdenar;

	public PontoPanel(MenuBase menuBase) {
		this.menuBase = menuBase;
		setBackground(new Color(0, 0, 0));
		setLayout(null);
		setBounds(10, 10, 680, 483);

		JLabel lblPonto = new JLabel("Registros de Pontos");
		lblPonto.setHorizontalAlignment(SwingConstants.CENTER);
		lblPonto.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblPonto.setForeground(new Color(255, 255, 255));
		lblPonto.setBounds(231, 43, 217, 20);
		add(lblPonto);

		JLabel lblPesquisar = new JLabel("Pesquisar:");
		lblPesquisar.setFont(new Font("Tahoma", Font.ITALIC, 14));
		lblPesquisar.setForeground(new Color(124, 77, 255));
		lblPesquisar.setBounds(10, 71, 75, 30);
		add(lblPesquisar);

		txtBuscar = new JTextField();
		txtBuscar.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		txtBuscar.setCaretColor(Color.WHITE);
		txtBuscar.setToolTipText("Pesquisar por matrícula");
		txtBuscar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		txtBuscar.setForeground(new Color(255, 255, 255));
		txtBuscar.setBackground(new Color(0, 0, 0));
		txtBuscar.setBounds(83, 76, 144, 20);
		txtBuscar.setColumns(10);
		add(txtBuscar);

		txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				filtrarRegistroPontos();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				filtrarRegistroPontos();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				filtrarRegistroPontos();
			}
		});

		JLabel lblOrdenar = new JLabel("Ordenar data:");
		lblOrdenar.setForeground(new Color(124, 77, 255));
		lblOrdenar.setFont(new Font("Tahoma", Font.ITALIC, 14));
		lblOrdenar.setBounds(475, 71, 104, 30);
		add(lblOrdenar);

		btnOrdenar = new JButton("Crescente");
		btnOrdenar.setBorder(new EmptyBorder(0, 0, 0, 0));
		btnOrdenar.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnOrdenar.setBackground(new Color(124, 77, 255));
		btnOrdenar.setForeground(new Color(0, 0, 0));
		btnOrdenar.setBounds(568, 75, 102, 22);
		add(btnOrdenar);

		btnOrdenar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (ordemCrescente) {
					ordenarPorDataAtual();
					btnOrdenar.setText("Crescente");
				} else {
					ordenarPorDataAtual();
					btnOrdenar.setText("Decrescente");
				}
				paginacao.setDados(registroPontosFiltrados);
				paginacao.setPaginaAtual(1);
				spinnerPagina.setValue(1);
				ordemCrescente = !ordemCrescente;
				atualizarTabela();
			}
		});

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.getViewport().setBackground(new Color(0, 0, 0));
		scrollPane.setOpaque(false);
		scrollPane.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		scrollPane.setBounds(10, 107, 660, 300);
		add(scrollPane);

		JPanel canto = new JPanel();
		canto.setBackground(new Color(124, 77, 255));
		scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);

		tableRegistroPontos = new JTable();
		tableRegistroPontos.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		tableRegistroPontos.setGridColor(new Color(124, 77, 255));
		tableRegistroPontos.setSelectionBackground(new Color(124, 77, 255));
		tableRegistroPontos.setBackground(new Color(0, 0, 0));
		tableRegistroPontos.setForeground(new Color(255, 255, 255));
		tableRegistroPontos.setFont(new Font("Tahoma", Font.PLAIN, 14));
		tableRegistroPontos.setRowHeight(30);
		tableRegistroPontos.getTableHeader().setBorder(null);

		JTableHeader header = tableRegistroPontos.getTableHeader();
		header.setPreferredSize(new Dimension(header.getWidth(), 30));

		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
		headerRenderer.setBackground(new Color(124, 77, 255));
		headerRenderer.setForeground(Color.WHITE);
		headerRenderer.setHorizontalAlignment(JLabel.CENTER);
		headerRenderer.setFont(new Font("Tahoma", Font.BOLD, 14));
		headerRenderer.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(124, 77, 255)));

		for (int i = 0; i < tableRegistroPontos.getColumnCount(); i++) {
			tableRegistroPontos.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
		}
		header.setDefaultRenderer(headerRenderer);
		scrollPane.setViewportView(tableRegistroPontos);

		tableRegistroPontos.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int linha = tableRegistroPontos.getSelectedRow();
				if (linha >= 0) {
					RegistroPonto registroPonto = model.getObjeto(linha);
					menuBase.mostrarPainelTelaCheia(new MeusPontosPanel(menuBase, registroPonto));
				}
			}
		});

		try {
			registroPontos = new RegistroPontoDAO().listarTodos();
		} catch (PersistenciaException e) {
			registroPontos = new ArrayList<>();
			JOptionPane.showMessageDialog(this, "Erro ao carregar registros de ponto: " + e.getMessage(),
					"Erro", JOptionPane.ERROR_MESSAGE);
		}

		registroPontosFiltrados = new ArrayList<>(registroPontos);
		ordenarPorDataAtual();
		ordemCrescente = false;
		paginacao = new Paginacao<>(registroPontosFiltrados, registroPontosPorPagina);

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

		List<ColunaTabela<RegistroPonto>> colunas = new ArrayList<>();
		colunas.add(new ColunaTabela<>("Matrícula", RegistroPonto::getMatriculaFunc));
		colunas.add(new ColunaTabela<>("Data", RegistroPonto::getDataRegistro));
		colunas.add(new ColunaTabela<>("Entrada", RegistroPonto::getHoraEntrada));
		colunas.add(new ColunaTabela<>("Intervalo", RegistroPonto::getHoraIntervalo));
		colunas.add(new ColunaTabela<>("Retorno", RegistroPonto::getHoraRetorno));
		colunas.add(new ColunaTabela<>("Saída", RegistroPonto::getHoraSaida));
		model = new TabelaPaginadaModel<>(paginacao.getPagina(), colunas);

		tableRegistroPontos.setModel(model);
		atualizarTabela();
		spinnerPagina.setModel(new SpinnerNumberModel(1, 1, paginacao.getTotalPaginas(), 1));
		
		JButton btnBaterPonto = new JButton("Registrar meu ponto");
		btnBaterPonto.setBorder(null);
		btnBaterPonto.setBackground(new Color(128, 0, 255));
		btnBaterPonto.setForeground(new Color(255, 255, 255));
		btnBaterPonto.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnBaterPonto.setBounds(256, 443, 168, 30);
		add(btnBaterPonto);
		
		btnBaterPonto.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				RegistroPonto registro = new RegistroPonto();

		        registro.setMatriculaFunc(
		            SessaoUsuario.getFuncionario().getMatriculaFunc()
		        );

		        menuBase.mostrarPainelTelaCheia(
		            new MeusPontosPanel(menuBase, registro)
		        );
			}
		});
	}

	private void atualizarTabela() {
		if (model == null) {
			return;
		}
		model.setDados(paginacao.getPagina());
		model.fireTableDataChanged();
	}

	private void filtrarRegistroPontos() {
		registroPontosFiltrados = Pesquisador.pesquisar(registroPontos, txtBuscar.getText(), RegistroPonto::getMatriculaFunc);
		paginacao.setDados(registroPontosFiltrados);
		paginacao.setPaginaAtual(1);
		spinnerPagina.setValue(1);
		atualizarTabela();
	}

	private void ordenarPorDataAtual() {
		if (ordemCrescente) {
			registroPontosFiltrados.sort((a, b) -> b.getDataRegistro().compareTo(a.getDataRegistro()));
		} else {
			registroPontosFiltrados.sort((a, b) -> a.getDataRegistro().compareTo(b.getDataRegistro()));
		}
	}
}