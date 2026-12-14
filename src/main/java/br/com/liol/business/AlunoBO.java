package br.com.liol.business;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import br.com.liol.data.AlunoDAO;
import br.com.liol.entities.Aluno;
import br.com.liol.entities.Pessoa;
import br.com.liol.entities.enums.Cargo;
import br.com.liol.entities.enums.StatusMatricula;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.exceptions.PersistenciaException;
import br.com.liol.utils.ValidadorDocumento;

public class AlunoBO {
	
	private final AlunoDAO AlunoDAO;
	
	public AlunoBO() {
		this(new AlunoDAO());
	}
	
	public AlunoBO(AlunoDAO alunoDAO) {
		this.AlunoDAO = alunoDAO;
	}

	public void cadastrar(Aluno aluno) throws NegocioException {
		
		List<Cargo> cargosPermitidos = Arrays.asList(Cargo.GERENTE, Cargo.RECEPCIONISTA);
		ValidadorDocumento.validarPermissao(cargosPermitidos);
		validarAtributosNulos(aluno);
		validarDadosPessoa(aluno);
		validarDadosAluno(aluno);
		
		validarCpfDuplicado(aluno.getCpf());
		
		aluno.setDataInscricao(LocalDate.now());
		
		try {
			AlunoDAO.inserir(aluno);
		} catch (PersistenciaException e) {
			e.printStackTrace();
			throw new NegocioException("Erro ao tentar salvar os dados do Aluno.");
		}
	}
	
	public void atualizar(Aluno aluno) throws NegocioException {
		
		List<Cargo> cargosPermitidos = Arrays.asList(Cargo.GERENTE,Cargo.RECEPCIONISTA);
		ValidadorDocumento.validarPermissao(cargosPermitidos);
		validarAtributosNulos(aluno);
		validarDadosPessoa(aluno);
		validarDadosAluno(aluno);
		
		Aluno alunoEncontrado = buscarPorMatricula(aluno.getMatriculaAluno());
			
		if (alunoEncontrado == null) {
			throw new NegocioException("Aluno não encontrado.");
		}
		
		String cpfLimpo = ValidadorDocumento.limparNumeros(aluno.getCpf());
		if (!cpfLimpo.equals(alunoEncontrado.getCpf())) {
			throw new NegocioException("Não é permitido alterar o CPF de um aluno.");
		}
		
		if (!aluno.getDataInscricao().equals(alunoEncontrado.getDataInscricao())) {
			throw new NegocioException("Não é permitido alterar a data de inscrição de um aluno.");
		}
		
		try {
			AlunoDAO.atualizar(aluno);
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao tentar atualizar os dados de: " + aluno);
		}
	}
	
	public List<Aluno> listarTodos() throws NegocioException {
		
		ValidadorDocumento.validarPermissao();
		
		try {
			List<Aluno> todosAlunos = AlunoDAO.listarTodos();
			return todosAlunos;
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao tentar listar os Alunos.");
		}
	}
	
	public List<Aluno> listarPorStatus(StatusMatricula statusMatricula) throws NegocioException {
		
		ValidadorDocumento.validarPermissao();
		validarObjetoNulo(statusMatricula, "Status da Matrícula");
		
		try {
			List<Aluno> alunosEncontrados = AlunoDAO.listarPorStatus(statusMatricula);
			return alunosEncontrados;
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao tentar listar os Alunos por Status da Matrícula.");
		}
	}
		
	public Aluno buscarPorCpf(String cpf) throws NegocioException {
		
		ValidadorDocumento.validarPermissao();
		validarStringNulo(cpf, "CPF");
		
		if (!ValidadorDocumento.isCpfValido(cpf)) {
			throw new NegocioException("CPF inválido.");
		}
		
		try {
			Aluno alunoEncontrado = AlunoDAO.buscarPorCpf(cpf);
			
			return alunoEncontrado;
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao tentar buscar Aluno por CPF.");
		}
	}
	
	public Aluno buscarPorMatricula(String matricula) throws NegocioException {
		
		ValidadorDocumento.validarPermissao();
		validarStringNulo(matricula, "Matrícula");
		validarMatricula(matricula);
		
		try {
			Aluno alunoEncontrado = AlunoDAO.buscarPorId(matricula);
			
			return alunoEncontrado;
		} catch (PersistenciaException e) {
			throw new NegocioException("Erro ao tentar buscar Aluno por Matrícula.");
		}
	}
	
