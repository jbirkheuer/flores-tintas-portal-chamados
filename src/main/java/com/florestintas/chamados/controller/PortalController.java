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

    private final ChamadoService chamadoService;

    public PortalController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @GetMapping("/")
    public String telaInicial(HttpSession session, Model model,
                              @RequestParam(required = false) String erroLogin) {
        model.addAttribute("perfil", session.getAttribute("perfil"));
        model.addAttribute("usuario", session.getAttribute("usuario"));
        model.addAttribute("unidadeSessao", session.getAttribute("unidadeSessao"));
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
        PerfilUsuario perfil = (PerfilUsuario) session.getAttribute("perfil");
        if (perfil == null) {
            return "redirect:/?erroLogin=Acesso+restrito.+Faca+login+para+continuar.";
        }

        String usuario = (String) session.getAttribute("usuario");
        String unidadeSessao = (String) session.getAttribute("unidadeSessao");

        Chamado novo = new Chamado();
        if (perfil == PerfilUsuario.LOJA && unidadeSessao != null && !"TODAS".equals(unidadeSessao)) {
            novo.setCodigoLoja(unidadeSessao);
        }

        model.addAttribute("perfil", perfil);
        model.addAttribute("usuario", usuario);
        model.addAttribute("unidadeSessao", unidadeSessao);
        model.addAttribute("novoChamado", novo);
        model.addAttribute("lojas", ChamadoRepository.CODIGOS_LOJAS);
        model.addAttribute("categorias", CategoriaChamado.values());
        model.addAttribute("urgencias", UrgenciaChamado.values());
        model.addAttribute("statuses", StatusChamado.values());
        model.addAttribute("chamados", chamadoService.listarFila(perfil, unidadeSessao, loja, categoria, status));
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
        PerfilUsuario perfil = (PerfilUsuario) session.getAttribute("perfil");
        if (perfil == null) {
            return "redirect:/?erroLogin=Sessao+encerrada.+Faca+login+novamente.";
        }

        String usuario = (String) session.getAttribute("usuario");
        String unidadeSessao = (String) session.getAttribute("unidadeSessao");

        if (bindingResult.hasErrors()) {
            model.addAttribute("tipoAlerta", "ERRO");
            model.addAttribute("tituloAlerta", "Campos obrigatórios pendentes ou inválidos");
            model.addAttribute("mensagemAlerta", "Corrija os itens indicados abaixo e envie o formulário novamente.");
            model.addAttribute("errosValidacao", bindingResult.getAllErrors());
            model.addAttribute("perfil", perfil);
            model.addAttribute("usuario", usuario);
            return "resultado";
        }

        try {
            Chamado salvo = chamadoService.abrirChamado(novoChamado, usuario, perfil, unidadeSessao, arquivosEvidencia);
            model.addAttribute("tipoAlerta", "SUCESSO");
            model.addAttribute("tituloAlerta", "Chamado #" + salvo.getIdChamado() + " registrado com sucesso");
            model.addAttribute("mensagemAlerta", "Gravado com status Aberto na unidade " + salvo.getCodigoLoja() + " e registrado no histórico.");
            model.addAttribute("chamado", salvo);
            model.addAttribute("statuses", StatusChamado.values());
            model.addAttribute("perfil", perfil);
            model.addAttribute("usuario", usuario);
            return "resultado";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("tipoAlerta", "ERRO");
            model.addAttribute("tituloAlerta", "Anexo inválido");
            model.addAttribute("mensagemAlerta", ex.getMessage());
            model.addAttribute("perfil", perfil);
            model.addAttribute("usuario", usuario);
            return "resultado";
        }
    }

    @GetMapping("/chamados/{id}")
    public String detalheChamado(@PathVariable Long id, HttpSession session, Model model) {
        PerfilUsuario perfil = (PerfilUsuario) session.getAttribute("perfil");
        if (perfil == null) {
            return "redirect:/?erroLogin=Faca+login+para+consultar+o+chamado.";
        }

        String usuario = (String) session.getAttribute("usuario");
        String unidadeSessao = (String) session.getAttribute("unidadeSessao");
        Chamado c = chamadoService.consultarDetalhe(id, perfil, unidadeSessao);

        model.addAttribute("tipoAlerta", "INFO");
        model.addAttribute("tituloAlerta", "Detalhe e histórico do chamado #" + c.getIdChamado());
        model.addAttribute("mensagemAlerta", "Consulte o estado atual, os dados da ocorrência e a linha do tempo cronológica.");
        model.addAttribute("chamado", c);
        model.addAttribute("statuses", StatusChamado.values());
        model.addAttribute("perfil", perfil);
        model.addAttribute("usuario", usuario);
        return "resultado";
    }

    @GetMapping("/chamados/{id}/evidencias/{indice}")
    public ResponseEntity<Resource> visualizarEvidencia(@PathVariable Long id,
                                                        @PathVariable int indice,
                                                        HttpSession session) {
        PerfilUsuario perfil = (PerfilUsuario) session.getAttribute("perfil");
        if (perfil == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String unidadeSessao = (String) session.getAttribute("unidadeSessao");

        try {
            ChamadoService.EvidenciaArquivo evidencia = chamadoService.obterEvidencia(
                    id, indice, perfil, unidadeSessao);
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
        PerfilUsuario perfil = (PerfilUsuario) session.getAttribute("perfil");
        if (perfil == null) {
            return "redirect:/?erroLogin=Sessao+encerrada.+Faca+login+novamente.";
        }

        String usuario = (String) session.getAttribute("usuario");
        Chamado atualizado = chamadoService.atualizarStatus(id, novoStatus, observacao, usuario, perfil);

        model.addAttribute("tipoAlerta", "SUCESSO");
        model.addAttribute("tituloAlerta", "Status atualizado para " + atualizado.getStatus().getRotulo());
        model.addAttribute("mensagemAlerta", "Novo registro adicionado ao histórico do chamado #" + atualizado.getIdChamado() + ".");
        model.addAttribute("chamado", atualizado);
        model.addAttribute("statuses", StatusChamado.values());
        model.addAttribute("perfil", perfil);
        model.addAttribute("usuario", usuario);
        return "resultado";
    }
}