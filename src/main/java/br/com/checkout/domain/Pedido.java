package br.com.checkout.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public final class Pedido {

    private final String cliente;
    private final String cep;
    private final List<ItemPedido> itens;

    private Pedido(Builder builder) {
        this.cliente = builder.cliente;
        this.cep = builder.cep;
        this.itens = List.copyOf(builder.itens);
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getCliente() {
        return cliente;
    }

    public String getCep() {
        return cep;
    }

    public String getCepNumerico() {
        return cep == null ? "" : cep.replaceAll("\\D", "");
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public BigDecimal getSubtotal() {
        return itens.stream()
                .map(ItemPedido::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getPesoTotalKg() {
        return itens.stream()
                .map(ItemPedido::pesoTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static final class Builder {

        private String cliente;
        private String cep;
        private final List<ItemPedido> itens = new ArrayList<>();

        private Builder() {
        }

        public Builder cliente(String cliente) {
            this.cliente = cliente;
            return this;
        }

        public Builder cep(String cep) {
            this.cep = cep;
            return this;
        }

        public Builder item(String sku, String descricao, int quantidade, BigDecimal precoUnitario, BigDecimal pesoKg) {
            this.itens.add(new ItemPedido(sku, descricao, quantidade, precoUnitario, pesoKg));
            return this;
        }

        public Pedido build() {
            return new Pedido(this);
        }
    }
}
