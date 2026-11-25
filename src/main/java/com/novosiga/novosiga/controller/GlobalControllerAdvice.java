package com.novosiga.novosiga.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.novosiga.novosiga.service.CarrinhoService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private CarrinhoService carrinhoService;

    @ModelAttribute("carrinhoQtd")
    public int carrinhoQtd(HttpSession session) {
        return carrinhoService.contarItens(session);
    }

    @ModelAttribute("carrinhoTotal")
    public BigDecimal carrinhoTotal(HttpSession session) {
        return carrinhoService.calcularTotal(session);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrityViolation(
            DataIntegrityViolationException ex,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("mensagemErro",
                "Não é possível excluir ou alterar este registro pois ele está vinculado a outros cadastros no sistema.");
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isBlank()) {
            try {
                java.net.URI uri = java.net.URI.create(referer);
                if (uri.getPath() != null && uri.getPath().startsWith("/")) {
                    return "redirect:" + uri.getPath();
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
        return "redirect:/novosiga";
    }
}
