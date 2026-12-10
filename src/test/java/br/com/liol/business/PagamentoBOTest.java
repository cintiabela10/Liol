package br.com.liol.business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import br.com.liol.data.AlunoDAO;
import br.com.liol.data.AssinaturaDAO;
import br.com.liol.data.PagamentoDAO;
import br.com.liol.entities.Aluno;
import br.com.liol.entities.Assinatura;
import br.com.liol.entities.Pagamento;
import br.com.liol.entities.enums.StatusMatricula;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.exceptions.PersistenciaException;

class PagamentoBOTest {

    private static class AlunoDAOFalso extends AlunoDAO {
        private final Aluno aluno;

        AlunoDAOFalso(Aluno aluno) {
            this.aluno = aluno;
        }

        @Override
        public Aluno buscarPorId(String matriculaAluno) {
            return aluno;
        }
    }

    private static class AssinaturaDAOFalso extends AssinaturaDAO {
        private final Assinatura assinatura;

        AssinaturaDAOFalso(Assinatura assinatura) {
            this.assinatura = assinatura;
        }

        @Override
        public Assinatura buscarMaisRecentePorAluno(String matriculaAluno) {
            return assinatura;
        }
    }

    private static class PagamentoDAOFalso extends PagamentoDAO {
        private Pagamento salvo;
        private final boolean falhar;

        PagamentoDAOFalso(boolean falhar) {
            this.falhar = falhar;
        }

        @Override
        public void inserir(Pagamento pagamento) throws PersistenciaException {
            if (falhar) {
                throw new PersistenciaException("falha simulada");
            }
            this.salvo = pagamento;
        }
    }

    private Aluno criarAluno(StatusMatricula status) {
        Aluno aluno = new Aluno();
        aluno.setMatriculaAluno("ALU0001");
        aluno.setMatricula(status);
        return aluno;
    }

    private Assinatura criarAssinatura(double valor) {
        Assinatura assinatura = new Assinatura();
        assinatura.setMatriculaAluno("ALU0001");
        assinatura.setValorFinal(valor);
        return assinatura;
    }

    private Pagamento criarPagamento(String matricula) {
        Pagamento pagamento = new Pagamento();
        pagamento.setMatriculaAluno(matricula);
        return pagamento;
    }

    private PagamentoBO criarBO(Aluno aluno, Assinatura assinatura, PagamentoDAOFalso pagamentoDAO) {
        return new PagamentoBO(pagamentoDAO, new AlunoDAOFalso(aluno), new AssinaturaDAOFalso(assinatura));
    }

    @Test
    void deveRegistrarPagamentoComValorEDataAutomaticosParaMatriculaAtiva() throws NegocioException {
        PagamentoDAOFalso dao = new PagamentoDAOFalso(false);
        PagamentoBO bo = criarBO(criarAluno(StatusMatricula.ATIVA), criarAssinatura(99.90), dao);

        bo.registrar(criarPagamento("ALU0001"));

        assertNotNull(dao.salvo);
        assertEquals(99.90, dao.salvo.getValorPago(), 0.001);
        assertEquals(LocalDate.now(), dao.salvo.getDataPagamento());
    }

    @Test
    void deveSobrescreverValorEDataInformadosManualmente() throws NegocioException {
        PagamentoDAOFalso dao = new PagamentoDAOFalso(false);
        PagamentoBO bo = criarBO(criarAluno(StatusMatricula.ATIVA), criarAssinatura(120.00), dao);

        Pagamento pagamento = criarPagamento("ALU0001");
        pagamento.setValorPago(1.00);
        pagamento.setDataPagamento(LocalDate.of(2000, 1, 1));

        bo.registrar(pagamento);

        assertEquals(120.00, dao.salvo.getValorPago(), 0.001);
        assertEquals(LocalDate.now(), dao.salvo.getDataPagamento());
    }

    @Test
    void deveRecusarMatriculaExpirada() {
        PagamentoDAOFalso dao = new PagamentoDAOFalso(false);
        PagamentoBO bo = criarBO(criarAluno(StatusMatricula.EXPIRADA), criarAssinatura(99.90), dao);

        assertThrows(NegocioException.class, () -> bo.registrar(criarPagamento("ALU0001")));
        assertNull(dao.salvo);
    }

    @Test
    void deveRecusarMatriculaCancelada() {
        PagamentoDAOFalso dao = new PagamentoDAOFalso(false);
        PagamentoBO bo = criarBO(criarAluno(StatusMatricula.CANCELADA), criarAssinatura(99.90), dao);

        assertThrows(NegocioException.class, () -> bo.registrar(criarPagamento("ALU0001")));
        assertNull(dao.salvo);
    }

    @Test
    void deveRecusarAlunoInexistente() {
        PagamentoDAOFalso dao = new PagamentoDAOFalso(false);
        PagamentoBO bo = criarBO(null, criarAssinatura(99.90), dao);

        assertThrows(NegocioException.class, () -> bo.registrar(criarPagamento("ALU9999")));
        assertNull(dao.salvo);
    }

    @Test
    void deveRecusarAlunoSemAssinatura() {
        PagamentoDAOFalso dao = new PagamentoDAOFalso(false);
        PagamentoBO bo = criarBO(criarAluno(StatusMatricula.ATIVA), null, dao);

        assertThrows(NegocioException.class, () -> bo.registrar(criarPagamento("ALU0001")));
        assertNull(dao.salvo);
    }

    @Test
    void deveRecusarAssinaturaComValorInvalido() {
        PagamentoDAOFalso dao = new PagamentoDAOFalso(false);
        PagamentoBO bo = criarBO(criarAluno(StatusMatricula.ATIVA), criarAssinatura(0), dao);

        assertThrows(NegocioException.class, () -> bo.registrar(criarPagamento("ALU0001")));
        assertNull(dao.salvo);
    }

    @Test
    void deveRecusarPagamentoNulo() {
        PagamentoDAOFalso dao = new PagamentoDAOFalso(false);
        PagamentoBO bo = criarBO(criarAluno(StatusMatricula.ATIVA), criarAssinatura(99.90), dao);

        assertThrows(NegocioException.class, () -> bo.registrar(null));
    }

    @Test
    void deveRecusarMatriculaEmBranco() {
        PagamentoDAOFalso dao = new PagamentoDAOFalso(false);
        PagamentoBO bo = criarBO(criarAluno(StatusMatricula.ATIVA), criarAssinatura(99.90), dao);

        assertThrows(NegocioException.class, () -> bo.registrar(criarPagamento("   ")));
    }

    @Test
    void deveConverterFalhaDePersistenciaEmNegocioException() {
        PagamentoDAOFalso dao = new PagamentoDAOFalso(true);
        PagamentoBO bo = criarBO(criarAluno(StatusMatricula.ATIVA), criarAssinatura(99.90), dao);

        assertThrows(NegocioException.class, () -> bo.registrar(criarPagamento("ALU0001")));
    }
}
