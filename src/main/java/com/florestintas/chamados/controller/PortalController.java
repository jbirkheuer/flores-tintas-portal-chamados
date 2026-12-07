package com.florestintas.chamados.controller;

import com.florestintas.chamados.model.*;
import com.florestintas.chamados.repository.ChamadoRepository;
import com.florestintas.chamados.service.ChamadoService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.util.NoSuchElementException;

@Controller
public class PortalController {

    private record ContextoSessao(PerfilUsuario perfil, String usuario, String unidadeSessao) {}

    private final ChamadoService chamadoService;

    public PortalController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @GetMapping("/")
    public String telaInicial(HttpSession session, Model model,
                              @RequestParam(required = false) String erroLogin) {
        ContextoSessao ctx = lerSessao(session);
        model.addAttribute("perfil", ctx.perfil());
        model.addAttribute("usuario", ctx.usuario());
        model.addAttribute("unidadeSessao", ctx.unidadeSessao());
        model.addAttribute("lojas", ChamadoRepository.CODIGOS_LOJAS);
        model.addAttribute("erroLogin", erroLogin);
        return "login";
    }

    @PostMapping("/entrar")
    public String entrar(@RequestParam String usuario,
                         @RequestParam String senha,
                         HttpSession session) {
        var contaOpt = chamadoService.autenticar(usuario, senha);
        if (contaOpt.isEmpty()) {
            return "redirect:/?erroLogin=Usuario+ou+senha+invalidos.+Verifique+e+tente+novamente.";
        }
        Usuario conta = contaOpt.get();
        session.setAttribute("usuario", conta.getLogin());
        session.setAttribute("perfil", conta.getPerfil());
        session.setAttribute("unidadeSessao",
                conta.getPerfil() == PerfilUsuario.LOJA ? conta.getCodigoLoja() : "TODAS");
        return "redirect:/chamados";
    }

