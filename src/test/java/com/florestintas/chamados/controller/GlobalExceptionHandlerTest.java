package com.florestintas.chamados.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import com.florestintas.chamados.model.PerfilUsuario;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpSession session;
    private Model model;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        session = new MockHttpSession();
        model = new ExtendedModelMap();
    }

    @Test
    void deveTratarSecurityExceptionComSessaoPreenchida() {
        session.setAttribute("perfil", PerfilUsuario.TI);
        session.setAttribute("usuario", "ti.analista");

        String view = handler.tratarAcessoNegado(
                new SecurityException("Acesso negado à unidade"), session, model
        );

        assertEquals("resultado", view);
        assertEquals("BLOQUEIO", model.getAttribute("tipoAlerta"));
        assertEquals("Operação não autorizada para o perfil atual", model.getAttribute("tituloAlerta"));
        assertEquals("Acesso negado à unidade", model.getAttribute("mensagemAlerta"));
        assertEquals(PerfilUsuario.TI, model.getAttribute("perfil"));
        assertEquals("ti.analista", model.getAttribute("usuario"));
    }

    @Test
    void deveTratarIllegalArgumentExceptionComSessaoVaziaUsandoPadroes() {
        String view = handler.tratarRegraOuBusca(
                new IllegalArgumentException("Status inválido"), session, model
        );

        assertEquals("resultado", view);
        assertEquals("ERRO", model.getAttribute("tipoAlerta"));
        assertEquals("Não foi possível concluir a solicitação", model.getAttribute("tituloAlerta"));
        assertEquals("Status inválido", model.getAttribute("mensagemAlerta"));
        assertEquals(PerfilUsuario.LOJA, model.getAttribute("perfil"));
        assertEquals("visitante", model.getAttribute("usuario"));
    }

    @Test
    void deveTratarNoSuchElementException() {
        session.setAttribute("perfil", PerfilUsuario.LOJA);
        session.setAttribute("usuario", "loja013");

        String view = handler.tratarRegraOuBusca(
                new NoSuchElementException("Chamado não encontrado"), session, model
        );

        assertEquals("resultado", view);
        assertEquals("ERRO", model.getAttribute("tipoAlerta"));
        assertEquals("Chamado não encontrado", model.getAttribute("mensagemAlerta"));
        assertEquals(PerfilUsuario.LOJA, model.getAttribute("perfil"));
        assertEquals("loja013", model.getAttribute("usuario"));
    }

    @Test
    void deveTratarErroGenericoSemExporDetalhesInternos() {
        String view = handler.tratarErroGenerico(
                new RuntimeException("NullPointerException interno"), session, model
        );

        assertEquals("resultado", view);
        assertEquals("ERRO", model.getAttribute("tipoAlerta"));
        assertEquals("Falha temporária no processamento", model.getAttribute("tituloAlerta"));
        assertEquals(
                "Tente novamente. Se o problema persistir, acione o suporte técnico.",
                model.getAttribute("mensagemAlerta")
        );
        assertEquals(PerfilUsuario.LOJA, model.getAttribute("perfil"));
        assertEquals("visitante", model.getAttribute("usuario"));
    }
}