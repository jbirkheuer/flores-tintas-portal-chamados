package com.florestintas.chamados.service;

import com.florestintas.chamados.model.*;
import com.florestintas.chamados.repository.ChamadoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ChamadoService {

    private static final long TAMANHO_MAX_BYTES = 5L * 1024 * 1024;
    private static final Set<String> EXTENSOES_PERMITIDAS = Set.of("png", "jpg", "jpeg", "webp", "pdf");

    private final ChamadoRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String diretorioEvidencias;
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();

    public ChamadoService(ChamadoRepository repository,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.evidencias.diretorio:uploads/evidencias}") String diretorioEvidencias) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.diretorioEvidencias = diretorioEvidencias;
        seedUsuarios();
    }

    private void seedUsuarios() {
        // Senhas fictícias codificadas com BCrypt na inicialização (nunca texto puro)
        usuarios.put("loja011", new Usuario(1L, "loja011",
                passwordEncoder.encode("Loja011@Demo"), PerfilUsuario.LOJA, "011", true));
        usuarios.put("loja105", new Usuario(2L, "loja105",
                passwordEncoder.encode("Loja105@Demo"), PerfilUsuario.LOJA, "105", true));
        usuarios.put("analista.ti", new Usuario(3L, "analista.ti",
                passwordEncoder.encode("SuporteTi@Demo"), PerfilUsuario.TI, null, true));
    }

    public Optional<Usuario> autenticar(String login, String senhaInformada) {
        if (login == null || login.isBlank() || senhaInformada == null || senhaInformada.isBlank()) {
            return Optional.empty();
        }
        Usuario conta = usuarios.get(login.trim());
        if (conta == null || !conta.isAtivo()) {
            return Optional.empty();
        }
        if (!passwordEncoder.matches(senhaInformada, conta.getSenhaHash())) {
            return Optional.empty();
        }
        if (conta.getPerfil() == PerfilUsuario.LOJA && !repository.existeUnidadeAtiva(conta.getCodigoLoja())) {
            return Optional.empty();
        }
        return Optional.of(conta);
    }

    public Chamado abrirChamado(Chamado novo, String autorLogin, PerfilUsuario perfil, String unidadeSessao) {
        return abrirChamado(novo, autorLogin, perfil, unidadeSessao, (MultipartFile[]) null);
    }

    public Chamado abrirChamado(Chamado novo,
                                String autorLogin,
                                PerfilUsuario perfil,
                                String unidadeSessao,
                                MultipartFile arquivoEvidencia) {
        MultipartFile[] arquivos = (arquivoEvidencia == null) ? null : new MultipartFile[]{arquivoEvidencia};
        return abrirChamado(novo, autorLogin, perfil, unidadeSessao, arquivos);
    }

    public Chamado abrirChamado(Chamado novo,
                                String autorLogin,
                                PerfilUsuario perfil,
                                String unidadeSessao,
                                MultipartFile[] arquivosEvidencia) {
        String lojaFinal = (perfil == PerfilUsuario.LOJA && unidadeSessao != null && !"TODAS".equals(unidadeSessao))
                ? unidadeSessao
                : novo.getCodigoLoja();

        if (!repository.existeUnidadeAtiva(lojaFinal)) {
            throw new IllegalArgumentException("Unidade inválida. Selecione uma das lojas 001, 011, 013, 015, 105 ou 107.");
        }

        String evidenciaTexto = sanitizarReferenciaEvidencia(novo.getReferenciaEvidencia());
        String evidenciaFinal = processarEvidencias(arquivosEvidencia, evidenciaTexto);

        Chamado criado = repository.criarChamado(
                lojaFinal,
                novo.getCategoria(),
                novo.getUrgencia(),
                StatusChamado.ABERTO,
                novo.getTitulo().trim(),
                novo.getDescricao().trim(),
                evidenciaFinal,
                autorLogin,
                "Chamado aberto pela unidade " + lojaFinal + "."
        );
        return repository.salvar(criado);
    }

    public List<Chamado> listarFila(PerfilUsuario perfil, String unidadeSessao,
                                    String lojaFiltro, CategoriaChamado categoria, StatusChamado status) {
        String lojaEfetiva = lojaFiltro;
        if (perfil == PerfilUsuario.LOJA && unidadeSessao != null && !"TODAS".equals(unidadeSessao)) {
            lojaEfetiva = unidadeSessao;
        }
        return repository.listarFiltrado(lojaEfetiva, categoria, status);
    }

    public Chamado consultarDetalhe(Long idChamado, PerfilUsuario perfil, String unidadeSessao) {
        Chamado c = repository.buscarPorId(idChamado)
                .orElseThrow(() -> new NoSuchElementException("Chamado #" + idChamado + " não encontrado."));
        if (perfil == PerfilUsuario.LOJA && unidadeSessao != null && !"TODAS".equals(unidadeSessao)
                && !c.getCodigoLoja().equals(unidadeSessao)) {
            throw new SecurityException("Acesso negado: seu perfil está vinculado à unidade " + unidadeSessao + ".");
        }
        return c;
    }

    public Chamado atualizarStatus(Long idChamado, StatusChamado novoStatus, String observacao,
                                   String autorLogin, PerfilUsuario perfil) {
        if (perfil != PerfilUsuario.TI) {
            throw new SecurityException("Apenas usuários com perfil TI podem atualizar o status do chamado.");
        }
        if (novoStatus == null) {
            throw new IllegalArgumentException("Selecione um status válido.");
        }
        if (observacao == null || observacao.isBlank()) {
            throw new IllegalArgumentException("Informe uma observação técnica antes de salvar a atualização.");
        }

        Chamado c = repository.buscarPorId(idChamado)
                .orElseThrow(() -> new NoSuchElementException("Chamado #" + idChamado + " não encontrado."));

        String anterior = c.getStatus().getRotulo();
        c.setStatus(novoStatus);
        c.setAtualizadoEm(LocalDateTime.now());
        c.getHistorico().add(new HistoricoChamado(
                repository.proximoIdHistorico(), autorLogin, anterior, novoStatus, observacao.trim()));
        return repository.salvar(c);
    }

    private String processarEvidencias(MultipartFile[] arquivosEvidencia, String referenciaInformada) {
        if (arquivosEvidencia == null || arquivosEvidencia.length == 0) {
            return referenciaInformada;
        }

        List<String> salvos = new ArrayList<>();
        for (MultipartFile arquivo : arquivosEvidencia) {
            if (arquivo == null || arquivo.isEmpty()) {
                continue;
            }
            salvos.add(salvarArquivoUnico(arquivo));
        }

        if (salvos.isEmpty()) {
            return referenciaInformada;
        }
        return String.join(" | ", salvos);
    }

    private String salvarArquivoUnico(MultipartFile arquivoEvidencia) {
        String nomeOriginal = Path.of(Objects.toString(arquivoEvidencia.getOriginalFilename(), ""))
                .getFileName()
                .toString();
        String extensao = extrairExtensao(nomeOriginal);

        if (!EXTENSOES_PERMITIDAS.contains(extensao)) {
            throw new IllegalArgumentException("Formato de anexo inválido. Use PNG, JPG, JPEG, WEBP ou PDF.");
        }

        if (arquivoEvidencia.getSize() > TAMANHO_MAX_BYTES) {
            throw new IllegalArgumentException("O arquivo anexado ultrapassa o limite de 5 MB.");
        }

        try {
            Path baseDir = Path.of(diretorioEvidencias).toAbsolutePath().normalize();
            Files.createDirectories(baseDir);

            String nomeArmazenado = UUID.randomUUID() + "." + extensao;
            Path destino = baseDir.resolve(nomeArmazenado).normalize();

            if (!destino.startsWith(baseDir)) {
                throw new IllegalArgumentException("Caminho de arquivo inválido.");
            }

            Files.copy(arquivoEvidencia.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return nomeArmazenado + " (" + nomeOriginal + ")";
        } catch (IOException ex) {
            throw new IllegalStateException("Falha ao salvar o arquivo de evidência.", ex);
        }
    }

    private String extrairExtensao(String nomeArquivo) {
        int indicePonto = nomeArquivo.lastIndexOf('.');
        if (indicePonto < 0 || indicePonto == nomeArquivo.length() - 1) {
            return "";
        }
        return nomeArquivo.substring(indicePonto + 1).toLowerCase(Locale.ROOT);
    }

    private String sanitizarReferenciaEvidencia(String ref) {
        if (ref == null || ref.isBlank()) {
            return "";
        }
        String trimmed = ref.trim();
        if (trimmed.toLowerCase(Locale.ROOT).startsWith("javascript:")) {
            throw new IllegalArgumentException("Referência de evidência inválida.");
        }
        return trimmed;
    }
}