package br.com.liol.entities;

import br.com.liol.entities.enums.AreaMuscular;

public class Exercicio {
    private int idExercicio;
    private String nomeExercicio;
    private AreaMuscular areaMuscular;

    public Exercicio() {}

    public Exercicio(int idExercicio, String nomeExercicio, AreaMuscular areaMuscular) {
        this.idExercicio = idExercicio;
        this.nomeExercicio = nomeExercicio;
        this.areaMuscular = areaMuscular;
    }

    public int getIdExercicio() { return idExercicio; }
    public void setIdExercicio(int idExercicio) { this.idExercicio = idExercicio; }

    public String getNomeExercicio() { return nomeExercicio; }
    public void setNomeExercicio(String nomeExercicio) { this.nomeExercicio = nomeExercicio; }

    public AreaMuscular getAreaMuscular() { return areaMuscular; }
    public void setAreaMuscular(AreaMuscular areaMuscular) { this.areaMuscular = areaMuscular; }

    @Override
    public String toString() {
        return nomeExercicio + " (" + areaMuscular + ")";
    }
}