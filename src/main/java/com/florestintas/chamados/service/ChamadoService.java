package com.florestintas.chamados.service;

import com.florestintas.chamados.model.*;
import com.florestintas.chamados.repository.ChamadoRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ChamadoService {

    private final ChamadoRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();

    public ChamadoService(ChamadoRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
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
        String lojaFinal = (perfil == PerfilUsuario.LOJA && unidadeSessao != null && !"TODAS".equals(unidadeSessao))
                ? unidadeSessao
                : novo.getCodigoLoja();

        if (!repository.existeUnidadeAtiva(lojaFinal)) {
            throw new IllegalArgumentException("Unidade inválida. Selecione uma das lojas 001, 011, 013, 015, 105 ou 107.");
        }

        String evidenciaLimpa = sanitizarReferenciaEvidencia(novo.getReferenciaEvidencia());

        Chamado criado = repository.criarChamado(
                lojaFinal,
                novo.getCategoria(),
                novo.getUrgencia(),
                StatusChamado.ABERTO,
                novo.getTitulo().trim(),
                novo.getDescricao().trim(),
                evidenciaLimpa,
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