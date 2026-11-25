package com.novosiga.novosiga.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class UploadExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxUpload(MaxUploadSizeExceededException ex, RedirectAttributes redirectAttributes,
            HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("erroUpload",
                "A imagem é grande demais. Envie um arquivo de até 15 MB.");
        String origem = request.getHeader("Referer");
        if (origem != null && origem.contains("/alunos")) {
            return "redirect:/alunos/criar";
        }
        return "redirect:/produtos/criar";
    }
}
