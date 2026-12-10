package br.com.liol.mock;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.com.liol.entities.Funcionario;
import br.com.liol.entities.Gerente;
import br.com.liol.entities.Instrutor;
import br.com.liol.entities.Recepcionista;
import br.com.liol.entities.enums.StatusFuncionario;

public class MockupFuncionarios {
	
	public static List<Funcionario> listar() {
		
		List<Funcionario> funcionarios = new ArrayList<Funcionario>();
		
		funcionarios.add(criarRecepcionista("Roberto Reis", "111.111.111-11"
				, LocalDate.of(1990, 4, 5), 
				"(81) 91111-1111", "roberto.reis18@liol.com", "Rua das Tulipas", "Casa Caiada", "53030-000", 2000, "1234"
				 , LocalDate.of(2022, 1, 10),
				 StatusFuncionario.ATIVO));
		
		funcionarios.add(criarInstrutor("Carlos Ribeiro", "222.222.222-22", 
				LocalDate.of(1991, 7, 20), 
				"(81) 92222-2222", "carlos.ribeiro69@liol.com", "Rua das Peonias", "Maranguape I", "53441-000", 2400, "5678"
				 , LocalDate.of(2022, 1, 10),
				StatusFuncionario.ATIVO, 222222));
		
		funcionarios.add(criarGerente("Marcia Araujo", "333.333.333-33", 
				LocalDate.of(1992, 9, 15), 
				"(81) 93333-3333", "marcia.araujo4@liol.com", "Rua das Rosas", "Janga", "53435-000", 3500, "9988"
				 , LocalDate.of(2022, 1, 10),
				StatusFuncionario.ATIVO, 333333));
		
		funcionarios.add(criarInstrutor("Pedro Gomes", "444.444.444-44",
				LocalDate.of(1993, 5, 7),
				"(81) 94444-4444", "pedro.gomes73@liol.com", "Rua das Margaridas", "Rio Doce", "53040-000", 2400,"7766"
				 , LocalDate.of(2023, 5, 15),
				StatusFuncionario.FERIAS, 444444));
		
		return funcionarios;
	}
	
	
	private static Recepcionista criarRecepcionista(
			String nome,
            String cpf,
            LocalDate dataNascimento,
            String telefone,
            String email,
            String logradouro,
            String bairro,
            String cep,
            double salario,
            String senha,
            LocalDate dataAdmissao,
            StatusFuncionario status) {
		
		Recepcionista recepcionista = new Recepcionista();
		
		recepcionista.setNomeCompleto(nome);
		recepcionista.setCpf(cpf);
		recepcionista.setDataNasc(dataNascimento);
		recepcionista.setTelefone(telefone);
		recepcionista.setEmail(email);
		recepcionista.setLogradouro(logradouro);
		recepcionista.setBairro(bairro);
		recepcionista.setCep(cep);
		recepcionista.setSalario(salario);
		recepcionista.setSenhaHash(senha);
		recepcionista.setDataAdmissao(dataAdmissao);
		recepcionista.setStatusFuncionario(status);
		
		return recepcionista;
	}
	
	private static Instrutor criarInstrutor(
			String nome,
            String cpf,
            LocalDate dataNascimento,
            String telefone,
            String email,
            String logradouro,
            String bairro,
            String cep,
            double salario,
            String senha,
            LocalDate dataAdmissao,
            StatusFuncionario status,
            int cref) {
		
		Instrutor instrutor = new Instrutor();
		
		instrutor.setNomeCompleto(nome);
		instrutor.setCpf(cpf);
		instrutor.setDataNasc(dataNascimento);
		instrutor.setTelefone(telefone);
		instrutor.setEmail(email);
		instrutor.setLogradouro(logradouro);
		instrutor.setBairro(bairro);
		instrutor.setCep(cep);
		instrutor.setSalario(salario);
		instrutor.setSenhaHash(senha);
		instrutor.setDataAdmissao(dataAdmissao);
		instrutor.setStatusFuncionario(status);
		instrutor.setCref(cref);
		
		return instrutor;
	}
	
	private static Gerente criarGerente(
			String nome,
            String cpf,
            LocalDate dataNascimento,
            String telefone,
            String email,
            String logradouro,
            String bairro,
            String cep,
            double salario,
            String senha,
            LocalDate dataAdmissao,
            StatusFuncionario status,
            int cra) {
		
		Gerente gerente = new Gerente();
		
		gerente.setNomeCompleto(nome);
		gerente.setCpf(cpf);
		gerente.setDataNasc(dataNascimento);
		gerente.setTelefone(telefone);
		gerente.setEmail(email);
		gerente.setLogradouro(logradouro);
		gerente.setBairro(bairro);
		gerente.setCep(cep);
		gerente.setSalario(salario);
		gerente.setSenhaHash(senha);
		gerente.setDataAdmissao(dataAdmissao);
		gerente.setStatusFuncionario(status);
		gerente.setCra(cra);
		
		return gerente;
	}
}