    @PostMapping("/sair")
    public String sair(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/chamados")
    public String fluxoCentral(HttpSession session, Model model,
                               @RequestParam(required = false) String loja,
                               @RequestParam(required = false) CategoriaChamado categoria,
                               @RequestParam(required = false) StatusChamado status) {
        ContextoSessao ctx = lerSessao(session);
        if (ctx.perfil() == null) {
            return "redirect:/?erroLogin=Acesso+restrito.+Faca+login+para+continuar.";
        }

        Chamado novo = new Chamado();
        if (ctx.perfil() == PerfilUsuario.LOJA && ctx.unidadeSessao() != null && !"TODAS".equals(ctx.unidadeSessao())) {
            novo.setCodigoLoja(ctx.unidadeSessao());
        }

        model.addAttribute("perfil", ctx.perfil());
        model.addAttribute("usuario", ctx.usuario());
        model.addAttribute("unidadeSessao", ctx.unidadeSessao());
        model.addAttribute("novoChamado", novo);
        model.addAttribute("lojas", ChamadoRepository.CODIGOS_LOJAS);
        model.addAttribute("categorias", CategoriaChamado.values());
        model.addAttribute("urgencias", UrgenciaChamado.values());
        model.addAttribute("statuses", StatusChamado.values());
        model.addAttribute("chamados", chamadoService.listarFila(
                ctx.perfil(), ctx.unidadeSessao(), loja, categoria, status));
        model.addAttribute("filtroLoja", loja);
        model.addAttribute("filtroCategoria", categoria);
        model.addAttribute("filtroStatus", status);
        return "fluxo-central";
    }

    @PostMapping(value = "/chamados", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String abrirChamado(@Valid @ModelAttribute("novoChamado") Chamado novoChamado,
                               BindingResult bindingResult,
                               @RequestParam(value = "arquivoEvidencia", required = false) MultipartFile[] arquivosEvidencia,
                               HttpSession session,
                               Model model) {
        ContextoSessao ctx = lerSessao(session);
        if (ctx.perfil() == null) {
            return "redirect:/?erroLogin=Sessao+encerrada.+Faca+login+novamente.";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("tipoAlerta", "ERRO");
            model.addAttribute("tituloAlerta", "Campos obrigatórios pendentes ou inválidos");
            model.addAttribute("mensagemAlerta", "Corrija os itens indicados abaixo e envie o formulário novamente.");
            model.addAttribute("errosValidacao", bindingResult.getAllErrors());
            model.addAttribute("perfil", ctx.perfil());
            model.addAttribute("usuario", ctx.usuario());
            return "resultado";
        }

        try {
            Chamado salvo = chamadoService.abrirChamado(
                    novoChamado, ctx.usuario(), ctx.perfil(), ctx.unidadeSessao(), arquivosEvidencia);
            model.addAttribute("tipoAlerta", "SUCESSO");
            model.addAttribute("tituloAlerta", "Chamado #" + salvo.getIdChamado() + " registrado com sucesso");
            model.addAttribute("mensagemAlerta", "Gravado com status Aberto na unidade " + salvo.getCodigoLoja() + " e registrado no histórico.");
            model.addAttribute("chamado", salvo);
            model.addAttribute("statuses", StatusChamado.values());
            model.addAttribute("perfil", ctx.perfil());
            model.addAttribute("usuario", ctx.usuario());
            return "resultado";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("tipoAlerta", "ERRO");
            model.addAttribute("tituloAlerta", "Dados inválidos");
            model.addAttribute("mensagemAlerta", ex.getMessage());
            model.addAttribute("perfil", ctx.perfil());
            model.addAttribute("usuario", ctx.usuario());
            return "resultado";
        }
    }

    @GetMapping("/chamados/{id}")
    public String detalheChamado(@PathVariable Long id, HttpSession session, Model model) {
        ContextoSessao ctx = lerSessao(session);
        if (ctx.perfil() == null) {
            return "redirect:/?erroLogin=Faca+login+para+consultar+o+chamado.";
        }

        Chamado c = chamadoService.consultarDetalhe(id, ctx.perfil(), ctx.unidadeSessao());

        model.addAttribute("tipoAlerta", "INFO");
        model.addAttribute("tituloAlerta", "Detalhe e histórico do chamado #" + c.getIdChamado());
        model.addAttribute("mensagemAlerta", "Consulte o estado atual, os dados da ocorrência e a linha do tempo cronológica.");
        model.addAttribute("chamado", c);
        model.addAttribute("statuses", StatusChamado.values());
        model.addAttribute("perfil", ctx.perfil());
        model.addAttribute("usuario", ctx.usuario());
        return "resultado";
    }

    @GetMapping("/chamados/{id}/evidencias/{indice}")
    public ResponseEntity<Resource> visualizarEvidencia(@PathVariable Long id,
                                                        @PathVariable int indice,
                                                        HttpSession session) {
        ContextoSessao ctx = lerSessao(session);
        if (ctx.perfil() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            ChamadoService.EvidenciaArquivo evidencia = chamadoService.obterEvidencia(
                    id, indice, ctx.perfil(), ctx.unidadeSessao());
            Resource recurso = new UrlResource(evidencia.caminho().toUri());
            if (!recurso.exists() || !recurso.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            String nomeSeguro = evidencia.nomeOriginal().replace("\"", "");
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(evidencia.contentType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nomeSeguro + "\"")
                    .header("X-Content-Type-Options", "nosniff")
                    .body(recurso);
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (NoSuchElementException | MalformedURLException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/chamados/{id}/status")
    public String atualizarStatus(@PathVariable Long id,
                                  @RequestParam StatusChamado novoStatus,
                                  @RequestParam String observacao,
                                  HttpSession session,
                                  Model model) {
        ContextoSessao ctx = lerSessao(session);
        if (ctx.perfil() == null) {
            return "redirect:/?erroLogin=Sessao+encerrada.+Faca+login+novamente.";
        }

        Chamado atualizado = chamadoService.atualizarStatus(id, novoStatus, observacao, ctx.usuario(), ctx.perfil());

        model.addAttribute("tipoAlerta", "SUCESSO");
        model.addAttribute("tituloAlerta", "Status atualizado para " + atualizado.getStatus().getRotulo());
        model.addAttribute("mensagemAlerta", "Novo registro adicionado ao histórico do chamado #" + atualizado.getIdChamado() + ".");
        model.addAttribute("chamado", atualizado);
        model.addAttribute("statuses", StatusChamado.values());
        model.addAttribute("perfil", ctx.perfil());
        model.addAttribute("usuario", ctx.usuario());
        return "resultado";
    }

    private ContextoSessao lerSessao(HttpSession session) {
        PerfilUsuario perfil = (PerfilUsuario) session.getAttribute("perfil");
        String usuario = (String) session.getAttribute("usuario");
        String unidadeSessao = (String) session.getAttribute("unidadeSessao");
        return new ContextoSessao(perfil, usuario, unidadeSessao);
    }
}