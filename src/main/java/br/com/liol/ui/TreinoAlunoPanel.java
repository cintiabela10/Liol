//VERSÃO INICIAL - MUITO AINDA NEM FAZ NADA
package br.com.liol.ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.SwingConstants;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;
import br.com.liol.entities.Treino;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.business.TreinoBO;
import br.com.liol.entities.Aluno;
import br.com.liol.entities.ItemTreino;

import java.awt.Dimension;
import javax.swing.JTextField;
import javax.swing.JButton;

public class TreinoAlunoPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTextField textFieldNome;
	private JTextField textFieldObjetivo;
	private JTextField textFieldTreino;
	private JTable table;
	private List<Treino> treinos = new ArrayList<>();
	private MenuBase menuBase;
	private Aluno aluno;
	private JButton btnA;
	private JButton btnB;
	private JButton btnC;
	/**
	 * Create the panel.
	 */
	public TreinoAlunoPanel(MenuBase menuBase, Aluno aluno) {
		this.menuBase = menuBase;
	    this.aluno = aluno;
		setPreferredSize(new Dimension(960, 540));
		setForeground(new Color(255, 255, 255));
		setBackground(new Color(0, 0, 0));
		setLayout(null);
		
		JButton btnVoltar = new JButton("←");
		btnVoltar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				menuBase.mostrarPainel(new PerfilAlunoPanel(menuBase, aluno));
			}
		});
		btnVoltar.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		btnVoltar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnVoltar.setFont(new Font("Tahoma", Font.BOLD, 18));
		btnVoltar.setForeground(new Color(124, 77, 255));
		btnVoltar.setBackground(new Color(255, 255, 255));
		btnVoltar.setFocusPainted(false);
		btnVoltar.setBounds(30, 25, 55, 38);
		add(btnVoltar);
		
		JLabel lblTreinoDoAluno = new JLabel("Treino do aluno");
		lblTreinoDoAluno.setHorizontalAlignment(SwingConstants.CENTER);
		lblTreinoDoAluno.setForeground(Color.WHITE);
		lblTreinoDoAluno.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblTreinoDoAluno.setBounds(399, 43, 161, 20);
		add(lblTreinoDoAluno);
		
		JPanel panel = new JPanel();
		panel.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		panel.setBackground(new Color(0, 0, 0));
		panel.setBounds(50, 88, 860, 315);
		add(panel);
		panel.setLayout(null);
		
		JLabel lblNome = new JLabel("Nome");
		lblNome.setHorizontalAlignment(SwingConstants.CENTER);
		lblNome.setBounds(10, 13, 42, 17);
		lblNome.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblNome.setForeground(new Color(255, 255, 255));
		panel.add(lblNome);
		
		textFieldNome = new JTextField();
		textFieldNome.setForeground(new Color(255, 255, 255));
		textFieldNome.setColumns(10);
		textFieldNome.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldNome.setBackground(Color.BLACK);
		textFieldNome.setBounds(66, 13, 96, 18);
		panel.add(textFieldNome);
		
		JLabel lblObjetivo = new JLabel("Objetivo");
		lblObjetivo.setHorizontalAlignment(SwingConstants.CENTER);
		lblObjetivo.setForeground(Color.WHITE);
		lblObjetivo.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblObjetivo.setBounds(176, 13, 78, 17);
		panel.add(lblObjetivo);
		
		textFieldObjetivo = new JTextField();
		textFieldObjetivo.setForeground(new Color(255, 255, 255));
		textFieldObjetivo.setColumns(10);
		textFieldObjetivo.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldObjetivo.setBackground(Color.BLACK);
		textFieldObjetivo.setBounds(268, 13, 96, 18);
		panel.add(textFieldObjetivo);
		
		textFieldTreino = new JTextField();
		textFieldTreino.setForeground(new Color(255, 255, 255));
		textFieldTreino.setColumns(10);
		textFieldTreino.setBorder(new LineBorder(new Color(124, 77, 255), 2, true));
		textFieldTreino.setBackground(Color.BLACK);
		textFieldTreino.setBounds(470, 13, 96, 18);
		panel.add(textFieldTreino);
		
		JLabel lblObjetivo_1 = new JLabel("Treino");
		lblObjetivo_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblObjetivo_1.setForeground(Color.WHITE);
		lblObjetivo_1.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblObjetivo_1.setBounds(378, 13, 78, 17);
		panel.add(lblObjetivo_1);
		
		btnA = new JButton("A");
		btnA.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnA.setForeground(Color.WHITE);
		btnA.setBackground(new Color(124, 77, 255));
		btnA.setBounds(20, 41, 42, 32);
		panel.add(btnA);
		btnA.addActionListener(e -> exibirTreino(0));
		
		btnB = new JButton("B");
		btnB.setForeground(Color.WHITE);
		btnB.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnB.setBackground(new Color(124, 77, 255));
		btnB.setBounds(76, 41, 42, 32);
		panel.add(btnB);
		btnB.addActionListener(e -> exibirTreino(1));

		
		btnC = new JButton("C");
		btnC.setForeground(Color.WHITE);
		btnC.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnC.setBackground(new Color(124, 77, 255));
		btnC.setBounds(133, 41, 42, 32);
		panel.add(btnC);
		btnC.addActionListener(e -> exibirTreino(2));
		
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBorder(new LineBorder(new Color(124, 77, 255), 2));
		scrollPane.setBackground(new Color(0, 0, 0));
		scrollPane.setBounds(14, 84, 831, 221);
		panel.add(scrollPane);
		
		table = new JTable();
		table.setModel(new DefaultTableModel(
			new Object[][] {
				{null, null, null},
				{null, null, null},
				{null, null, null},
				{null, null, null},
				{null, null, null},
				{null, null, null},
				{null, null, null},
				{null, null, null},
				{null, null, null},
				{null, null, null},
				{null, null, null},
				{null, null, null},
				{null, null, null},
			},
			new String[] {
				"Exerc\u00EDcio", "N\u00B0 S\u00E9ries", "Repeti\u00E7\u00F5es"
			}
		));
		table.getColumnModel().getColumn(0).setMinWidth(25);
		table.getColumnModel().getColumn(1).setPreferredWidth(80);
		table.getColumnModel().getColumn(2).setPreferredWidth(92);
		table.setFont(new Font("Tahoma", Font.PLAIN, 14));
		table.setForeground(new Color(124, 77, 255));
		table.setBackground(new Color(0, 0, 0));
		scrollPane.setViewportView(table);
		scrollPane.getViewport().setBackground(Color.BLACK);
		
		JButton btnEditar = new JButton("Editar");
		btnEditar.setForeground(new Color(124, 77, 255));
		btnEditar.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnEditar.setEnabled(true);
		btnEditar.setBounds(236, 435, 91, 21);
		add(btnEditar);
		
		JButton btnImprimir = new JButton("Imprimir");
		btnImprimir.setForeground(new Color(124, 77, 255));
		btnImprimir.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnImprimir.setEnabled(true);
		btnImprimir.setBounds(597, 435, 91, 21);
		add(btnImprimir);
		carregarTreinos();
		atualizarBotoes();
		exibirTreino(0);
	}
	private void atualizarBotoes() {
	    btnA.setEnabled(treinos.size() > 0);
	    btnB.setEnabled(treinos.size() > 1);
	    btnC.setEnabled(treinos.size() > 2);
	}
	private void exibirTreino(int posicao) {
	    DefaultTableModel modelo = (DefaultTableModel) table.getModel();
	    modelo.setRowCount(0);

	    textFieldNome.setText(aluno.getNomeCompleto());

	    if (posicao < 0 || posicao >= treinos.size()) {
	        textFieldObjetivo.setText("");
	        textFieldTreino.setText("");
	        return;
	    }

	    Treino treino = treinos.get(posicao);
	    textFieldObjetivo.setText(treino.getObjetivo());
	    textFieldTreino.setText(treino.getNomeTreino());

	    for (ItemTreino item : treino.getItens()) {
	        modelo.addRow(new Object[] {
	            item.getExercicio().getNomeExercicio(),
	            item.getSeries(),
	            item.getRepeticoes()
	        });
	    }
	}
		private void carregarTreinos() {
		    try {
		        treinos = new TreinoBO().listarTreinosDoAluno(aluno.getMatriculaAluno());
		    } catch (NegocioException e) {
		        treinos = new ArrayList<>();
		        JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		    }
		}
	}
