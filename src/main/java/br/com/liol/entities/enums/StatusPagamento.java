package br.com.liol.entities.enums;

public enum StatusPagamento {
	
	PAGO("Pago"),
	PENDENTE("Pendente"),
	ATRASADO("Atrasado"),
	CANCELADO("Cancelado");
	
	private final String descricao;
	
	StatusPagamento(String descricao) {
		this.descricao = descricao;
	}
	
	@Override
	public String toString() {
		return descricao;
	}
}
