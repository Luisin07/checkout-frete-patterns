package br.com.checkout.domain;

import java.math.BigDecimal;

public record ItemPedido(String sku, String descricao, int quantidade, BigDecimal precoUnitario, BigDecimal pesoKg) {

    public BigDecimal subtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public BigDecimal pesoTotal() {
        return pesoKg.multiply(BigDecimal.valueOf(quantidade));
    }
}
