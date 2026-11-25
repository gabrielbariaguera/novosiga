package com.novosiga.novosiga.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novosiga.novosiga.model.Aluno;
import com.novosiga.novosiga.model.ItemCarrinho;
import com.novosiga.novosiga.model.ItemDoPedido;
import com.novosiga.novosiga.model.Pedido;
import com.novosiga.novosiga.model.Produto;

import jakarta.servlet.http.HttpSession;

@Service
public class CarrinhoService {

    public static final String SESSION_CART_KEY = "NOVOSIGA_CARRINHO";

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private ProdutoService produtoService;

    @SuppressWarnings("unchecked")
    private Map<Integer, ItemCarrinho> obterMapaCarrinho(HttpSession session) {
        Object atributo = session.getAttribute(SESSION_CART_KEY);
        if (atributo instanceof Map<?, ?>) {
            return (Map<Integer, ItemCarrinho>) atributo;
        }
        Map<Integer, ItemCarrinho> novoMapa = new LinkedHashMap<>();
        session.setAttribute(SESSION_CART_KEY, novoMapa);
        return novoMapa;
    }

    public List<ItemCarrinho> listarItens(HttpSession session) {
        return new ArrayList<>(obterMapaCarrinho(session).values());
    }

    public void adicionarProduto(HttpSession session, Produto produto, int quantidade) {
        if (produto == null || produto.getIdProduto() == null) {
            return;
        }
        int qtdValida = Math.max(1, quantidade);
        Map<Integer, ItemCarrinho> mapa = obterMapaCarrinho(session);
        ItemCarrinho existente = mapa.get(produto.getIdProduto());
        if (existente != null) {
            existente.setQuantidade(existente.getQuantidade() + qtdValida);
            existente.setDescricaoProduto(produto.getDescricaoProduto());
            existente.setMarcaProduto(produto.getMarcaProduto());
            existente.setModeloProduto(produto.getModeloProduto());
            existente.setPrecoUnitario(produto.getValorProduto() != null ? produto.getValorProduto() : BigDecimal.ZERO);
            existente.setTemImagem(produto.getImagemProduto() != null);
        } else {
            ItemCarrinho novo = new ItemCarrinho(
                    produto.getIdProduto(),
                    produto.getDescricaoProduto(),
                    produto.getMarcaProduto(),
                    produto.getModeloProduto(),
                    produto.getValorProduto() != null ? produto.getValorProduto() : BigDecimal.ZERO,
                    qtdValida,
                    produto.getImagemProduto() != null);
            mapa.put(produto.getIdProduto(), novo);
        }
    }

    public void atualizarQuantidade(HttpSession session, Integer idProduto, int quantidade) {
        if (idProduto == null) {
            return;
        }
        Map<Integer, ItemCarrinho> mapa = obterMapaCarrinho(session);
        if (quantidade <= 0) {
            mapa.remove(idProduto);
            return;
        }
        ItemCarrinho item = mapa.get(idProduto);
        if (item != null) {
            item.setQuantidade(quantidade);
        }
    }

    public void removerProduto(HttpSession session, Integer idProduto) {
        if (idProduto == null) {
            return;
        }
        obterMapaCarrinho(session).remove(idProduto);
    }

    public void limpar(HttpSession session) {
        obterMapaCarrinho(session).clear();
    }

    public int contarItens(HttpSession session) {
        return obterMapaCarrinho(session).values().stream()
                .mapToInt(item -> item.getQuantidade() != null ? item.getQuantidade() : 0)
                .sum();
    }

    public BigDecimal calcularTotal(HttpSession session) {
        return obterMapaCarrinho(session).values().stream()
                .map(ItemCarrinho::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public Pedido finalizarCompra(HttpSession session, Aluno aluno, LocalDate dataPedido) {
        List<ItemCarrinho> itensCarrinho = listarItens(session);
        if (itensCarrinho.isEmpty() || aluno == null) {
            return null;
        }

        Pedido pedido = new Pedido();
        pedido.setAluno(aluno);
        pedido.setDataPedido(dataPedido != null ? dataPedido : LocalDate.now());

        List<ItemDoPedido> itensPedido = new ArrayList<>();
        for (ItemCarrinho ic : itensCarrinho) {
            Produto produto = produtoService.findById(ic.getIdProduto());
            if (produto == null) {
                continue;
            }
            ItemDoPedido itemPedido = new ItemDoPedido();
            itemPedido.setProduto(produto);
            itemPedido.setQuantidade(ic.getQuantidade());
            itemPedido.setPreco(produto.getValorProduto() != null ? produto.getValorProduto().doubleValue() : 0.0);
            itemPedido.atualizarSubtotal();
            itemPedido.setPedido(pedido);
            itensPedido.add(itemPedido);
        }

        if (itensPedido.isEmpty()) {
            return null;
        }

        pedido.setItens(itensPedido);
        Pedido pedidoSalvo = pedidoService.save(pedido);
        limpar(session);
        return pedidoSalvo;
    }
}
