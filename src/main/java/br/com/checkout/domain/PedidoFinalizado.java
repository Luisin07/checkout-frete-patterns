package br.com.checkout.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoFinalizado(
        Long id,
        String cliente,
        String cep,
        List<ItemPedido> itens,
        BigDecimal subtotal,
        CotacaoFrete frete,
        BigDecimal total,
        LocalDateTime criadoEm
) {
}
