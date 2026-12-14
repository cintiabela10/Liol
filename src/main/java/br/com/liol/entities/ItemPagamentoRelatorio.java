package br.com.liol.entities;

import java.time.LocalDate;
import br.com.liol.entities.enums.StatusPagamento;

public class ItemPagamentoRelatorio {

	private int idPagamento;
	private String matriculaAluno;
	private String nomeAluno;
	private String cpfAluno;
	private LocalDate dataPagamento;
	private double valorPago;
	private String formaPagamento;
	private StatusPagamento statusPagamento;

	public int getIdPagamento() {
		return idPagamento;
	}

	public void setIdPagamento(int idPagamento) {
		this.idPagamento = idPagamento;
	}

	public String getMatriculaAluno() {
		return matriculaAluno;
	}

	public void setMatriculaAluno(String matriculaAluno) {
		this.matriculaAluno = matriculaAluno;
	}

	public String getNomeAluno() {
		if (nomeAluno != null) {
			return nomeAluno;
		}
		return "Aluno não identificado";
	}

	public void setNomeAluno(String nomeAluno) {
		this.nomeAluno = nomeAluno;
	}

	public String getCpfAluno() {
		if (cpfAluno != null) {
			return cpfAluno;
		}
		return "";
	}

	public void setCpfAluno(String cpfAluno) {
		this.cpfAluno = cpfAluno;
	}

	public String getCpfLimpo() {
		return getCpfAluno().replace(".", "").replace("-", "").trim();
	}

	public LocalDate getDataPagamento() {
		return dataPagamento;
	}

	public void setDataPagamento(LocalDate dataPagamento) {
		this.dataPagamento = dataPagamento;
	}

	public double getValorPago() {
		return valorPago;
	}

	public void setValorPago(double valorPago) {
		this.valorPago = valorPago;
	}

	public String getFormaPagamento() {
		if (formaPagamento != null) {
			return formaPagamento;
		}
		return "-";
	}

	public void setFormaPagamento(String formaPagamento) {
		this.formaPagamento = formaPagamento;
	}

	public StatusPagamento getStatusPagamento() {
		return statusPagamento;
	}

	public void setStatusPagamento(StatusPagamento statusPagamento) {
		this.statusPagamento = statusPagamento;
	}
}