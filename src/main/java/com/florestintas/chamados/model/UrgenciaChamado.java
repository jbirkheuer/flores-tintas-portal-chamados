package com.florestintas.chamados.model;

public enum UrgenciaChamado {
    CRITICA("Crítica", 1),
    ALTA("Alta", 2),
    MEDIA("Média", 3),
    BAIXA("Baixa", 4);

    private final String rotulo;
    private final int ordem;

    UrgenciaChamado(String rotulo, int ordem) {
        this.rotulo = rotulo;
        this.ordem = ordem;
    }

    public String getRotulo() {
        return rotulo;
    }

    public int getOrdem() {
        return ordem;
    }
}