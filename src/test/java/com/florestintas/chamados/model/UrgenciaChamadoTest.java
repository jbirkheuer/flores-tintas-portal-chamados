package com.florestintas.chamados.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UrgenciaChamadoTest {

    @Test
    void deveConterTodasAsUrgenciasComRotulosEOrdensEsperados() {
        assertEquals(4, UrgenciaChamado.values().length);

        assertEquals("Crítica", UrgenciaChamado.CRITICA.getRotulo());
        assertEquals(1, UrgenciaChamado.CRITICA.getOrdem());
        assertEquals(UrgenciaChamado.CRITICA, UrgenciaChamado.valueOf("CRITICA"));

        assertEquals("Alta", UrgenciaChamado.ALTA.getRotulo());
        assertEquals(2, UrgenciaChamado.ALTA.getOrdem());
        assertEquals(UrgenciaChamado.ALTA, UrgenciaChamado.valueOf("ALTA"));

        assertEquals("Média", UrgenciaChamado.MEDIA.getRotulo());
        assertEquals(3, UrgenciaChamado.MEDIA.getOrdem());
        assertEquals(UrgenciaChamado.MEDIA, UrgenciaChamado.valueOf("MEDIA"));

        assertEquals("Baixa", UrgenciaChamado.BAIXA.getRotulo());
        assertEquals(4, UrgenciaChamado.BAIXA.getOrdem());
        assertEquals(UrgenciaChamado.BAIXA, UrgenciaChamado.valueOf("BAIXA"));
    }
}