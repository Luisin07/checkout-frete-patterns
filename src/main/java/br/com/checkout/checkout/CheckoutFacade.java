package br.com.checkout.checkout;

import br.com.checkout.domain.CotacaoFrete;
import br.com.checkout.domain.Pedido;
import br.com.checkout.domain.PedidoFinalizado;
import br.com.checkout.domain.RegraNegocioException;
import br.com.checkout.evento.PedidoFinalizadoEvent;
import br.com.checkout.frete.FreteService;
import br.com.checkout.repository.PedidoRepository;
import br.com.checkout.validacao.ValidadorPedido;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckoutFacade {

    private final ValidadorPedido cadeiaValidacao;
    private final FreteService freteService;
    private final PedidoRepository repository;
    private final ApplicationEventPublisher eventos;

    public CheckoutFacade(ValidadorPedido cadeiaValidacao, FreteService freteService,
                          PedidoRepository repository, ApplicationEventPublisher eventos) {
        this.cadeiaValidacao = cadeiaValidacao;
        this.freteService = freteService;
        this.repository = repository;
        this.eventos = eventos;
    }

    public List<CotacaoFrete> simularFrete(Pedido pedido) {
        cadeiaValidacao.validar(pedido);
        return freteService.cotarTodos(pedido);
    }

    public PedidoFinalizado finalizar(Pedido pedido, String codigoFrete) {
        // ===== BLOCO 1: valida_pedido (chain of responsibility) =====
        cadeiaValidacao.validar(pedido);

        // ===== BLOCO 2: cota_frete_escolhido (strategy) =====
        CotacaoFrete frete = freteService.cotar(pedido, codigoFrete);
        BigDecimal total = pedido.getSubtotal().add(frete.valor());

        // ===== BLOCO 3: persiste_pedido =====
        PedidoFinalizado finalizado = repository.salvar(new PedidoFinalizado(
                repository.proximoId(), pedido.getCliente(), pedido.getCep(), pedido.getItens(),
                pedido.getSubtotal(), frete, total, LocalDateTime.now()));

        // ===== BLOCO 4: publica_evento (observers reagem sem acoplamento) =====
        eventos.publishEvent(new PedidoFinalizadoEvent(finalizado));
        return finalizado;
    }

    public PedidoFinalizado buscar(Long id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Pedido não encontrado: " + id));
    }
}
