package br.com.liol.business;

import br.com.liol.data.FuncionarioDAO;
import br.com.liol.entities.Funcionario;
import br.com.liol.entities.Gerente;
import br.com.liol.entities.Instrutor;
import br.com.liol.entities.Pessoa;
import br.com.liol.entities.enums.Cargo;
import br.com.liol.entities.enums.StatusFuncionario;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.exceptions.PersistenciaException;
import br.com.liol.service.EmailService;
import br.com.liol.utils.Seguranca;
import br.com.liol.utils.ValidadorDocumento;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class FuncionarioBO {

    private final FuncionarioDAO FuncionarioDAO;
    
    public FuncionarioBO() {
    	this(new FuncionarioDAO());
    }
    
    public FuncionarioBO(FuncionarioDAO funcionarioDAO) {
    	this.FuncionarioDAO = funcionarioDAO;
    }

    public void cadastrar(Funcionario funcionario) throws NegocioException {
    	
    	List<Cargo> cargosPermitidos = Arrays.asList(Cargo.GERENTE);
    	ValidadorDocumento.validarPermissao(cargosPermitidos);
    	validarAtributosNulos(funcionario);
    	validarDadosPessoa(funcionario);
    	validarDadosFuncionario(funcionario);
    	
    	validarCpfDuplicado(funcionario.getCpf());
    	validarEmailDuplicado(funcionario.getEmail());
    	
    	String hash = Seguranca.gerarHash(funcionario.getSenhaHash().trim());
    	funcionario.setSenhaHash(hash);
    	
    	if (!funcionario.getCargo().equals(Cargo.GERENTE)) {
			
	    	Funcionario supervisor = SessaoUsuario.getFuncionario();
	    	funcionario.setSupervisorMatricula(supervisor.getMatriculaFunc());
    	}
    	
    	try {
			FuncionarioDAO.inserir(funcionario);
			
			enviarEmailBoasVindas(funcionario.getEmail(), funcionario.getNomeCompleto());
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao tentar salvar os dados do Funcionário.");
		} 
    }
    
    public void atualizar(Funcionario funcionario) throws NegocioException {
    	
    	List<Cargo> cargosPermitidos = Arrays.asList(Cargo.GERENTE);
    	ValidadorDocumento.validarPermissao(cargosPermitidos);
    	validarAtributosNulos(funcionario);
    	validarDadosPessoa(funcionario);
    	validarDadosFuncionario(funcionario);
    	
    	Funcionario funcionarioEncontrado = buscarPorMatricula(funcionario.getMatriculaFunc());
    	
		if (funcionarioEncontrado == null) {
			throw new NegocioException("Funcionário não encontrado.");
		}
		
		String cpfLimpo = ValidadorDocumento.limparNumeros(funcionario.getCpf());
		if (!cpfLimpo.equals(funcionarioEncontrado.getCpf())) {
			throw new NegocioException("Não é permitido alterar o CPF de um Funcionário.");
		}
		
		if (!funcionario.getDataAdmissao().equals(funcionarioEncontrado.getDataAdmissao())) {
			throw new NegocioException("Não é permitido alterar a data de admissão de um Funcionário.");
		}
		
		if (!funcionario.getSenhaHash().equals(funcionarioEncontrado.getSenhaHash())) {
			throw new NegocioException("Você não tem permissão para alterar a senha de um Funcionário.");
		}
		
		if (!funcionario.getEmail().equals(funcionarioEncontrado.getEmail())) {
			validarEmailDuplicado(funcionario.getEmail());
		}
		
		if (funcionarioEncontrado.getCargo().equals(Cargo.GERENTE)) {
			validarAtualizacaoGerente(funcionario, funcionarioEncontrado);
		}
		
		try {
			FuncionarioDAO.atualizar(funcionario);
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao tentar atualizar os dados de: " + funcionario);
		}
    }

    public List<Funcionario> listarTodos() throws NegocioException {
        
    	ValidadorDocumento.validarPermissao();
    	
    	try {
			List<Funcionario> funcionarios = FuncionarioDAO.listarTodos();
			return funcionarios;
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao tentar listar os Funcionários.");
		}
    }
    
    public Funcionario buscarPorCpf(String cpf) throws NegocioException {
    	
    	ValidadorDocumento.validarPermissao();
    	validarStringNulo(cpf, "CPF");
    	
    	if (!ValidadorDocumento.isCpfValido(cpf)) {
			throw new NegocioException("CPF inválido.");
		}
    	
    	try {
			Funcionario funcionarioEncontrado = FuncionarioDAO.buscarPorCpf(cpf);
			
			return funcionarioEncontrado;
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao tentar buscar Funcionário por CPF.");
		}
    }
    
    public Funcionario buscarPorMatricula(String matricula) throws NegocioException {
    	
    	ValidadorDocumento.validarPermissao();
    	validarStringNulo(matricula, "Matrícula");
    	validarMatricula(matricula);
    	
    	try {
			Funcionario funcionarioEncontrado = FuncionarioDAO.buscarPorId(matricula);
			
			return funcionarioEncontrado;
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao tentar buscar Funcionário por matrícula.");
		}
    }
    
    public Funcionario buscarPorEmail(String email) throws NegocioException {
    	
    	ValidadorDocumento.validarPermissao();
    	validarStringNulo(email, "E-mail");
    	
    	if (!ValidadorDocumento.isEmailValido(email)) {
			throw new NegocioException("E-mail inválido.");
		}
    	
    	try {
			Funcionario funcionarioEncontrado = FuncionarioDAO.buscarPorEmail(email);
			
			return funcionarioEncontrado;
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao tentar buscar Funcionário por E-mail.");
		}
    }
    
    public void terminar(Funcionario funcionario) throws NegocioException {
    	
        List<Cargo> cargosPermitidos = Arrays.asList(Cargo.GERENTE);
        ValidadorDocumento.validarPermissao(cargosPermitidos);
  
        Funcionario funcionarioLogado = SessaoUsuario.getFuncionario();
        if (funcionarioLogado.getMatriculaFunc().equals(funcionario.getMatriculaFunc())) {
            throw new NegocioException(
                "Você não pode terminar o seu próprio usuário.");
        }
        try {
            FuncionarioDAO.atualizarStatus(funcionario.getMatriculaFunc(),StatusFuncionario.INATIVO);

        } catch (PersistenciaException e) {
            throw new NegocioException("Erro ao terminar funcionário.");
        }
    }
    
    private void validarDadosPessoa(Pessoa pessoa) throws NegocioException {
    	
    	validarIdade(pessoa.getIdade());
    	validarGenero(pessoa.getGenero());
    	
		if (!ValidadorDocumento.isCpfValido(pessoa.getCpf())) {
			throw new NegocioException("CPF inválido.");
		}
		
		if (!ValidadorDocumento.isEmailValido(pessoa.getEmail())) {
			throw new NegocioException("E-mail inválido.");
		}
		
		if (!ValidadorDocumento.isCepValido(pessoa.getCep())) {
			throw new NegocioException("CEP inválido.");
		}
		
		if (!ValidadorDocumento.isTelefoneValido(pessoa.getTelefone())) {
			throw new NegocioException("Telefone inválido.");
		}
		
		if (pessoa.getSenhaHash().length() < 6) {
			throw new NegocioException("A senha deve ter pelo menos 6 caracteres.");
		}
    }
    
    private void validarDadosFuncionario(Funcionario funcionario) throws NegocioException {
    	
    	validarRegistroProfissional(funcionario);
    	validarDataAdmissao(funcionario.getDataAdmissao());
    	validarSalario(funcionario.getSalario());
    }
    
    private void validarAtributosNulos(Funcionario funcionario) throws NegocioException {
    	
    	if (funcionario == null) {
			throw new NegocioException("Funcionário inválido.");
		}
    	
    	// Verifica se todos os atributos da classe Pessoa são nulos
		validarStringNulo(funcionario.getCpf(), "CPF");
		validarStringNulo(funcionario.getNomeCompleto(), "Nome Completo");
		validarStringNulo(Character.toString(funcionario.getGenero()), "Gênero");
		validarStringNulo(funcionario.getLogradouro(), "Logradouro");
		validarStringNulo(funcionario.getBairro(), "Bairro");
		validarStringNulo(funcionario.getCep(), "CEP");
		validarStringNulo(funcionario.getTelefone(), "Telefone");
		validarStringNulo(funcionario.getEmail(), "Email");
		validarStringNulo(funcionario.getSenhaHash(), "Senha");
		
		validarObjetoNulo(funcionario.getDataNasc(), "Data de Nascimento");
		
		// Verifica se os atributos da classe Funcionário são nulos
		validarObjetoNulo(funcionario.getDataAdmissao(), "Data de Admissão");
		validarObjetoNulo(funcionario.getStatusFuncionario(), "Status do Funcionário");
    }
    
    private void validarStringNulo(String valor, String nomeCampo) throws NegocioException {
    	
    	if (valor == null || valor.isBlank()) {
			throw new NegocioException(String.format("O campo %s é obrigatório.", nomeCampo));
		}
    }
    
    private void validarObjetoNulo(Object valor, String nomeCampo) throws NegocioException {
    	
    	if (valor == null) {
    		throw new NegocioException(String.format("O campo %s é obrigatório.", nomeCampo));
		}
    }
    
    private void validarDataAdmissao(LocalDate dataAdmissao)  throws NegocioException {
    	
    	if (dataAdmissao.isAfter(LocalDate.now())) {
			throw new NegocioException("A Data de Admissão não pode ser no futuro.");
		}
    }
    
    private void validarSalario(double salario) throws NegocioException {
    	
    	if (salario <= 0 || salario > 100000) {
			throw new NegocioException("Salário inválido.");
		}
    }
    
	private void validarGenero(char genero) throws NegocioException {
		
		char upper = Character.toUpperCase(genero);
		
		if (!(upper == 'F' || upper == 'M')) {
			throw new NegocioException("Gênero inválido.");
		}
	}
    
    private void validarIdade(int idade) throws NegocioException {
    	
    	if (idade < 14) {
			throw new NegocioException("Idade inválida.");
		}
    }
    
    private void validarMatricula(String matricula) throws NegocioException {
    	
    	if (!ValidadorDocumento.isMatriculaFuncionarioValida(matricula)) {
			throw new NegocioException("Matrícula inválida.");
		}
    }
    
    private void validarCpfDuplicado(String cpf) throws NegocioException {
    	
    	Funcionario funcionarioEncontrado = buscarPorCpf(cpf);
    	
    	if (funcionarioEncontrado != null) {
			throw new NegocioException("Este CPF já está cadastrado.");
		}
    }
    
    private void validarEmailDuplicado(String email) throws NegocioException {
    	
    	Funcionario funcionarioEncontrado = buscarPorEmail(email);
    	
    	if (funcionarioEncontrado != null) {
			throw new NegocioException("Este e-mail já está cadastrado.");
		}
    }
    
    private void validarAtualizacaoGerente(Funcionario funcionario, Funcionario funcionarioEncontrado) throws NegocioException {
    	
    	Funcionario funcionarioLogado = SessaoUsuario.getFuncionario();
    	
    	if (funcionarioLogado.getMatriculaFunc().equals(funcionarioEncontrado.getMatriculaFunc())) {
			
    		if (!funcionario.getCargo().equals(Cargo.GERENTE)) {
				throw new NegocioException("Você não tem permissão para alterar o próprio cargo.");
			}
    		
    		if (funcionario.getSalario() != funcionarioEncontrado.getSalario()) {
    			throw new NegocioException("Você não tem permissão para alterar o próprio salário.");
			}
    		SessaoUsuario.setFuncionarioLogado(funcionario);
		}
    }
    
    private void validarRegistroProfissional(Funcionario funcionario) throws NegocioException {
        if (funcionario instanceof Instrutor) {
            Instrutor instrutor = (Instrutor) funcionario;
            if (!ValidadorDocumento.isRegistroConselhoValido(instrutor.getCref())) {
                throw new NegocioException("O CREF é obrigatório e deve ser válido para o cargo de Instrutor.");
            }
        } else if (funcionario instanceof Gerente) {
            Gerente gerente = (Gerente) funcionario;
            if (!ValidadorDocumento.isRegistroConselhoValido(gerente.getCra())) {
                throw new NegocioException("O CRA é obrigatório e deve ser válido para o cargo de Gerente.");
            }
        }
    }
    
    private void enviarEmailBoasVindas(String email, String nomeFuncionario) {
    	new Thread(() -> {
    		try {
    			EmailService emailService = new EmailService();
    			emailService.enviarEmailBoasVindas(email, nomeFuncionario);
    		} catch (RuntimeException e) {
    			System.err.println("Funcionário cadastrado, mas falhou ao enviar e-mail: " + e.getMessage());
    		}
    	}).start();
    }

}