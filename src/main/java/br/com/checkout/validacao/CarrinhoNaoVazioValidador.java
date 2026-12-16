package br.com.checkout.validacao;

import br.com.checkout.domain.ItemPedido;
import br.com.checkout.domain.Pedido;
import br.com.checkout.domain.RegraNegocioException;

public class CarrinhoNaoVazioValidador extends ValidadorPedido {

    @Override
    protected void verificar(Pedido pedido) {
        if (pedido.getItens().isEmpty()) {
            throw new RegraNegocioException("O carrinho está vazio");
        }
        for (ItemPedido item : pedido.getItens()) {
            if (item.quantidade() <= 0) {
                throw new RegraNegocioException("Quantidade inválida para o item " + item.sku());
            }
        }
    }
}
