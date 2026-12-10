package br.com.liol.utils;

import java.util.List;

import javax.swing.table.AbstractTableModel;

public class TabelaPaginadaModel <T> extends AbstractTableModel {
	private List<T> dados;
	private List<ColunaTabela<T>> colunas;
	
	public TabelaPaginadaModel(List<T> dados, List<ColunaTabela<T>> colunas) {
	    this.dados = dados;
	    this.colunas = colunas;
	}
	
	@Override
	public int getRowCount() {
	    return dados.size();
	}
	
	@Override
	public int getColumnCount() {
	    return colunas.size();
	}
	
	@Override
	public String getColumnName(int column) {
	    return colunas.get(column).getNome();
	}
	
	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
	    T objeto = dados.get(rowIndex);
	    return colunas.get(columnIndex).getValor(objeto);
	}
	
	public T getObjeto(int linha) {
	    return dados.get(linha);
	}
	
	public void setDados(List<T> novosDados) {
	    this.dados = novosDados;
	    fireTableDataChanged();
	}
}
