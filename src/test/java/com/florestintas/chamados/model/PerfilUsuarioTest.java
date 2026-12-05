package com.florestintas.chamados.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PerfilUsuarioTest {

    @Test
    void deveConterTodosOsPerfisComRotulosEsperados() {
        assertEquals(2, PerfilUsuario.values().length);

        assertEquals("Colaborador de Loja", PerfilUsuario.LOJA.getRotulo());
        assertEquals(PerfilUsuario.LOJA, PerfilUsuario.valueOf("LOJA"));

        assertEquals("Analista de TI", PerfilUsuario.TI.getRotulo());
        assertEquals(PerfilUsuario.TI, PerfilUsuario.valueOf("TI"));
    }
}