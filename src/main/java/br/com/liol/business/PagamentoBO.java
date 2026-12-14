package br.com.liol.business;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.com.liol.data.AlunoDAO;
import br.com.liol.data.AssinaturaDAO;
import br.com.liol.data.PagamentoDAO;
import br.com.liol.entities.Aluno;
import br.com.liol.entities.Assinatura;
import br.com.liol.entities.Pagamento;
import br.com.liol.entities.enums.StatusMatricula;
import br.com.liol.entities.enums.StatusPagamento;
import br.com.liol.entities.enums.TipoPlano;
import br.com.liol.exceptions.NegocioException;
import br.com.liol.exceptions.PersistenciaException;
import br.com.liol.entities.Plano;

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
            if (pagamento.getStatusPagamento() == null) {
                pagamento.setStatusPagamento(StatusPagamento.PAGO);
            }

            pagamentoDAO.inserir(pagamento);
        } catch (PersistenciaException e) {
            throw new NegocioException("Não foi possível registrar o pagamento: " + e.getMessage());
        }
    }

    public void gerarParcelas(String matriculaAluno, TipoPlano plano, int quantidadeParcelas, String formaPagamento) throws NegocioException {
        if (plano == null) {
            throw new NegocioException("Selecione um plano válido.");
        }
        gerarParcelasInterno(matriculaAluno, obterNomePlano(plano), obterValorPlano(plano), quantidadeParcelas);
    }

    public void gerarParcelas(String matriculaAluno, Plano plano, int quantidadeParcelas, String formaPagamento) throws NegocioException {
        if (plano == null) {
            throw new NegocioException("Selecione um plano válido.");
        }
        gerarParcelasInterno(matriculaAluno, plano.getNome(), plano.getValor(), quantidadeParcelas);
    }

    private void gerarParcelasInterno(String matriculaAluno, String nomePlano, double valorTotalPlano, int quantidadeParcelas) throws NegocioException {
        if (matriculaAluno == null || matriculaAluno.isBlank()) {
            throw new NegocioException("A matrícula do aluno é obrigatória.");
        }
        if (quantidadeParcelas <= 0) {
            throw new NegocioException("A quantidade de parcelas deve ser maior que zero.");
        }

        String matricula = matriculaAluno.trim();

        try {
            Aluno aluno = alunoDAO.buscarPorId(matricula);
            validarMatriculaAtiva(aluno);

            double valorParcela = valorTotalPlano / quantidadeParcelas;
            String cpfAdm = (SessaoUsuario.getFuncionario() != null)
                    ? SessaoUsuario.getFuncionario().getCpf()
                    : null;

            for (int i = 0; i < quantidadeParcelas; i++) {
                Pagamento parcela = new Pagamento();
                parcela.setMatriculaAluno(matricula);
                parcela.setValorPago(valorParcela);
                parcela.setFormaPagamento(nomePlano + " (" + (i + 1) + "/" + quantidadeParcelas + ")");
                parcela.setCpfResponsavel(cpfAdm);
                parcela.setDataPagamento(LocalDate.now().plusMonths(i));
                parcela.setStatusPagamento(i == 0 ? StatusPagamento.PAGO : StatusPagamento.PENDENTE);

                pagamentoDAO.inserir(parcela);
            }
        } catch (PersistenciaException e) {
            throw new NegocioException("Erro ao gerar parcelas do plano: " + e.getMessage());
        }
    }

    public void removerParcelasPendentes(String matriculaAluno) throws NegocioException {
        if (matriculaAluno == null || matriculaAluno.isBlank()) {
            return;
        }
        try {
            List<Pagamento> lista = pagamentoDAO.listarPorAluno(matriculaAluno.trim());
            for (Pagamento p : lista) {
                if (p.getStatusPagamento() != StatusPagamento.PAGO) {
                    pagamentoDAO.excluir(p.getIdPagamento());
                }
            }
        } catch (PersistenciaException e) {
            throw new NegocioException("Erro ao limpar parcelas pendentes do plano anterior: " + e.getMessage());
        }
    }

    public void pagarParcela(int idPagamento, String formaPagamento) throws NegocioException {
        try {
            Pagamento pagamento = pagamentoDAO.buscarPorId(idPagamento);
            if (pagamento == null) {
                throw new NegocioException("Pagamento não encontrado.");
            }
            if (pagamento.getStatusPagamento() == StatusPagamento.PAGO) {
                throw new NegocioException("Esta parcela já está paga.");
            }

            pagamento.setStatusPagamento(StatusPagamento.PAGO);
            pagamento.setDataPagamento(LocalDate.now());
            pagamento.setFormaPagamento(formaPagamento);

            if (SessaoUsuario.getFuncionario() != null) {
                pagamento.setCpfResponsavel(SessaoUsuario.getFuncionario().getCpf());
            }

            pagamentoDAO.atualizar(pagamento);
        } catch (PersistenciaException e) {
            throw new NegocioException("Erro ao confirmar pagamento: " + e.getMessage());
        }
    }

    public void excluirPagamento(int idPagamento) throws NegocioException {
        try {
            pagamentoDAO.excluir(idPagamento);
        } catch (PersistenciaException e) {
            throw new NegocioException("Erro ao excluir pagamento: " + e.getMessage());
        }
    }

    public List<Pagamento> listarPorAluno(String matriculaAluno) throws NegocioException {
        if (matriculaAluno == null || matriculaAluno.isBlank()) {
            throw new NegocioException("Matrícula do aluno inválida.");
        }
        try {
            return pagamentoDAO.listarPorAluno(matriculaAluno.trim());
        } catch (PersistenciaException e) {
            throw new NegocioException("Erro ao listar pagamentos do aluno: " + e.getMessage());
        }
    }

    public List<Pagamento> listarParcelasPlanoAtual(String matriculaAluno, LocalDate dataInicioPlano) throws NegocioException {
        List<Pagamento> todos = listarPorAluno(matriculaAluno);
        if (dataInicioPlano == null) {
            return todos;
        }

        LocalDate inicioMes = dataInicioPlano.withDayOfMonth(1);
        List<Pagamento> atuais = new ArrayList<>();

        for (Pagamento p : todos) {
            if (p.getDataPagamento() != null && !p.getDataPagamento().isBefore(inicioMes)) {
                atuais.add(p);
            }
        }
        return atuais;
    }

    public String verificarStatusQuitacao(List<Pagamento> pagamentos) {
        if (pagamentos == null || pagamentos.isEmpty()) {
            return "Nenhuma parcela registrada";
        }

        int pagas = 0;
        for (Pagamento p : pagamentos) {
            if (p.getStatusPagamento() == StatusPagamento.PAGO) {
                pagas++;
            }
        }

        int total = pagamentos.size();
        int porcentagem = (pagas * 100) / total;

        if (pagas == total) {
            return "100% Pago (" + pagas + "/" + total + ")";
        } else {
            return porcentagem + "% Pago (" + pagas + "/" + total + " parcelas)";
        }
    }

    private double obterValorPlano(TipoPlano plano) {
        switch (plano) {
            case MENSAL:
                return 60.00;
            case TRIMESTRAL:
                return 180.00;
            case SEMESTRAL:
                return 360.00;
            default:
                return 720.00;
        }
    }

    private String obterNomePlano(TipoPlano plano) {
        switch (plano) {
            case MENSAL:
                return "Mensal";
            case TRIMESTRAL:
                return "Trimestral";
            case SEMESTRAL:
                return "Semestral";
            default:
                return "Anual";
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