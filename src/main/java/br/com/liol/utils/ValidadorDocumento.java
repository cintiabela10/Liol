package br.com.liol.utils;

import java.util.List;

import br.com.liol.business.SessaoUsuario;
import br.com.liol.entities.enums.Cargo;
import br.com.liol.exceptions.NegocioException;

public class ValidadorDocumento {

    private ValidadorDocumento() {
       
    }

    public static String limparNumeros(String valor) {
        if (valor == null) {
            return null;
        }
        return valor.replaceAll("\\D", "");
    }

    public static boolean isCpfValido(String cpf) {
        String numeros = limparNumeros(cpf);

        if (numeros == null || numeros.length() != 11 || todosDigitosIguais(numeros)) {
            return false;
        }

        int primeiroDigitoCalculado = calcularDigitoCpf(numeros, 9, 10);
        int segundoDigitoCalculado = calcularDigitoCpf(numeros, 10, 11);

        int primeiroDigitoReal = Character.getNumericValue(numeros.charAt(9));
        int segundoDigitoReal = Character.getNumericValue(numeros.charAt(10));

        if (primeiroDigitoCalculado == primeiroDigitoReal && segundoDigitoCalculado == segundoDigitoReal) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean isRegistroConselhoValido(int numeroRegistro) {
        if (numeroRegistro > 0 && numeroRegistro <= 999999) {
            return true;
        } else {
            return false;
        }
    }

    private static boolean todosDigitosIguais(String numeros) {
        char primeiro = numeros.charAt(0);
        for (int i = 1; i < numeros.length(); i++) {
            if (numeros.charAt(i) != primeiro) {
                return false;
            }
        }
        return true;
    }

    private static int calcularDigitoCpf(String numeros, int quantidadeDigitos, int pesoInicial) {
        int soma = 0;
        int peso = pesoInicial;

        for (int i = 0; i < quantidadeDigitos; i++) {
            int digito = Character.getNumericValue(numeros.charAt(i));
            soma = soma + (digito * peso);
            peso--;
        }

        int resto = (soma * 10) % 11;

        if (resto == 10) {
            return 0;
        } else {
            return resto;
        }
    }

    public static boolean isEmailValido(String email) {
    	
    	// Valida se:
    	// A parte local do e-mail tem até 64 caracteres;
    	// A parte local do e-mail não tem ponto, ífen ou underline no começo e no final;
    	// A parte local do e-mail tem caracteres A-Z maiúsculos ou minúsculos e números 0-9;
    	// A parte de domínio do e-mail tem até 255 caracteres;
    	// A parte de domínio do e-mail não tem ponto ou ífen no começo ou no final;
    	// A parte de domínio do e-mail tem caracteres A-Z maiúsculos ou minúsculos e números 0-9;
    	// A parte de domínio do e-mail tem pelo menos "@example.com".
    	String validador = "^(?=.{1,64}@)[A-Za-z0-9]+([._-][A-Za-z0-9]+)*@(?=.{1,255}$)[A-Za-z0-9]+(-[A-Za-z0-9]+)*(\\.[A-Za-z0-9]+(-[A-Za-z0-9]+)*)+$";
    	
    	if (!email.matches(validador)) {
    		return false;
    	}
    	
    	return true;
    }
    
    public static boolean isCepValido(String cep) {
    	
    	String cepLimpo = limparNumeros(cep);
    	
    	if (!cepLimpo.matches("^[0-9]{8}$")) {
			return false;
		}
    	
    	return true;
    }
    
    // Valida telefone com DDD e "9" na frente: (81) 91234-5678
    public static boolean isTelefoneValido(String telefone) {
    	
    	String telefoneLimpo = limparNumeros(telefone);
    	
    	if (!telefoneLimpo.matches("^[0-9]{11}$")) {
			return false;
		}
    	
    	return true;
    }
    
    public static boolean isMatriculaAlunoValida(String matricula) {
    	
    	if (!matricula.matches("^ALU[0-9]{4}$")) {
			return false;
		}
    	
    	return true;
    }
    
    public static boolean isMatriculaFuncionarioValida(String matricula) {
    	
    	if (!matricula.matches("^FUN[0-9]{4}$")) {
			return false;
		}
    	
    	return true;
    }
    
	public static void validarPermissao(List<Cargo> permitidos) throws NegocioException {
		
		if (!SessaoUsuario.estaLogado() || !permitidos.contains(SessaoUsuario.getCargoLogado())) {
			throw new NegocioException("Você não tem permissão para realizar esta ação.");
		}
	}
	
	public static void validarPermissao() throws NegocioException {
		
		if (!SessaoUsuario.estaLogado()) {
			throw new NegocioException("Você não tem permissão para realizar esta ação.");
		}
	}
}