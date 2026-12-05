package com.florestintas.chamados.model;

public enum CategoriaChamado {
    PDV("PDV / Frente de Caixa"),
    IMPRESSORA_FISCAL("Impressora Fiscal"),
    MAQUINA_TINTOMETRICA("Máquina Tintométrica"),
    ERP_AUTCOM("ERP AutCom / CITEL"),
    OUTROS("Outros / Infraestrutura");

    private final String rotulo;

    CategoriaChamado(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}