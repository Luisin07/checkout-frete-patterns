package br.com.checkout.frete;

import br.com.checkout.domain.CotacaoFrete;
import br.com.checkout.domain.Pedido;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class RetiradaLojaStrategy implements FreteStrategy {

    @Override
    public String codigo() {
        return "RETIRADA";
    }

    @Override
    public boolean atende(Pedido pedido) {
        return RegiaoCep.isCapitalSaoPaulo(pedido.getCepNumerico());
    }

    @Override
    public CotacaoFrete cotar(Pedido pedido) {
        return new CotacaoFrete(codigo(), "Retirada na loja (São Paulo)", new BigDecimal("0.00"), 1);
    }
}
