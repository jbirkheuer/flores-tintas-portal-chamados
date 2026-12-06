package com.florestintas.chamados.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.junit.jupiter.api.Test;

class ChamadoTest {

    @Test
    void deveInicializarValoresPadraoERetornarVazioQuandoDatasForemNulas() {
        Chamado chamado = new Chamado();

        assertEquals(StatusChamado.ABERTO, chamado.getStatus());
        assertEquals("", chamado.getCategoriaExibicao());
        assertNotNull(chamado.getHistorico());
        assertTrue(chamado.getHistorico().isEmpty());
        assertEquals("", chamado.getCriadoEmFormatado());
        assertEquals("", chamado.getAtualizadoEmFormatado());
    }

    @Test
    void devePreencherTodosOsCamposEFormatarDatasCorretamente() {
        Chamado chamado = new Chamado();
        LocalDateTime criado = LocalDateTime.of(2026, 12, 5, 14, 30);
        LocalDateTime atualizado = LocalDateTime.of(2026, 12, 5, 15, 45);
        HistoricoChamado item = new HistoricoChamado(
                1L, "ti.user", "ABERTO", StatusChamado.CONCLUIDO, "Resolvido"
        );

        chamado.setIdChamado(100L);
        chamado.setCodigoLoja("011");
        chamado.setCategoria(CategoriaChamado.CAIXA);
        chamado.setUrgencia(UrgenciaChamado.ALTA);
        chamado.setStatus(StatusChamado.CONCLUIDO);
        chamado.setTitulo("Caixa travando na emissão");
        chamado.setDescricao("Caixa 02 congela ao finalizar NFC-e");
        chamado.setReferenciaEvidencia("print_caixa.png");
        chamado.setAbertoPorLogin("loja011");
        chamado.setCriadoEm(criado);
        chamado.setAtualizadoEm(atualizado);
        chamado.setHistorico(List.of(item));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        assertEquals(100L, chamado.getIdChamado());
        assertEquals("011", chamado.getCodigoLoja());
        assertEquals(CategoriaChamado.CAIXA, chamado.getCategoria());
        assertEquals("Caixa", chamado.getCategoriaExibicao());
        assertEquals(UrgenciaChamado.ALTA, chamado.getUrgencia());
        assertEquals(StatusChamado.CONCLUIDO, chamado.getStatus());
        assertEquals("Caixa travando na emissão", chamado.getTitulo());
        assertEquals("Caixa 02 congela ao finalizar NFC-e", chamado.getDescricao());
        assertEquals("print_caixa.png", chamado.getReferenciaEvidencia());
        assertEquals("loja011", chamado.getAbertoPorLogin());
        assertEquals(criado.format(fmt), chamado.getCriadoEmFormatado());
        assertEquals(atualizado.format(fmt), chamado.getAtualizadoEmFormatado());
        assertEquals(1, chamado.getHistorico().size());
        assertEquals(item, chamado.getHistorico().get(0));
    }

    @Test
    void deveExibirModalidadeQuandoCategoriaForOutrosComTexto() {
        Chamado chamado = new Chamado();
        chamado.setCategoria(CategoriaChamado.OUTROS);
        chamado.setModalidadeOutros("  Telefonia VOIP  ");

        assertEquals("  Telefonia VOIP  ", chamado.getModalidadeOutros());
        assertEquals("Outros — Telefonia VOIP", chamado.getCategoriaExibicao());
    }
}