package br.com.checkout.api;

import br.com.checkout.domain.Pedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record PedidoRequest(
        @NotBlank String cliente,
        @NotBlank String cep,
        @NotNull @Valid List<Item> itens,
        String frete
) {

    public record Item(
            @NotBlank String sku,
            @NotBlank String descricao,
            @Min(1) int quantidade,
            @NotNull @DecimalMin("0.01") BigDecimal precoUnitario,
            @NotNull @DecimalMin("0.001") BigDecimal pesoKg
    ) {
    }

    public Pedido toPedido() {
        // ===== BLOCO 1: converte_dto_para_dominio (builder) =====
        Pedido.Builder builder = Pedido.builder().cliente(cliente).cep(cep);
        itens.forEach(i -> builder.item(i.sku(), i.descricao(), i.quantidade(), i.precoUnitario(), i.pesoKg()));
        return builder.build();
    }
}
