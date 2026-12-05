package com.florestintas.chamados.model;

public enum StatusChamado {
    ABERTO("Aberto", "○"),
    EM_ANDAMENTO("Em Andamento", "↻"),
    AGUARDANDO_CITEL("Aguardando CITEL", "⏳"),
    CONCLUIDO("Concluído", "✔");

    private final String rotulo;
    private final String simbolo;

    StatusChamado(String rotulo, String simbolo) {
        this.rotulo = rotulo;
        this.simbolo = simbolo;
    }

    public String getRotulo() {
        return rotulo;
    }

    public String getSimbolo() {
        return simbolo;
    }
}