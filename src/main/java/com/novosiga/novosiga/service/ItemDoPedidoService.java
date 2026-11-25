package com.novosiga.novosiga.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novosiga.novosiga.model.ItemDoPedido;
import com.novosiga.novosiga.model.Produto;
import com.novosiga.novosiga.repository.ItemDoPedidoRepository;

@Service
public class ItemDoPedidoService {

    @Autowired
    private ItemDoPedidoRepository itemDoPedidoRepository;

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private ProdutoService produtoService;

    @Transactional
    public ItemDoPedido save(ItemDoPedido item) {
        if (item.getProduto() != null && item.getProduto().getIdProduto() != null) {
            Produto produto = produtoService.findById(item.getProduto().getIdProduto());
            item.setProduto(produto);
            if (produto != null && produto.getValorProduto() != null && item.getPreco() == null) {
                item.setPreco(produto.getValorProduto().doubleValue());
            }
        }
        item.atualizarSubtotal();
        ItemDoPedido salvo = itemDoPedidoRepository.save(item);
        if (salvo.getPedido() != null && salvo.getPedido().getIdPedido() != null) {
            pedidoService.recalcularTotal(salvo.getPedido().getIdPedido());
        }
        return salvo;
    }

    public List<ItemDoPedido> findAll() {
        return itemDoPedidoRepository.findAll();
    }

    public List<ItemDoPedido> findByPedido(Integer idPedido) {
        return itemDoPedidoRepository.findByPedidoIdPedido(idPedido);
    }

    public ItemDoPedido findById(Integer id) {
        return itemDoPedidoRepository.findById(id).orElse(null);
    }

    @Transactional
    public void deleteById(Integer id) {
        ItemDoPedido item = findById(id);
        Integer idPedido = item != null && item.getPedido() != null ? item.getPedido().getIdPedido() : null;
        itemDoPedidoRepository.deleteById(id);
        if (idPedido != null) {
            pedidoService.recalcularTotal(idPedido);
        }
    }
}
