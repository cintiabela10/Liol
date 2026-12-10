package br.com.liol.utils;

import java.util.function.Function;

public class ColunaTabela <T> {
	private String nome;
	private Function<T, Object> extractor;
	
	public ColunaTabela(String nome, Function<T, Object> extractor) {
		this.nome = nome;
		this.extractor = extractor;
	}
	
	public String getNome() {
		return nome;
	}
	
	public Object getValor(T objeto) {
		return extractor.apply(objeto);
	}
	
}
