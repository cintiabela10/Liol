package br.com.liol.business;

import java.util.Random;
import java.time.LocalDateTime;
import java.time.Duration;

import br.com.liol.data.FuncionarioDAO;
import br.com.liol.entities.Funcionario;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.exceptions.PersistenciaException;
import br.com.liol.service.EmailService;
import br.com.liol.utils.Seguranca;

public class RecuperarSenhaBO {

	private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();
	private final EmailService emailService = new EmailService();

	private static final int MINUTOS_EXPIRACAO = 5;
	private static final int SEGUNDOS_COOLDOWN = 60;	
	
	private String emailValidado;
	private String codigoGerado;
	private LocalDateTime expiraEm;
	private LocalDateTime proximoEnvioPermitido;
	
	public void solicitarCodigo(String email) throws NegocioException {
		if (email == null || email.trim().isEmpty()) {
			throw new NegocioException("Informe o e-mail cadastrado.");
		}

		String emailLimpo = email.trim();
		
		if (this.proximoEnvioPermitido != null && LocalDateTime.now().isBefore(this.proximoEnvioPermitido)) {
			long faltam = Duration.between(LocalDateTime.now(), this.proximoEnvioPermitido).getSeconds() + 1;
			throw new NegocioException("Aguarde " + faltam + " segundo(s) para solicitar um novo código.");
		}

		try {
			Funcionario funcionario = funcionarioDAO.buscarPorEmail(emailLimpo);

			if (funcionario == null) {
				throw new NegocioException("E-mail não encontrado entre os funcionários cadastrados.");
			}

			String codigo = gerarCodigoVerificacao();
			emailService.enviarCodigoRecuperacao(emailLimpo, codigo);
			
			LocalDateTime agora = LocalDateTime.now();
			this.emailValidado = emailLimpo;
			this.codigoGerado = codigo;
			this.expiraEm = agora.plusMinutes(MINUTOS_EXPIRACAO);
			this.proximoEnvioPermitido = agora.plusSeconds(SEGUNDOS_COOLDOWN);
			
		} catch (NegocioException e) {
			throw e;
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao consultar funcionário: " + e.getMessage());
		} catch (Exception e) {
			throw new NegocioException("Erro ao enviar o e-mail: " + e.getMessage());
		}
	}
	
	public void reenviarCodigo() throws NegocioException {
		if (this.emailValidado == null || this.emailValidado.isBlank()) {
			throw new NegocioException("Nenhum e-mail validado para reenvio.");
		}
		solicitarCodigo(this.emailValidado);
	}
	
	public void redefinirSenha(String codigoDigitado, String novaSenha) throws NegocioException {
		if (this.codigoGerado == null || this.expiraEm == null) {
			throw new NegocioException("Solicite um código de verificação primeiro.");
		}

		if (LocalDateTime.now().isAfter(this.expiraEm)) {
			this.codigoGerado = null;
			this.expiraEm = null;
			throw new NegocioException("O código expirou (limite de 5 minutos). Clique em 'Reenviar código'.");
		}

		if (codigoDigitado == null || codigoDigitado.trim().isEmpty()
				|| novaSenha == null || novaSenha.trim().isEmpty()) {
			throw new NegocioException("Preencha o código de verificação e a nova senha.");
		}

		if (!codigoDigitado.trim().equals(this.codigoGerado)) {
			throw new NegocioException("Código de verificação inválido! Confira o código enviado no seu e-mail.");
		}
		try {
			String senhaHash = Seguranca.gerarHash(novaSenha.trim());
			funcionarioDAO.atualizarSenha(this.emailValidado, senhaHash);
			
			this.emailValidado = null;
			this.codigoGerado = null;
			this.expiraEm = null;
			this.proximoEnvioPermitido = null;
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao atualizar a senha: " + e.getMessage());
		}
	}

	private String gerarCodigoVerificacao() {
		Random random = new Random();
		int numero = 100000 + random.nextInt(900000);
		return String.valueOf(numero);
	}
}