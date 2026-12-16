package br.com.checkout.validacao;

import br.com.checkout.domain.Pedido;
import br.com.checkout.domain.RegraNegocioException;

public class CepValidador extends ValidadorPedido {

    @Override
    protected void verificar(Pedido pedido) {
        if (pedido.getCep() == null || !pedido.getCep().matches("\\d{5}-?\\d{3}")) {
            throw new RegraNegocioException("CEP inválido: " + pedido.getCep());
        }
    }
}
