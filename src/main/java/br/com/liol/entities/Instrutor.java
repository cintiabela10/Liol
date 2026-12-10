package br.com.liol.entities;

import br.com.liol.entities.enums.Cargo;

public class Instrutor extends Funcionario {
    private int cref;

    public Instrutor() {
        setSalario(2000.00);
    }

    public int getCref() { return cref; }
    public void setCref(int cref) { this.cref = cref; }

    @Override
    public Cargo getCargo() { return Cargo.INSTRUTOR; }

    @Override
    public String getRegistroConselho() { return String.valueOf(cref); }
}