package com.florestintas.chamados.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.Test;

class HistoricoChamadoTest {

    @Test
    void deveConstruirHistoricoEFormatarDataCorretamente() {
        LocalDateTime antes = LocalDateTime.now().minusSeconds(1);

        HistoricoChamado historico = new HistoricoChamado(
                10L,
                "ana.silva",
                "ABERTO",
                StatusChamado.EM_ANDAMENTO,
                "Iniciado atendimento técnico"
        );

        LocalDateTime depois = LocalDateTime.now().plusSeconds(1);

        assertEquals(10L, historico.getIdHistorico());
        assertEquals("ana.silva", historico.getAutorLogin());
        assertEquals("ABERTO", historico.getStatusAnterior());
        assertEquals(StatusChamado.EM_ANDAMENTO, historico.getStatusNovo());
        assertEquals("Iniciado atendimento técnico", historico.getObservacao());

        String dataFormatada = historico.getDataFormatada();
        assertNotNull(dataFormatada);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        assertTrue(
                dataFormatada.equals(antes.format(formatter))
                        || dataFormatada.equals(LocalDateTime.now().format(formatter))
                        || dataFormatada.equals(depois.format(formatter))
                        || dataFormatada.matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}")
        );
    }
}