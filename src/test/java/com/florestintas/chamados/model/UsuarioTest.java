package com.florestintas.chamados.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UsuarioTest {

    @Test
    void deveConstruirUsuarioDeLojaAtivoCorretamente() {
        Usuario usuario = new Usuario(
                1L,
                "loja001",
                "$2a$10$hashExemploLoja001",
                PerfilUsuario.LOJA,
                "001",
                true
        );

        assertEquals(1L, usuario.getIdUsuario());
        assertEquals("loja001", usuario.getLogin());
        assertEquals("$2a$10$hashExemploLoja001", usuario.getSenhaHash());
        assertEquals(PerfilUsuario.LOJA, usuario.getPerfil());
        assertEquals("001", usuario.getCodigoLoja());
        assertTrue(usuario.isAtivo());
    }

    @Test
    void deveConstruirUsuarioDeTiSemCodigoDeLojaEInativoCorretamente() {
        Usuario usuario = new Usuario(
                2L,
                "ti.admin",
                "$2a$10$hashExemploTiAdmin",
                PerfilUsuario.TI,
                null,
                false
        );

        assertEquals(2L, usuario.getIdUsuario());
        assertEquals("ti.admin", usuario.getLogin());
        assertEquals("$2a$10$hashExemploTiAdmin", usuario.getSenhaHash());
        assertEquals(PerfilUsuario.TI, usuario.getPerfil());
        assertNull(usuario.getCodigoLoja());
        assertFalse(usuario.isAtivo());
    }
}