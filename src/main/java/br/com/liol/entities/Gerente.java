package br.com.liol.entities;

import br.com.liol.entities.enums.Cargo;

public class Gerente extends Funcionario {
    private int cra;

    public Gerente() {
        setSalario(5000.00);
    }

    public int getCra() { return cra; }
    public void setCra(int cra) { this.cra = cra; }

    @Override
    public Cargo getCargo() { return Cargo.GERENTE; }

    @Override
    public String getRegistroConselho() { return String.valueOf(cra); }
}