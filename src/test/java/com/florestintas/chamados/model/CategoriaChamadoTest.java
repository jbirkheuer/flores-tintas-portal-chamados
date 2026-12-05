package com.florestintas.chamados.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CategoriaChamadoTest {

    @Test
    void deveConterTodasAsCategoriasComRotulosEsperados() {
        assertEquals(5, CategoriaChamado.values().length);

        assertEquals("PDV / Frente de Caixa", CategoriaChamado.PDV.getRotulo());
        assertEquals(CategoriaChamado.PDV, CategoriaChamado.valueOf("PDV"));

        assertEquals("Impressora Fiscal", CategoriaChamado.IMPRESSORA_FISCAL.getRotulo());
        assertEquals(CategoriaChamado.IMPRESSORA_FISCAL, CategoriaChamado.valueOf("IMPRESSORA_FISCAL"));

        assertEquals("Máquina Tintométrica", CategoriaChamado.MAQUINA_TINTOMETRICA.getRotulo());
        assertEquals(CategoriaChamado.MAQUINA_TINTOMETRICA, CategoriaChamado.valueOf("MAQUINA_TINTOMETRICA"));

        assertEquals("ERP AutCom / CITEL", CategoriaChamado.ERP_AUTCOM.getRotulo());
        assertEquals(CategoriaChamado.ERP_AUTCOM, CategoriaChamado.valueOf("ERP_AUTCOM"));

        assertEquals("Outros / Infraestrutura", CategoriaChamado.OUTROS.getRotulo());
        assertEquals(CategoriaChamado.OUTROS, CategoriaChamado.valueOf("OUTROS"));
    }
}