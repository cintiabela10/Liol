package br.com.liol.entities.enums;

public enum AreaMuscular {
	
	SUPERIOR_ANTERIOR("Superior (Anterior)"),
	SUPERIOR_POSTERIOR("Superior (Posterior)"),
    INFERIOR("Inferior"),
	CORPO_INTEIRO("Corpo Inteiro");

    private final String descricao;

    AreaMuscular(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
    
    public static AreaMuscular fromDescricao(String descricao) {
        for (AreaMuscular area : values()) {
            if (area.toString().equalsIgnoreCase(descricao)) {
                return area;
            }
        }

        throw new IllegalArgumentException("Área muscular inválida: " + descricao);
    }

}
