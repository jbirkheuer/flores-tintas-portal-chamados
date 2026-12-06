package com.florestintas.chamados.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Chamado {
    private Long idChamado;

    @NotBlank(message = "Selecione uma loja válida (001, 011, 013, 015, 105 ou 107).")
    @Pattern(regexp = "001|011|013|015|105|107",
             message = "Código de loja inválido. Use apenas 001, 011, 013, 015, 105 ou 107.")
    private String codigoLoja;

    @NotNull(message = "Selecione a categoria do chamado.")
    private CategoriaChamado categoria;

    @Size(max = 120, message = "A modalidade de 'Outros' deve ter no máximo 120 caracteres.")
    private String modalidadeOutros;

    @NotNull(message = "Selecione o nível de urgência.")
    private UrgenciaChamado urgencia;

    private StatusChamado status = StatusChamado.ABERTO;

    @NotBlank(message = "Informe um título curto para o chamado.")
    @Size(max = 120, message = "O título deve ter no máximo 120 caracteres.")
    private String titulo;

    @NotBlank(message = "Descreva o ocorrido para facilitar o atendimento.")
    @Size(max = 1500, message = "A descrição deve ter no máximo 1500 caracteres.")
    private String descricao;

    @Size(max = 255, message = "A referência de evidência deve ter no máximo 255 caracteres.")
    private String referenciaEvidencia;

    private String abertoPorLogin;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;
    private List<HistoricoChamado> historico = new ArrayList<>();

    public Long getIdChamado() {
        return idChamado;
    }

    public void setIdChamado(Long idChamado) {
        this.idChamado = idChamado;
    }

    public String getCodigoLoja() {
        return codigoLoja;
    }

    public void setCodigoLoja(String codigoLoja) {
        this.codigoLoja = codigoLoja;
    }

    public CategoriaChamado getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaChamado categoria) {
        this.categoria = categoria;
    }

    public String getModalidadeOutros() {
        return modalidadeOutros;
    }

    public void setModalidadeOutros(String modalidadeOutros) {
        this.modalidadeOutros = modalidadeOutros;
    }

    public String getCategoriaExibicao() {
        if (categoria == null) {
            return "";
        }
        if (categoria == CategoriaChamado.OUTROS && modalidadeOutros != null && !modalidadeOutros.isBlank()) {
            return categoria.getRotulo() + " — " + modalidadeOutros.trim();
        }
        return categoria.getRotulo();
    }

    public UrgenciaChamado getUrgencia() {
        return urgencia;
    }

    public void setUrgencia(UrgenciaChamado urgencia) {
        this.urgencia = urgencia;
    }

    public StatusChamado getStatus() {
        return status;
    }

    public void setStatus(StatusChamado status) {
        this.status = status;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getReferenciaEvidencia() {
        return referenciaEvidencia;
    }

    public void setReferenciaEvidencia(String referenciaEvidencia) {
        this.referenciaEvidencia = referenciaEvidencia;
    }

    public String getAbertoPorLogin() {
        return abertoPorLogin;
    }

    public void setAbertoPorLogin(String abertoPorLogin) {
        this.abertoPorLogin = abertoPorLogin;
    }

    public String getCriadoEmFormatado() {
        return criadoEm == null ? "" : criadoEm.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public String getAtualizadoEmFormatado() {
        return atualizadoEm == null ? "" : atualizadoEm.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public void setAtualizadoEm(LocalDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }

    public List<HistoricoChamado> getHistorico() {
        return historico;
    }

    public void setHistorico(List<HistoricoChamado> historico) {
        this.historico = historico;
    }
}