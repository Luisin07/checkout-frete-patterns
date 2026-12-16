package br.com.checkout.validacao;

import br.com.checkout.domain.Pedido;
import br.com.checkout.domain.RegraNegocioException;

import java.math.BigDecimal;

public class PesoMaximoValidador extends ValidadorPedido {

    private final BigDecimal pesoMaximoKg;

    public PesoMaximoValidador(BigDecimal pesoMaximoKg) {
        this.pesoMaximoKg = pesoMaximoKg;
    }

    @Override
    protected void verificar(Pedido pedido) {
        if (pedido.getPesoTotalKg().compareTo(pesoMaximoKg) > 0) {
            throw new RegraNegocioException("Peso total de " + pedido.getPesoTotalKg() + " kg excede o limite de " + pesoMaximoKg + " kg");
        }
    }
}
