package com.novosiga.novosiga.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novosiga.novosiga.model.ItemDoPedido;
import com.novosiga.novosiga.model.Pedido;
import com.novosiga.novosiga.model.Produto;
import com.novosiga.novosiga.repository.PedidoRepository;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProdutoService produtoService;

    @Transactional
    public Pedido save(Pedido pedido) {
        if (pedido.getDataPedido() == null) {
            pedido.setDataPedido(LocalDate.now());
        }
        if (pedido.getItens() == null) {
            pedido.setItens(new ArrayList<>());
        }

        Iterator<ItemDoPedido> iterator = pedido.getItens().iterator();
        while (iterator.hasNext()) {
            ItemDoPedido item = iterator.next();
            Integer idProduto = item.getProduto() != null ? item.getProduto().getIdProduto() : null;
            if (idProduto == null || item.getQuantidade() == null || item.getQuantidade() <= 0) {
                iterator.remove();
                continue;
            }

            Produto produto = produtoService.findById(idProduto);
            item.setProduto(produto);
            if (produto != null && produto.getValorProduto() != null) {
                item.setPreco(produto.getValorProduto().doubleValue());
            }
            item.atualizarSubtotal();
            item.setPedido(pedido);
        }

        pedido.atualizarTotal();
        return pedidoRepository.save(pedido);
    }

    public List<Pedido> findAll() {
        return pedidoRepository.findAll();
    }

    public Pedido findById(Integer id) {
        return pedidoRepository.findById(id).orElse(null);
    }

    public void deleteById(Integer id) {
        pedidoRepository.deleteById(id);
    }

    @Transactional
    public void recalcularTotal(Integer idPedido) {
        Pedido pedido = findById(idPedido);
        if (pedido == null) {
            return;
        }
        pedido.atualizarTotal();
        pedidoRepository.save(pedido);
    }
}
