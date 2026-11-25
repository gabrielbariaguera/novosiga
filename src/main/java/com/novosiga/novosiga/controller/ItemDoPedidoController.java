package com.novosiga.novosiga.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.novosiga.novosiga.model.ItemDoPedido;
import com.novosiga.novosiga.service.ItemDoPedidoService;
import com.novosiga.novosiga.service.PedidoService;
import com.novosiga.novosiga.service.ProdutoService;

@Controller
@RequestMapping("/itens")
public class ItemDoPedidoController {

    @Autowired
    private ItemDoPedidoService itemDoPedidoService;

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private ProdutoService produtoService;

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("itens", itemDoPedidoService.findAll());
        return "itempedido/listarItens";
    }

    @GetMapping("/criar")
    public String criarForm(Model model) {
        model.addAttribute("item", new ItemDoPedido());
        model.addAttribute("pedidos", pedidoService.findAll());
        model.addAttribute("produtos", produtoService.findAll());
        return "itempedido/formularioItem";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute ItemDoPedido item) {
        itemDoPedidoService.save(item);
        return "redirect:/itens/listar";
    }

    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Integer id, Model model) {
        ItemDoPedido item = itemDoPedidoService.findById(id);
        if (item == null) {
            return "redirect:/itens/listar";
        }
        model.addAttribute("item", item);
        model.addAttribute("pedidos", pedidoService.findAll());
        model.addAttribute("produtos", produtoService.findAll());
        return "itempedido/formularioItem";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id) {
        itemDoPedidoService.deleteById(id);
        return "redirect:/itens/listar";
    }
}
