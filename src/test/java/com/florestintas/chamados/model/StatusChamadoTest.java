package com.florestintas.chamados.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class StatusChamadoTest {

    @Test
    void deveConterTodosOsStatusComRotulosESimbolosEsperados() {
        assertEquals(4, StatusChamado.values().length);

        assertEquals("Aberto", StatusChamado.ABERTO.getRotulo());
        assertEquals("○", StatusChamado.ABERTO.getSimbolo());
        assertEquals(StatusChamado.ABERTO, StatusChamado.valueOf("ABERTO"));

        assertEquals("Em Andamento", StatusChamado.EM_ANDAMENTO.getRotulo());
        assertEquals("↻", StatusChamado.EM_ANDAMENTO.getSimbolo());
        assertEquals(StatusChamado.EM_ANDAMENTO, StatusChamado.valueOf("EM_ANDAMENTO"));

        assertEquals("Aguardando CITEL", StatusChamado.AGUARDANDO_CITEL.getRotulo());
        assertEquals("⏳", StatusChamado.AGUARDANDO_CITEL.getSimbolo());
        assertEquals(StatusChamado.AGUARDANDO_CITEL, StatusChamado.valueOf("AGUARDANDO_CITEL"));

        assertEquals("Concluído", StatusChamado.CONCLUIDO.getRotulo());
        assertEquals("✔", StatusChamado.CONCLUIDO.getSimbolo());
        assertEquals(StatusChamado.CONCLUIDO, StatusChamado.valueOf("CONCLUIDO"));
    }
}