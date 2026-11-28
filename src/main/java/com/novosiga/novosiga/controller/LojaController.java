package com.novosiga.novosiga.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.novosiga.novosiga.model.Produto;
import com.novosiga.novosiga.service.ProdutoService;

@Controller
@RequestMapping("/loja")
public class LojaController {

    @Autowired
    private ProdutoService produtoService;

    @GetMapping({"", "/"})
    public String vitrine(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "marca", required = false) String marca,
            @RequestParam(value = "precoMin", required = false) BigDecimal precoMin,
            @RequestParam(value = "precoMax", required = false) BigDecimal precoMax,
            @RequestParam(value = "ordem", required = false) String ordem,
            Model model) {
        List<Produto> todos = produtoService.findAll();
        List<Produto> produtos = produtoService.buscarComFiltros(q, marca, precoMin, precoMax, ordem);
        boolean temFiltroAtivo = (q != null && !q.isBlank())
                || (marca != null && !marca.isBlank())
                || precoMin != null
                || precoMax != null
                || (ordem != null && !ordem.isBlank());

        model.addAttribute("produtos", produtos);
        model.addAttribute("totalGeralProdutos", todos.size());
        model.addAttribute("marcasDisponiveis", produtoService.listarMarcas());
        model.addAttribute("filtroQ", q != null ? q : "");
        model.addAttribute("filtroMarca", marca != null ? marca : "");
        model.addAttribute("filtroPrecoMin", precoMin);
        model.addAttribute("filtroPrecoMax", precoMax);
        model.addAttribute("filtroOrdem", ordem != null ? ordem : "");
        model.addAttribute("temFiltroAtivo", temFiltroAtivo);
        return "loja/vitrine";
    }
}
