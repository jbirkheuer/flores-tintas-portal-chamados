package com.florestintas.chamados.repository;

import com.florestintas.chamados.model.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class ChamadoRepository {

    public static final List<String> CODIGOS_LOJAS = List.of("001", "011", "013", "015", "105", "107");

    private final Map<String, Unidade> unidades = new LinkedHashMap<>();
    private final Map<Long, Chamado> chamados = new LinkedHashMap<>();
    private final AtomicLong seqChamado = new AtomicLong(100);
    private final AtomicLong seqHistorico = new AtomicLong(1);

    public ChamadoRepository() {
        seedUnidadesEChamados();
    }

    private void seedUnidadesEChamados() {
        long idUnidade = 1;
        for (String codigo : CODIGOS_LOJAS) {
            unidades.put(codigo, new Unidade(idUnidade++, codigo, true));
        }

        salvar(criarChamado("011", CategoriaChamado.IMPRESSORA_FISCAL, UrgenciaChamado.ALTA,
                StatusChamado.ABERTO,
                "Impressora fiscal sem comunicação no caixa 02",
                "Falha ao emitir cupom fiscal durante atendimento no caixa 02.",
                "evidencia-caixa02-ficticia.png", "loja011",
                "Chamado aberto pela loja 011."));

        salvar(criarChamado("105", CategoriaChamado.ERP_AUTCOM, UrgenciaChamado.CRITICA,
                StatusChamado.AGUARDANDO_CITEL,
                "Retorno pendente no ERP AutCom / CITEL",
                "Movimento fiscal aguardando retorno da fornecedora CITEL.",
                "protocolo-citel-ficticio.png", "loja105",
                "Encaminhado para acompanhamento junto à CITEL."));

        salvar(criarChamado("013", CategoriaChamado.MAQUINA_TINTOMETRICA, UrgenciaChamado.MEDIA,
                StatusChamado.EM_ANDAMENTO,
                "Ajuste de dosagem na máquina tintométrica",
                "Verificação de calibração em andamento com suporte técnico.",
                "", "loja013",
                "Triagem e verificação inicial em andamento."));
    }

    public boolean existeUnidadeAtiva(String codigoLoja) {
        Unidade u = unidades.get(codigoLoja);
        return u != null && u.isAtiva();
    }

    public long proximoIdHistorico() {
        return seqHistorico.getAndIncrement();
    }

    public Chamado criarChamado(String codigoLoja, CategoriaChamado categoria, UrgenciaChamado urgencia,
                                StatusChamado statusInicial, String titulo, String descricao,
                                String evidencia, String autorLogin, String obsInicial) {
        long id = seqChamado.incrementAndGet();
        LocalDateTime agora = LocalDateTime.now();
        Chamado c = new Chamado();
        c.setIdChamado(id);
        c.setCodigoLoja(codigoLoja);
        c.setCategoria(categoria);
        c.setUrgencia(urgencia);
        c.setStatus(statusInicial);
        c.setTitulo(titulo);
        c.setDescricao(descricao);
        c.setReferenciaEvidencia(evidencia == null ? "" : evidencia.trim());
        c.setAbertoPorLogin(autorLogin);
        c.setCriadoEm(agora);
        c.setAtualizadoEm(agora);
        c.getHistorico().add(new HistoricoChamado(proximoIdHistorico(), autorLogin, null, statusInicial, obsInicial));
        return c;
    }

    public Chamado salvar(Chamado chamado) {
        if (chamado.getIdChamado() == null) {
            chamado.setIdChamado(seqChamado.incrementAndGet());
        }
        chamados.put(chamado.getIdChamado(), chamado);
        return chamado;
    }

    public Optional<Chamado> buscarPorId(Long idChamado) {
        return Optional.ofNullable(chamados.get(idChamado));
    }

    public List<Chamado> listarFiltrado(String lojaFiltro, CategoriaChamado catFiltro, StatusChamado statusFiltro) {
        return chamados.values().stream()
                .filter(c -> lojaFiltro == null || lojaFiltro.isBlank() || c.getCodigoLoja().equals(lojaFiltro))
                .filter(c -> catFiltro == null || c.getCategoria() == catFiltro)
                .filter(c -> statusFiltro == null || c.getStatus() == statusFiltro)
                .sorted(Comparator.comparingInt((Chamado c) -> c.getUrgencia().getOrdem())
                        .thenComparing(Chamado::getIdChamado))
                .collect(Collectors.toList());
    }
}