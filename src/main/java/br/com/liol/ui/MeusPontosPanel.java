package br.com.liol.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;

import br.com.liol.business.SessaoUsuario;
import br.com.liol.data.RegistroPontoDAO;
import br.com.liol.entities.RegistroPonto;
import br.com.liol.entities.enums.Cargo;
import br.com.liol.exceptions.PersistenciaException;

public class MeusPontosPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

	private TelaLogin telaLogin;
	private JPanel painelListaPontos;
	private JLabel lblTitulo;
	private JButton btnRegistrarPonto;
	private MenuBase menuBase;
	private RegistroPonto registroPonto;

	public MeusPontosPanel() {
		setBounds(new Rectangle(0, 0, 910, 483));
		setBackground(new Color(0, 0, 0));
		setLayout(null);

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
		painelMoldura.setBorder(new LineBorder(new Color(134, 77, 255), 3, true));
		painelMoldura.setLayout(null);
		painelMoldura.setBounds(80, 95, 800, 365);
		add(painelMoldura);

		JLabel lblData = new JLabel("Data");
		lblData.setOpaque(true);
		lblData.setBackground(new Color(149, 117, 255));
		lblData.setForeground(Color.WHITE);
		lblData.setHorizontalAlignment(SwingConstants.CENTER);
		lblData.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblData.setBounds(25, 20, 130, 50);
		painelMoldura.add(lblData);

		JLabel lblEntrada = new JLabel("Entrada");
		lblEntrada.setOpaque(true);
		lblEntrada.setBackground(new Color(149, 117, 255));
		lblEntrada.setForeground(Color.WHITE);
		lblEntrada.setHorizontalAlignment(SwingConstants.CENTER);
		lblEntrada.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblEntrada.setBounds(170, 20, 130, 50);
		painelMoldura.add(lblEntrada);

		JLabel lblIntervalo = new JLabel("Intervalo");
		lblIntervalo.setOpaque(true);
		lblIntervalo.setBackground(new Color(149, 117, 255));
		lblIntervalo.setForeground(Color.WHITE);
		lblIntervalo.setHorizontalAlignment(SwingConstants.CENTER);
		lblIntervalo.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblIntervalo.setBounds(315, 20, 130, 50);
		painelMoldura.add(lblIntervalo);

		JLabel lblRetorno = new JLabel("Retorno");
		lblRetorno.setOpaque(true);
		lblRetorno.setBackground(new Color(149, 117, 255));
		lblRetorno.setForeground(Color.WHITE);
		lblRetorno.setHorizontalAlignment(SwingConstants.CENTER);
		lblRetorno.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblRetorno.setBounds(460, 20, 130, 50);
		painelMoldura.add(lblRetorno);

		JLabel lblSaida = new JLabel("Saída");
		lblSaida.setOpaque(true);
		lblSaida.setBackground(new Color(149, 117, 255));
		lblSaida.setForeground(Color.WHITE);
		lblSaida.setHorizontalAlignment(SwingConstants.CENTER);
		lblSaida.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblSaida.setBounds(605, 20, 130, 50);
		painelMoldura.add(lblSaida);

		painelListaPontos = new JPanel();
		painelListaPontos.setBackground(Color.BLACK);
		painelListaPontos.setLayout(null);
		painelListaPontos.setPreferredSize(new Dimension(740, 290));

		JScrollPane scrollPontos = new JScrollPane(painelListaPontos);
		scrollPontos.setBounds(25, 85, 755, 260);
		scrollPontos.setBorder(null);
		scrollPontos.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		scrollPontos.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPontos.getViewport().setBackground(Color.BLACK);
		painelMoldura.add(scrollPontos);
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
		return SessaoUsuario.estaLogado()
				&& SessaoUsuario.getFuncionario() != null
				&& SessaoUsuario.getFuncionario().getCargo() == Cargo.GERENTE;
	}

	private void configurarVisibilidadeBotaoRegistro() {
		btnRegistrarPonto.setVisible(!ehGerente());
	}

	private void registrarPontoHoje() {
		String matricula = resolverMatricula();
		if (matricula == null || matricula.isBlank()) {
			JOptionPane.showMessageDialog(this, "Nenhum funcionário logado para registrar ponto.",
					"Aviso", JOptionPane.WARNING_MESSAGE);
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
				JOptionPane.showMessageDialog(this, "Todos os pontos de hoje já foram registrados!",
						"Ponto Completo", JOptionPane.INFORMATION_MESSAGE);
				return;
			}

			JOptionPane.showMessageDialog(this,
					tipoRegistrado + " registrada às " + agora.format(FORMATO_HORA) + ".",
					"Ponto Registrado", JOptionPane.INFORMATION_MESSAGE);
			carregarPontos();

		} catch (PersistenciaException e) {
			JOptionPane.showMessageDialog(this, "Erro ao registrar ponto: " + e.getMessage(),
					"Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void atualizarTextoBotaoRegistro(List<RegistroPonto> pontos) {
		if (!btnRegistrarPonto.isVisible()) {
			return;
		}

		LocalDate hoje = LocalDate.now();
		RegistroPonto pontoHoje = null;
		for (RegistroPonto p : pontos) {
			if (hoje.equals(p.getDataRegistro())) {
				pontoHoje = p;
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
		limparPontos();

		String matricula = resolverMatricula();
		if (matricula == null || matricula.isBlank()) {
			exibirMensagemVazia("Nenhum funcionário selecionado.");
			return;
		}

		if (ehGerente() && registroPonto != null) {
			lblTitulo.setText("Pontos - " + matricula);
		} else {
			lblTitulo.setText("Meus pontos");
		}

		try {
			RegistroPontoDAO dao = new RegistroPontoDAO();
			List<RegistroPonto> pontos = dao.listarPorFuncionario(matricula);
			atualizarTextoBotaoRegistro(pontos);

			if (pontos.isEmpty()) {
				exibirMensagemVazia("Nenhum registro de ponto encontrado para " + matricula + ".");
				return;
			}

			for (int i = 0; i < pontos.size(); i++) {
				RegistroPonto p = pontos.get(i);

				String data = p.getDataRegistro() != null ? p.getDataRegistro().format(FORMATO_DATA) : "--/--/----";
				String entrada = formatarHora(p.getHoraEntrada());
				String intervalo = formatarHora(p.getHoraIntervalo());
				String retorno = formatarHora(p.getHoraRetorno());
				String saida = formatarHora(p.getHoraSaida());

				boolean okEntrada = p.getHoraEntrada() != null;
				boolean okIntervalo = p.getHoraIntervalo() != null;
				boolean okRetorno = p.getHoraRetorno() != null;
				boolean okSaida = p.getHoraSaida() != null;

				adicionarLinhaPonto(i, data, entrada, okEntrada, intervalo, okIntervalo, retorno, okRetorno, saida, okSaida);
			}
		} catch (PersistenciaException e) {
			JOptionPane.showMessageDialog(this, "Erro ao buscar pontos no banco de dados: " + e.getMessage(),
					"Erro", JOptionPane.ERROR_MESSAGE);
		}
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

	private String formatarHora(LocalTime hora) {
		return hora != null ? hora.format(FORMATO_HORA) : "--:--";
	}

	private void exibirMensagemVazia(String mensagem) {
		JLabel lblVazio = new JLabel(mensagem);
		lblVazio.setHorizontalAlignment(SwingConstants.CENTER);
		lblVazio.setForeground(Color.WHITE);
		lblVazio.setFont(new Font("Tahoma", Font.PLAIN, 15));
		lblVazio.setBounds(0, 100, 710, 30);
		painelListaPontos.add(lblVazio);
		painelListaPontos.revalidate();
		painelListaPontos.repaint();
	}

	public void limparPontos() {
		painelListaPontos.removeAll();
		painelListaPontos.setPreferredSize(new Dimension(740, 290));
		painelListaPontos.revalidate();
		painelListaPontos.repaint();
	}

	public void adicionarLinhaPonto(int indiceLinha, String data, String entrada, boolean okEntrada, String intervalo, boolean okIntervalo, String retorno, boolean okRetorno, String saida, boolean okSaida) {
		int posY = 5 + (indiceLinha * 62);

		painelListaPontos.add(criarCelula(data, 0, posY, false, true));
		painelListaPontos.add(criarCelula(entrada, 145, posY, true, okEntrada));
		painelListaPontos.add(criarCelula(intervalo, 290, posY, true, okIntervalo));
		painelListaPontos.add(criarCelula(retorno, 435, posY, true, okRetorno));
		painelListaPontos.add(criarCelula(saida, 580, posY, true, okSaida));

		int alturaTotal = posY + 65;
		if (alturaTotal > painelListaPontos.getPreferredSize().height) {
			painelListaPontos.setPreferredSize(new Dimension(740, alturaTotal));
		}

		painelListaPontos.revalidate();
		painelListaPontos.repaint();
	}

	private JPanel criarCelula(String texto, int posX, int posY, boolean mostrarStatus, boolean statusOk) {
		JPanel card = new JPanel() {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(new Color(238, 238, 238));
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

				if (mostrarStatus) {
					g2.setColor(statusOk ? new Color(118, 215, 76) : new Color(235, 87, 87));
					g2.fillRoundRect(getWidth() - 24, 8, 15, 9, 8, 8);
				}
				g2.dispose();
			}
		};
		card.setOpaque(false);
		card.setLayout(null);
		card.setBounds(posX, posY, 130, 50);

		JLabel lblTexto = new JLabel(texto);
		lblTexto.setHorizontalAlignment(SwingConstants.CENTER);
		lblTexto.setForeground(new Color(134, 77, 255));
		lblTexto.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblTexto.setBounds(0, 5, 130, 42);
		card.add(lblTexto);

		return card;
	}
}
