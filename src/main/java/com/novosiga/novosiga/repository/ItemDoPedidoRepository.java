package com.novosiga.novosiga.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.novosiga.novosiga.model.ItemDoPedido;

public interface ItemDoPedidoRepository extends JpaRepository<ItemDoPedido, Integer> {

    @EntityGraph(attributePaths = {"pedido", "produto"})
    @Override
    List<ItemDoPedido> findAll();

    @EntityGraph(attributePaths = {"pedido", "produto"})
    @Override
    Optional<ItemDoPedido> findById(Integer id);

    List<ItemDoPedido> findByPedidoIdPedido(Integer idPedido);
}
