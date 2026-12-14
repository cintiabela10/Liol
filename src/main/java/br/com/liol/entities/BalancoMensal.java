package br.com.liol.entities;

import java.time.YearMonth;

public class BalancoMensal {

	private YearMonth competencia;
	private int quantidadePagamentos;
	private double receita;
	private double gastos;

	public BalancoMensal(YearMonth competencia, int quantidadePagamentos, double receita, double gastos) {
		this.competencia = competencia;
		this.quantidadePagamentos = quantidadePagamentos;
		this.receita = receita;
		this.gastos = gastos;
	}

	public YearMonth getCompetencia() { return competencia; }
	public int getQuantidadePagamentos() { return quantidadePagamentos; }
	public double getReceita() { return receita; }
	public double getGastos() { return gastos; }
	public double getSaldo() { return receita - gastos; }
}