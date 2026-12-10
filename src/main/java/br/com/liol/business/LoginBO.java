package br.com.liol.business;

import br.com.liol.data.FuncionarioDAO;
import br.com.liol.entities.Funcionario;
import br.com.liol.entities.enums.StatusFuncionario;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.exceptions.PersistenciaException;

public class LoginBO {
	private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

	public void logar(String email, String senha) throws NegocioException {
		if (email == null || email.trim().isEmpty() || senha == null || senha.isEmpty()) {
			throw new NegocioException("Preencha o e-mail e a senha.");
		}

		try {
			Funcionario funcionario = funcionarioDAO.buscarPorEmail(email.trim());

			if (funcionario == null || funcionario.getSenhaHash() == null
					|| !funcionario.getSenhaHash().equals(senha)) {
				throw new NegocioException("Usuário ou senha inválidos!");
			}

			if (funcionario.getStatusFuncionario() != StatusFuncionario.ATIVO) {
				throw new NegocioException("Usuário não disponível (" + funcionario.getStatusFuncionario() + ").");
			}

			SessaoUsuario.iniciarSessao(funcionario);
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao consultar o banco de dados: " + e.getMessage());
		}
	}
	
	public void deslogar() {
		SessaoUsuario.encerrarSessao();
	}
}