	public List<Aluno> buscarPorNome(String nome) throws NegocioException {
		
		ValidadorDocumento.validarPermissao();
		validarStringNulo(nome, "Nome do Aluno");
		String nomeLimpo = nome.trim();
		
		try {
			List<Aluno> alunosEncontrados = AlunoDAO.buscarPorNome(nomeLimpo);
			
			return alunosEncontrados;
		} catch (PersistenciaException e) {
			e.printStackTrace();
			throw new NegocioException("Erro ao tentar buscar Aluno por Nome.");
		}
	}
	
	public void inativar(Aluno aluno) throws NegocioException {
		
		List<Cargo> cargosPermitidos = Arrays.asList(Cargo.GERENTE, Cargo.RECEPCIONISTA);
		ValidadorDocumento.validarPermissao(cargosPermitidos);
		
		 Aluno alunoEncontrado = buscarPorMatricula(aluno.getMatriculaAluno());
		 alunoEncontrado.setMatricula(StatusMatricula.CANCELADA);
		 
		 atualizar(alunoEncontrado);
	}
	
	private void validarDadosPessoa(Pessoa pessoa) throws NegocioException {
		
		// Valida Gênero e Idade 
		validarGenero(pessoa.getGenero());
		validarIdade(pessoa.getIdade());
		
		// Valida CPF, E-mail, CEP e Telefone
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
	}
	
	private void validarDadosAluno(Aluno aluno) throws NegocioException {
		
		validarAltura(aluno.getAltura());
		validarPeso(aluno.getPeso());
		
	}
	
	private void validarAtributosNulos(Aluno aluno) throws NegocioException {
		
		if (aluno == null) {
			throw new NegocioException("Aluno inválido.");
		}
		
		// Verifica se todos os atributos da classe Pessoa são nulos (Atributos int e double nunca são nulos)
		validarStringNulo(aluno.getCpf(), "CPF");
		validarStringNulo(aluno.getNomeCompleto(), "Nome Completo");
		validarStringNulo(Character.toString(aluno.getGenero()), "Gênero");
		validarStringNulo(aluno.getLogradouro(), "Logradouro");
		validarStringNulo(aluno.getBairro(), "Bairro");
		validarStringNulo(aluno.getCep(), "CEP");
		validarStringNulo(aluno.getTelefone(), "Telefone");
		validarStringNulo(aluno.getEmail(), "Email");
		
		validarObjetoNulo(aluno.getDataNasc(), "Data de Nascimento");
		
		// Verifica se todos os atributos da classe Aluno são nulos (Atributos int e double nunca são nulos) (Matricula e o Status dela são definidos depois)
		validarObjetoNulo(aluno.getObjetivo(), "Objetivo");
		validarObjetoNulo(aluno.getTipoPlano(), "Tipo do Plano");
		validarObjetoNulo(aluno.getMatricula(), "Status da Matrícula");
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
	
	private void validarGenero(char genero) throws NegocioException {
		
		char upper = Character.toUpperCase(genero);
		
		if (!(upper == 'F' || upper == 'M')) {
			throw new NegocioException("Gênero inválido.");
		}
	}
	
	private void validarIdade(int idade) throws NegocioException {
		
		if (idade < 14) {
			throw new NegocioException("O Aluno não possui a idade mínima para se matricular.");
		}
	}
	
	private void validarAltura(double altura) throws NegocioException {
		
		if (altura < 0.5 || altura > 2.5) {
			throw new NegocioException("Altura inválida.");
		}
	}
	
	private void validarPeso(double peso) throws NegocioException {
		
		if (peso < 20 || peso > 350) {
			throw new NegocioException("Peso inválido.");
		}
	}
	
	private void validarMatricula(String matricula) throws NegocioException {
		
		if (!ValidadorDocumento.isMatriculaAlunoValida(matricula)) {
			throw new NegocioException("Matrícula inválida");
		}
	}
	
	private void validarCpfDuplicado(String cpf) throws NegocioException {
		
		Aluno alunoEncontrado = buscarPorCpf(cpf);
		
		if (alunoEncontrado != null) {
			throw new NegocioException("Este CPF já está cadastrado.");
		}
	}
	
}
