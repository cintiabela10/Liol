package br.com.liol.entities;

import br.com.liol.entities.enums.Cargo;

public class Recepcionista extends Funcionario {

    public Recepcionista() {
        setSalario(1542.00);
    }

    @Override
    public Cargo getCargo() { return Cargo.RECEPCIONISTA; }

    @Override
    public String getRegistroConselho() { return "N/A"; }
}