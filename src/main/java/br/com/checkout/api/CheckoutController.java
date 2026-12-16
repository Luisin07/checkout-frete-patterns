package br.com.checkout.api;

import br.com.checkout.checkout.CheckoutFacade;
import br.com.checkout.domain.CotacaoFrete;
import br.com.checkout.domain.PedidoFinalizado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CheckoutController {

    private final CheckoutFacade checkout;

    public CheckoutController(CheckoutFacade checkout) {
        this.checkout = checkout;
    }

    @PostMapping("/fretes/simulacao")
    public List<CotacaoFrete> simularFrete(@RequestBody @Valid PedidoRequest request) {
        return checkout.simularFrete(request.toPedido());
    }

    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoFinalizado finalizar(@RequestBody @Valid PedidoRequest request) {
        return checkout.finalizar(request.toPedido(), request.frete());
    }

    @GetMapping("/pedidos/{id}")
    public PedidoFinalizado buscar(@PathVariable Long id) {
        return checkout.buscar(id);
    }
}
