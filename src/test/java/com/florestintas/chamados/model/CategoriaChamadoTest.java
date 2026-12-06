package com.florestintas.chamados.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CategoriaChamadoTest {

    @Test
    void deveConterTodasAsCategoriasComRotulosEsperados() {
        assertEquals(7, CategoriaChamado.values().length);

        assertEquals("Balcão/Vendas", CategoriaChamado.BALCAO_VENDAS.getRotulo());
        assertEquals(CategoriaChamado.BALCAO_VENDAS, CategoriaChamado.valueOf("BALCAO_VENDAS"));

        assertEquals("Caixa", CategoriaChamado.CAIXA.getRotulo());
        assertEquals(CategoriaChamado.CAIXA, CategoriaChamado.valueOf("CAIXA"));

        assertEquals("Impressoras", CategoriaChamado.IMPRESSORAS.getRotulo());
        assertEquals(CategoriaChamado.IMPRESSORAS, CategoriaChamado.valueOf("IMPRESSORAS"));

        assertEquals("Máquina Tintométrica", CategoriaChamado.MAQUINA_TINTOMETRICA.getRotulo());
        assertEquals(CategoriaChamado.MAQUINA_TINTOMETRICA, CategoriaChamado.valueOf("MAQUINA_TINTOMETRICA"));

        assertEquals("Relatórios (AutCom)", CategoriaChamado.RELATORIOS_AUTCOM.getRotulo());
        assertEquals(CategoriaChamado.RELATORIOS_AUTCOM, CategoriaChamado.valueOf("RELATORIOS_AUTCOM"));

        assertEquals("Infraestrutura", CategoriaChamado.INFRAESTRUTURA.getRotulo());
        assertEquals(CategoriaChamado.INFRAESTRUTURA, CategoriaChamado.valueOf("INFRAESTRUTURA"));

        assertEquals("Outros", CategoriaChamado.OUTROS.getRotulo());
        assertEquals(CategoriaChamado.OUTROS, CategoriaChamado.valueOf("OUTROS"));
    }
}