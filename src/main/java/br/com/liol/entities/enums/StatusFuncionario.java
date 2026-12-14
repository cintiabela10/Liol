package br.com.liol.entities.enums;

public enum StatusFuncionario {
	
	ATIVO("Ativo"),
	FERIAS("Ferias"),
	LICENCA("Licenca"),
	INATIVO("Inativo");
	
	private final String descricao;
	
	StatusFuncionario(String descricao) {
		this.descricao = descricao;
	}
	
	@Override
	public String toString() {
		return descricao;
	}
}
