package br.com.checkout.repository;

import br.com.checkout.domain.PedidoFinalizado;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PedidoRepository {

    private final Map<Long, PedidoFinalizado> pedidos = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong();

    public long proximoId() {
        return sequencia.incrementAndGet();
    }

    public PedidoFinalizado salvar(PedidoFinalizado pedido) {
        pedidos.put(pedido.id(), pedido);
        return pedido;
    }

    public Optional<PedidoFinalizado> buscarPorId(Long id) {
        return Optional.ofNullable(pedidos.get(id));
    }
}
