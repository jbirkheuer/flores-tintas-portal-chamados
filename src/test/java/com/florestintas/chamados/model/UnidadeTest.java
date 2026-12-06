package com.florestintas.chamados.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UnidadeTest {

    @Test
    void deveConstruirUnidadeAtivaCorretamente() {
        Unidade unidade = new Unidade(1L, "001", true);

        assertEquals(1L, unidade.getIdUnidade());
        assertEquals("001", unidade.getCodigoLoja());
        assertTrue(unidade.isAtiva());
    }

    @Test
    void deveConstruirUnidadeInativaCorretamente() {
        Unidade unidade = new Unidade(2L, "107", false);

        assertEquals(2L, unidade.getIdUnidade());
        assertEquals("107", unidade.getCodigoLoja());
        assertFalse(unidade.isAtiva());
    }
}