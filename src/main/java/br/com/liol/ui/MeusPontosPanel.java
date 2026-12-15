package br.com.liol.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import br.com.liol.business.SessaoUsuario;
import br.com.liol.data.RegistroPontoDAO;
import br.com.liol.entities.RegistroPonto;
import br.com.liol.entities.enums.Cargo;
import br.com.liol.exceptions.PersistenciaException;
import br.com.liol.utils.ColunaTabela;
import br.com.liol.utils.Paginacao;
import br.com.liol.utils.TabelaPaginadaModel;

public class MeusPontosPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

	private TelaLogin telaLogin;
	private JTable tabelaRegistroPontos;
	private List<RegistroPonto> registroPontos;
	private Paginacao<RegistroPonto> paginacao;
	private TabelaPaginadaModel<RegistroPonto> model;
	private JSpinner spinnerPagina;
	private JLabel lblTitulo;
	private JButton btnRegistrarPonto;
	private MenuBase menuBase;
	private RegistroPonto registroPonto;

	public MeusPontosPanel() {
		setBounds(new Rectangle(0, 0, 910, 483));
		setBackground(new Color(0, 0, 0));
		setLayout(null);
		
		spinnerPagina = new JSpinner(new SpinnerNumberModel(1, 1, 1, 1));
		spinnerPagina.setBorder(null);
		spinnerPagina.setForeground(new Color(0, 0, 0));
		spinnerPagina.setFont(new Font("Tahoma", Font.PLAIN, 14));
		spinnerPagina.setBackground(new Color(0, 0, 0));
		spinnerPagina.setBounds(435, 450, 40, 20);
		add(spinnerPagina);
		
				JComponent editor = spinnerPagina.getEditor();
				
						spinnerPagina.addChangeListener(new ChangeListener() {
							public void stateChanged(ChangeEvent e) {
								paginacao.setPaginaAtual((Integer) spinnerPagina.getValue());
								atualizarTabela();
							}
						});

		lblTitulo = new JLabel("Meus pontos");
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitulo.setForeground(new Color(255, 255, 255));
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblTitulo.setBounds(305, 30, 300, 35);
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
				if (menuBase != null) {
					if (ehGerente()) {
						menuBase.mostrarPainel(new PontoPanel(menuBase));
					} else {
						menuBase.mostrarPainel(new HomePanel());
					}
				}
			}
		});

		btnRegistrarPonto = new JButton("Registrar Ponto");
		btnRegistrarPonto.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		btnRegistrarPonto.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnRegistrarPonto.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnRegistrarPonto.setForeground(Color.WHITE);
		btnRegistrarPonto.setBackground(new Color(124, 77, 255));
		btnRegistrarPonto.setFocusPainted(false);
		btnRegistrarPonto.setBounds(700, 25, 180, 38);
		btnRegistrarPonto.setVisible(false);
		add(btnRegistrarPonto);

		btnRegistrarPonto.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				registrarPontoHoje();
			}
		});

		JPanel painelMoldura = new JPanel();
		painelMoldura.setBackground(Color.BLACK);
		painelMoldura.setLayout(null);
		painelMoldura.setBounds(80, 95, 800, 365);
		add(painelMoldura);

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.getViewport().setBackground(new Color(0, 0, 0));
		scrollPane.setOpaque(false);
		scrollPane.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		scrollPane.setBounds(15, 15, 770, 330);
		painelMoldura.add(scrollPane);
		
		JPanel canto = new JPanel();
		canto.setBackground(new Color(124, 77, 255));
		scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);

		tabelaRegistroPontos = new JTable();
		tabelaRegistroPontos.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		tabelaRegistroPontos.setGridColor(new Color(124, 77, 255));
		tabelaRegistroPontos.setSelectionBackground(new Color(124, 77, 255));
		tabelaRegistroPontos.setBackground(new Color(0, 0, 0));
		tabelaRegistroPontos.setForeground(new Color(255, 255, 255));
		tabelaRegistroPontos.setFont(new Font("Tahoma", Font.PLAIN, 14));
		tabelaRegistroPontos.setRowHeight(30);
		tabelaRegistroPontos.getTableHeader().setBorder(null);

		JTableHeader header = tabelaRegistroPontos.getTableHeader();
		header.setPreferredSize(new Dimension(header.getWidth(), 30));
		
		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
		headerRenderer.setBackground(new Color(124, 77, 255));
		headerRenderer.setForeground(Color.WHITE);
		headerRenderer.setHorizontalAlignment(JLabel.CENTER);
		headerRenderer.setFont(new Font("Tahoma", Font.BOLD, 14));
		headerRenderer.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(124, 77, 255)));

		for (int i = 0; i < tabelaRegistroPontos.getColumnCount(); i++) {
			tabelaRegistroPontos.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
		}
		header.setDefaultRenderer(headerRenderer);
		scrollPane.setViewportView(tabelaRegistroPontos);
		JFormattedTextField txt = ((JSpinner.DefaultEditor) editor).getTextField();
		txt.setBackground(new Color(30, 30, 30));
		txt.setForeground(Color.WHITE);
	}

	public MeusPontosPanel(TelaLogin telaLogin) {
		this();
		this.telaLogin = telaLogin;
		configurarVisibilidadeBotaoRegistro();
		carregarPontos();
	}

	public MeusPontosPanel(MenuBase menuBase, RegistroPonto registroPonto) {
		this();
		this.menuBase = menuBase;
		this.registroPonto = registroPonto;
		configurarVisibilidadeBotaoRegistro();
		carregarPontos();
	}

	private boolean ehGerente() {
		return SessaoUsuario.estaLogado()&& SessaoUsuario.getFuncionario() != null && SessaoUsuario.getFuncionario().getCargo() == Cargo.GERENTE;
	}

	private void configurarVisibilidadeBotaoRegistro() {
	    String matriculaLogada = SessaoUsuario.getFuncionario().getMatriculaFunc();
	    String matriculaTela = resolverMatricula();
	    btnRegistrarPonto.setVisible(matriculaLogada != null && matriculaLogada.equals(matriculaTela));
	}

	private void registrarPontoHoje() {
		String matricula = resolverMatricula();
		if (matricula == null || matricula.isBlank()) {
			JOptionPane.showMessageDialog(this, "Nenhum funcionário logado para registrar ponto.", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}

		LocalDate hoje = LocalDate.now();
		LocalTime agora = LocalTime.now().withSecond(0).withNano(0);
		RegistroPontoDAO dao = new RegistroPontoDAO();

		try {
			RegistroPonto pontoHoje = dao.buscarPorFuncionarioEData(matricula, hoje);
			String tipoRegistrado;

			if (pontoHoje == null) {
				pontoHoje = new RegistroPonto();
				pontoHoje.setMatriculaFunc(matricula);
				pontoHoje.setDataRegistro(hoje);
				pontoHoje.setHoraEntrada(agora);
				dao.inserir(pontoHoje);
				tipoRegistrado = "Entrada";
			} else if (pontoHoje.getHoraEntrada() == null) {
				pontoHoje.setHoraEntrada(agora);
				dao.atualizar(pontoHoje);
				tipoRegistrado = "Entrada";
			} else if (pontoHoje.getHoraIntervalo() == null) {
				pontoHoje.setHoraIntervalo(agora);
				dao.atualizar(pontoHoje);
				tipoRegistrado = "Intervalo";
			} else if (pontoHoje.getHoraRetorno() == null) {
				pontoHoje.setHoraRetorno(agora);
				dao.atualizar(pontoHoje);
				tipoRegistrado = "Retorno";
			} else if (pontoHoje.getHoraSaida() == null) {
				pontoHoje.setHoraSaida(agora);
				dao.atualizar(pontoHoje);
				tipoRegistrado = "Saída";
			} else {
				JOptionPane.showMessageDialog(this, "Todos os pontos de hoje já foram registrados!", "Ponto Completo", JOptionPane.INFORMATION_MESSAGE);
				return;
			}

			JOptionPane.showMessageDialog(this, tipoRegistrado + " registrada às " + agora.format(FORMATO_HORA) + ".", "Ponto Registrado", JOptionPane.INFORMATION_MESSAGE);
			carregarPontos();

		} catch (PersistenciaException e) {
			JOptionPane.showMessageDialog(this, "Erro ao registrar ponto: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void atualizarTextoBotaoRegistro(List<RegistroPonto> pontos) {
		if (!btnRegistrarPonto.isVisible()) {
			return;
		}

		LocalDate hoje = LocalDate.now();
		RegistroPonto pontoHoje = null;
		for (RegistroPonto pontoAtual : pontos) {
			if (hoje.equals(pontoAtual.getDataRegistro())) {
				pontoHoje = pontoAtual;
				break;
			}
		}

		if (pontoHoje == null || pontoHoje.getHoraEntrada() == null) {
			btnRegistrarPonto.setText("Registrar Entrada");
			btnRegistrarPonto.setEnabled(true);
		} else if (pontoHoje.getHoraIntervalo() == null) {
			btnRegistrarPonto.setText("Registrar Intervalo");
			btnRegistrarPonto.setEnabled(true);
		} else if (pontoHoje.getHoraRetorno() == null) {
			btnRegistrarPonto.setText("Registrar Retorno");
			btnRegistrarPonto.setEnabled(true);
		} else if (pontoHoje.getHoraSaida() == null) {
			btnRegistrarPonto.setText("Registrar Saída");
			btnRegistrarPonto.setEnabled(true);
		} else {
			btnRegistrarPonto.setText("Ponto Concluído");
			btnRegistrarPonto.setEnabled(false);
		}
	}

	private void carregarPontos() {
	    String matricula = resolverMatricula();
	    if (matricula == null) {
	        return;
	    }

	    try {
	        RegistroPontoDAO dao = new RegistroPontoDAO();
	        registroPontos = dao.listarPorFuncionario(matricula);
	        atualizarTextoBotaoRegistro(registroPontos);
	        
	        List<ColunaTabela<RegistroPonto>> colunas = new ArrayList<>();
	        colunas.add(new ColunaTabela<>("Data",RegistroPonto::getDataRegistro));
	        colunas.add(new ColunaTabela<>("Entrada",RegistroPonto::getHoraEntrada));
	        colunas.add(new ColunaTabela<>("Intervalo",RegistroPonto::getHoraIntervalo));
	        colunas.add(new ColunaTabela<>("Retorno", RegistroPonto::getHoraRetorno));
	        colunas.add(new ColunaTabela<>("Saída", RegistroPonto::getHoraSaida));
	        paginacao = new Paginacao<>(registroPontos, 15);
	        model = new TabelaPaginadaModel<>(paginacao.getPagina(), colunas);
	        
	        tabelaRegistroPontos.setModel(model);
	        atualizarTabela();
	        spinnerPagina.setModel(new SpinnerNumberModel(1, 1, paginacao.getTotalPaginas(), 1));
	        

	    } catch (PersistenciaException e) {
	        JOptionPane.showMessageDialog(this, e.getMessage());
	    }
	}
	
	private void atualizarTabela() {
	    if (model == null) {
	        return;
	    }
	    model.setDados(paginacao.getPagina());
	    model.fireTableDataChanged();
	}

	private String resolverMatricula() {
		if (ehGerente() && registroPonto != null && registroPonto.getMatriculaFunc() != null && !registroPonto.getMatriculaFunc().isBlank()) {
			return registroPonto.getMatriculaFunc().trim();
		}
		if (SessaoUsuario.estaLogado() && SessaoUsuario.getFuncionario() != null) {
			return SessaoUsuario.getFuncionario().getMatriculaFunc();
		}
		return null;
	}
}
