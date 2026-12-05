package com.florestintas.chamados.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistoricoChamado {
    private final Long idHistorico;
    private final String autorLogin;
    private final String statusAnterior;
    private final StatusChamado statusNovo;
    private final String observacao;
    private final LocalDateTime registradoEm;

    public HistoricoChamado(Long idHistorico, String autorLogin, String statusAnterior,
                            StatusChamado statusNovo, String observacao) {
        this.idHistorico = idHistorico;
        this.autorLogin = autorLogin;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.observacao = observacao;
        this.registradoEm = LocalDateTime.now();
    }

    public Long getIdHistorico() {
        return idHistorico;
    }

    public String getAutorLogin() {
        return autorLogin;
    }

    public String getStatusAnterior() {
        return statusAnterior;
    }

    public StatusChamado getStatusNovo() {
        return statusNovo;
    }

    public String getObservacao() {
        return observacao;
    }

    public String getDataFormatada() {
        return registradoEm.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}