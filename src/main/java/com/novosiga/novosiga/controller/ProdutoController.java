package com.novosiga.novosiga.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.novosiga.novosiga.model.Produto;
import com.novosiga.novosiga.service.ProdutoService;

@Controller
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @PostMapping("/produtos/salvar")
    public String salvar(@ModelAttribute Produto produto,
            @RequestParam(value = "foto", required = false) MultipartFile foto) {
        try {
            if (foto != null && !foto.isEmpty()) {
                produto.setImagemProduto(foto.getBytes());
                produto.setTipoImagem(foto.getContentType());
            } else if (produto.getIdProduto() != null) {
                Produto produtoExistente = produtoService.findById(produto.getIdProduto());
                if (produtoExistente != null) {
                    produto.setImagemProduto(produtoExistente.getImagemProduto());
                    produto.setTipoImagem(produtoExistente.getTipoImagem());
                }
            }
            produtoService.save(produto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/produtos/listar";
    }

    @GetMapping("/produtos/listar")
    public String listar(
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
        return "produto/listarProdutos";
    }

    @GetMapping("/produtos/criar")
    public String criarForm(Model model) {
        model.addAttribute("produto", new Produto());
        return "produto/formularioProduto";
    }

    @GetMapping("/produtos/excluir/{id}")
    public String excluir(@PathVariable Integer id) {
        produtoService.deleteById(id);
        return "redirect:/produtos/listar";
    }

    @GetMapping("/produtos/editar/{id}")
    public String editarForm(@PathVariable Integer id, Model model) {
        Produto produto = produtoService.findById(id);
        if (produto == null) {
            return "redirect:/produtos/listar";
        }
        model.addAttribute("produto", produto);
        return "produto/formularioProduto";
    }

    @GetMapping("/produtos/foto/{id}")
    public ResponseEntity<byte[]> foto(@PathVariable Integer id) {
        Produto produto = produtoService.findById(id);
        if (produto == null || produto.getImagemProduto() == null) {
            return ResponseEntity.notFound().build();
        }
        String tipo = produto.getTipoImagem() != null ? produto.getTipoImagem() : MediaType.IMAGE_JPEG_VALUE;
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(tipo)).body(produto.getImagemProduto());
    }
}
