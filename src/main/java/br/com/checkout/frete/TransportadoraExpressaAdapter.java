package br.com.checkout.frete;

import br.com.checkout.domain.CotacaoFrete;
import br.com.checkout.domain.Pedido;
import br.com.checkout.frete.legado.TransportadoraExpressaClient;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class TransportadoraExpressaAdapter implements FreteStrategy {

    private final TransportadoraExpressaClient client;

    public TransportadoraExpressaAdapter(TransportadoraExpressaClient client) {
        this.client = client;
    }

    @Override
    public String codigo() {
        return "EXPRESSA";
    }

    @Override
    public boolean atende(Pedido pedido) {
        return "OK".equals(consultar(pedido).get("status"));
    }

    @Override
    public CotacaoFrete cotar(Pedido pedido) {
        Map<String, Object> resposta = consultar(pedido);

        // ===== BLOCO 1: converte_resposta_legada (centavos para BigDecimal) =====
        long centavos = ((Number) resposta.get("valor_centavos")).longValue();
        BigDecimal valor = BigDecimal.valueOf(centavos, 2);
        int prazo = Integer.parseInt(resposta.get("prazo").toString().replaceAll("\\D", ""));

        return new CotacaoFrete(codigo(), "Transportadora Expressa", valor, prazo);
    }

    private Map<String, Object> consultar(Pedido pedido) {
        // ===== BLOCO 2: adapta_entrada (kg para gramas) =====
        int pesoGramas = pedido.getPesoTotalKg().multiply(BigDecimal.valueOf(1000)).intValue();
        return client.calcularFrete(pedido.getCepNumerico(), pesoGramas);
    }
}
