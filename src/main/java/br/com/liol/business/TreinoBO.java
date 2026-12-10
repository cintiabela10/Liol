package br.com.liol.business;

import java.util.List;

import br.com.liol.data.TreinoDAO;
import br.com.liol.entities.Treino;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.exceptions.PersistenciaException;

public class TreinoBO {

	private final TreinoDAO treinoDAO;

	public TreinoBO() {
		this(new TreinoDAO());
	}

	public TreinoBO(TreinoDAO treinoDAO) {
		this.treinoDAO = treinoDAO;
	}

	public List<Treino> listarTreinosDoAluno(String matriculaAluno) throws NegocioException {

		if (matriculaAluno == null || matriculaAluno.isBlank()) {
			throw new NegocioException("A matrícula do aluno é obrigatória para consultar os treinos.");
		}

		try {
			return treinoDAO.listarPorAluno(matriculaAluno.trim());
		} catch (PersistenciaException e) {
			throw new NegocioException("Não foi possível consultar os treinos do aluno: " + e.getMessage());
		}
	}

}