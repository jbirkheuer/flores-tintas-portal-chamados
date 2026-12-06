package com.florestintas.chamados.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import com.florestintas.chamados.model.CategoriaChamado;
import com.florestintas.chamados.model.Chamado;
import com.florestintas.chamados.model.PerfilUsuario;
import com.florestintas.chamados.model.StatusChamado;
import com.florestintas.chamados.model.UrgenciaChamado;
import com.florestintas.chamados.model.Usuario;
import com.florestintas.chamados.repository.ChamadoRepository;
import com.florestintas.chamados.service.ChamadoService;

@ExtendWith(MockitoExtension.class)
class PortalControllerTest {

    @Mock
    private ChamadoService chamadoService;

    @InjectMocks
    private PortalController controller;

    private MockHttpSession session;
    private Model model;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        model = new ExtendedModelMap();
    }

    @Test
    void deveExibirTelaInicialComAtributosDaSessaoELojas() {
        session.setAttribute("perfil", PerfilUsuario.LOJA);
        session.setAttribute("usuario", "loja001");
        session.setAttribute("unidadeSessao", "001");

        String view = controller.telaInicial(session, model, "erroTeste");

        assertEquals("login", view);
        assertEquals(PerfilUsuario.LOJA, model.getAttribute("perfil"));
        assertEquals("loja001", model.getAttribute("usuario"));
        assertEquals("001", model.getAttribute("unidadeSessao"));
        assertEquals(ChamadoRepository.CODIGOS_LOJAS, model.getAttribute("lojas"));
        assertEquals("erroTeste", model.getAttribute("erroLogin"));
    }

    @Test
    void deveAutenticarUsuarioLojaERedirecionarParaChamados() {
        Usuario conta = new Usuario(1L, "loja001", "hash", PerfilUsuario.LOJA, "001", true);
        when(chamadoService.autenticar("loja001", "1234")).thenReturn(Optional.of(conta));

        String view = controller.entrar("loja001", "1234", session);

        assertEquals("redirect:/chamados", view);
        assertEquals("loja001", session.getAttribute("usuario"));
        assertEquals(PerfilUsuario.LOJA, session.getAttribute("perfil"));
        assertEquals("001", session.getAttribute("unidadeSessao"));
    }

    @Test
    void deveAutenticarUsuarioTiDefinindoUnidadeSessaoComoTodas() {
        Usuario conta = new Usuario(2L, "ti.admin", "hash", PerfilUsuario.TI, null, true);
        when(chamadoService.autenticar("ti.admin", "admin")).thenReturn(Optional.of(conta));

        String view = controller.entrar("ti.admin", "admin", session);

        assertEquals("redirect:/chamados", view);
        assertEquals("ti.admin", session.getAttribute("usuario"));
        assertEquals(PerfilUsuario.TI, session.getAttribute("perfil"));
        assertEquals("TODAS", session.getAttribute("unidadeSessao"));
    }

    @Test
    void deveRedirecionarComErroQuandoAutenticacaoFalhar() {
        when(chamadoService.autenticar("invalido", "errada")).thenReturn(Optional.empty());

        String view = controller.entrar("invalido", "errada", session);

        assertTrue(view.startsWith("redirect:/?erroLogin="));
    }

    @Test
    void deveInvalidarSessaoAoSair() {
        session.setAttribute("usuario", "loja001");

        String view = controller.sair(session);

        assertEquals("redirect:/", view);
        assertTrue(session.isInvalid());
    }

    @Test
    void deveRedirecionarNoFluxoCentralQuandoNaoHaPerfilNaSessao() {
        String view = controller.fluxoCentral(session, model, null, null, null);

        assertTrue(view.startsWith("redirect:/?erroLogin="));
    }

    @Test
    void deveExibirFluxoCentralParaPerfilLojaPreenchendoUnidadeNoNovoChamado() {
        session.setAttribute("perfil", PerfilUsuario.LOJA);
        session.setAttribute("usuario", "loja011");
        session.setAttribute("unidadeSessao", "011");

        Chamado c = new Chamado();
        c.setIdChamado(10L);
        when(chamadoService.listarFila(
                PerfilUsuario.LOJA, "011", "011", CategoriaChamado.BALCAO_VENDAS, StatusChamado.ABERTO))
                .thenReturn(List.of(c));

        String view = controller.fluxoCentral(
                session, model, "011", CategoriaChamado.BALCAO_VENDAS, StatusChamado.ABERTO);

        assertEquals("fluxo-central", view);
        Chamado novoChamado = (Chamado) model.getAttribute("novoChamado");
        assertNotNull(novoChamado);
        assertEquals("011", novoChamado.getCodigoLoja());
        assertEquals(List.of(c), model.getAttribute("chamados"));
    }

    @Test
    void deveExibirFluxoCentralParaPerfilTiSemForcarUnidadeNoNovoChamado() {
        session.setAttribute("perfil", PerfilUsuario.TI);
        session.setAttribute("usuario", "ti.user");
        session.setAttribute("unidadeSessao", "TODAS");
        when(chamadoService.listarFila(PerfilUsuario.TI, "TODAS", null, null, null))
                .thenReturn(List.of());

        String view = controller.fluxoCentral(session, model, null, null, null);

        assertEquals("fluxo-central", view);
        Chamado novoChamado = (Chamado) model.getAttribute("novoChamado");
        assertNotNull(novoChamado);
        assertNull(novoChamado.getCodigoLoja());
    }

    @Test
    void deveRedirecionarAoAbrirChamadoSemSessao() {
        Chamado chamado = new Chamado();
        BindingResult bindingResult = new BeanPropertyBindingResult(chamado, "novoChamado");

        String view = controller.abrirChamado(chamado, bindingResult, session, model);

        assertTrue(view.startsWith("redirect:/?erroLogin="));
    }

    @Test
    void deveRetornarErroNaViewQuandoHouverErrosDeValidacaoAoAbrirChamado() {
        session.setAttribute("perfil", PerfilUsuario.LOJA);
        session.setAttribute("usuario", "loja001");
        session.setAttribute("unidadeSessao", "001");

        Chamado chamado = new Chamado();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(chamado, "novoChamado");
        bindingResult.addError(new FieldError("novoChamado", "titulo", "Informe um título curto"));

        String view = controller.abrirChamado(chamado, bindingResult, session, model);

        assertEquals("resultado", view);
        assertEquals("ERRO", model.getAttribute("tipoAlerta"));
        assertNotNull(model.getAttribute("errosValidacao"));
    }

    @Test
    void deveAbrirChamadoComSucessoERetornarResultado() {
        session.setAttribute("perfil", PerfilUsuario.LOJA);
        session.setAttribute("usuario", "loja001");
        session.setAttribute("unidadeSessao", "001");

        Chamado entrada = new Chamado();
        entrada.setCodigoLoja("001");
        entrada.setCategoria(CategoriaChamado.RELATORIOS_AUTCOM);
        entrada.setUrgencia(UrgenciaChamado.CRITICA);
        entrada.setTitulo("Erro de sincronização");
        entrada.setDescricao("Falha no envio de dados para o servidor");

        Chamado salvo = new Chamado();
        salvo.setIdChamado(42L);
        salvo.setCodigoLoja("001");
        salvo.setStatus(StatusChamado.ABERTO);

        BindingResult bindingResult = new BeanPropertyBindingResult(entrada, "novoChamado");
        when(chamadoService.abrirChamado(entrada, "loja001", PerfilUsuario.LOJA, "001")).thenReturn(salvo);

        String view = controller.abrirChamado(entrada, bindingResult, session, model);

        assertEquals("resultado", view);
        assertEquals("SUCESSO", model.getAttribute("tipoAlerta"));
        assertEquals(salvo, model.getAttribute("chamado"));
        verify(chamadoService).abrirChamado(entrada, "loja001", PerfilUsuario.LOJA, "001");
    }

    @Test
    void deveRedirecionarAoConsultarDetalheSemSessao() {
        String view = controller.detalheChamado(1L, session, model);

        assertTrue(view.startsWith("redirect:/?erroLogin="));
    }

    @Test
    void deveExibirDetalheDoChamadoQuandoAutenticado() {
        session.setAttribute("perfil", PerfilUsuario.TI);
        session.setAttribute("usuario", "ti.user");
        session.setAttribute("unidadeSessao", "TODAS");

        Chamado chamado = new Chamado();
        chamado.setIdChamado(7L);
        when(chamadoService.consultarDetalhe(7L, PerfilUsuario.TI, "TODAS")).thenReturn(chamado);

        String view = controller.detalheChamado(7L, session, model);

        assertEquals("resultado", view);
        assertEquals("INFO", model.getAttribute("tipoAlerta"));
        assertEquals(chamado, model.getAttribute("chamado"));
    }

    @Test
    void deveRedirecionarAoAtualizarStatusSemSessao() {
        String view = controller.atualizarStatus(
                1L, StatusChamado.EM_ANDAMENTO, "Iniciando", session, model
        );

        assertTrue(view.startsWith("redirect:/?erroLogin="));
    }

    @Test
    void deveAtualizarStatusComSucessoERetornarResultado() {
        session.setAttribute("perfil", PerfilUsuario.TI);
        session.setAttribute("usuario", "ti.user");

        Chamado atualizado = new Chamado();
        atualizado.setIdChamado(7L);
        atualizado.setStatus(StatusChamado.CONCLUIDO);

        when(chamadoService.atualizarStatus(
                7L, StatusChamado.CONCLUIDO, "Concluído com sucesso", "ti.user", PerfilUsuario.TI
        )).thenReturn(atualizado);

        String view = controller.atualizarStatus(
                7L, StatusChamado.CONCLUIDO, "Concluído com sucesso", session, model
        );

        assertEquals("resultado", view);
        assertEquals("SUCESSO", model.getAttribute("tipoAlerta"));
        assertEquals(atualizado, model.getAttribute("chamado"));
    }
}