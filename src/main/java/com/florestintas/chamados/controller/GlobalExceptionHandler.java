package com.florestintas.chamados.controller;

import com.florestintas.chamados.model.PerfilUsuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.NoSuchElementException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SecurityException.class)
    public String tratarAcessoNegado(SecurityException ex, HttpSession session, Model model) {
        prepararSessao(session, model);
        model.addAttribute("tipoAlerta", "BLOQUEIO");
        model.addAttribute("tituloAlerta", "Operação não autorizada para o perfil atual");
        model.addAttribute("mensagemAlerta", ex.getMessage());
        return "resultado";
    }

    @ExceptionHandler({IllegalArgumentException.class, NoSuchElementException.class})
    public String tratarRegraOuBusca(RuntimeException ex, HttpSession session, Model model) {
        prepararSessao(session, model);
        model.addAttribute("tipoAlerta", "ERRO");
        model.addAttribute("tituloAlerta", "Não foi possível concluir a solicitação");
        model.addAttribute("mensagemAlerta", ex.getMessage());
        return "resultado";
    }

    @ExceptionHandler(Exception.class)
    public String tratarErroGenerico(Exception ex, HttpSession session, Model model) {
        prepararSessao(session, model);
        model.addAttribute("tipoAlerta", "ERRO");
        model.addAttribute("tituloAlerta", "Falha temporária no processamento");
        model.addAttribute("mensagemAlerta", "Tente novamente. Se o problema persistir, acione o suporte técnico.");
        return "resultado";
    }

    private void prepararSessao(HttpSession session, Model model) {
        PerfilUsuario perfil = (PerfilUsuario) session.getAttribute("perfil");
        String usuario = (String) session.getAttribute("usuario");
        model.addAttribute("perfil", perfil != null ? perfil : PerfilUsuario.LOJA);
        model.addAttribute("usuario", usuario != null ? usuario : "visitante");
    }
}