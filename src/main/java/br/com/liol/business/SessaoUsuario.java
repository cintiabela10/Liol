package br.com.liol.business;

import br.com.liol.entities.Funcionario;
import br.com.liol.entities.enums.Cargo;
import br.com.liol.exceptions.NegocioException;

public class SessaoUsuario {
	
	private static Funcionario funcionarioLogado;
	
	private SessaoUsuario() {
		
	}
	
	static void iniciarSessao(Funcionario funcionario) throws NegocioException {
		
		if (funcionarioLogado != null) {
			throw new NegocioException("Apenas um login por vez é permitido.");
		}
		
		funcionarioLogado = funcionario;
	}
	
	static void encerrarSessao() {
		funcionarioLogado = null;
	}
	
	static void setFuncionarioLogado(Funcionario funcionarioAtualizado) {
		funcionarioLogado = funcionarioAtualizado;
	}
	
	public static Funcionario getFuncionario() {
		return funcionarioLogado;
	}
	
	public static Cargo getCargoLogado() throws NegocioException {
		
		if (funcionarioLogado == null) {
			throw new NegocioException("Nenhum funcionário logado.");
		}
		
		return funcionarioLogado.getCargo();
	}
	
	public static boolean estaLogado() {
		if (funcionarioLogado == null) {
			return false;
		}
		
		return true;
	}
}
