package br.com.liol.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class Pesquisador {

    @SafeVarargs
    public static <T> List<T> pesquisar(List<T> dados, String termo, Function<T, String>... campos) {
        List<T> resultado = new ArrayList<>();
        termo = termo.toLowerCase().trim();

        if (termo.isEmpty()) {
            resultado.addAll(dados);
            return resultado;
        }

        for (T item : dados) {
            for (Function<T, String> campo : campos) {
                String valor = campo.apply(item);
                
                if (valor != null && valor.toLowerCase().contains(termo)) {
                    resultado.add(item);
                    break;
                }
            }
        }
        return resultado;
    }
}