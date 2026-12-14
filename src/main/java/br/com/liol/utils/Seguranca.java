package br.com.liol.utils;

import org.mindrot.jbcrypt.BCrypt;

public class Seguranca {
	
	public static String gerarHash(String senhaPura) {
		
		String senhaHash = BCrypt.hashpw(senhaPura, BCrypt.gensalt(10));
		return senhaHash;
	}
	
	public static boolean verificarSenha(String senhaPura, String senhaHash) {
		
		boolean senhaCorreta = BCrypt.checkpw(senhaPura, senhaHash);
		
		if (!senhaCorreta) {
			return false;
		}
		return true;
	}
}
