package br.com.checkout.evento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class EstoqueListener {

    private static final Logger log = LoggerFactory.getLogger(EstoqueListener.class);

    @EventListener
    public void aoFinalizarPedido(PedidoFinalizadoEvent evento) {
        evento.pedido().itens().forEach(item ->
                log.info("[ESTOQUE] Baixa de {} unidade(s) do SKU {}", item.quantidade(), item.sku()));
    }
}
