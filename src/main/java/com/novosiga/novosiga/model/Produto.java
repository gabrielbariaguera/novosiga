package com.novosiga.novosiga.model;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer idProduto;

    @Column(nullable = false, length = 255)
    private String descricaoProduto;

    @Column(nullable = false, length = 80)
    private String marcaProduto;

    @Column(nullable = false, length = 80)
    private String modeloProduto;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorProduto;

    @Lob
    private byte[] imagemProduto;

    @Column(length = 20)
    private String tipoImagem;

    //Um produto pode aparecer em vários itens de pedidos
    //Isso representa o lado 1 do relacionamento 1:N com ItemDoPedido
    @OneToMany(mappedBy = "produto")
    private List<ItemDoPedido> itens;
}
