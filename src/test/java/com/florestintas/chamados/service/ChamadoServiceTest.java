package com.florestintas.chamados.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.florestintas.chamados.model.CategoriaChamado;
import com.florestintas.chamados.model.Chamado;
import com.florestintas.chamados.model.PerfilUsuario;
import com.florestintas.chamados.model.StatusChamado;
import com.florestintas.chamados.model.UrgenciaChamado;
import com.florestintas.chamados.model.Usuario;
import com.florestintas.chamados.repository.ChamadoRepository;

@ExtendWith(MockitoExtension.class)
class ChamadoServiceTest {

    @Mock
    private ChamadoRepository repository;

    @TempDir
    Path tempDir;

    private PasswordEncoder passwordEncoder;
    private ChamadoService service;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(4);
        service = new ChamadoService(repository, passwordEncoder, tempDir.toString());
        lenient().when(repository.existeUnidadeAtiva("011")).thenReturn(true);
        lenient().when(repository.existeUnidadeAtiva("105")).thenReturn(true);
    }

    @Test
    void deveAutenticarUsuariosValidosELojaETi() {
        Optional<Usuario> loja = service.autenticar("  loja011  ", "Loja011@Demo");
        assertTrue(loja.isPresent());
        assertEquals("loja011", loja.get().getLogin());
        assertEquals(PerfilUsuario.LOJA, loja.get().getPerfil());

        Optional<Usuario> ti = service.autenticar("analista.ti", "SuporteTi@Demo");
        assertTrue(ti.isPresent());
        assertEquals(PerfilUsuario.TI, ti.get().getPerfil());
    }

    @Test
    void deveRejeitarAutenticacaoInvalidaOuSemUnidadeAtiva() {
        assertTrue(service.autenticar(null, "senha").isEmpty());
        assertTrue(service.autenticar(" ", "senha").isEmpty());
        assertTrue(service.autenticar("loja011", null).isEmpty());
        assertTrue(service.autenticar("loja011", "   ").isEmpty());
        assertTrue(service.autenticar("usuario.inexistente", "senha").isEmpty());
        assertTrue(service.autenticar("loja011", "SenhaErrada").isEmpty());

        when(repository.existeUnidadeAtiva("011")).thenReturn(false);
        assertTrue(service.autenticar("loja011", "Loja011@Demo").isEmpty());
    }

    @Test
    void deveAbrirChamadoForcandoUnidadeDaSessaoParaPerfilLoja() {
        Chamado entrada = new Chamado();
        entrada.setCodigoLoja("999");
        entrada.setCategoria(CategoriaChamado.CAIXA);
        entrada.setUrgencia(UrgenciaChamado.ALTA);
        entrada.setTitulo("  Caixa sem resposta  ");
        entrada.setDescricao("  Caixa 01 congelou  ");
        entrada.setReferenciaEvidencia("  foto.png  ");

        Chamado criado = new Chamado();
        criado.setCodigoLoja("011");
        criado.setStatus(StatusChamado.ABERTO);

        when(repository.criarChamado(
                eq("011"),
                eq(CategoriaChamado.CAIXA),
                eq(UrgenciaChamado.ALTA),
                eq(StatusChamado.ABERTO),
                eq("Caixa sem resposta"),
                eq("Caixa 01 congelou"),
                eq("foto.png"),
                eq("loja011"),
                eq("Chamado aberto pela unidade 011.")
        )).thenReturn(criado);
        when(repository.salvar(criado)).thenReturn(criado);

        Chamado resultado = service.abrirChamado(entrada, "loja011", PerfilUsuario.LOJA, "011");

        assertNotNull(resultado);
        assertEquals("011", resultado.getCodigoLoja());
        verify(repository).salvar(criado);
    }

    @Test
    void deveSalvarArquivoEvidenciaValidoESobrescreverReferenciaComNomeArmazenado() throws Exception {
        Chamado entrada = new Chamado();
        entrada.setCodigoLoja("011");
        entrada.setCategoria(CategoriaChamado.CAIXA);
        entrada.setUrgencia(UrgenciaChamado.ALTA);
        entrada.setTitulo("Comprovante ilegível");
        entrada.setDescricao("Impressora térmica falhou");

        MockMultipartFile arquivo = new MockMultipartFile(
                "arquivoEvidencia",
                "comprovante.png",
                "image/png",
                "conteudo-imagem".getBytes()
        );

        Chamado criado = new Chamado();
        criado.setCodigoLoja("011");
        when(repository.criarChamado(
                eq("011"),
                eq(CategoriaChamado.CAIXA),
                eq(UrgenciaChamado.ALTA),
                eq(StatusChamado.ABERTO),
                eq("Comprovante ilegível"),
                eq("Impressora térmica falhou"),
                any(String.class),
                eq("loja011"),
                eq("Chamado aberto pela unidade 011.")
        )).thenAnswer(inv -> {
            String refSalva = inv.getArgument(6);
            assertTrue(refSalva.endsWith(" (comprovante.png)"));
            String uuidNome = refSalva.substring(0, refSalva.indexOf(" "));
            assertTrue(Files.exists(tempDir.resolve(uuidNome)));
            return criado;
        });
        when(repository.salvar(criado)).thenReturn(criado);

        Chamado resultado = service.abrirChamado(entrada, "loja011", PerfilUsuario.LOJA, "011", arquivo);
        assertNotNull(resultado);
    }

    @Test
    void deveSalvarMultiplosArquivosEvidenciaValidosSeparadosPorPipe() throws Exception {
        Chamado entrada = new Chamado();
        entrada.setCodigoLoja("011");
        entrada.setCategoria(CategoriaChamado.CAIXA);
        entrada.setUrgencia(UrgenciaChamado.ALTA);
        entrada.setTitulo("Duas evidências no caixa");
        entrada.setDescricao("Foto do erro e cupom em PDF");

        MockMultipartFile arq1 = new MockMultipartFile(
                "arquivoEvidencia", "erro.jpg", "image/jpeg", "jpg".getBytes());
        MockMultipartFile arq2 = new MockMultipartFile(
                "arquivoEvidencia", "cupom.pdf", "application/pdf", "pdf".getBytes());

        Chamado criado = new Chamado();
        criado.setCodigoLoja("011");
        when(repository.criarChamado(
                eq("011"),
                eq(CategoriaChamado.CAIXA),
                eq(UrgenciaChamado.ALTA),
                eq(StatusChamado.ABERTO),
                eq("Duas evidências no caixa"),
                eq("Foto do erro e cupom em PDF"),
                any(String.class),
                eq("loja011"),
                eq("Chamado aberto pela unidade 011.")
        )).thenAnswer(inv -> {
            String refSalva = inv.getArgument(6);
            String[] partes = refSalva.split(" \\| ");
            assertEquals(2, partes.length);
            assertTrue(partes[0].endsWith(" (erro.jpg)"));
            assertTrue(partes[1].endsWith(" (cupom.pdf)"));
            assertTrue(Files.exists(tempDir.resolve(partes[0].substring(0, partes[0].indexOf(" ")))));
            assertTrue(Files.exists(tempDir.resolve(partes[1].substring(0, partes[1].indexOf(" ")))));
            return criado;
        });
        when(repository.salvar(criado)).thenReturn(criado);

        Chamado resultado = service.abrirChamado(
                entrada, "loja011", PerfilUsuario.LOJA, "011", new MockMultipartFile[]{arq1, arq2});
        assertNotNull(resultado);
    }

    @Test
    void deveRejeitarArquivoEvidenciaComExtensaoInvalidaOuTamanhoMaiorQue5Mb() {
        Chamado entrada = new Chamado();
        entrada.setCodigoLoja("011");
        entrada.setCategoria(CategoriaChamado.CAIXA);
        entrada.setUrgencia(UrgenciaChamado.ALTA);
        entrada.setTitulo("Teste anexo");
        entrada.setDescricao("Descrição");

        MockMultipartFile scriptInvalido = new MockMultipartFile(
                "arquivoEvidencia",
                "payload.exe",
                "application/octet-stream",
                "MZ".getBytes()
        );

        assertThrows(IllegalArgumentException.class,
                () -> service.abrirChamado(entrada, "loja011", PerfilUsuario.LOJA, "011", scriptInvalido));

        byte[] grande = new byte[5 * 1024 * 1024 + 1];
        MockMultipartFile arquivoGrande = new MockMultipartFile(
                "arquivoEvidencia",
                "grande.pdf",
                "application/pdf",
                grande
        );

        assertThrows(IllegalArgumentException.class,
                () -> service.abrirChamado(entrada, "loja011", PerfilUsuario.LOJA, "011", arquivoGrande));
    }

    @Test
    void deveAbrirChamadoUsandoLojaInformadaParaPerfilTiSemEvidencia() {
        Chamado entrada = new Chamado();
        entrada.setCodigoLoja("105");
        entrada.setCategoria(CategoriaChamado.RELATORIOS_AUTCOM);
        entrada.setUrgencia(UrgenciaChamado.CRITICA);
        entrada.setTitulo("Falha no relatório AutCom");
        entrada.setDescricao("Erro no lote");
        entrada.setReferenciaEvidencia("   ");

        Chamado criado = new Chamado();
        criado.setCodigoLoja("105");
        when(repository.criarChamado(
                eq("105"),
                eq(CategoriaChamado.RELATORIOS_AUTCOM),
                eq(UrgenciaChamado.CRITICA),
                eq(StatusChamado.ABERTO),
                eq("Falha no relatório AutCom"),
                eq("Erro no lote"),
                eq(""),
                eq("analista.ti"),
                eq("Chamado aberto pela unidade 105.")
        )).thenReturn(criado);
        when(repository.salvar(criado)).thenReturn(criado);

        Chamado resultado = service.abrirChamado(entrada, "analista.ti", PerfilUsuario.TI, "TODAS");
        assertEquals("105", resultado.getCodigoLoja());
    }

    @Test
    void deveFalharAoAbrirChamadoComUnidadeInvalidaOuEvidenciaJavascript() {
        Chamado invalidoLoja = new Chamado();
        invalidoLoja.setCodigoLoja("999");
        when(repository.existeUnidadeAtiva("999")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.abrirChamado(invalidoLoja, "analista.ti", PerfilUsuario.TI, "TODAS"));

        Chamado xss = new Chamado();
        xss.setCodigoLoja("011");
        xss.setCategoria(CategoriaChamado.BALCAO_VENDAS);
        xss.setUrgencia(UrgenciaChamado.BAIXA);
        xss.setTitulo("Teste");
        xss.setDescricao("Teste");
        xss.setReferenciaEvidencia("  javascript:alert(1)  ");

        assertThrows(IllegalArgumentException.class,
                () -> service.abrirChamado(xss, "loja011", PerfilUsuario.LOJA, "011"));
    }

    @Test
    void deveListarFilaRespeitandoUnidadeParaLojaEFiltroLivreParaTi() {
        Chamado c = new Chamado();
        when(repository.listarFiltrado("011", CategoriaChamado.CAIXA, StatusChamado.ABERTO))
                .thenReturn(List.of(c));

        List<Chamado> filaLoja = service.listarFila(
                PerfilUsuario.LOJA, "011", "105", CategoriaChamado.CAIXA, StatusChamado.ABERTO
        );
        assertEquals(1, filaLoja.size());

        when(repository.listarFiltrado("105", null, null)).thenReturn(List.of(c));
        List<Chamado> filaTi = service.listarFila(
                PerfilUsuario.TI, "TODAS", "105", null, null
        );
        assertEquals(1, filaTi.size());
    }

    @Test
    void deveConsultarDetalheValidandoPermissaoEExistencia() {
        when(repository.buscarPorId(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> service.consultarDetalhe(99L, PerfilUsuario.TI, "TODAS"));

        Chamado chamadoLoja105 = new Chamado();
        chamadoLoja105.setIdChamado(2L);
        chamadoLoja105.setCodigoLoja("105");
        when(repository.buscarPorId(2L)).thenReturn(Optional.of(chamadoLoja105));

        assertThrows(SecurityException.class,
                () -> service.consultarDetalhe(2L, PerfilUsuario.LOJA, "011"));

        Chamado consultado = service.consultarDetalhe(2L, PerfilUsuario.LOJA, "105");
        assertEquals(2L, consultado.getIdChamado());
    }

    @Test
    void deveAtualizarStatusApenasParaPerfilTiComValidacoesEHistorico() {
        assertThrows(SecurityException.class,
                () -> service.atualizarStatus(1L, StatusChamado.EM_ANDAMENTO, "Obs", "loja011", PerfilUsuario.LOJA));

        assertThrows(IllegalArgumentException.class,
                () -> service.atualizarStatus(1L, null, "Obs", "analista.ti", PerfilUsuario.TI));

        assertThrows(IllegalArgumentException.class,
                () -> service.atualizarStatus(1L, StatusChamado.EM_ANDAMENTO, "   ", "analista.ti", PerfilUsuario.TI));

        when(repository.buscarPorId(404L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> service.atualizarStatus(404L, StatusChamado.EM_ANDAMENTO, "Obs", "analista.ti", PerfilUsuario.TI));

        Chamado chamado = new Chamado();
        chamado.setIdChamado(1L);
        chamado.setStatus(StatusChamado.ABERTO);
        when(repository.buscarPorId(1L)).thenReturn(Optional.of(chamado));
        when(repository.proximoIdHistorico()).thenReturn(50L);
        when(repository.salvar(any(Chamado.class))).thenAnswer(inv -> inv.getArgument(0));

        Chamado atualizado = service.atualizarStatus(
                1L, StatusChamado.CONCLUIDO, "  Resolvido no caixa  ", "analista.ti", PerfilUsuario.TI
        );

        assertEquals(StatusChamado.CONCLUIDO, atualizado.getStatus());
        assertNotNull(atualizado.getAtualizadoEmFormatado());
        assertEquals(1, atualizado.getHistorico().size());
        assertEquals("Resolvido no caixa", atualizado.getHistorico().get(0).getObservacao());
    }
}