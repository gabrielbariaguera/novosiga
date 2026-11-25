package com.novosiga.novosiga.model;

import java.io.Serializable;
import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItemCarrinho implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer idProduto;
    private String descricaoProduto;
    private String marcaProduto;
    private String modeloProduto;
    private BigDecimal precoUnitario;
    private Integer quantidade;
    private boolean temImagem;

    public BigDecimal getSubtotal() {
        if (precoUnitario == null || quantidade == null || quantidade <= 0) {
            return BigDecimal.ZERO;
        }
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
