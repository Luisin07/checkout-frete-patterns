package br.com.checkout.frete;

import br.com.checkout.domain.CotacaoFrete;
import br.com.checkout.domain.Pedido;

public interface FreteStrategy {

    String codigo();

    boolean atende(Pedido pedido);

    CotacaoFrete cotar(Pedido pedido);
}
