package br.com.liol.utils;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class Ordenador {

    public static <T> void ordenarAZ(List<T> dados, Function<T,String> campo) {
        dados.sort(Comparator.comparing(campo, String.CASE_INSENSITIVE_ORDER));
    }

    public static <T> void ordenarZA(List<T> dados, Function<T,String> campo) {
        dados.sort(Comparator.comparing(campo, String.CASE_INSENSITIVE_ORDER).reversed());
    }
}