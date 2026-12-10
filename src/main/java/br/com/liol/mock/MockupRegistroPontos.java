package br.com.liol.mock;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import br.com.liol.entities.RegistroPonto;

public class MockupRegistroPontos {

    public static List<RegistroPonto> listar() {

        List<RegistroPonto> registros =
                new ArrayList<>();

        registros.add(criarRegistro(
                1,
                "FUNC001",
                LocalDate.of(2026, 12, 1),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0),
                LocalTime.of(13, 0),
                LocalTime.of(17, 0)));

        registros.add(criarRegistro(
                2,
                "FUNC002",
                LocalDate.of(2026, 12, 1),
                LocalTime.of(7, 45),
                LocalTime.of(12, 0),
                LocalTime.of(13, 0),
                LocalTime.of(16, 45)));

        registros.add(criarRegistro(
                3,
                "FUNC003",
                LocalDate.of(2026, 11, 30),
                LocalTime.of(8, 10),
                null,
                null,
                null));

        registros.add(criarRegistro(
                4,
                "FUNC004",
                LocalDate.of(2026, 11, 29),
                LocalTime.of(9, 0),
                LocalTime.of(12, 0),
                LocalTime.of(13, 0),
                LocalTime.of(18, 0)));

        registros.add(criarRegistro(
                5,
                "FUNC005",
                LocalDate.of(2026, 11, 28),
                LocalTime.of(8, 0),
                null,
                null,
                null));

        registros.add(criarRegistro(
                6,
                "FUNC001",
                LocalDate.of(2026, 11, 27),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0),
                LocalTime.of(13, 0),
                LocalTime.of(17, 0)));

        registros.add(criarRegistro(
                7,
                "FUNC002",
                LocalDate.of(2026, 11, 26),
                LocalTime.of(7, 30),
                LocalTime.of(12, 5),
                LocalTime.of(13, 5),
                LocalTime.of(16, 45)));

        registros.add(criarRegistro(
                8,
                "FUNC003",
                LocalDate.of(2026, 11, 25),
                LocalTime.of(8, 20),
                LocalTime.of(12, 20),
                LocalTime.of(13, 20),
                LocalTime.of(17, 20)));

        registros.add(criarRegistro(
                9,
                "FUNC004",
                LocalDate.of(2026, 11, 24),
                LocalTime.of(8, 5),
                null,
                null,
                null));

        registros.add(criarRegistro(
                10,
                "FUNC005",
                LocalDate.of(2026, 11, 23),
                LocalTime.of(8, 15),
                LocalTime.of(12, 10),
                LocalTime.of(13, 10),
                LocalTime.of(17, 10)));

        return registros;
    }

    private static RegistroPonto criarRegistro(
            int id,
            String matricula,
            LocalDate data,
            LocalTime entrada,
            LocalTime intervalo,
            LocalTime retorno,
            LocalTime saida) {

        RegistroPonto registro =
                new RegistroPonto();

        registro.setIdPonto(id);
        registro.setMatriculaFunc(matricula);
        registro.setDataRegistro(data);
        registro.setHoraEntrada(entrada);
        registro.setHoraIntervalo(intervalo);
        registro.setHoraRetorno(retorno);
        registro.setHoraSaida(saida);

        return registro;
    }
}