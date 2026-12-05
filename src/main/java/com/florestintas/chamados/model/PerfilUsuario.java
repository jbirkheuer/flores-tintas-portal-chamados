package com.florestintas.chamados.model;

public enum PerfilUsuario {
    LOJA("Colaborador de Loja"),
    TI("Analista de TI");

    private final String rotulo;

    PerfilUsuario(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}