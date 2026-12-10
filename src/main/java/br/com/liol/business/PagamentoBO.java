package br.com.liol.business;

import java.time.LocalDate;

import br.com.liol.data.AlunoDAO;
import br.com.liol.data.AssinaturaDAO;
import br.com.liol.data.PagamentoDAO;
import br.com.liol.entities.Aluno;
import br.com.liol.entities.Assinatura;
import br.com.liol.entities.Pagamento;
import br.com.liol.entities.enums.StatusMatricula;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.exceptions.PersistenciaException;

public class PagamentoBO {

    private final PagamentoDAO pagamentoDAO;
    private final AlunoDAO alunoDAO;
    private final AssinaturaDAO assinaturaDAO;

    public PagamentoBO() {
        this(new PagamentoDAO(), new AlunoDAO(), new AssinaturaDAO());
    }

    public PagamentoBO(PagamentoDAO pagamentoDAO, AlunoDAO alunoDAO, AssinaturaDAO assinaturaDAO) {
        this.pagamentoDAO = pagamentoDAO;
        this.alunoDAO = alunoDAO;
        this.assinaturaDAO = assinaturaDAO;
    }

    public void registrar(Pagamento pagamento) throws NegocioException {
        validarDados(pagamento);

        String matricula = pagamento.getMatriculaAluno().trim();

        try {
            Aluno aluno = alunoDAO.buscarPorId(matricula);
            validarMatriculaAtiva(aluno);

            Assinatura assinatura = assinaturaDAO.buscarMaisRecentePorAluno(matricula);
            validarAssinatura(assinatura);

            pagamento.setMatriculaAluno(matricula);
            pagamento.setValorPago(assinatura.getValorFinal());
            pagamento.setDataPagamento(LocalDate.now());

            pagamentoDAO.inserir(pagamento);
        } catch (PersistenciaException e) {
            throw new NegocioException("Não foi possível registrar o pagamento: " + e.getMessage());
        }
    }

    private void validarDados(Pagamento pagamento) throws NegocioException {
        if (pagamento == null) {
            throw new NegocioException("Os dados do pagamento não podem ser nulos.");
        }

        String matricula = pagamento.getMatriculaAluno();
        if (matricula == null || matricula.isBlank()) {
            throw new NegocioException("A matrícula do aluno é obrigatória para registrar o pagamento.");
        }
    }

    private void validarMatriculaAtiva(Aluno aluno) throws NegocioException {
        if (aluno == null) {
            throw new NegocioException("Nenhum aluno encontrado com a matrícula informada.");
        }

        if (aluno.getMatricula() != StatusMatricula.ATIVA) {
            throw new NegocioException("Só é possível registrar pagamentos para matrículas ativas.");
        }
    }

    private void validarAssinatura(Assinatura assinatura) throws NegocioException {
        if (assinatura == null) {
            throw new NegocioException("O aluno não possui assinatura para gerar o valor do pagamento.");
        }

        if (assinatura.getValorFinal() <= 0) {
            throw new NegocioException("A assinatura do aluno possui um valor inválido.");
        }
    }
}