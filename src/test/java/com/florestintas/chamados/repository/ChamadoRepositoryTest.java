package com.florestintas.chamados.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.florestintas.chamados.model.CategoriaChamado;
import com.florestintas.chamados.model.Chamado;
import com.florestintas.chamados.model.StatusChamado;
import com.florestintas.chamados.model.UrgenciaChamado;

class ChamadoRepositoryTest {

    private ChamadoRepository repository;

    @BeforeEach
    void setUp() {
        repository = new ChamadoRepository();
    }

    @Test
    void deveVerificarUnidadesAtivasEInexistentes() {
        assertTrue(repository.existeUnidadeAtiva("001"));
        assertTrue(repository.existeUnidadeAtiva("107"));
        assertFalse(repository.existeUnidadeAtiva("999"));
        assertFalse(repository.existeUnidadeAtiva(null));
    }

    @Test
    void deveGerarProximosIdsDeHistoricoEmSequencia() {
        long id1 = repository.proximoIdHistorico();
        long id2 = repository.proximoIdHistorico();

        assertTrue(id2 > id1);
    }

    @Test
    void deveCriarChamadoComEvidenciaNulaOuComEspacosEHistoricoInicial() {
        Chamado comEspacos = repository.criarChamado(
                "001",
                CategoriaChamado.BALCAO_VENDAS,
                UrgenciaChamado.BAIXA,
                StatusChamado.ABERTO,
                "Titulo teste",
                "Descricao teste",
                "  evidencia.png  ",
                "loja001",
                "Abertura inicial"
        );

        assertNotNull(comEspacos.getIdChamado());
        assertEquals("evidencia.png", comEspacos.getReferenciaEvidencia());
        assertEquals(1, comEspacos.getHistorico().size());
        assertEquals("Abertura inicial", comEspacos.getHistorico().get(0).getObservacao());

        Chamado comNulo = repository.criarChamado(
                "001",
                CategoriaChamado.OUTROS,
                UrgenciaChamado.MEDIA,
                StatusChamado.ABERTO,
                "Titulo sem evidencia",
                "Descricao",
                null,
                "loja001",
                "Abertura sem anexo"
        );

        assertEquals("", comNulo.getReferenciaEvidencia());
    }

    @Test
    void deveSalvarGerandoIdQuandoNuloEMantendoQuandoExistenteEBuscarPorId() {
        Chamado novo = new Chamado();
        novo.setCodigoLoja("015");
        novo.setCategoria(CategoriaChamado.CAIXA);
        novo.setUrgencia(UrgenciaChamado.ALTA);
        novo.setTitulo("Caixa offline");
        novo.setDescricao("Sem rede no terminal");

        Chamado salvoNovo = repository.salvar(novo);
        assertNotNull(salvoNovo.getIdChamado());

        Optional<Chamado> encontrado = repository.buscarPorId(salvoNovo.getIdChamado());
        assertTrue(encontrado.isPresent());
        assertEquals("Caixa offline", encontrado.get().getTitulo());

        salvoNovo.setTitulo("Caixa online novamente");
        Chamado salvoAtualizado = repository.salvar(salvoNovo);
        assertEquals(salvoNovo.getIdChamado(), salvoAtualizado.getIdChamado());
        assertEquals("Caixa online novamente", repository.buscarPorId(salvoNovo.getIdChamado()).orElseThrow().getTitulo());

        assertTrue(repository.buscarPorId(-999L).isEmpty());
    }

    @Test
    void deveFiltrarEOrdenarChamadosPorUrgenciaEId() {
        List<Chamado> todos = repository.listarFiltrado(null, null, null);
        assertTrue(todos.size() >= 3);
        for (int i = 1; i < todos.size(); i++) {
            Chamado anterior = todos.get(i - 1);
            Chamado atual = todos.get(i);
            assertTrue(anterior.getUrgencia().getOrdem() <= atual.getUrgencia().getOrdem());
            if (anterior.getUrgencia().getOrdem() == atual.getUrgencia().getOrdem()) {
                assertTrue(anterior.getIdChamado() < atual.getIdChamado());
            }
        }

        List<Chamado> loja105 = repository.listarFiltrado("105", null, null);
        assertEquals(1, loja105.size());
        assertEquals("105", loja105.get(0).getCodigoLoja());

        List<Chamado> emBranco = repository.listarFiltrado("   ", CategoriaChamado.IMPRESSORAS, StatusChamado.ABERTO);
        assertEquals(1, emBranco.size());
        assertEquals(CategoriaChamado.IMPRESSORAS, emBranco.get(0).getCategoria());
        assertEquals(StatusChamado.ABERTO, emBranco.get(0).getStatus());
        assertNotEquals(loja105.get(0).getIdChamado(), emBranco.get(0).getIdChamado());
    }

    @Test
    void deveFiltrarPorLojaEspecificaECombinacoesDeFiltros() {
        List<Chamado> loja011 = repository.listarFiltrado("011", null, null);
        assertEquals(1, loja011.size());
        assertEquals("011", loja011.get(0).getCodigoLoja());

        List<Chamado> exato = repository.listarFiltrado(
                "011", CategoriaChamado.IMPRESSORAS, StatusChamado.ABERTO
        );
        assertEquals(1, exato.size());

        List<Chamado> semMatch = repository.listarFiltrado(
                "011", CategoriaChamado.CAIXA, StatusChamado.CONCLUIDO
        );
        assertTrue(semMatch.isEmpty());

        List<Chamado> lojaSemChamado = repository.listarFiltrado("001", null, null);
        assertTrue(lojaSemChamado.isEmpty());
    }
}