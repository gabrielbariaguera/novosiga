package com.novosiga.novosiga.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.novosiga.novosiga.model.Aluno;
import com.novosiga.novosiga.model.ItemCarrinho;
import com.novosiga.novosiga.model.Pedido;
import com.novosiga.novosiga.model.Produto;
import com.novosiga.novosiga.service.AlunoService;
import com.novosiga.novosiga.service.CarrinhoService;
import com.novosiga.novosiga.service.ProdutoService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/carrinho")
public class CarrinhoController {

    @Autowired
    private CarrinhoService carrinhoService;

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private AlunoService alunoService;

    @GetMapping({"", "/", "/ver"})
    public String verCarrinho(HttpSession session, Model model) {
        List<ItemCarrinho> itens = carrinhoService.listarItens(session);
        Set<Integer> idsNoCarrinho = itens.stream()
                .map(ItemCarrinho::getIdProduto)
                .collect(Collectors.toSet());

        List<Produto> produtosSugeridos = produtoService.findAll().stream()
                .filter(p -> p.getIdProduto() != null && !idsNoCarrinho.contains(p.getIdProduto()))
                .limit(4)
                .collect(Collectors.toList());

        model.addAttribute("itensCarrinho", itens);
        model.addAttribute("totalCarrinho", carrinhoService.calcularTotal(session));
        model.addAttribute("quantidadeTotal", carrinhoService.contarItens(session));
        model.addAttribute("alunos", alunoService.findAll());
        model.addAttribute("dataHoje", LocalDate.now());
        model.addAttribute("produtosSugeridos", produtosSugeridos);
        return "carrinho/verCarrinho";
    }

    @PostMapping("/adicionar")
    public String adicionar(
            @RequestParam("idProduto") Integer idProduto,
            @RequestParam(value = "quantidade", defaultValue = "1") Integer quantidade,
            @RequestParam(value = "redirect", required = false) String redirect,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Produto produto = produtoService.findById(idProduto);
        if (produto == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Produto não encontrado.");
            return "redirect:/produtos/listar";
        }
        int qtd = (quantidade == null || quantidade < 1) ? 1 : quantidade;
        carrinhoService.adicionarProduto(session, produto, qtd);
        redirectAttributes.addFlashAttribute("mensagemSucesso",
                "“" + produto.getDescricaoProduto() + "” adicionado ao carrinho!");

        if (redirect != null && redirect.startsWith("/") && !redirect.startsWith("//")) {
            return "redirect:" + redirect;
        }
        return "redirect:/carrinho";
    }

    @GetMapping("/adicionar/{id}")
    public String adicionarRapido(
            @PathVariable("id") Integer idProduto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Produto produto = produtoService.findById(idProduto);
        if (produto != null) {
            carrinhoService.adicionarProduto(session, produto, 1);
            redirectAttributes.addFlashAttribute("mensagemSucesso",
                    "“" + produto.getDescricaoProduto() + "” adicionado ao carrinho!");
        }
        return "redirect:/carrinho";
    }

    @PostMapping("/atualizar")
    public String atualizar(
            @RequestParam("idProduto") Integer idProduto,
            @RequestParam(value = "quantidade", required = false) Integer quantidade,
            @RequestParam(value = "acao", required = false) String acao,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        int qtdBase = (quantidade != null ? quantidade : 1);
        int qtdFinal = qtdBase;
        if ("incrementar".equalsIgnoreCase(acao)) {
            qtdFinal = qtdBase + 1;
        } else if ("decrementar".equalsIgnoreCase(acao)) {
            qtdFinal = qtdBase - 1;
        }

        carrinhoService.atualizarQuantidade(session, idProduto, qtdFinal);
        if (qtdFinal <= 0) {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Item removido do carrinho.");
        } else {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Quantidade atualizada no carrinho.");
        }
        return "redirect:/carrinho";
    }

    @GetMapping("/incrementar/{id}")
    public String incrementar(
            @PathVariable("id") Integer idProduto,
            HttpSession session) {
        Produto produto = produtoService.findById(idProduto);
        if (produto != null) {
            carrinhoService.adicionarProduto(session, produto, 1);
        }
        return "redirect:/carrinho";
    }

    @GetMapping("/decrementar/{id}")
    public String decrementar(
            @PathVariable("id") Integer idProduto,
            HttpSession session) {
        List<ItemCarrinho> itens = carrinhoService.listarItens(session);
        for (ItemCarrinho item : itens) {
            if (idProduto.equals(item.getIdProduto())) {
                carrinhoService.atualizarQuantidade(session, idProduto, item.getQuantidade() - 1);
                break;
            }
        }
        return "redirect:/carrinho";
    }

    @GetMapping("/remover/{id}")
    public String removerGet(
            @PathVariable("id") Integer idProduto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        carrinhoService.removerProduto(session, idProduto);
        redirectAttributes.addFlashAttribute("mensagemSucesso", "Item removido do carrinho.");
        return "redirect:/carrinho";
    }

    @PostMapping("/remover/{id}")
    public String removerPost(
            @PathVariable("id") Integer idProduto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        carrinhoService.removerProduto(session, idProduto);
        redirectAttributes.addFlashAttribute("mensagemSucesso", "Item removido do carrinho.");
        return "redirect:/carrinho";
    }

    @PostMapping("/limpar")
    public String limpar(HttpSession session, RedirectAttributes redirectAttributes) {
        carrinhoService.limpar(session);
        redirectAttributes.addFlashAttribute("mensagemSucesso", "Carrinho esvaziado.");
        return "redirect:/carrinho";
    }

    @GetMapping("/limpar")
    public String limparGet(HttpSession session, RedirectAttributes redirectAttributes) {
        carrinhoService.limpar(session);
        redirectAttributes.addFlashAttribute("mensagemSucesso", "Carrinho esvaziado.");
        return "redirect:/carrinho";
    }

    @PostMapping("/finalizar")
    public String finalizar(
            @RequestParam("idAluno") Integer idAluno,
            @RequestParam(value = "dataPedido", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataPedido,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (carrinhoService.contarItens(session) == 0) {
            redirectAttributes.addFlashAttribute("mensagemErro",
                    "Adicione pelo menos um produto ao carrinho antes de finalizar o pedido.");
            return "redirect:/carrinho";
        }

        Aluno aluno = idAluno != null ? alunoService.findById(idAluno) : null;
        if (aluno == null) {
            redirectAttributes.addFlashAttribute("mensagemErro",
                    "Selecione um aluno válido para concluir a compra.");
            return "redirect:/carrinho";
        }

        Pedido pedidoSalvo = carrinhoService.finalizarCompra(session, aluno, dataPedido);
        if (pedidoSalvo == null) {
            redirectAttributes.addFlashAttribute("mensagemErro",
                    "Não foi possível finalizar o pedido. Verifique os itens do carrinho.");
            return "redirect:/carrinho";
        }

        redirectAttributes.addFlashAttribute("mensagemSucesso",
                "Pedido #" + pedidoSalvo.getIdPedido() + " realizado com sucesso para " + aluno.getNomeAluno() + "!");
        return "redirect:/pedidos/listar";
    }
}
