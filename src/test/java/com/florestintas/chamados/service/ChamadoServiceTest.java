package com.florestintas.chamados.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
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
import org.springframework.web.multipart.MultipartFile;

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
    void deveExigirModalidadeQuandoCategoriaForOutros() {
        Chamado semModalidade = new Chamado();
        semModalidade.setCodigoLoja("011");
        semModalidade.setCategoria(CategoriaChamado.OUTROS);
        semModalidade.setUrgencia(UrgenciaChamado.BAIXA);
        semModalidade.setTitulo("Solicitação especial");
        semModalidade.setDescricao("Detalhes da solicitação");
        semModalidade.setModalidadeOutros("   ");

        assertThrows(IllegalArgumentException.class,
                () -> service.abrirChamado(semModalidade, "loja011", PerfilUsuario.LOJA, "011"));

        Chamado comModalidade = new Chamado();
        comModalidade.setCodigoLoja("011");
        comModalidade.setCategoria(CategoriaChamado.OUTROS);
        comModalidade.setUrgencia(UrgenciaChamado.BAIXA);
        comModalidade.setTitulo("Solicitação especial");
        comModalidade.setDescricao("Detalhes da solicitação");
        comModalidade.setModalidadeOutros("  Acesso remoto temporário  ");

        Chamado criado = new Chamado();
        criado.setCodigoLoja("011");
        when(repository.criarChamado(
                eq("011"),
                eq(CategoriaChamado.OUTROS),
                eq(UrgenciaChamado.BAIXA),
                eq(StatusChamado.ABERTO),
                eq("Solicitação especial"),
                eq("Detalhes da solicitação"),
                eq(""),
                eq("loja011"),
                eq("Chamado aberto pela unidade 011.")
        )).thenReturn(criado);
        when(repository.salvar(criado)).thenAnswer(inv -> inv.getArgument(0));

        Chamado resultado = service.abrirChamado(comModalidade, "loja011", PerfilUsuario.LOJA, "011");
        assertEquals("Acesso remoto temporário", resultado.getModalidadeOutros());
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
    void deveIgnorarArquivosNulosOuVaziosEManterReferenciaInformada() {
        Chamado entrada = new Chamado();
        entrada.setCodigoLoja("011");
        entrada.setCategoria(CategoriaChamado.CAIXA);
        entrada.setUrgencia(UrgenciaChamado.MEDIA);
        entrada.setTitulo("Sem arquivo válido");
        entrada.setDescricao("Usa referência textual");
        entrada.setReferenciaEvidencia(null);

        MockMultipartFile vazio = new MockMultipartFile(
                "arquivoEvidencia", "vazio.png", "image/png", new byte[0]);
        MultipartFile[] arquivos = new MultipartFile[]{null, vazio};

        Chamado criado = new Chamado();
        criado.setCodigoLoja("011");
        when(repository.criarChamado(
                eq("011"),
                eq(CategoriaChamado.CAIXA),
                eq(UrgenciaChamado.MEDIA),
                eq(StatusChamado.ABERTO),
                eq("Sem arquivo válido"),
                eq("Usa referência textual"),
                eq(""),
                eq("loja011"),
                eq("Chamado aberto pela unidade 011.")
        )).thenReturn(criado);
        when(repository.salvar(criado)).thenReturn(criado);

        Chamado resultado = service.abrirChamado(entrada, "loja011", PerfilUsuario.LOJA, "011", arquivos);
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
    void deveLancarIllegalStateExceptionQuandoFalharLeituraDoStreamDoAnexo() throws Exception {
        Chamado entrada = new Chamado();
        entrada.setCodigoLoja("011");
        entrada.setCategoria(CategoriaChamado.CAIXA);
        entrada.setUrgencia(UrgenciaChamado.ALTA);
        entrada.setTitulo("Erro de I/O");
        entrada.setDescricao("Falha ao ler stream");

        MultipartFile arquivoComErro = mock(MultipartFile.class);
        when(arquivoComErro.isEmpty()).thenReturn(false);
        when(arquivoComErro.getOriginalFilename()).thenReturn("evidencia.png");
        when(arquivoComErro.getSize()).thenReturn(10L);
        when(arquivoComErro.getInputStream()).thenThrow(new IOException("Falha de disco"));

        assertThrows(IllegalStateException.class,
                () -> service.abrirChamado(entrada, "loja011", PerfilUsuario.LOJA, "011", arquivoComErro));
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
    void deveObterEvidenciaPorIndiceValidandoPermissaoEArquivo() throws Exception {
        Path arq1 = tempDir.resolve("uuid-1.png");
        Path arq2 = tempDir.resolve("uuid-2.pdf");
        Path arq3 = tempDir.resolve("uuid-3.webp");
        Path arq4 = tempDir.resolve("uuid-4.jpeg");
        Path arq5 = tempDir.resolve("semext");
        Path arq6 = tempDir.resolve("uuid-6.png");
        Files.write(arq1, "png".getBytes());
        Files.write(arq2, "pdf".getBytes());
        Files.write(arq3, "webp".getBytes());
        Files.write(arq4, "jpeg".getBytes());
        Files.write(arq5, "bin".getBytes());
        Files.write(arq6, "png6".getBytes());

        Chamado chamado = new Chamado();
        chamado.setIdChamado(15L);
        chamado.setCodigoLoja("011");
        chamado.setReferenciaEvidencia(
                "uuid-1.png (print tela.png) | uuid-2.pdf (nota fiscal.pdf) | uuid-3.webp | uuid-4.jpeg (foto.jpeg) | semext (arquivo) | uuid-6.png (sem-fechar"
        );
        when(repository.buscarPorId(15L)).thenReturn(Optional.of(chamado));

        ChamadoService.EvidenciaArquivo evImg = service.obterEvidencia(15L, 0, PerfilUsuario.LOJA, "011");
        assertEquals(arq1.toAbsolutePath().normalize(), evImg.caminho());
        assertEquals("print tela.png", evImg.nomeOriginal());
        assertEquals("image/png", evImg.contentType());

        ChamadoService.EvidenciaArquivo evPdf = service.obterEvidencia(15L, 1, PerfilUsuario.TI, "TODAS");
        assertEquals(arq2.toAbsolutePath().normalize(), evPdf.caminho());
        assertEquals("nota fiscal.pdf", evPdf.nomeOriginal());
        assertEquals("application/pdf", evPdf.contentType());

        ChamadoService.EvidenciaArquivo evWebp = service.obterEvidencia(15L, 2, PerfilUsuario.LOJA, "011");
        assertEquals("uuid-3.webp", evWebp.nomeOriginal());
        assertEquals("image/webp", evWebp.contentType());

        ChamadoService.EvidenciaArquivo evJpeg = service.obterEvidencia(15L, 3, PerfilUsuario.LOJA, "011");
        assertEquals("image/jpeg", evJpeg.contentType());

        ChamadoService.EvidenciaArquivo evBin = service.obterEvidencia(15L, 4, PerfilUsuario.LOJA, "011");
        assertEquals("application/octet-stream", evBin.contentType());

        ChamadoService.EvidenciaArquivo evSemFechar = service.obterEvidencia(15L, 5, PerfilUsuario.LOJA, "011");
        assertEquals("uuid-6.png", evSemFechar.nomeOriginal());

        assertThrows(SecurityException.class,
                () -> service.obterEvidencia(15L, 0, PerfilUsuario.LOJA, "105"));
        assertThrows(NoSuchElementException.class,
                () -> service.obterEvidencia(15L, -1, PerfilUsuario.LOJA, "011"));
        assertThrows(NoSuchElementException.class,
                () -> service.obterEvidencia(15L, 9, PerfilUsuario.LOJA, "011"));
    }

    @Test
    void deveFalharAoObterEvidenciaQuandoNaoHaReferenciaOuArquivoNaoExisteOuEscapaDiretorio() {
        Chamado semRef = new Chamado();
        semRef.setIdChamado(20L);
        semRef.setCodigoLoja("011");
        semRef.setReferenciaEvidencia("   ");
        when(repository.buscarPorId(20L)).thenReturn(Optional.of(semRef));

        assertThrows(NoSuchElementException.class,
                () -> service.obterEvidencia(20L, 0, PerfilUsuario.LOJA, "011"));

        Chamado arquivoFaltando = new Chamado();
        arquivoFaltando.setIdChamado(21L);
        arquivoFaltando.setCodigoLoja("011");
        arquivoFaltando.setReferenciaEvidencia("inexistente.png (inexistente.png)");
        when(repository.buscarPorId(21L)).thenReturn(Optional.of(arquivoFaltando));

        assertThrows(NoSuchElementException.class,
                () -> service.obterEvidencia(21L, 0, PerfilUsuario.LOJA, "011"));

        Chamado traversal = new Chamado();
        traversal.setIdChamado(22L);
        traversal.setCodigoLoja("011");
        traversal.setReferenciaEvidencia("../escapado.png (escapado.png)");
        when(repository.buscarPorId(22L)).thenReturn(Optional.of(traversal));

        assertThrows(NoSuchElementException.class,
                () -> service.obterEvidencia(22L, 0, PerfilUsuario.LOJA, "011"));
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