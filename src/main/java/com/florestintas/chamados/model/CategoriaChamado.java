package com.florestintas.chamados.model;

public enum CategoriaChamado {
    BALCAO_VENDAS("Balcão/Vendas"),
    CAIXA("Caixa"),
    IMPRESSORAS("Impressoras"),
    MAQUINA_TINTOMETRICA("Máquina Tintométrica"),
    RELATORIOS_AUTCOM("Relatórios (AutCom)"),
    INFRAESTRUTURA("Infraestrutura"),
    OUTROS("Outros");

    private final String rotulo;

    CategoriaChamado(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}