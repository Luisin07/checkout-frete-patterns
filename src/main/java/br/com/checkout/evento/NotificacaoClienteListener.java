package br.com.checkout.evento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class NotificacaoClienteListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoClienteListener.class);

    @EventListener
    public void aoFinalizarPedido(PedidoFinalizadoEvent evento) {
        log.info("[NOTIFICACAO] E-mail de confirmação enviado para {} - pedido #{} - total R$ {}",
                evento.pedido().cliente(), evento.pedido().id(), evento.pedido().total());
    }
}
