package br.com.liol.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class Filtro {

    public static <T, V> List<T> filtrar(List<T> dados, Function<T, V> campo, List<V> valoresPermitidos) {
        List<T> resultado = new ArrayList<>();

        if (valoresPermitidos == null || valoresPermitidos.isEmpty()) {
            resultado.addAll(dados);
            return resultado;
        }

        for (T item : dados) {
            V valorCampo = campo.apply(item);

            if (valoresPermitidos.contains(valorCampo)) {
                resultado.add(item);
            }
        }
        return resultado;
    }
}