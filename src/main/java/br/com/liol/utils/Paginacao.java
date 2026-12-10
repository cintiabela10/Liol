package br.com.liol.utils;

import java.util.Collections;
import java.util.List;

public class Paginacao<T> {

    private List<T> dados;
    private int dadosPorPagina;
    private int paginaAtual;

    public Paginacao(List<T> dados, int dadosPorPagina) {
        this.dados = dados;
        this.dadosPorPagina = dadosPorPagina;
        this.paginaAtual = 1;
    }

    public int getPaginaAtual() {
        return paginaAtual;
    }

    public void setPaginaAtual(int paginaAtual) {
        this.paginaAtual = paginaAtual;
    }

    public int getTotalPaginas() {
        if (dados == null || dados.isEmpty()) {
            return 1;
        }

        return (int) Math.ceil((double) dados.size() / dadosPorPagina);
    }

    public List<T> getPagina() {
        int inicio = (paginaAtual - 1) * dadosPorPagina;
        int fim = Math.min(inicio + dadosPorPagina, dados.size());

        if (inicio >= dados.size()) {
            return Collections.emptyList();
        }

        return dados.subList(inicio, fim);
    }

    public void setDados(List<T> dados) {
        this.dados = dados;
        paginaAtual = 1;
    }
}