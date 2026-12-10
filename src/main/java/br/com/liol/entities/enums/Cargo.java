package br.com.liol.entities.enums;

public enum Cargo {
	
	INSTRUTOR("Instrutor"),
	RECEPCIONISTA("Recepcionista"),
	GERENTE("Gerente");
	
	private final String descricao;
	
	Cargo(String descricao) {
		this.descricao = descricao;
	}
	
	@Override
	public String toString() {
		return descricao;
	}
}
