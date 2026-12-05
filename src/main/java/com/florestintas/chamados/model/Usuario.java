package com.florestintas.chamados.model;

public class Usuario {
    private final Long idUsuario;
    private final String login;
    private final String senhaHash; // Hash BCrypt (nunca texto puro, MD5 ou SHA-1)
    private final PerfilUsuario perfil;
    private final String codigoLoja; // 001, 011, 013, 015, 105, 107 ou null para TI
    private final boolean ativo;

    public Usuario(Long idUsuario, String login, String senhaHash, PerfilUsuario perfil,
                   String codigoLoja, boolean ativo) {
        this.idUsuario = idUsuario;
        this.login = login;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
        this.codigoLoja = codigoLoja;
        this.ativo = ativo;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public String getLogin() {
        return login;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public String getCodigoLoja() {
        return codigoLoja;
    }

    public boolean isAtivo() {
        return ativo;
    }
}