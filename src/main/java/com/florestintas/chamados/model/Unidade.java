package com.florestintas.chamados.model;

public class Unidade {
    private final Long idUnidade;
    private final String codigoLoja; // 001, 011, 013, 015, 105 ou 107
    private final boolean ativa;

    public Unidade(Long idUnidade, String codigoLoja, boolean ativa) {
        this.idUnidade = idUnidade;
        this.codigoLoja = codigoLoja;
        this.ativa = ativa;
    }

    public Long getIdUnidade() {
        return idUnidade;
    }

    public String getCodigoLoja() {
        return codigoLoja;
    }

    public boolean isAtiva() {
        return ativa;
    }
}